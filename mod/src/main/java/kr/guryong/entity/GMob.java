package kr.guryong.entity;

import java.util.*;
import kr.guryong.core.*;
import kr.guryong.core.Mobs.*;
import kr.guryong.core.Skill.*;
import kr.guryong.game.*;
import kr.guryong.net.Net;
import net.minecraft.core.BlockPos;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.*;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.*;

/** 강호의 모든 적. 기본 몹을 물려받지 않고 정의(Mobs.Def)만 보고 움직인다. */
public class GMob extends PathfinderMob {
    static final EntityDataAccessor<Integer> LV = SynchedEntityData.defineId(GMob.class, EntityDataSerializers.INT), FLAG = SynchedEntityData.defineId(GMob.class, EntityDataSerializers.INT), LOOK = SynchedEntityData.defineId(GMob.class, EntityDataSerializers.INT);
    static final EntityDataAccessor<Float> HP = SynchedEntityData.defineId(GMob.class, EntityDataSerializers.FLOAT), MAX = SynchedEntityData.defineId(GMob.class, EntityDataSerializers.FLOAT), POISE = SynchedEntityData.defineId(GMob.class, EntityDataSerializers.FLOAT);
    public static final int BURN = 1, SLOW = 2, ROOT = 4, STUN = 8, GUARD = 16, TAUNT = 32, DOWN = 64, ELITE = 128, SHADE = 256;
    public final Def def; public Vec3 home; public double leash = 26; public String tag = ""; public int phase = 1; public UUID owner; public boolean silentDeath, noLoot, echo, chill; public double might = 1, quick = 1; public int rise, since; /** calm은 말을 걸기 전의 무사, spare는 지면 쓰러지지 않고 물러나는 상대. */ public boolean calm, spare, beaten; public final List<Atk> more = new ArrayList<>();
    ServerPlayer target; Atk atk; int atkT, rest = 20, wander, stunT, downT, slowT, rootT, burnT, guardT, tauntT, noSee, deadT = -1, breakLeft; double burnDmg; float lockYaw; Vec3 lockPos; Vec3[] spots; final Map<String, Integer> cds = new HashMap<>(); public final Map<UUID, Double> dealt = new HashMap<>(); ServerPlayer burner; boolean engaged; final Set<Integer> chargeHit = new HashSet<>();
    public GMob(EntityType<? extends GMob> t, Level l, Def d) { super(t, l); def = d; setPersistenceRequired(); if (d != null && d.fly) setNoGravity(false); }
    @Override protected void defineSynchedData(SynchedEntityData.Builder b) { super.defineSynchedData(b); b.define(LV, 1); b.define(FLAG, 0); b.define(LOOK, 1); b.define(HP, 1f); b.define(MAX, 1f); b.define(POISE, 1f); }
    public GMob setup(int lv, double hpMul, boolean elite) { entityData.set(LV, lv); float m = (float) (Stats.mobHp(lv) * def.hp * hpMul * (elite ? 2.6 : 1)); entityData.set(MAX, m); entityData.set(HP, m); entityData.set(POISE, (float) poiseMax()); if (elite) flag(ELITE, true); home = position(); return this; }
    public void toughen(double k) { float m = (float) (maxHp() * k); entityData.set(MAX, m); entityData.set(HP, m); }
    /** 싸우는 사람 수에 맞춰 버티는 힘을 늘린다. */
    public void crowd(int n) { float f = hp() / maxHp(), m = (float) (Stats.mobHp(lv()) * def.hp * (1 + .65 * (Math.max(1, n) - 1))); if (m > maxHp()) { entityData.set(MAX, m); entityData.set(HP, m * f); } }
    public int lv() { return entityData.get(LV); } public float hp() { return entityData.get(HP); } public float maxHp() { return entityData.get(MAX); } public void hp(float v) { entityData.set(HP, Math.clamp(v, 0, maxHp())); } public boolean has(int f) { return (entityData.get(FLAG) & f) != 0; } public void flag(int f, boolean on) { int v = entityData.get(FLAG); entityData.set(FLAG, on ? v | f : v & ~f); } public float poise() { return entityData.get(POISE); } public double poiseMax() { return def.poise * (has(ELITE) ? 1.8 : 1); } public boolean elite() { return has(ELITE); }
    /** 지금 보여 줄 모습. 큰물은 켜진 등의 수, 무명은 떠나간 용의 수, 나머지는 몇 막인지다. lamps가 0보다 작으면 큰물의 등은 다친 만큼 저절로 켜진다. */
    public int lamps = -1; public int look() { return entityData.get(LOOK); }
    public void relook() { double f = hp() / maxHp(); int v = switch (def.id) { case "mumyeong" -> f >= .62 ? 1 : Math.min(11, 2 + (int) ((.62 - f) / .62 * 9.6)); case "keunmul" -> 1 + (lamps >= 0 ? lamps : Math.min(5, (int) ((1 - f) * 7))); default -> phase; }; if (v != look()) entityData.set(LOOK, v); }
    /** 시안에 적힌 단단한 곳과 무른 곳. rel은 바라보는 쪽에서 때린 사람까지의 각도(왼쪽이 음수)다. */
    public double soft(float rel) {
        float a = Math.abs(rel); return switch (def.id) { case "haetae" -> rel < -40 && rel > -150 ? 1.5 : a < 40 ? .6 : 1; case "keunmul" -> look() >= 6 ? 1.2 : a < 65 ? .45 : 1; case "dukkeobi" -> phase > 1 && a > 110 ? 1.3 : 1; case "macheonung" -> phase == 1 && a > 55 && a < 125 ? 1.25 : 1; case "imugi" -> phase > 1 ? 1.1 : 1; case "sangyeo" -> phase == 3 ? 1.1 : 1; default -> 1; };
    }
    int softAt; /** 무른 곳과 단단한 곳을 맞았다고 가끔 알려 준다. */
    public void tell(double k) { if (k > .9 && k < 1.2 || tickCount - softAt < 14) return; softAt = tickCount; Net.at(this, k < 1 ? "block" : "soft", 0, 0, 0, 0, 0x7fe8f4, k < 1 ? "단단하다" : switch (def.id) { case "haetae" -> "깨진 어깨"; case "macheonung" -> "말 옆구리"; default -> "빈틈"; }); }
    /** 큰물의 문짝이 부서진다. */
    public void openUp(int t, String s) { atk = null; downT = t; flag(DOWN, true); Net.at(this, "anim", 1, t, 0, t, 0, "down"); Net.at(this, "break", 0, 0, 0, 0, 0xf0b050, s); }
    public void hold(int t) { rootT = Math.max(rootT, t); }
    public double atkPower() { return Stats.mobAtk(lv()) * def.atk * (elite() ? 1.25 : 1) * (phase == 3 ? 1.12 : 1) * might; }
    public boolean gone() { return deadT >= 0 || isRemoved(); } public ServerPlayer foe() { return target; } public boolean fighting() { return engaged && !gone(); }

