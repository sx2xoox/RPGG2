package kr.guryong.game;

import java.util.*;
import kr.guryong.core.*;
import kr.guryong.core.Skill.*;
import kr.guryong.entity.GMob;
import kr.guryong.net.Net;
import net.minecraft.core.BlockPos;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.*;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.*;

/** 맞고 때리는 계산. 날아가는 것과 바닥에 깔린 독도 엔티티가 아니라 여기 목록으로만 돈다. */
public final class Combat {
    static final Random R = new Random();
    static final class Bolt { ServerLevel l; GMob mob; Fighter by; Vec3 pos, v; double left, rad, dmg; Hit h; Map<String, Double> eff; String look; final Set<Integer> hit = new HashSet<>(); }
    static final class Pool { ServerLevel l; Vec3 pos; double r, dmg; int t; boolean slow; }
    static final class Echo { ServerLevel l; GMob mob; Vec3 o; float yaw; Hit h; boolean ring; int t; double dmg; } static final List<Echo> ECHOES = new ArrayList<>(); static final List<Bolt> BOLTS = new ArrayList<>(); static final List<Pool> POOLS = new ArrayList<>();
    public static void clear() { BOLTS.clear(); POOLS.clear(); ECHOES.clear(); }
    public static double flat(Entity a, Entity b) { return Math.hypot(a.getX() - b.getX(), a.getZ() - b.getZ()); }
    public static double flat2(Vec3 a, Vec3 b) { return Math.hypot(a.x - b.x, a.z - b.z); }
    public static float yawTo(Vec3 a, Vec3 b) { return (float) Math.toDegrees(Math.atan2(b.z - a.z, b.x - a.x)) - 90; }
    public static boolean targetable(ServerPlayer p) { Fighter f = Game.f(p); return f != null && p.isAlive() && !p.isSpectator() && !p.isCreative() && !f.down() && f.hideT <= 0 && !f.d.uid.isEmpty(); }
    public static List<GMob> mobs(ServerLevel l, Vec3 o, double r) { return l.getEntitiesOfClass(GMob.class, new AABB(o.x - r, o.y - r, o.z - r, o.x + r, o.y + r, o.z + r), m -> !m.gone() && Math.hypot(m.getX() - o.x, m.getZ() - o.z) <= r + m.getBbWidth() / 2); }
    public static int tokens(ServerPlayer p, GMob self) { int n = 0; if (p == null) return 0; for (GMob m : mobs(p.level(), p.position(), 14)) if (m != self && m.foe() == p && m.current() != null) n++; return n; }
    /** 발밑 땅을 찾는다. */
    public static Vec3 ground(ServerLevel l, Vec3 p) { BlockPos b = BlockPos.containing(p.x, p.y + 1.5, p.z); for (int i = 0; i < 12; i++) { if (!l.getBlockState(b.below()).getCollisionShape(l, b.below()).isEmpty()) return new Vec3(p.x, b.getY() - 1 + l.getBlockState(b.below()).getCollisionShape(l, b.below()).max(net.minecraft.core.Direction.Axis.Y), p.z); b = b.below(); } return p; }
    public static boolean inside(Vec3 o, float yaw, Hit h, double off, boolean ring, Vec3 q, double rad) {
        double dx = q.x - o.x, dz = q.z - o.z, d = Math.hypot(dx, dz);
        return switch (h.shape()) {
            case CIRCLE -> d <= h.range() + rad && (!ring || h.wide() <= 0 || d >= h.wide() - rad); case TARGET -> d <= h.wide() + rad;
            case ARC -> d <= h.range() + off + rad && (d < .8 + off || Math.abs(Mth.wrapDegrees((float) Math.toDegrees(Math.atan2(dz, dx)) - 90 - yaw)) <= h.wide() / 2 + Math.toDegrees(Math.atan2(rad, d)));
            case LINE -> { double a = Math.toRadians(yaw), fx = -Math.sin(a), fz = Math.cos(a), f = dx * fx + dz * fz, s = Math.abs(dx * fz - dz * fx); yield f >= -.6 - rad && f <= h.range() + off + rad && s <= h.wide() / 2 + rad; }
            default -> false; };
    }
    /** 무공이 적에게 닿았다. */
    public static void hit(Fighter f, GMob m, Hit h, Skill k, int count, int idx) { damage(f, m, h.mult(), h, k.eff, k.slot, count); }
    static void damage(Fighter f, GMob m, double mult, Hit h, Map<String, Double> eff, int slot, int count) {
        ServerPlayer p = f.p; if (m.has(GMob.TAUNT)) { m.status("", 0, 0, p); Net.at(m, "atk", 2, 14, 0, 0, 0, m.def.atks.get(0).anim); hurtPlayer(p, m, m.atkPower() * 1.5, .6, m.position()); Net.at(m, "parry", 0, 0, 0, 0, 0xc8ccd8, ""); return; }
        float rel = Mth.wrapDegrees(yawTo(m.position(), p.position()) - m.yBodyRot); boolean front = Math.abs(rel) < 80; double soft = m.soft(rel); m.tell(soft); mult *= soft; if (m.has(GMob.GUARD) && front) { Net.at(m, "block", 0, 0, 0, 0, 0xa08050, "막힘"); mult *= .12; }
        boolean back = !front; boolean crit = R.nextDouble() < f.st.crit + (back && f.d.sect == Sect.BIYEON ? .12 : 0); double cm = f.st.cdmg; if (f.st.four("mumyeong") && ++f.tally % 10 == 0) f.markT = Math.max(f.markT, 40); if (f.markT > 0) { crit = true; cm *= 1.35; f.markT = 0; }
        double d = mult * f.atk() * (.95 + R.nextDouble() * .1) * (crit ? cm : 1) * Stats.reduce(Stats.mobDef(m.lv()) * m.def.def, f.lv()) * (m.def.boss ? 1 + f.st.boss : 1) * (count > 1 ? 1 + f.st.many : 1) * (m.has(GMob.DOWN) ? f.st.four("munjigi") ? 1.62 : 1.35 : 1) * (f.st.four("gwakchil") && f.hp < f.st.hp * .5 ? 1.16 : 1) * (slot > 0 ? f.spring : f.springT > 0 && f.st.four("macheonung") ? 1.3 : 1) * (!front && f.st.four("haetae") ? 1.14 : 1) * (1 + .04 * f.eye(m)); int gap = m.lv() - f.lv(); if (gap > 6) d *= Math.max(.3, 1 - (gap - 6) * .07);
        if (f.st.leech > 0) f.hp = Math.min(f.st.hp, f.hp + Math.min(d * f.st.leech, f.st.hp * .012)); f.combat = 120;
        m.struck(p, d, h.stagger(), h.knock(), p.position(), crit); if (h.lift() > 0 && !m.def.boss) { m.setDeltaMovement(m.getDeltaMovement().x, h.lift(), m.getDeltaMovement().z); m.needsSync = true; }
        Net.near(p.level(), m.getX(), m.getY(), m.getZ(), 48, new Net.Fx("hit", m.getId(), (float) m.getX(), (float) (m.getY() + m.getBbHeight() * .6), (float) m.getZ(), f.yaw, (float) d, h.stagger(), crit ? 1 : 0, p.getId(), f.d.sect == null ? 0xc8b890 : f.d.sect.color, slot == 5 ? "ult" : slot > 0 ? "skill" : ""));
        if (!m.gone() && crit && f.st.four("heosudaejang") && f.reapT <= 0) { f.reapT = 40; tickMob(m, p, d * .5); } if (!m.gone() && slot == 5 && f.st.four("keunmul")) tickMob(m, p, d * .25); if (f.st.four("sangyeo") && ++f.toll % 14 == 0) f.heal(f.st.hp * .03, true);
        if (crit && !m.gone() && f.st.four("jukmang") && !eff.containsKey("burn")) m.status("burn", 4, f.atk() * .15, p);
        for (var e : eff.entrySet()) switch (e.getKey()) { case "burn" -> m.status("burn", 4, f.atk() * e.getValue(), p); case "slow", "root", "stun" -> m.status(e.getKey(), e.getValue(), 0, p); default -> {} }
    }
    public static void tickMob(GMob m, ServerPlayer by, double dmg) { if (by == null || Game.f(by) == null || m.gone()) return; m.struck(by, dmg, 0, 0, m.position(), false); Net.near((ServerLevel) m.level(), m.getX(), m.getY(), m.getZ(), 40, new Net.Fx("dot", m.getId(), (float) m.getX(), (float) (m.getY() + m.getBbHeight()), (float) m.getZ(), 0, (float) dmg, 0, 0, by.getId(), 0xe0803a, "")); }
    /** 플레이어가 맞는다. 피했거나 막았으면 false. */
    public static boolean hurtPlayer(ServerPlayer p, GMob m, double dmg, double kb, Vec3 from) {
        Fighter f = Game.f(p); if (f == null || f.down()) return false; if (f.evade > 0) { Net.at(p, "evade", 0, 0, 0, 0, 0x9fc8bc, "피함"); f.gise = Math.min(100, f.gise + 5); f.evade = Math.max(f.evade, 3); if (f.st.four("baek") && f.feintT <= 0) { f.markT = Math.max(f.markT, 80); f.feintT = 80; } return false; }
        if (f.guard > 0) { double c = f.counter; f.guard = 0; f.cast = null; f.evade = 14; f.gise = Math.min(100, f.gise + 8); Net.at(p, "parry", 0, 0, 0, 0, 0xc8743a, "되받아치기"); Net.at(p, "pose", 14, 0, 0, 0, 0, "heavy2"); if (m != null && !m.gone() && flat(p, m) < 9 + m.getBbWidth()) damage(f, m, c, new Hit(0, Shape.ARC, 5, 120, c, 1.1, 0, 30), Map.of(), 2, 1); hurtRaw(f, dmg * .25 * Stats.reduce(f.st.def, m == null ? f.lv() : m.lv()), "hurt"); return false; }
        double d = dmg * Stats.reduce(f.st.def, m == null ? f.lv() : m.lv()) * (.94 + R.nextDouble() * .12) * (1 - f.st.guard) * (f.armorT > 0 ? 1 - f.armor : 1) * (1 - .04 * f.eye(m)); int gap = m == null ? 0 : m.lv() - f.lv(); if (gap > 5) d *= 1 + (gap - 5) * .06; hurtRaw(f, d, "hurt"); f.combat = 160; if (f.st.four("dukkeobi") && f.shellT <= 0 && !f.down()) { f.shellT = 160; f.shield = Math.max(f.shield, f.st.hp * .14); f.shieldT = Math.max(f.shieldT, 100); Net.at(p, "shield", 0, 0, 0, 100, 0xc8b060, ""); } f.stopChan(f.chan != null ? "맞아서 멈췄다" : "");
        if (kb > 0 && !f.down()) { Vec3 v = p.position().subtract(from); double n = Math.max(.2, Math.hypot(v.x, v.z)); shove(p, new Vec3(v.x / n * kb * .55, .12 + kb * .16, v.z / n * kb * .55)); } return true;
    }
    static void hurtRaw(Fighter f, double d, String k) { if (f.shield > 0) { double s = Math.min(f.shield, d); f.shield -= s; d -= s; } f.hp -= d; Net.at(f.p, k, (float) d, (float) (d / f.st.hp), 0, 0, 0xb8322a, ""); if (f.hp <= 0 && f.st.four("muyeong") && f.lastT <= 0) { f.lastT = 3600; f.hp = f.st.hp * .3; f.evade = Math.max(f.evade, 30); Net.at(f.p, "buff", 0, 0, 0, 30, 0xc0a080, "버텨 냈다"); } if (f.hp <= 0) f.collapse(); }
    public static void raw(ServerPlayer p, double d, String k) { Fighter f = Game.f(p); if (f != null && !f.down() && f.evade <= 0) hurtRaw(f, d, k); }
    public static void shove(ServerPlayer p, Vec3 v) { p.setDeltaMovement(v); p.connection.send(new ClientboundSetEntityMotionPacket(p.getId(), v)); }
    public static void pushAll(GMob m, double r) { for (ServerPlayer p : ((ServerLevel) m.level()).players()) if (p.distanceTo(m) < r) { Vec3 v = p.position().subtract(m.position()); double n = Math.max(.3, Math.hypot(v.x, v.z)); shove(p, new Vec3(v.x / n * .9, .35, v.z / n * .9)); } }
    public static void bolt(ServerLevel l, GMob mob, Fighter by, Vec3 pos, float yaw, double dy, double speed, double range, double wide, double dmg, Hit h, Map<String, Double> eff, String look) {
        double a = Math.toRadians(yaw); Vec3 dir = new Vec3(-Math.sin(a), dy, Math.cos(a)).normalize(); Bolt b = new Bolt(); b.l = l; b.mob = mob; b.by = by; b.pos = pos; b.v = dir.scale(speed); b.left = range; b.rad = Math.max(.35, wide / 2); b.dmg = dmg; b.h = h; b.eff = eff; b.look = look; BOLTS.add(b);
        Net.near(l, pos.x, pos.y, pos.z, 72, new Net.Fx("bolt", by != null ? by.p.getId() : mob.getId(), (float) pos.x, (float) pos.y, (float) pos.z, yaw, (float) (dir.y * speed), (float) (Math.hypot(dir.x, dir.z) * speed), (float) wide, (int) Math.ceil(range / speed), by != null ? by.d.sect == null ? 0x8f8468 : by.d.sect.color : 0xc05a30, look));
    }
    public static void pool(ServerLevel l, Vec3 o, double r, int t, double dmg, int color, boolean slow) { Pool p = new Pool(); p.l = l; p.pos = o; p.r = r; p.t = t; p.dmg = dmg; p.slow = slow; POOLS.add(p); Net.near(l, o.x, o.y, o.z, 64, new Net.Fx("pool", 0, (float) o.x, (float) o.y, (float) o.z, 0, (float) r, 0, 0, t, color, "")); }
    /** 친 자리에 한 박자 늦게 다시 치는 물결. */
    public static void echo(ServerLevel l, GMob m, Vec3 o, float yaw, Hit h, boolean ring, int t, double dmg) { Echo e = new Echo(); e.l = l; e.mob = m; e.o = o; e.yaw = yaw; e.h = h; e.ring = ring; e.t = t; e.dmg = dmg; ECHOES.add(e); double off = h.shape() == Shape.CIRCLE ? 0 : m.getBbWidth() / 2; Net.near(l, o.x, o.y, o.z, 64, new Net.Fx("tele", m.getId(), (float) o.x, (float) o.y, (float) o.z, yaw, (float) (h.range() + off), (float) h.wide(), ring ? 1 : 0, t, 0x3f7a88, h.shape().name())); }
    /** 이 자리에 몇 틱 뒤 물결이 닿는지. 닿지 않으면 99. */
    public static int echoAt(ServerLevel l, Vec3 q) { int b = 99; for (Echo e : ECHOES) if (e.l == l && inside(e.o, e.yaw, e.h, e.mob.getBbWidth() / 2, e.ring, q, .5)) b = Math.min(b, e.t); return b; }
    static void echoes() { for (Iterator<Echo> it = new ArrayList<>(ECHOES).iterator(); it.hasNext(); ) { Echo e = it.next(); if (!e.mob.isRemoved() && !e.mob.gone() && --e.t > 0) continue; ECHOES.remove(e); if (e.mob.isRemoved() || e.mob.gone()) continue; Net.near(e.l, e.o.x, e.o.y, e.o.z, 64, new Net.Fx("boom", e.mob.getId(), (float) e.o.x, (float) e.o.y, (float) e.o.z, e.yaw, (float) e.h.range(), (float) e.h.wide(), e.ring ? 1 : 0, 0, 0x4a3a30, e.h.shape().name())); for (ServerPlayer p : new ArrayList<>(e.l.players())) if (targetable(p) && inside(e.o, e.yaw, e.h, e.mob.getBbWidth() / 2, e.ring, p.position(), .3) && Math.abs(p.getY() - e.o.y) < 4.7) hurtPlayer(p, e.mob, e.dmg, e.h.knock() * .5, e.o); } }
    public static void tick() {
        echoes();
        for (Iterator<Bolt> it = BOLTS.iterator(); it.hasNext(); ) { Bolt b = it.next(); if (b.mob != null && b.mob.isRemoved()) { it.remove(); continue; } Vec3 n = b.pos.add(b.v); var c = b.l.clip(new ClipContext(b.pos, n, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, net.minecraft.world.phys.shapes.CollisionContext.empty())); boolean wall = c.getType() != HitResult.Type.MISS; if (wall) n = c.getLocation(); boolean end = wall;
            if (b.by != null) { for (GMob m : mobs(b.l, n, 5)) if (!b.hit.contains(m.getId()) && m.getBoundingBox().inflate(b.rad, .3, b.rad).clip(b.pos, n).isPresent() | m.getBoundingBox().inflate(b.rad, .3, b.rad).contains(n)) { b.hit.add(m.getId()); Skill k = Skills.of(b.look); damage(b.by, m, b.dmg, b.h, b.eff, k == null ? 0 : k.slot, b.hit.size()); b.by.gain(k == null ? Skills.at(Sect.CHEONGSONG, 0, 0) : k); if (b.h.wide() < 1.6) { end = true; break; } } }
            else for (ServerPlayer p : b.l.players()) if (targetable(p) && !b.hit.contains(p.getId()) && (p.getBoundingBox().inflate(b.rad).clip(b.pos, n).isPresent() || p.getBoundingBox().inflate(b.rad).contains(n))) { b.hit.add(p.getId()); if (hurtPlayer(p, b.mob, b.dmg, b.h.knock(), b.pos)) b.mob.afflict(p, b.eff); if (b.h.wide() < 1.6) end = true; }
            b.pos = n; b.left -= b.v.length(); if (end) Net.near(b.l, n.x, n.y, n.z, 56, new Net.Fx("bend", b.by != null ? b.by.p.getId() : b.mob.getId(), (float) n.x, (float) n.y, (float) n.z, 0, 0, 0, 0, 0, 0, b.look)); if (end || b.left <= 0) it.remove(); }
        for (Iterator<Pool> it = POOLS.iterator(); it.hasNext(); ) { Pool q = it.next(); if (q.t-- <= 0) { it.remove(); continue; } if (q.t % 10 == 0) for (ServerPlayer p : q.l.players()) if (targetable(p) && Math.hypot(p.getX() - q.pos.x, p.getZ() - q.pos.z) < q.r && Math.abs(p.getY() - q.pos.y) < 2) { Fighter f = Game.f(p); if (f.on("haedok")) continue; hurtPlayerPool(f, q); } }
    }
    static void hurtPlayerPool(Fighter f, Pool q) { if (f.evade > 0) return; hurtRaw(f, q.dmg * Stats.reduce(f.st.def, f.lv()), "burn"); if (q.slow && !f.down()) f.slow(16); }
}
