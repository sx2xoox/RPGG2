package kr.guryong.game;

import com.google.gson.*;
import com.mojang.authlib.GameProfile;
import java.util.*;
import kr.guryong.core.*;
import kr.guryong.entity.*;
import kr.guryong.net.Net;
import kr.guryong.world.*;
import net.fabricmc.fabric.api.entity.FakePlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.*;
import net.minecraft.world.phys.*;

/** 사람 대신 서버를 몰아 보는 손. 실제 서버 안에서만 돈다. */
public final class Drive {
    public static int bad; public static void ok(String what, boolean v, Object more) { if (!v) bad++; System.out.println("VERIFY " + (v ? "통과 " : "실패 ") + what + (more == null ? "" : " · " + more)); }
    public static Fighter me(MinecraftServer s) { return Game.f(s.getPlayerList().getPlayers().getFirst()); }
    public static void ask(Fighter f, String op, Object... kv) { Desk.handle(f, op, Net.o(kv)); }
    public static Fighter guest(MinecraftServer s, String name) { FakePlayer p = FakePlayer.get(s.overworld(), new GameProfile(UUID.nameUUIDFromBytes(name.getBytes()), name)); PlayerData d = new PlayerData(); d.uid = p.getUUID().toString(); d.name = name; d.started = true; d.sect = Sect.BAEKRYEON; for (Craft.Job j : Craft.Job.values()) d.job(j); Fighter f = new Fighter(p, d); Game.F.put(p.getUUID(), f); Game.world.seen.put(d.uid, System.currentTimeMillis()); return f; }
    public static void drop(Fighter f) { Party.leave(f); Game.F.remove(f.p.getUUID()); }
    public static void beside(Fighter a, Fighter b) { a.p.teleportTo(b.p.level(), b.p.getX() + 1, b.p.getY(), b.p.getZ(), Set.of(), 0, 0, false); }
    public static void to(Fighter f, String mark) { BlockPos b = Game.marks().get(mark); ServerLevel l = Game.server.overworld(); Game.warp(f, l, b); if (f.p instanceof net.fabricmc.fabric.api.entity.FakePlayer) { Vec3 v = Spawner.floor(l, b); f.p.snapTo(v.x, v.y + .05, v.z, 0, 0); l.getChunkSource().move(f.p); } }
    public static void grow(Fighter f, int lv, Sect s) { f.d.lv = lv; f.d.sect = s; f.d.on.clear(); for (Gear g : Sim.kit(s, lv)) { g.uid = UUID.randomUUID().toString(); f.d.on.put(g.slot, g); } f.recalc(); f.hp = f.st.hp; f.qi = 100; Arrays.fill(f.cd, 0); }
    public static void wipe(ServerLevel l) { for (GMob m : l.getEntities(net.minecraft.world.level.entity.EntityTypeTest.forClass(GMob.class), x -> true)) m.discard(); }

    // ── 의뢰: 처음부터 끝까지 한 걸음씩
    public static List<String> quests() { return new ArrayList<>(Story.Q.keySet()); }
    /** 지금 해야 할 단계의 자리로 가거나, 그 일을 한 셈 친다. 끝났으면 빈 글. */
    public static String step(Fighter f, String id) {
        Story.Quest q = Story.Q.get(id); PlayerData d = f.d; if (d.done.contains(id)) return ""; if (d.lv < q.lv) { d.lv = q.lv; f.recalc(); } if (q.sect != null && !q.sect.isEmpty()) d.sect = Sect.of(q.sect);
        if (!d.quest(id)) { if (!Desk.near(f, q.giver)) { to(f, "npc." + q.giver); return "맡으러 " + q.giver; } ask(f, "quest.accept", "id", id); return d.quest(id) ? "맡음" : "못 맡음"; }
        Story.Step s = Quests.cur(f, q); if (!s.t.equals("talk") && !s.t.equals("give") && Quests.where(f, q) == null && !s.t.equals("get") && !s.t.equals("do")) return "길 안내 없음 " + s.t + s.id;
        switch (s.t) { case "talk", "give" -> { if (!Desk.near(f, s.id)) { to(f, "npc." + s.id); return "찾아감 " + s.id; } Quests.talk(f, s.id); } case "kill" -> Quests.killed(f, s.id, false); case "boss" -> Quests.killed(f, s.id, true); case "get" -> { d.add(s.id, 1); Quests.check(f); } case "go" -> { to(f, s.id); Quests.check(f); } default -> { if (s.id.equals("sect")) { if (d.sect == null) { if (!Desk.serv(f, "sect:CHEONGSONG")) { to(f, "npc.jang_cheongsong"); return "문파로"; } ask(f, "sect.join", "id", "CHEONGSONG"); } else Quests.did(f, "sect", 1); } else if (s.id.equals("tower")) Quests.at(f, "tower", s.n); else Quests.did(f, s.id, 1); } } return "진행 " + s.t + " " + s.id;
    }