    @Override protected void customServerAiStep(ServerLevel l) {
        if (deadT >= 0) { getNavigation().stop(); if (++deadT > 26) discard(); return; }
        if (home == null) home = position(); if (def.boss && tickCount % 10 == 0) relook();
        for (var e : cds.entrySet()) if (e.getValue() > 0) e.setValue(e.getValue() - 1);
        if (burnT > 0 && --burnT % 10 == 0) Combat.tickMob(this, burner, burnDmg / 2); if (gone()) return; flag(BURN, burnT > 0); flag(SLOW, slowT > 0); flag(ROOT, rootT > 0); if (slowT > 0) slowT--; if (rootT > 0) { rootT--; getNavigation().stop(); }
        if (guardT > 0 && --guardT == 0) flag(GUARD, false); if (tauntT > 0 && --tauntT == 0) flag(TAUNT, false);
        if (downT > 0) { getNavigation().stop(); if (--downT == 0) { flag(DOWN, false); entityData.set(POISE, (float) poiseMax()); Net.at(this, "anim", 0, 0, 0, 0, 0, "idle"); rest = 10; } return; }
        if (stunT > 0) { getNavigation().stop(); if (--stunT == 0) flag(STUN, false); return; }
        if (tickCount % 20 == 0 && poise() < poiseMax() && atk == null) entityData.set(POISE, (float) Math.min(poiseMax(), poise() + poiseMax() * (def.boss ? .02 : .12)));
        if (atk != null) { runAttack(l); return; }
        if (!calm && (tickCount % 8 == 0 || target == null)) pickTarget(l);
        if (calm) { target = null; getNavigation().stop(); var w = l.getNearestPlayer(this, 8); if (w != null) getLookControl().setLookAt(w, 20, 20); return; }
        if (target == null) { idle(); return; }
        double d = Combat.flat(this, target) - getBbWidth() / 2; getLookControl().setLookAt(target, 30, 30); boolean sees = tickCount % 5 != 0 || hasLineOfSight(target); noSee = sees ? 0 : noSee + 5;
        if (rest > 0) rest--; else if (tryAttack(d)) return;
        if (tickCount % 6 == 0 && rootT <= 0) move(d);
    }
    int lost; /** 상대가 잠깐 안 보인다고 싸움을 접지 않는다. 다섯 숨은 두리번거린다. */
    void idle() { if (engaged && home.distanceTo(position()) <= leash && lost++ < 100) { getNavigation().stop(); return; }
        if (engaged && home.distanceTo(position()) > 3) { getNavigation().moveTo(home.x, home.y, home.z, 1.2); if (tickCount % 5 == 0) hp(hp() + maxHp() * .04f); if (home.distanceTo(position()) > 60) snapTo(home); return; }
        if (engaged) { engaged = false; phase = 1; dealt.clear(); hp(maxHp()); relook(); breakLeft = 0; if (def.boss) Game.bossReset(this); }
        if (!def.boss && --wander < 0) { wander = 90 + random.nextInt(180); getNavigation().moveTo(home.x + random.nextInt(13) - 6, home.y, home.z + random.nextInt(13) - 6, .55); }
    }
    void pickTarget(ServerLevel l) {
        ServerPlayer best = null; double bs = 1e9; if (home.distanceTo(position()) > leash * (def.boss ? 1.7 : 1.6)) { target = null; return; }
        for (ServerPlayer p : l.players()) { if (!Combat.targetable(p)) continue; double d = p.distanceTo(this), r = engaged ? def.sight * 1.8 : def.sight * (lv() + 8 < Game.f(p).lv() ? .35 : .75); if (d > r || home.distanceTo(p.position()) > leash * 2) continue; if (!engaged && !hasLineOfSight(p)) continue; double s = d - Math.min(14, dealt.getOrDefault(p.getUUID(), 0.0) / maxHp() * 40) - (p == target ? 3 : 0); if (s < bs) { bs = s; best = p; } }
        if (best != null && !engaged) { engaged = true; rest = 8 + random.nextInt(16); Net.at(this, "alert", 0, 0, 0, 0, 0, ""); if (def.boss) { if (!tag.equals("tower")) rest = 52; Game.bossStart(this); } else for (GMob m : l.getEntitiesOfClass(GMob.class, getBoundingBox().inflate(9))) if (!m.engaged && !m.def.boss && m.target == null) { m.target = best; m.engaged = true; } }
        target = best; if (best != null) lost = 0;
    }
    public void provoke(ServerPlayer p) { if (target == null) { target = p; if (!engaged) { engaged = true; rest = def.boss && !tag.equals("tower") ? 52 : 6; if (def.boss) Game.bossStart(this); } } }
    double sp() { return (slowT > 0 ? .5 : 1) * (phase == 3 ? 1.15 : 1) * (def.id.equals("mumyeong") ? 1 + .03 * (look() - 1) : 1); }
    void move(double d) {
        if (def.id.equals("sangyeo") && phase == 3) { getNavigation().stop(); return; }   // 주저앉은 상여는 움직이지 못한다
        double keep = 0; for (Atk a : def.atks) keep = Math.max(keep, a.e("keep")); boolean crowd = !def.boss && Combat.tokens(target, this) >= 3;
        if (keep > 0 && d < keep * .55 && (phase == 1 || !def.boss)) { Vec3 away = position().subtract(target.position()).normalize().scale(5).add(position()); getNavigation().moveTo(away.x, away.y, away.z, sp()); }
        else if (crowd && d < 6 || keep > 0 && d < keep && noSee == 0) { double a = Math.atan2(getZ() - target.getZ(), getX() - target.getX()) + (getId() % 2 == 0 ? .7 : -.7), r = keep > 0 ? keep : 5.5; getNavigation().moveTo(target.getX() + Math.cos(a) * r, target.getY(), target.getZ() + Math.sin(a) * r, .7 * sp()); }
        else if (d > 1.4) getNavigation().moveTo(target, sp() * (engaged && d > 6 ? 1.12 : 1)); else getNavigation().stop();
    }
    boolean tryAttack(double d) {
        if (noSee > 10 || !def.boss && Combat.tokens(target, this) >= 3) return false; List<Atk> can = new ArrayList<>(); int sum = 0;
        for (Atk a : more.isEmpty() ? def.atks : all()) if (a.phase <= phase && a.until >= phase && d >= a.min && d <= a.max && cds.getOrDefault(a.id, 0) <= 0) { can.add(a); sum += a.weight; }
        if (can.isEmpty()) return false; int q = random.nextInt(sum); for (Atk a : can) if ((q -= a.weight) < 0) { begin(a); return true; } return false;
    }
    List<Atk> all() { List<Atk> l = new ArrayList<>(def.atks); l.addAll(more); return l; }
    /** 여러 갈래로 갈라지는 공격은 갈래마다 향하는 쪽이 다르다. */
    float yawOf(int i) { return lockYaw + (float) (atk == null ? 0 : atk.e("turn") * i); }
    public Atk current() { return atk; } public int windLeft() { return atk == null ? -1 : wind() - atkT; }
    /** 이 자리에 서 있으면 몇 틱 뒤에 맞는지. 안전하면 99. */
    public int threat(Vec3 q) { if (atk == null || spots == null || atkT < 6) return 99; int best = 99; for (int i = 0; i < spots.length; i++) { Hit h = atk.hits.get(i); int t = wind() + h.at() - atkT; if (t < 0 || t >= best || h.shape() == Shape.SHOT) continue; if (Combat.inside(spots[i], yawOf(i), h, getBbWidth() / 2, h.wide() > 0 && atk.e("ring") > 0, q, .5)) best = t; } return best; }
    /** 공격 시작: 방향을 정하고 바닥에 예고를 그린다. */
    void begin(Atk a) {
        if (a.e("blink") > 0) blink(); atk = a; atkT = 0; chargeHit.clear(); cds.put(a.id, (int) (a.cd * (phase == 3 ? .8 : 1))); getNavigation().stop(); Vec3 tp = target.position(); lockPos = position(); lockYaw = Combat.yawTo(position(), tp); setYRot(lockYaw); yBodyRot = yHeadRot = lockYaw; int wind = wind();
        spots = new Vec3[a.hits.size()]; ServerLevel l = (ServerLevel) level(); List<ServerPlayer> ps = new ArrayList<>(); for (ServerPlayer p : l.players()) if (Combat.targetable(p) && p.distanceTo(this) < 30) ps.add(p); if (ps.isEmpty()) ps.add(target);
        Net.at(this, "atk", wind, a.len, 0, a.hits.isEmpty() ? 0 : 1, 0, a.anim); if (!a.say.isEmpty()) Net.near(l, getX(), getY(), getZ(), 48, new Net.Fx("say", getId(), 0, 0, 0, 0, 0, 0, 0, 70, 0, a.say));
        for (int i = 0; i < spots.length; i++) {
            Hit h = a.hits.get(i); Vec3 s = lockPos; if (h.shape() == Shape.TARGET) { ServerPlayer p = ps.get(i % ps.size()); double sp = i < ps.size() ? 0 : 2.2 + h.wide() + Math.max(0, a.hits.size() - 4) * .9; double an = random.nextDouble() * 6.28; s = Combat.ground(l, p.position().add(Math.cos(an) * sp * random.nextDouble(), 0, Math.sin(an) * sp * random.nextDouble())); if (a.e("leap") > 0 && s.distanceTo(lockPos) > h.range()) s = lockPos.add(s.subtract(lockPos).normalize().scale(h.range())); }
            spots[i] = s; if (h.shape() != Shape.SHOT) { double off = getBbWidth() / 2; Net.near(l, s.x, s.y, s.z, 64, new Net.Fx("tele", getId(), (float) s.x, (float) s.y, (float) s.z, yawOf(i), (float) (h.range() + (h.shape() == Shape.CIRCLE ? 0 : off)), (float) h.wide(), a.e("ring") > 0 ? 1 : 0, wind + h.at(), 0xb8322a, h.shape().name())); }
            else if (i == 0) Net.near(l, s.x, s.y, s.z, 64, new Net.Fx("tele", getId(), (float) s.x, (float) s.y, (float) s.z, lockYaw, (float) Math.min(h.range(), 14), .5f, 0, wind, 0xb8322a, "LINE"));
        }
        if (a.e("guard") > 0) { flag(GUARD, true); guardT = wind + (int) (a.e("guard") * 20); } if (a.e("break") > 0) breakLeft = (int) a.e("break");
    }
    int wind() { return Math.max(7, (int) Math.round(atk.wind * (phase == 3 ? .85 : 1) * (def.id.equals("mumyeong") ? 1 - .022 * (look() - 1) : 1) * quick)); }
    void runAttack(ServerLevel l) {
        Atk a = atk; int w = wind(), t = atkT++ - w; getNavigation().stop(); setYRot(lockYaw); yBodyRot = yHeadRot = lockYaw;
        if (t == 0) {
            if (a.e("charge") != 0) { double s = a.e("charge"); chargeV(s); } if (a.e("leap") > 0 && spots.length > 0) { Vec3 v = spots[0].subtract(position()); double f = 7; setDeltaMovement(v.x / f, .42 + v.y * .06, v.z / f); needsSync = true; }
            if (a.e("taunt") > 0) { flag(TAUNT, true); tauntT = (int) (a.e("taunt") * 20); } if (a.e("heal") > 0 && (breakLeft > 0 || a.e("break") == 0)) { hp(hp() + (float) (maxHp() * a.e("heal"))); Net.at(this, "heal", 0, 0, 0, 0, 0x7fae5a, ""); }
            if (a.e("summon") > 0) for (int i = 0; i < a.e("summon"); i++) { double an = i * 6.28 / a.e("summon"); GMob m = Spawner.spawn(l, a.summon, Combat.ground(l, position().add(Math.cos(an) * 5, 1, Math.sin(an) * 5)), Math.max(1, lv() - 2), .6, false); if (m != null) { m.tag = "add:" + getId(); m.noLoot = true; m.leash = 60; m.target = target; m.engaged = true; } }
        }
        for (int i = 0; i < a.hits.size(); i++) if (a.hits.get(i).at() == t) strike(l, a, a.hits.get(i), i);
        if (a.e("suicide") > 0 && !a.hits.isEmpty() && t >= a.hits.getLast().at()) { noLoot = true; entityData.set(HP, 0f); if (target != null) dealt.merge(target.getUUID(), 1.0, Double::sum); fall(target); return; }
        if (t >= a.len - a.wind) { atk = null; rest = def.idle + random.nextInt(14); if (phase == 3 || quick < 1) rest /= 2; }
    }
    /** 연기를 남기고 상대 등 뒤로 옮긴다. 설 자리가 없으면 그대로 있는다. */
    void blink() { double r = Math.toRadians(target.getYRot()); Vec3 v = Combat.ground((ServerLevel) level(), target.position().add(Math.sin(r) * 2.4, 1, -Math.cos(r) * 2.4)); if (Math.abs(v.y - target.getY()) > 2.5 || !level().noCollision(this, getBoundingBox().move(v.subtract(position())).deflate(.05).move(0, .1, 0))) return; Net.at(this, "smoke", 0, 0, 0, 0, 0, ""); snapTo(v.x, v.y, v.z, getYRot(), 0); Net.near((ServerLevel) level(), v.x, v.y, v.z, 48, new Net.Fx("smoke", getId(), (float) v.x, (float) v.y, (float) v.z, 0, 0, 0, 0, 0, 0, "")); }
    void chargeV(double s) { double r = Math.toRadians(lockYaw); setDeltaMovement(-Math.sin(r) * s, .1, Math.cos(r) * s); needsSync = true; }
    void strike(ServerLevel l, Atk a, Hit h, int i) {
        double dmg = atkPower() * h.mult(); Vec3 o = a.e("leap") > 0 ? position() : spots[i];
        if (h.shape() == Shape.SHOT) { int n = Math.max(1, a.hits.size()); float y = a.e("fan") > 0 ? lockYaw + (i - (n - 1) / 2f) * (float) a.e("fan") : target != null && i > 0 ? Combat.yawTo(position(), target.position()) : lockYaw; double dy = target == null ? 0 : Math.clamp((target.getY() + 1 - getY() - getBbHeight() * .6) / Math.max(3, distanceTo(target)), -.7, .7); Combat.bolt(l, this, null, position().add(0, getBbHeight() * .6, 0), y, dy, a.look.endsWith("arrow") || a.look.equals("knife") ? 1.3 : a.look.equals("wave") ? 1 : .8, h.range(), h.wide(), dmg, h, a.eff, a.look); return; }
        Net.near(l, o.x, o.y, o.z, 64, new Net.Fx("boom", getId(), (float) o.x, (float) o.y, (float) o.z, yawOf(i), (float) h.range(), (float) h.wide(), a.e("ring") > 0 ? 1 : 0, 0, def.boss ? 0x6a2a20 : 0x4a3a30, h.shape().name()));
        for (ServerPlayer p : l.players()) if (Combat.targetable(p) && Combat.inside(o, yawOf(i), h, getBbWidth() / 2, a.e("ring") > 0, p.position(), .3) && Math.abs(p.getY() - o.y) < 3.2 + (def.boss ? 1.5 : 0)) {
            if (a.id.equals("glare")) { Vec3 lk = p.getLookAngle(), to = position().subtract(p.position()).normalize(); if (lk.x * to.x + lk.z * to.z < .15) { Game.toast(p, "눈길을 피했다."); continue; } }
            if (Combat.hurtPlayer(p, this, dmg, h.knock(), o)) { afflict(p, a.eff); if (chill && Game.f(p) != null) Game.f(p).slow(24); } }
        if (echo && !more.contains(a)) Combat.echo(l, this, o, yawOf(i), h, a.e("ring") > 0, 18, dmg * .6);
        if (a.e("pool") > 0) Combat.pool(l, o, h.shape() == Shape.TARGET ? h.wide() : h.range(), (int) (a.e("pool") * 20), atkPower() * .14, def.id.equals("imugi") || a.e("burn") > 0 || def.id.equals("jaeuimangnyeong") ? 0xd8602a : def.id.equals("deungbuljigi") ? 0x9a2a30 : def.id.equals("keunmul") ? 0x3f7a88 : 0x7a9a4a, a.e("slow") > 0);
    }
    /** 맞은 사람에게 따라붙는 것들. 직접 맞든 날아온 것에 맞든 같다. */
    public void afflict(ServerPlayer p, Map<String, Double> e) {
        Fighter f = Game.f(p); if (f == null) return; double v = e.getOrDefault("slow", 0.0); if (v > 0) f.slow((int) (v * 20)); if ((v = e.getOrDefault("stun", 0.0)) > 0) f.stun((int) (v * 20)); if ((v = e.getOrDefault("burn", 0.0)) > 0) f.burn(atkPower() * v, 80); if ((v = e.getOrDefault("venom", 0.0)) > 0) f.venom(atkPower() * v, 100); if ((v = e.getOrDefault("root", 0.0)) > 0) f.root((int) (v * 20));
        if ((v = e.getOrDefault("blind", 0.0)) > 0) Net.msg(p, "blind", Net.o("t", (int) (v * 20))); if ((v = e.getOrDefault("leech", 0.0)) > 0) { hp(hp() + (float) (maxHp() * v)); Net.at(this, "heal", 0, 0, 0, 0, 0xb8322a, ""); }
        if ((v = e.getOrDefault("pull", 0.0)) > 0) { Vec3 d = position().subtract(p.position()); Combat.shove(p, new Vec3(d.x * .3 * v, .35 * v, d.z * .3 * v)); }
    }
    /** 맞았을 때. 자세가 무너지면 크게 휘청인다. */
    public void struck(ServerPlayer by, double dmg, int stagger, double kb, Vec3 from, boolean crit) {
        if (gone() || calm) return; provoke(by); dealt.merge(by.getUUID(), dmg, Double::sum); hp(hp() - (float) dmg); if (breakLeft > 0 && (breakLeft -= stagger) <= 0) { atk = null; downT = 60; flag(DOWN, true); Net.at(this, "anim", 1, 60, 0, 60, 0, "down"); Net.at(this, "break", 0, 0, 0, 0, 0xc8963a, def.broke); }
        if (downT <= 0 && stagger > 0) { float p = poise() - stagger; entityData.set(POISE, Math.max(0, p)); if (p <= 0) { atk = null; downT = def.boss ? 84 : 26; guardT = tauntT = 0; flag(GUARD, false); flag(TAUNT, false); flag(DOWN, true); Net.at(this, "anim", 1, downT, 0, downT, 0, def.boss ? "down" : "stagger"); Net.at(this, "break", 0, 0, 0, 0, 0xc8963a, def.boss ? "자세가 무너졌다" : ""); } else if (!def.boss && atk == null) Net.at(this, "flinch", 0, 0, 0, 0, 0, ""); }
        if (!def.boss && kb > 0 && !def.still) { Vec3 v = position().subtract(from); double n = Math.max(.1, Math.hypot(v.x, v.z)), k = kb * .55 / Math.sqrt(Math.max(1, def.hp)); setDeltaMovement(getDeltaMovement().scale(.4).add(v.x / n * k, .06 + kb * .1, v.z / n * k)); needsSync = true; }
        if (hp() <= 0 && spare) { hp(1); beaten = calm = true; atk = null; target = null; downT = 0; flag(DOWN, false); flag(GUARD, false); Net.at(this, "anim", 1, 40, 0, 40, 0, "stagger"); return; }
        if (hp() <= 0) { if (rise-- > 0) { hp(maxHp() * .4f); atk = null; rest = 30; guardT = tauntT = 0; flag(GUARD, false); flag(TAUNT, false); Net.at(this, "atk", 20, 34, 0, 0, 0, def.cry); Net.at(this, "phase", phase, 0, 0, 0, 0x3f7a88, "물이 다시 차오른다. 아직 끝나지 않았다."); Combat.pushAll(this, 8); return; } fall(by); return; }
        if (!def.rage.isEmpty() && phase == 1 && hp() < maxHp() * .5) { phase = 3; rest = 8; Net.at(this, "phase", 3, 0, 0, 0, 0xb8322a, ""); Net.near((ServerLevel) level(), getX(), getY(), getZ(), 48, new Net.Fx("say", getId(), 0, 0, 0, 0, 0, 0, 0, 50, 0, def.rage)); }
        if (def.boss) { double f = hp() / maxHp(); int np = f < .3 && !def.phase3.isEmpty() ? 3 : f < .62 && !def.phase2.isEmpty() ? 2 : 1; if (np > phase) { phase = np; atk = null; guardT = 0; flag(GUARD, false); rest = 24; Net.at(this, "atk", 20, 34, 0, 0, 0, def.cry); Net.at(this, "phase", phase, 0, 0, 0, 0xb8322a, np == 2 ? def.phase2 : def.phase3); Combat.pushAll(this, 8); } relook(); }
    }
    public void status(String k, double sec, double dmg, ServerPlayer by) { int t = (int) (sec * 20); double r = def.boss ? .4 : 1; switch (k) { case "burn" -> { burnT = 80; burnDmg = dmg * (def.id.equals("heosudaejang") ? 2 : 1); burner = by; } case "slow" -> slowT = Math.max(slowT, (int) (t * r)); case "root" -> { if (def.boss) slowT = Math.max(slowT, t); else rootT = t; } case "stun" -> { if (!def.boss && downT <= 0) { stunT = t; atk = null; flag(STUN, true); Net.at(this, "anim", 1, t, 0, t, 0, "stagger"); } } } }
    public boolean slowed() { return slowT > 0 || rootT > 0; }
    void fall(ServerPlayer by) { deadT = 0; atk = null; entityData.set(HP, 0f); entityData.set(FLAG, 0); setNoAi(false); Net.at(this, "anim", 2, 24, 0, 24, 0, "death"); Game.mobDead(this, by); }
    @Override public boolean hurtServer(ServerLevel l, DamageSource s, float d) { if (gone() || s.getEntity() != null) return false; if (s.is(net.minecraft.world.damagesource.DamageTypes.FELL_OUT_OF_WORLD) || s.is(net.minecraft.world.damagesource.DamageTypes.GENERIC_KILL)) { discard(); return true; } if (tickCount % 20 == 0 && (isInLava() || isUnderWater()) && home != null) { if (def.boss) snapTo(home); else if (!engaged) discard(); } return false; }
    @Override public boolean isPushable() { return !def.boss && deadT < 0; } @Override public boolean removeWhenFarAway(double d) { return false; } @Override public boolean isPickable() { return deadT < 0; } @Override public boolean fireImmune() { return true; } @Override public boolean causeFallDamage(double d, float m, DamageSource s) { return false; }
}
