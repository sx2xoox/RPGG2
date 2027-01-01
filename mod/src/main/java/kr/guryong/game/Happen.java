package kr.guryong.game;

import java.util.*;
import kr.guryong.core.*;
import kr.guryong.entity.*;
import kr.guryong.net.Net;
import kr.guryong.world.Region;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.*;
import net.minecraft.world.phys.Vec3;

/** 들판을 걷다 마주치는 일. 몇 분에 한 번 가까운 데서 벌어지고, 근처에 있으면 누구나 끼어들 수 있다. */
public final class Happen {
    public enum Kind {
        JANG("발 묶인 장사꾼", "장사꾼을 둘러싼 놈들을 쫓아낸다"), BANG("방 붙은 놈", "현상금이 걸린 놈을 잡는다"), BIMU("길 위의 비무", "무사에게 말을 걸어 한 수 겨룬다"), SAEM("용맥이 새는 자리", "몰려드는 것들을 막아 낸다"), DEUNG("혼자 걷는 등불", "등불이 멀어지기 전에 따라간다");
        public final String ko, hint; Kind(String k, String h) { ko = k; hint = h; }
    }
    public static final class Ev { public Kind k; ServerLevel l; public Vec3 at; public int t, wave, left = 6000, gap, lv, over = -1; public final List<GMob> foes = new ArrayList<>(); public Npc man; public GMob rival; final Set<UUID> in = new LinkedHashSet<>(), told = new HashSet<>(); String sent = ""; public boolean won; }
    public static final List<Ev> ON = new ArrayList<>(); static final Map<UUID, Long> NEXT = new HashMap<>(); static final Random R = new Random(); static final int SEE = 150, JOIN = 42, FULL = 8;
    static final String[][] GANG = {{"sandojeok", "mangnani", "gungsu"}, {"heukgeon", "bisukkun", "heukuigungsu"}, {"danpunghyeopgaek", "jangyobyeong", "heukgeon"}};
    static final String[] WANTED = {"외눈 만복", "절름발이 두칠", "소도둑 강쇠", "칼자국 춘삼", "쌍도끼 막돌", "빚쟁이 구만", "말도둑 천돌", "솥뚜껑 덕구"}, RIVAL = {"남쪽에서 온 조현", "검을 찾는 하윤", "떠돌이 무사 석진", "도장을 잃은 백산", "말수 적은 이겸"};
    static final String[] HELP = {"살았습니다. 이 길로 십 년을 다녔는데 이런 놈들은 처음이에요.", "짐이 남은 것만 해도 어딥니까. 이거라도 받아 가세요.", "다리가 풀려서 못 일어나겠네. 먼저 가세요, 난 좀 쉬다 가리다."}, LOSE = {"졌다. 그 걸음은 어디서 배웠나?", "내가 졌소. 다음에 만나면 술은 내가 사지.", "한 수 배웠습니다. 칼을 다시 갈아야겠네."}, WIN = {"오늘은 여기까지. 몸 추스르고 또 봅시다.", "손목에 힘이 너무 들어갔소. 다음에 다시 합시다."};
    public static void clear() { ON.clear(); NEXT.clear(); }
    static int gang(int lv) { return lv < 14 ? 0 : lv < 26 ? 1 : 2; }