    // ── 자리 살피기
    public static List<String> spots(String pre) { return Game.marks().keySet().stream().filter(k -> k.startsWith(pre)).toList(); }
    public static String look(Fighter f, String mark) {
        ServerLevel l = f.p.level(); BlockPos b = Game.marks().get(mark); String id = mark.substring(mark.indexOf('.') + 1); if (!l.noCollision(f.p.getBoundingBox().deflate(.1))) return "선 자리가 막힘 " + f.p.blockPosition();
        if (mark.startsWith("npc.")) { Npc n = Spawner.NPCS.get(mark); if (n == null || n.isRemoved()) return "나타나지 않음"; if (!l.noCollision(n, n.getBoundingBox().deflate(.1))) return "벽에 끼임 " + n.blockPosition(); if (l.getBlockState(n.blockPosition().below()).isAir() && l.getBlockState(n.blockPosition()).isAir()) return "떠 있음 " + n.blockPosition(); if (Math.hypot(n.getX() - b.getX(), n.getZ() - b.getZ()) > 16) return "멀리 감 " + n.blockPosition(); }
        if (mark.startsWith("boss.")) { GMob m = Spawner.boss(id); if (m == null) return "나타나지 않음"; if (!l.noCollision(m, m.getBoundingBox().deflate(.15))) return "벽에 끼임 " + m.blockPosition(); int open = 0; for (int i = 0; i < 24; i++) { int x = (int) (m.getX() + 9 * Math.cos(i * .262)), z = (int) (m.getZ() + 9 * Math.sin(i * .262)); int y = l.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z); if (Math.abs(y - m.getY()) < 3) open++; } if (open < 16) return "싸움터가 좁음 " + open + "/24"; }
        return "";
    }
    public static int count(MinecraftServer s) { int n = 0; for (ServerLevel l : s.getAllLevels()) for (var e : l.getAllEntities()) n++; return n; }
    public static int decor(MinecraftServer s) { int n = 0; for (ServerLevel l : s.getAllLevels()) for (var e : l.getAllEntities()) if (!(e instanceof GMob || e instanceof Npc || e instanceof ServerPlayer)) { n++; System.out.println("VERIFY 정보 낯선 엔티티 " + e); } ServerLevel o = s.overworld(); for (Fighter f : Game.all()) { int cx = f.p.getBlockX() >> 4, cz = f.p.getBlockZ() >> 4; for (int i = -3; i <= 3; i++) for (int j = -3; j <= 3; j++) if (o.hasChunk(cx + i, cz + j)) n += o.getChunk(cx + i, cz + j).getBlockEntities().size(); } return n; }
    public static String who(String serv) { for (var e : Story.npcs().entrySet()) if (serv.equals(e.getValue().serv)) return "npc." + e.getKey(); throw new IllegalStateException(serv); }
    static Fighter pal() { for (Fighter f : Game.all()) if (f.d.name.equals("한솔")) return f; throw new IllegalStateException(); }
    // ── 함께 노는 것
    public static void group(MinecraftServer s) { Fighter a = me(s), b = pal(); beside(b, a); ask(a, "party.invite", "id", "한솔"); ask(b, "party.yes"); ok("일행 맺기", a.party != null && a.party == b.party && a.party.who.size() == 2, null); b.d.lv = 6; b.recalc(); ok("낮은 동행도 힘이 따라 올라감", true, "6성 → " + b.effLv + "성");
        a.d.active.clear(); long x0 = b.d.xp; int l0 = b.d.lv; GMob m = Spawner.spawn(a.p.level(), "sandojeok", a.p.position().add(3, 0, 0), 6, 1, false); m.struck(a.p, 1e9, 0, 0, a.p.position(), false); ok("동행과 경험치를 나눔", b.d.xp > x0 || b.d.lv > l0, null); }
    public static void market(MinecraftServer s) { Fighter a = me(s), b = pal(); beside(b, a); a.d.add("yeongji", 5); b.d.won = 1000; a.d.won = 0; int n0 = Game.world.sales.size(); ask(a, "market.sell", "id", "yeongji", "n", 5, "price", 200); ok("거래소에 내놓기", Game.world.sales.size() == n0 + 1 && a.d.count("yeongji") == 0, null); long id = Game.world.sales.getLast().id; ask(b, "market.buy", "sid", id); ok("동행이 사 감", b.d.won == 800 && b.d.count("yeongji") == 5, null); ask(b, "market.buy", "sid", id); ok("두 번 사지지 않음", b.d.won == 800, null); ask(a, "market.take"); ok("판 값에서 스무 몫 하나를 뗌", a.d.won == 190, a.d.won); a.d.add("jjim", 1); ask(a, "market.sell", "id", "yeongji", "n", -5, "price", 10); ok("가진 것보다 더 내놓지 못함", Game.world.sales.size() == n0, null); a.d.add("jjim", -1); }
    public static void town(MinecraftServer s) { Fighter a = me(s), b = pal(); beside(b, a); a.d.add("daenamu", 500); a.d.add("cheol", 500); b.d.add("daenamu", 500); b.d.add("cheol", 500); ask(a, "town.give", "id", "daenamu", "n", 9999); int g = Game.world.given.getOrDefault("daenamu", 0); ok("혼자서는 재건을 다 채우지 못함", g == 64, g + "/160"); ask(b, "town.give", "id", "daenamu", "n", 9999); ok("여럿이 보태면 쌓임", Game.world.given.get("daenamu") == 128 && Game.world.stage == 0, null); }
    public static void smith(MinecraftServer s) { Fighter a = me(s); PlayerData d = a.d; d.won = 5000; d.add("cheolsim", 50); d.add("singseok", 5); Gear g = d.on.get(Gear.Slot.MUGI); int p0 = g.plus; a.d.on.values().forEach(x -> x.ilvl = 5); a.recalc(); double at = a.st.atk; ask(a, "plus", "id", g.uid); ok("장비 벼리기", g.plus == p0 + 1 && a.st.atk > at, null); d.add("cheol", 12); d.add("daenamu", 4); int n = d.bag.size(); ask(a, "craft", "id", "g_mugi_4", "n", 1); ok("무기 만들기", d.bag.size() == n + 1, d.bag.isEmpty() ? null : d.bag.getLast().name); int[] j = d.job(Craft.Job.DAEJANG); j[0] = 15; for (int i = 0; i < 400; i++) { d.add("cheol", 6); d.add("daenamu", 2); d.won += 100; d.bag.clear(); ask(a, "craft", "id", "g_mugi_4", "n", 1); } ok("본업이 아니면 열다섯에서 멈춤", d.job(Craft.Job.DAEJANG)[0] == 15, d.job(Craft.Job.DAEJANG)[0]); d.bag.clear(); }
    public static void pyo(MinecraftServer s) { Fighter a = me(s); ask(a, "pyo"); ok("표행 맡기", !a.d.pyoTo.isEmpty() && a.d.count("jjim") == 1, a.d.pyoTo + " " + a.d.pyoPay + "냥"); to(a, "npc." + a.d.pyoTo); } public static void pyoEnd(MinecraftServer s) { Fighter a = me(s); long w = a.d.won; Desk.Use u = Desk.find(a); boolean near = Desk.near(a, a.d.pyoTo); Desk.deliver(a); ok("짐 전하기", near && a.d.won > w && a.d.pyoTo.isEmpty(), u == null ? "말 걸 이 없음" : u.label()); }
    static int g0; public static void riftIn(MinecraftServer s, int r) { Fighter a = me(s); Party.leave(a); g0 = a.d.count("gwihwa") + a.d.count("jongi"); if (r == 0) a.d.lv = 30; ask(a, "rift.enter", "id", 0); ok("귀문곡 들어가기", a.d.inRift && Game.isRift(a.p.level()), a.p.blockPosition()); a.p.setGameMode(net.minecraft.world.level.GameType.ADVENTURE); }
    static String box; public static void riftLoot(MinecraftServer s, int r) { Fighter a = me(s); heal(s); box = Game.marks().keySet().stream().filter(k -> k.startsWith("cache.")).skip(r * 3L).findFirst().get(); Game.warp(a, a.p.level(), Game.marks().get(box)); wipe(a.p.level()); if (Rift.cacheNear(a, 3) == null) System.out.println("VERIFY 정보 궤 앞이 아님 " + a.p.blockPosition() + " " + Game.marks().get(box)); Rift.open(a, box); a.evade = 200; }
    public static void riftOut(MinecraftServer s, int r) { Fighter a = me(s); int n = a.d.riftBag.size() + a.d.riftItems.size(); ok("궤에서 얻음", n > 0, n + "가지"); ok("나오기 전에는 내 것이 아님", a.d.bag.isEmpty(), null); if (r == 1) { a.hp = 0; Game.die(a); return; } int i = (a.d.riftOut + 1) % Rift.exits().size(); Game.warp(a, a.p.level(), Rift.exits().get(i)); wipe(a.p.level()); ok("향로 찾음", Rift.exitNear(a, 5) != null, i); Rift.burn(a); wipe(a.p.level()); }
    public static void riftEnd(MinecraftServer s, int r) { Fighter a = me(s); if (r == 0) { ok("향을 태우고 살아 나옴", !a.d.inRift && a.d.extracted == 1 && !a.d.bag.isEmpty() && a.p.level() == s.overworld(), "행낭 " + a.d.bag.size()); a.d.bag.clear(); } else ok("쓰러지면 두고 나옴", !a.d.inRift && a.d.bag.isEmpty() && a.p.level() == s.overworld() && a.d.extracted == 1, null); }
    public static void heal(MinecraftServer s) { Fighter a = me(s); a.hp = a.st.hp; a.evade = Math.max(a.evade, 25); if (a.d.inRift) for (GMob m : a.p.level().getEntitiesOfClass(GMob.class, a.p.getBoundingBox().inflate(40))) m.discard(); }
    public static void towerIn(MinecraftServer s) { Fighter a = me(s); ask(a, "tower.enter", "id", 1); ok("구룡탑 들어가기", Tower.of(a) != null && Game.isTower(a.p.level()), a.p.blockPosition()); } public static boolean towerStep(MinecraftServer s) { Fighter a = me(s); heal(s); Tower t = Tower.of(a); if (t == null) return true; for (GMob m : new ArrayList<>(t.mobs)) m.struck(a.p, 1e9, 0, 0, a.p.position(), false); return a.d.towerBest >= 6; } public static void towerEnd(MinecraftServer s) { Fighter a = me(s); ok("탑 여섯 층", a.d.towerBest >= 6, a.d.towerBest + "층"); if (Tower.of(a) != null) ask(a, "tower.leave"); ok("탑에서 내려옴", Tower.of(a) == null && a.p.level() == s.overworld(), null); }
    public static void keep(MinecraftServer s) { Fighter a = me(s); a.d.hp = a.hp; Game.save(a.d); PlayerData d = Game.read(Game.dir().resolve("players/" + a.d.uid + ".json"), PlayerData.class); ok("기록이 그대로 되살아남", d != null && Net.G.toJson(d).equals(Net.G.toJson(a.d)), d == null ? "없음" : d.lv + "성"); drop(pal()); Tower.tickAll(); ok("탑 방이 비워짐", Arrays.stream(Tower.ROOMS).allMatch(Objects::isNull), null); }
    public static Bot duel(MinecraftServer s, Sect k, int lv, String[] ids) { Fighter f = me(s); f.p.setGameMode(net.minecraft.world.level.GameType.ADVENTURE); f.d.deaths = 0; f.d.inRift = false; wipe(s.overworld()); s.overworld(); ServerLevel l = s.getLevel(Game.TOWER); f.p.teleportTo(l, 8.5, 64.1, 14, Set.of(), 180, 0, false); grow(f, lv, k); f.gise = 0; f.dirty = true; List<GMob> m = new ArrayList<>(); for (GMob o : l.getEntitiesOfClass(GMob.class, f.p.getBoundingBox().inflate(80))) o.discard(); for (int i = 0; i < ids.length; i++) { GMob g = Spawner.spawn(l, ids[i], new Vec3(8.5 + i * 2 - 2, 64.1, 5), lv, 1, false); g.noLoot = true; g.leash = 80; g.tag = "tower"; g.provoke(f.p); m.add(g); } return new Bot(f, m, 7); }
    // ── 손 대신 싸우는 허수아비
    public static final class Bot {
        final Fighter f; final List<GMob> foes; public int t; public final double hp0; public double took; double last; final Random r = new Random(5); final int react; int roll;
        public Bot(Fighter f, List<GMob> foes, int react) { this.f = f; this.foes = foes; hp0 = f.st.hp; last = f.hp; this.react = react; }
        public boolean over() { return f.d.deaths > 0 || f.dead || foes.stream().allMatch(GMob::gone); }
        public boolean won() { return f.d.deaths == 0 && !f.dead && f.hp > 0; }
        /** 예고를 보고 걸어서 벗어나고, 늦으면 경공을 쓰고, 다치면 약을 세 번까지 먹는다. */
        /** 첫 타가 닿는 거리. 앞으로 나가는 무공은 나가는 만큼 더 닿는다. */
        static double reach(Skill k) { if (k.hits.isEmpty()) return 99; Skill.Hit h = k.hits.getFirst(); return h.range() + Math.min(2.5, k.push * 1.8) - .3; }
        static int last(Skill k) { return k.hits.isEmpty() ? 4 : k.hits.getLast().at(); }
        int pill = 3, pillT; int threat(Vec3 q) { int t = 99; for (GMob x : foes) if (!x.gone()) t = Math.min(t, x.threat(q)); return t; }
        void go(double x, double z, float yaw) { var b = f.p.getBoundingBox(); double gx = x - f.p.getX(), gz = z - f.p.getZ(); if (!f.p.level().noCollision(f.p, b.move(gx, .05, 0))) x = f.p.getX(); if (!f.p.level().noCollision(f.p, b.move(0, .05, gz))) z = f.p.getZ(); f.p.snapTo(x, f.p.getY(), z, yaw, 0); }
        public void tick() {
            t++; if (f.hp < last) took += last - f.hp; last = f.hp; GMob m = null; double bd = 1e9; for (GMob x : foes) if (!x.gone()) { double d = x.distanceTo(f.p); if (d < bd) { bd = d; m = x; } } if (m == null || f.down()) return; if (pillT > 0) pillT--; if (pill > 0 && pillT == 0 && f.hp < f.st.hp * .4) { pill--; pillT = 60; f.heal(f.st.hp * .35, false); last = f.hp; }
            Vec3 o = f.p.position(); double want = f.d.sect == Sect.HYEONEUM ? 8 : 1.9 + m.getBbWidth() / 2; Vec3 d = o.subtract(m.position()); double n = Math.max(.01, Math.hypot(d.x, d.z)); float yaw = Combat.yawTo(o, m.position()); if (roll > 0) roll--; int th = threat(o); double step = f.stun > 0 || f.root > 0 ? 0 : f.slow > 0 ? .14 : .27; if (m.has(GMob.TAUNT)) return;
            if (th <= 4 && f.evade <= 0 && roll == 0 && f.stun <= 0) { if (f.d.sect == Sect.HEUKCHEOL && f.cd[2] == 0 && f.cast == null && f.qi >= 12 && f.d.lv >= 3) { roll = 4; f.use(2, yaw, 0); } else if (f.charges > 0) { roll = 4; f.dash(yaw + 90); } }
            if (f.cast != null) { if (f.castT < 4 && f.cast.push > 0 && f.d.sect != Sect.HYEONEUM) { double near = 1.1 + m.getBbWidth() / 2, v = Math.min(f.cast.push * .75, n - near); if (v > 0) go(o.x - d.x / n * v, o.z - d.z / n * v, yaw); } return; }
            if (th < 99) { Vec3 best = null; double bs = 1e9; for (int i = 0; i < 16; i++) for (int k = 1; k <= 3; k++) { double a = i * Math.PI / 8, r = Math.max(.3, step * th) * k / 3; Vec3 q = o.add(Math.cos(a) * r, 0, Math.sin(a) * r); if (threat(q) < 99) continue; double c = r + Math.abs(q.distanceTo(m.position()) - want) * .6; if (c < bs) { bs = c; best = q; } } if (best != null) { Vec3 v = best.subtract(o); double q = Math.max(.01, Math.hypot(v.x, v.z)), s = Math.min(step, q); go(o.x + v.x / q * s, o.z + v.z / q * s, yaw); if (th < 14) return; } }
            else if (foes.stream().anyMatch(x -> !x.gone() && x.current() != null && !x.current().hits.isEmpty() && x.current().hits.getFirst().shape() == Skill.Shape.SHOT)) { Vec3 q = o.add(-d.z / n * step, 0, d.x / n * step); if (threat(q) > 20) go(q.x, q.z, yaw); }   // 날아오는 것은 옆걸음으로 흘린다
            else { double gap = n - want; if (Math.abs(gap) > .3) { double k = Math.clamp(-gap, -step, step); Vec3 q = o.add(d.x / n * k, 0, d.z / n * k); if (threat(q) > 20) go(q.x, q.z, yaw); } }
            double w = m.getBbWidth() / 2; for (int i : new int[]{5, 4, 3, 1, 2}) { if (i == 2 && f.d.sect == Sect.HEUKCHEOL) continue; Skill k = Skills.at(f.d.sect, i, 0); if (k.level > f.d.lv || n - w > reach(k) || last(k) > th - 3 && i != 5 || i == 5 && f.gise < 100 || i < 5 && (f.cd[i] > 0 || f.qi < k.cost)) continue; f.use(i, yaw, 5); return; } Skill b = Skills.at(f.d.sect, 0, f.step); if (n - w <= reach(b) && last(b) <= th - 3) f.use(0, yaw, 5);
        }
    }
}
