package kr.guryong.game;

import java.util.*;
import kr.guryong.core.*;
import kr.guryong.core.Skill.*;
import kr.guryong.net.Net;
import net.minecraft.server.level.*;
import net.minecraft.world.effect.*;
import net.minecraft.world.phys.Vec3;

/** 싸우는 중인 사람의 상태. 저장하지 않는다. */
public final class Fighter {
    public final ServerPlayer p; public final PlayerData d; public double hp, qi = 100, gise, shield; public Stats st; public int[] cd = new int[8]; public Skill cast; public int castT, castLen; float yaw, pitch; double rate = 1; int queued = -1, queueT, step, stepT; public int evade, guard, stun, slow, root, shieldT, hideT, markT, burnT, combat, downT = -1, reviveT, armorT, fieldT; double counter, burnDmg, armor; Vec3 field; Skill fieldSkill; public int charges = 2, chargeT; public double spring = 1; int springT, feintT, shellT, lastT, reapT, toll, tally; public double mend = 1, breath = 1; double atkBuff, hasteBuff; int buffT; ServerPlayer reviver;
    public String region = "", hint = ""; public Party party; public Channel chan; public int effLv, statT; public boolean dirty = true; Vec3 aim = Vec3.ZERO; String quickSay = ""; int jumpAir; public long lastUse;
    /** 자리에 서서 하는 일: 채집, 향로 피우기, 상자 열기, 일으키기, 낚시. */
    public static final class Channel { public final String kind, label; public int t, total; public final Vec3 at; public final Runnable done; public int bite = -1; public Channel(String k, String l, int total, Vec3 at, Runnable d) { kind = k; label = l; this.total = total; this.at = at; done = d; } }
    public Fighter(ServerPlayer p, PlayerData d) { this.p = p; this.d = d; recalc(); hp = d.hp > 0 ? Math.min(d.hp, st.hp) : st.hp; qi = d.qi; }
    /** 그 우두머리에게 져 본 횟수(다섯까지). 물그림자는 겨루는 자리라 치지 않는다. */
    int eye(kr.guryong.entity.GMob m) { return m == null || !m.def.boss || m.has(kr.guryong.entity.GMob.SHADE) ? 0 : d.lost.getOrDefault(m.def.id, 0); }
    public int lv() { return effLv; } boolean dead; public boolean down() { return downT >= 0 || dead; } public boolean on(String b) { Long t = d.buffs.get(b); return t != null && t > System.currentTimeMillis(); }
    /** 낮은 지역에서는 힘이 눌리고, 일행 중 높은 사람이 있으면 따라 올라간다. */
    public void recalc() {
        int e = d.lv; if (party != null) for (Fighter f : party.near(this, 96)) e = Math.max(e, f.d.lv - 4); if (!d.inRift && !Game.isTower(p.level())) { int r = Spawner.levelAt(p.level(), p.getX(), p.getZ()); e = Math.min(e, r + 7); } else if (d.inRift) e = Math.max(e, Math.min(d.lv + 6, Rift.level(d.riftTier) - 2));
        effLv = Math.max(1, e); double f = st == null ? 1 : hp / st.hp; st = Stats.of(d.sect, effLv, d.realm, d.on.values()); if (on("maeun") || on("yakseon")) st.hp *= 1.08; if (on("yakseon")) st.atk *= 1.05; if (on("jinbo")) st.atk *= 1.08; if (Game.world != null && Game.world.stage >= 10) { st.atk *= 1.03; st.hp *= 1.03; } if (on("eunoegui")) st.qi += .15; hp = Math.min(st.hp, f * st.hp);
    }
    double atk() { return st.atk * (buffT > 0 ? 1 + atkBuff : 1); }
    public void tick() {
        ServerLevel l = p.level(); if (++statT % 40 == 0) recalc(); if (statT % 10 == 0) { Tower w = Tower.of(this); mend = w != null ? w.mend() : d.inRift && Rift.twist(this, 4) ? .5 : 1; breath = w != null ? w.breath() : 1; } for (int i = 0; i < cd.length; i++) if (cd[i] > 0) cd[i]--; if (chargeT > 0 && --chargeT == 0) { if (++charges < maxCharges()) chargeT = dashCd(); }
        if (springT > 0) springT--; if (feintT > 0) feintT--; if (reapT > 0) reapT--; if (shellT > 0) shellT--; if (lastT > 0) lastT--; if (evade > 0) evade--; if (guard > 0) guard--; if (slow > 0) slow--; if (root > 0) root--; if (shieldT > 0 && --shieldT == 0) shield = 0; if (hideT > 0 && --hideT == 0) p.setInvisible(false); if (markT > 0) markT--; if (buffT > 0) buffT--; if (combat > 0) combat--; if (armorT > 0) armorT--; if (stepT > 0 && --stepT == 0) step = 0; if (queueT > 0 && --queueT == 0) queued = -1;
        if (burnT > 0 && --burnT % 20 == 0) Combat.raw(p, burnDmg, "burn"); if (down()) { downTick(); return; }
        qi = Math.min(100, qi + (combat > 0 ? .36 : .8) * st.qi * breath); if (combat == 0) { hp = Math.min(st.hp, hp + st.hp * (on("jumeok") ? .0014 : .0006)); if (statT % 20 == 0) gise = Math.max(0, gise - .6); } else if (on("jumeok")) hp = Math.min(st.hp, hp + st.hp * .0003);
        if (fieldT > 0) { fieldT--; if (fieldT % 20 == 0 && field != null) for (Fighter f : allies(20)) if (f.p.position().distanceTo(field) < 5.8) { f.heal(f.st.hp * fieldSkill.e("field"), false); f.armor = fieldSkill.e("armor"); f.armorT = 25; } }
        if (stun > 0) { stun--; cast = null; return; }
        if (cast != null) { castT++; Skill now = cast; for (int i = 0; i < now.hits.size() && cast == now; i++) if (Math.max(1, (int) Math.round(now.hits.get(i).at() / rate)) == castT) strike(l, now.hits.get(i), i); if (cast != null && castT >= castLen) { Skill c = cast; cast = null; if (c.slot == 0) stepT = 14; } }
        if (cast == null && queued >= 0) { int q = queued; queued = -1; use(q, yaw, pitch); }
        if (chan != null) chanTick();
    }
    void chanTick() {
        Channel c = chan; if (p.position().distanceTo(c.at) > (c.kind.equals("향로") ? 5 : 1.6) || cast != null || stun > 0) { stopChan(c.kind.equals("향로") ? "향로에서 멀어졌다" : ""); return; }
        c.t++; if (c.kind.equals("낚시")) { if (c.bite < 0 && c.t >= c.total) { c.bite = 16; Net.fx(p, new Net.Fx("bite", p.getId(), 0, 0, 0, 0, 0, 0, 0, 16, 0, "")); } else if (c.bite >= 0 && --c.bite < 0) stopChan("놓쳤다"); return; }
        if (c.t >= c.total) { chan = null; Net.msg(p, "chan", Net.o("t", 0)); c.done.run(); }
    }
    public void channel(String kind, String label, int total, Runnable done) { chan = new Channel(kind, label, total, p.position(), done); Net.msg(p, "chan", Net.o("t", total, "kind", kind, "label", label)); Net.at(p, "pose", kind.equals("낚시") ? 9999 : total, 0, 0, 0, 0, kind.equals("채집") || kind.equals("채광") ? "work" : "talk"); }
    public void stopChan(String why) { if (chan == null) return; chan = null; Net.msg(p, "chan", Net.o("t", 0)); Net.at(p, "pose", 0, 0, 0, 0, 0, ""); if (!why.isEmpty()) Game.toast(p, why); }
    int maxCharges() { return d.sect == Sect.BIYEON ? 2 : 1; } int dashCd() { Skill k = Skills.at(d.sect == null ? Sect.CHEONGSONG : d.sect, 6, 0); return (int) (k.cd * (1 - st.dodge)); }
    /** 조작이 들어왔다. slot: 0 기본, 1~4 무공, 5 오의. */
    public void use(int slot, float yaw, float pitch) {
        if (down() || stun > 0) return; this.yaw = yaw; this.pitch = pitch; if (slot < 0 || slot > 5) return; Skill k = Skills.at(d.sect == null ? Sect.CHEONGSONG : d.sect, slot, slot == 0 ? step : 0); if (d.sect == null && slot > 0) { Game.toast(p, "아직 배운 무공이 없다"); return; }
        if (cast != null) { queued = slot; queueT = 9; return; } if (k.level > d.lv) { Game.toast(p, k.ko + "은(는) " + k.level + "성에 익힌다"); return; }
        if (slot > 0 && slot < 5) { if (cd[slot] > 0) { queued = -1; return; } if (qi < k.cost) { Game.toast(p, "내공이 모자란다"); return; } qi -= k.cost; cd[slot] = (int) (k.cd * (1 - st.haste)); }
        if (slot == 5) { if (gise < 100) return; gise = st.four("imugi") ? 30 : 0; evade = Math.max(evade, 14); }
        if (slot > 0) { spring = springT > 0 && st.four("sangun") ? 1.25 : 1; if (!k.hits.isEmpty()) springT = 0; } stopChan(""); rate = buffT > 0 ? 1 + hasteBuff : 1; cast = k; castT = 0; castLen = Math.max(4, (int) Math.round(k.time / rate)); step = slot == 0 ? step + 1 : 0; stepT = 0; aim = aimPoint(k); if (hideT > 0 && !k.hits.isEmpty()) { hideT = 0; p.setInvisible(false); }
        if (d.sect == Sect.HYEONEUM || slot > 0 || true) this.yaw = assist(k, yaw);
        Net.near(p.level(), p.getX(), p.getY(), p.getZ(), 72, new Net.Fx("cast", p.getId(), (float) aim.x, (float) aim.y, (float) aim.z, this.yaw, (float) rate, 0, 0, castLen, d.sect == null ? 0x8f8468 : d.sect.color, k.id)); effects(k);
    }
    /** 조준이 살짝 빗나가도 가장 가까운 적 쪽으로 붙여 준다. */
    float assist(Skill k, float yaw) { if (k.hits.isEmpty()) return yaw; Hit h = k.hits.getFirst(); double r = h.shape() == Shape.SHOT ? 14 : h.range() + k.push * 2 + 1, best = 24; float out = yaw; for (var m : Combat.mobs(p.level(), p.position(), r)) { float y = Combat.yawTo(p.position(), m.position()); double a = Math.abs(net.minecraft.util.Mth.wrapDegrees(y - yaw)); if (a < best) { best = a; out = y; } } return out; }
    Vec3 aimPoint(Skill k) { double r = 0; for (Hit h : k.hits) if (h.shape() == Shape.TARGET) r = h.range(); if (r == 0) return p.position(); Vec3 best = null; double bs = 1e9; for (var m : Combat.mobs(p.level(), p.position(), r + 1)) { double a = Math.abs(net.minecraft.util.Mth.wrapDegrees(Combat.yawTo(p.position(), m.position()) - yaw)); if (a > 50) continue; double s = a / 10 + m.distanceTo(p) / 4; if (s < bs) { bs = s; best = m.position(); } } if (best != null) return best; double t = Math.toRadians(yaw), q = Math.clamp(r * (1 - pitch / 60), 3, r); return Combat.ground(p.level(), p.position().add(-Math.sin(t) * q, 1, Math.cos(t) * q)); }
    void effects(Skill k) {
        if (k.e("evade") > 0) evade = Math.max(evade, (int) (k.e("evade") * 20)); if (k.e("guard") > 0) { guard = (int) (k.e("guard") * 20); counter = k.e("counter"); } if (k.e("hide") > 0) { hideT = (int) (k.e("hide") * 20); p.setInvisible(true); for (var m : Combat.mobs(p.level(), p.position(), 24)) if (!m.def.boss) m.dealt.remove(p.getUUID()); } if (k.e("mark") > 0) markT = 120; double r = k.e("party");
        if (k.e("heal") > 0) for (Fighter f : allies(r)) f.heal(st.hp * k.e("heal") * (f == this ? 1 : .85), true); if (k.e("shield") > 0) for (Fighter f : allies(r)) { f.shield = Math.max(f.shield, st.hp * k.e("shield")); f.shieldT = 120; Net.at(f.p, "shield", 0, 0, 0, 120, 0xd9b45a, ""); }
        if (k.e("field") > 0) { field = p.position(); fieldT = (int) (k.e("buff") * 20); fieldSkill = k; } if (k.e("atkup") > 0) for (Fighter f : allies(r)) { f.atkBuff = k.e("atkup"); f.hasteBuff = k.e("hasteup"); f.buffT = (int) (k.e("buff") * 20); Net.at(f.p, "buff", 0, 0, 0, f.buffT, 0x9a6fae, "흥취"); }
    }
    public List<Fighter> allies(double r) { List<Fighter> l = new ArrayList<>(); l.add(this); if (r > 0) for (Fighter f : Game.all()) if (f != this && f.p.level() == p.level() && f.p.distanceTo(p) <= r && !f.down() && (party == null || f.party == party || f.party == null)) l.add(f); return l; }
    public void heal(double v, boolean show) { if (down()) return; double b = hp; hp = Math.min(st.hp, hp + v * mend); if (show && hp - b > 1) Net.at(p, "heal", (float) (hp - b), 0, 0, 0, 0x7fae5a, ""); }
    void strike(ServerLevel l, Hit h, int idx) {
        if (h.shape() == Shape.SHOT) { float y = yaw + (cast.e("fan") > 0 ? (float) ((idx % 3 - 1) * cast.e("fan")) : 0); double dy = -Math.tan(Math.toRadians(Math.clamp(pitch, -50, 40))); for (var m : Combat.mobs(l, p.position(), h.range())) if (Math.abs(net.minecraft.util.Mth.wrapDegrees(Combat.yawTo(p.position(), m.position()) - y)) < 7) { dy = (m.getY() + m.getBbHeight() * .5 - p.getY() - 1.2) / Math.max(1, Combat.flat(p, m)); break; } Combat.bolt(l, null, this, p.position().add(0, 1.2, 0), y, dy, d.sect == Sect.BIYEON ? 1.5 : 1.15, h.range(), h.wide(), h.mult(), h, cast.eff, cast.id); return; }
        Vec3 o = h.shape() == Shape.TARGET ? aim : p.position(); int n = 0; List<kr.guryong.entity.GMob> hit = new ArrayList<>(); for (var m : Combat.mobs(l, o, Math.max(h.range(), h.wide()) + 4)) if (Combat.inside(o, yaw, h, 0, false, m.position(), m.getBbWidth() / 2 + .25) && Math.abs(m.getY() - o.y) < 3.5 + m.getBbHeight() / 2) hit.add(m);
        Skill now = cast; for (var m : hit) { Combat.hit(this, m, h, now, hit.size(), n++); if (cast != now) break; }   // 반격에 끊기면 남은 적에게는 닿지 않는다
        if (!hit.isEmpty()) gain(now);
    }
    void gain(Skill k) { combat = 120; if (k.slot != 5) gise = Math.min(100, gise + (k.slot == 0 ? 2.4 : 5.0 / Math.max(1, Math.min(3, k.hits.size()))) * (1 + st.gise)); }
    public void dash(float yaw) { if (down() || stun > 0 || charges <= 0 || cast != null && cast.slot == 5) return; charges--; springT = 60; if (chargeT <= 0) chargeT = dashCd(); if (root > 0) { root = 0; p.removeEffect(MobEffects.SLOWNESS); } cast = null; queued = -1; guard = 0; stopChan(""); Skill k = Skills.at(d.sect == null ? Sect.CHEONGSONG : d.sect, 6, 0); evade = Math.max(evade, (int) (k.e("evade") * 20)); Net.near(p.level(), p.getX(), p.getY(), p.getZ(), 64, new Net.Fx("cast", p.getId(), 0, 0, 0, yaw, 1, 0, 0, k.time, d.sect == null ? 0x8f8468 : d.sect.color, k.id)); }
    public void airJump() { if (down() || qi < 6) return; qi -= 6; p.fallDistance = 0; Net.at(p, "airjump", 0, 0, 0, 0, d.sect == null ? 0x8f8468 : d.sect.color, ""); }
    public void slow(int t) { slow = Math.max(slow, t); p.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, t, 1, true, false, false)); } public void stun(int t) { stun = Math.max(stun, t); cast = null; p.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, t, 6, true, false, false)); Net.at(p, "pose", t, 0, 0, 0, 0, "stagger"); } public void root(int t) { root = Math.max(root, t); p.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, t, 6, true, false, false)); Net.at(p, "bind", t, 0, 0, 0, 0xd8d2c4, "묶였다"); } public void venom(double dps, int t) { burn(dps, t); } public void burn(double dps, int t) { if (on("haedok")) return; burnDmg = dps; burnT = Math.max(burnT, t); }
    public void collapse() {
        cast = null; stopChan(""); hp = 0; if (hideT > 0) { hideT = 0; p.setInvisible(false); } boolean help = false; for (Fighter f : Game.all()) if (f != this && !f.down() && f.p.level() == p.level() && f.p.distanceTo(p) < 64) help = true;
        if (!help) { Game.die(this); return; } downT = 500; Net.at(p, "pose", 500, 0, 0, 0, 0, "down"); Net.msg(p, "down", Net.o("t", 500)); for (Fighter f : Game.all()) if (f != this && f.p.level() == p.level()) Game.toast(f.p, d.name + " 쓰러짐. 곁에서 일으켜 세울 수 있다."); p.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 520, 6, true, false, false));
    }
    void downTick() { if (dead) return; if (--downT <= 0) { downT = -1; p.removeEffect(MobEffects.SLOWNESS); Game.die(this); } }
    public void revive() { if (!down() || dead) return; downT = -1; hp = st.hp * .4; evade = 40; p.removeEffect(MobEffects.SLOWNESS); Net.at(p, "pose", 0, 0, 0, 0, 0, ""); Net.msg(p, "down", Net.o("t", 0)); }
}