    public static void tick(ServerLevel l) {
        for (Ev e : new ArrayList<>(ON)) { step(e); if (e.over == 0) { sweep(e); ON.remove(e); } }
        if (l.getGameTime() % 40 != 0) return; long now = l.getGameTime();
        for (Fighter f : new ArrayList<>(Game.all())) {
            ServerPlayer p = f.p; if (p.level() != l || p.isSpectator() || p.isCreative() || !f.d.started) continue; Long n = NEXT.putIfAbsent(p.getUUID(), now + 2400); if (n == null || n > now || f.d.lv < 3 || f.combat > 0 || f.down() || f.chan != null || !f.d.pyoTo.isEmpty() || Tower.of(f) != null) continue;
            if (ON.stream().anyMatch(e -> e.at.distanceTo(p.position()) < SEE)) continue; Vec3 v = spot(l, p); if (v != null) start(l, v, pick(l), Spawner.levelAt(l, v.x, v.z)); NEXT.put(p.getUUID(), now + (v == null ? 200 : 6000 + R.nextInt(3600)));
        }
    }
    static Kind pick(ServerLevel l) { if (l.isDarkOutside() && R.nextInt(5) < 2) return Kind.DEUNG; return Kind.values()[R.nextInt(4)]; }
    /** 마을과 우두머리 자리를 피해, 고르고 트인 땅을 찾는다. */
    static Vec3 spot(ServerLevel l, ServerPlayer p) {
        for (int i = 0; i < 14; i++) { double a = R.nextDouble() * 6.283, r = 36 + R.nextDouble() * 24, x = p.getX() + Math.cos(a) * r, z = p.getZ() + Math.sin(a) * r; if (Spawner.safe(x, z) || Spawner.nearPeople(x, z, 34) || Spawner.region(l, x, z) == Region.GWIMUN || Math.abs(x) > 2050 || Math.abs(z) > 2050) continue; if (Game.marks().entrySet().stream().anyMatch(e -> e.getKey().startsWith("boss.") && Math.hypot(e.getValue().getX() - x, e.getValue().getZ() - z) < 56)) continue;
            Vec3 v = Spawner.stand(l, x, z, p.getY()); if (v == null) continue; boolean flat = true; for (int k = 0; k < 4 && flat; k++) { Vec3 q = Spawner.stand(l, x + Math.cos(k * 1.571) * 5, z + Math.sin(k * 1.571) * 5, v.y); flat = q != null && Math.abs(q.y - v.y) <= 3; } if (flat) return v; }
        return null;
    }
    static int crowd(Ev e) { int n = 0; for (ServerPlayer p : e.l.players()) if (Combat.targetable(p) && p.position().distanceTo(e.at) < JOIN + 20) n++; return Math.max(1, n); }
    static GMob foe(Ev e, String id, double r, double a, boolean elite) { Vec3 v = null; for (int i = 0; i < 6 && v == null; i++) v = Spawner.stand(e.l, e.at.x + Math.cos(a + i) * r, e.at.z + Math.sin(a + i) * r, e.at.y); GMob m = Spawner.spawn(e.l, id, v == null ? e.at : v, e.lv, 1, elite); if (m != null) { m.leash = 44; m.tag = "happen"; e.foes.add(m); } return m; }
    static void gangUp(Ev e, int n) { String[] g = GANG[gang(e.lv)]; for (int i = 0; i < n; i++) foe(e, g[i % g.length], 4 + R.nextDouble() * 2, i * 6.283 / n, false); }
    public static Ev start(ServerLevel l, Vec3 at, Kind k, int lv) {
        Ev e = new Ev(); e.l = l; e.at = at; e.k = k; e.lv = Math.max(1, lv); ON.add(e); int n = crowd(e);
        switch (k) {
            case JANG -> { e.man = Spawner.person(l, "town" + R.nextInt(6), BlockPos.containing(at), "sit", false); gangUp(e, 3 + Math.min(4, n - 1)); }
            case BANG -> { String[] g = GANG[gang(lv)]; GMob m = foe(e, g[R.nextInt(2)], 1, 0, true); if (m != null) { m.setCustomName(Component.literal(WANTED[R.nextInt(WANTED.length)])); m.toughen(1.7 * (1 + .55 * (n - 1))); m.quick = .9; m.might = 1.1; } gangUp(e, 1 + n); }
            case BIMU -> { GMob m = foe(e, lv < 14 ? "dobusu" : lv < 28 ? "danpunghyeopgaek" : "heukgeon", 0, 0, true); if (m == null) { e.over = 0; break; } e.rival = m; m.calm = true; m.spare = true; m.noLoot = true; m.setCustomName(Component.literal(RIVAL[R.nextInt(RIVAL.length)])); m.toughen(1.5); }
            case SAEM -> e.gap = 60; case DEUNG -> { e.left = 2400; e.gap = 400; }
        }
        return e;
    }
    static void say(Ev e, net.minecraft.world.entity.Entity w, String s) { if (w != null) Net.near(e.l, w.getX(), w.getY(), w.getZ(), 40, new Net.Fx("say", w.getId(), 0, 0, 0, 0, 0, 0, 0, 90, 0, s)); }
    static void step(Ev e) {
        e.t++; if (e.over > 0) { e.over--; return; } boolean near = false; for (Fighter f : Game.all()) if (f.p.level() == e.l) { double d = f.p.position().distanceTo(e.at); near |= d < SEE + 30; if (d < JOIN && Combat.targetable(f.p) && (e.k != Kind.BIMU || e.rival != null && e.rival.dealt.containsKey(f.p.getUUID()))) e.in.add(f.p.getUUID()); }
        if (!near || --e.left <= 0) { if (e.left <= 0 && e.man != null) say(e, e.man, "다들 어디로 갔지…"); end(e, false, 0); return; }
        int live = 0; for (GMob m : e.foes) if (!m.gone()) live++; if (e.k != Kind.BIMU && e.foes.stream().anyMatch(m -> m.isRemoved() && m.hp() > 0)) { end(e, false, 0); return; }   // 다들 떠나 버려 적이 흩어진 것은 물리친 게 아니다
        switch (e.k) {
            case JANG -> { if (e.wave == 0 && !e.in.isEmpty() && e.t % 120 == 30) say(e, e.man, "거기, 좀 도와주세요!"); if (live == 0) { if (e.wave++ == 0) { gangUp(e, 2 + Math.min(4, crowd(e))); for (GMob m : e.foes) if (!m.gone()) for (ServerPlayer p : e.l.players()) if (Combat.targetable(p) && p.distanceTo(m) < 30) { m.provoke(p); break; } say(e, e.man, "뒤에 더 있어요!"); } else { say(e, e.man, HELP[R.nextInt(HELP.length)]); end(e, true, 500); } } }
            case BANG -> { GMob m = e.foes.isEmpty() ? null : e.foes.getFirst(); if (m == null || m.gone()) { if (m != null && m.hp() <= 0) end(e, true, 20); else end(e, false, 0); } else e.at = m.position(); }
            case BIMU -> { GMob m = e.rival; if (m == null || m.isRemoved()) { end(e, false, 0); break; } if (m.beaten) { say(e, m, LOSE[R.nextInt(LOSE.length)]); end(e, true, 200); } else if (!m.calm) { boolean any = false; for (ServerPlayer p : e.l.players()) any |= Combat.targetable(p) && p.distanceTo(m) < 34; if (!any) { m.calm = true; m.hp(m.maxHp()); say(e, m, WIN[R.nextInt(WIN.length)]); end(e, false, 120); } } }
            case SAEM -> { if (e.t % 50 == 0) Net.near(e.l, e.at.x, e.at.y, e.at.z, 72, new Net.Fx("vein", 0, (float) e.at.x, (float) e.at.y, (float) e.at.z, 0, e.wave, 0, 0, 50, 0x6fc2b0, "")); if (e.in.isEmpty()) break; if (live == 0 && --e.gap <= 0) { if (e.wave == 3) { end(e, true, 20); break; } e.wave++; e.gap = 50; int n = 2 + e.wave / 2 + Math.min(4, crowd(e)); Region g = Spawner.region(e.l, e.at.x, e.at.z); for (int i = 0; i < n; i++) { GMob m = foe(e, Spawner.pick(g, 1 + e.lv), 9, i * 6.283 / n + e.wave, false); if (m != null) for (ServerPlayer p : e.l.players()) if (Combat.targetable(p) && p.distanceTo(m) < 40) { m.provoke(p); break; } } } }
            case DEUNG -> wisp(e);
        }
        if (e.over < 0 && e.t % 20 == 1) tell(e, live);
    }
    /** 등불은 사람이 다가오면 조금 더 먼 데로 옮겨 간다. 다섯 번 따라가면 멈춘다. */
    static void wisp(Ev e) {
        if (e.t % 8 == 0) Net.near(e.l, e.at.x, e.at.y, e.at.z, 90, new Net.Fx("wisp", 0, (float) e.at.x, (float) e.at.y + 1.5f, (float) e.at.z, 0, 0, 0, 0, 10, 0xf0b868, "")); ServerPlayer by = null; for (ServerPlayer p : e.l.players()) if (Combat.targetable(p) && Combat.flat2(p.position(), e.at) < 3.6 && Math.abs(p.getY() - e.at.y) < 6) by = p;
        if (by == null) { if (e.wave > 0 && --e.gap <= 0) end(e, false, 0); return; } e.in.add(by.getUUID()); if (++e.wave >= 6) { Net.near(e.l, e.at.x, e.at.y, e.at.z, 72, new Net.Fx("cache", 0, (float) e.at.x, (float) e.at.y, (float) e.at.z, 0, 0, 0, 0, 0, 0, "")); end(e, true, 1); return; }
        double base = Math.atan2(e.at.z - by.getZ(), e.at.x - by.getX()); for (int i = 0; i < 16; i++) { double a = base + (i % 2 == 0 ? 1 : -1) * i * .2, r = 15 + R.nextInt(7); Vec3 v = Spawner.stand(e.l, e.at.x + Math.cos(a) * r, e.at.z + Math.sin(a) * r, e.at.y); if (v != null && Math.abs(v.y - e.at.y) < 7) { Net.near(e.l, v.x, v.y, v.z, 72, new Net.Fx("hop", 0, (float) e.at.x, (float) e.at.y + 1.5f, (float) e.at.z, 0, (float) v.x, (float) v.y + 1.5f, (float) v.z, 16, 0xf0b868, "")); e.at = v; e.gap = 300; return; } }
        e.wave = 5; e.gap = 300;
    }
    static void tell(Ev e, int live) {
        String b = switch (e.k) { case JANG -> "남은 놈 " + live; case BANG -> Math.round(Math.max(0, e.foes.getFirst().hp() / e.foes.getFirst().maxHp()) * 100) + "%"; case SAEM -> e.wave == 0 ? "" : e.wave + "/3 · 남은 것 " + live; case DEUNG -> e.wave == 0 ? "" : e.wave + "/5"; case BIMU -> ""; }; String nm = e.k == Kind.BANG && !e.foes.isEmpty() && e.foes.getFirst().getCustomName() != null ? e.foes.getFirst().getCustomName().getString() : e.k.ko;
        for (ServerPlayer p : e.l.players()) { Fighter f = Game.f(p); if (f == null) continue; double d = p.position().distanceTo(e.at); if (d < SEE) { boolean first = e.told.add(p.getUUID()); Net.msg(p, "happen", Net.o("on", 1, "a", nm, "b", e.k.hint, "c", b, "x", (int) e.at.x, "y", (int) e.at.y, "z", (int) e.at.z, "first", first ? 1 : 0)); } else if (e.told.remove(p.getUUID())) Net.msg(p, "happen", Net.o("on", 0)); }
    }
    /** 들판에서 F를 눌렀을 때: 기다리는 무사에게 비무를 청한다. */
    static Desk.Use use(Fighter f) { for (Ev e : ON) if (e.k == Kind.BIMU && e.over < 0 && e.rival != null && e.rival.calm && !e.rival.beaten && e.rival.distanceTo(f.p) < 3.6) return new Desk.Use("비무 청하기", () -> { GMob m = e.rival; if (!m.calm || m.beaten) return; m.calm = false; int n = f.party == null ? 1 : 1 + f.party.near(f, 24).size(); if (n > 1) m.toughen(1 + .55 * (n - 1)); say(e, m, "좋소. 봐주지는 않겠소."); m.provoke(f.p); }); return null; }
    static void end(Ev e, boolean won, int rest) {
        e.over = rest; e.won = won; for (UUID u : e.told) for (Fighter f : Game.all()) if (f.p.getUUID().equals(u)) Net.msg(f.p, "happen", Net.o("on", 0)); for (GMob m : e.foes) if (m != e.rival && !m.gone()) m.discard(); long now = e.l.getGameTime(); if (!won) return;
        for (Fighter f : new ArrayList<>(Game.all())) if (e.in.contains(f.p.getUUID()) && f.p.level() == e.l && f.p.position().distanceTo(e.at) < SEE && !f.down()) { NEXT.put(f.p.getUUID(), now + 6000 + R.nextInt(3600)); reward(f, e); }
    }
    /** 하루 여덟 번까지는 온전히, 그 뒤로는 셋 중 하나만큼 받는다. */
    static void reward(Fighter f, Ev e) {
        long day = System.currentTimeMillis() / 86400000; if (f.d.happenDay != day) { f.d.happenDay = day; f.d.happenN = 0; } boolean full = f.d.happenN++ < FULL; f.d.happened++; double k = full ? 1 : .34; int lv = e.lv; Game.xp(f, (int) (Stats.mobXp(lv, f.lv()) * 11 * k)); long won = Math.round((6 + lv * 2.4) * (e.k == Kind.BANG ? 3 : e.k == Kind.JANG ? 2.2 : 1) * k); f.d.won += won; String got = won + "냥";
        if (full) switch (e.k) { case JANG -> { Loot.item(f, lv < 15 ? "jumeok" : "geumchang", 2); if (R.nextInt(3) == 0) Loot.gear(f, lv, .6, 0); } case BANG -> Loot.gear(f, lv + 1, 1.6, 1); case BIMU -> { Loot.item(f, "chunggi", 1); if (R.nextInt(2) == 0) Loot.gear(f, lv + 1, 1.2, 1); } case SAEM -> Loot.item(f, f.d.lv >= Stats.CAP ? "maek" : "dolgaru", f.d.lv >= Stats.CAP ? 2 : 1 + R.nextInt(2)); case DEUNG -> { Loot.item(f, lv < 15 ? "jongi" : "honbul", 2); if (R.nextInt(2) == 0) Loot.gear(f, lv + 1, 1.3, 1); } }
        Net.msg(f.p, "title", Net.o("a", e.k.ko, "b", switch (e.k) { case JANG -> "장사꾼이 " + got + "을 쥐여 주었다"; case BANG -> "현상금 " + got; case BIMU -> "비무에서 이겼다 · " + got; case SAEM -> "새던 물길이 잦아들었다 · " + got; case DEUNG -> "등불이 멎은 자리에 꾸러미가 있었다 · " + got; }, "k", "good")); f.dirty = true;
    }
    static void sweep(Ev e) { for (GMob m : e.foes) if (!m.isRemoved()) m.discard(); if (e.man != null) e.man.discard(); }
}
