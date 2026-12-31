package kr.guryong.game;

import com.mojang.authlib.GameProfile;
import java.util.*;
import kr.guryong.core.*;
import kr.guryong.entity.GMob;
import kr.guryong.world.Region;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.entity.FakePlayer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.*;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;

/** 화면 없는 진짜 서버에서 여러 판을 한꺼번에 벌인다. drill은 적의 모든 공격을 겪어 보고, duel은 문파와 고을의 균형을 잰다. */
public final class Arena implements ModInitializer {
    static final int ROOMS = 60; static final Deque<Game1> WAIT = new ArrayDeque<>(); static final List<Game1> DONE = new ArrayList<>(); static final Game1[] NOW = new Game1[ROOMS]; static int tick; static long t0;
    static final class Game1 { double lastHp; Map<GMob, Double> was = new IdentityHashMap<>(); String key, kind; Sect sect; int lv; String[] ids; int room, t; Fighter f; List<GMob> foes = new ArrayList<>(); Drive.Bot bot; Set<String> seen = new TreeSet<>(); int hurt; double last; boolean won; double sec, took; }
    @Override public void onInitialize() { if (System.getenv("GURYONG_ARENA") == null) return; ServerTickEvents.END_SERVER_TICK.register(s -> { try { switch (System.getenv("GURYONG_ARENA")) { case "quest" -> quest(s); case "place", "play" -> script(s); default -> step(s); } } catch (Throwable t) { t.printStackTrace(); end(1); } }); }
    // ── 진짜로 접속한 것과 같은 사람 하나로 순서대로 해 보는 점검
    record Todo(int rest, Runnable run) {} static final Deque<Todo> TODO = new ArrayDeque<>(); static int hold; static final List<io.netty.channel.embedded.EmbeddedChannel> WIRE = new ArrayList<>(); static final List<String> BAD = new ArrayList<>(); static int most;
    static void then(int wait, Runnable r) { TODO.add(new Todo(wait, r)); }
    static ServerPlayer join(MinecraftServer s, String n) { var g = new GameProfile(UUID.nameUUIDFromBytes(n.getBytes()), n); var k = net.minecraft.server.network.CommonListenerCookie.createInitial(g, false); ServerPlayer p = new ServerPlayer(s, s.overworld(), g, k.clientInformation()); var c = new net.minecraft.network.Connection(net.minecraft.network.protocol.PacketFlow.SERVERBOUND); WIRE.add(new io.netty.channel.embedded.EmbeddedChannel(c)); s.getPlayerList().placeNewPlayer(c, p, k); return p; }
    static void script(MinecraftServer s) {
        if (tick++ == 0) { t0 = System.nanoTime(); s.tickRateManager().requestGameToSprint(2000000); join(s, "막내"); if (System.getenv("GURYONG_ARENA").equals("place")) place(s); else play(s); return; }
        for (var c : WIRE) c.releaseOutbound(); if (!ready(s)) { if (++late % 2000 == 0) System.out.println("ARENA 땅을 기다리는 중 " + s.getPlayerList().getPlayers().getFirst().blockPosition() + " 남은 일 " + TODO.size()); try { Thread.sleep(2); } catch (InterruptedException e) { return; } return; } if (hold-- > 0) return; Todo t = TODO.poll(); if (t == null) { System.out.printf("ARENA 끝 %d틱 %.0f초 실패 %d%n", tick, (System.nanoTime() - t0) / 1e9, Drive.bad); end(Drive.bad == 0 ? 0 : 3); } hold = t.rest; t.run.run();
    }
    static int late; /** 둘레의 땅이 다 불러와져야 시간이 간다. */
    static boolean ready(MinecraftServer s) { ServerPlayer p = s.getPlayerList().getPlayers().getFirst(); p.level().getChunkSource().move(p); var c = p.chunkPosition(); for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) if (!p.level().getChunkSource().isPositionTicking(net.minecraft.world.level.ChunkPos.pack(c.x() + x, c.z() + z))) return false; return true; }
    static void place(MinecraftServer s) {
        then(5, () -> { Fighter f = Drive.me(s); f.d.started = true; Drive.grow(f, 60, Sect.CHEONGSONG); f.p.setGameMode(GameType.CREATIVE); }); List<String> all = new ArrayList<>(Drive.spots("npc.")); all.addAll(Drive.spots("boss.")); all.addAll(Drive.spots("yong.")); all.removeIf(k -> Game.marks().get(k).getX() > 5000 || System.getenv("ONLY") != null && !k.equals(System.getenv("ONLY")));
        for (String k : all) { String[] r = {""}; then(26, () -> { Game.world.bossAt.clear(); Drive.to(Drive.me(s), k); }); then(0, () -> { r[0] = Drive.look(Drive.me(s), k); if (!r[0].isEmpty()) hold = 30; }); then(26, () -> {}); then(0, () -> { r[0] = Drive.look(Drive.me(s), k); if (!r[0].isEmpty()) BAD.add(k + " " + r[0]); most = Math.max(most, Drive.count(s)); }); }
        then(0, () -> { Drive.ok("사람·우두머리·비석 자리 " + all.size() + "곳", BAD.isEmpty(), BAD); Drive.ok("온 땅을 돌아도 쌓이지 않는 엔티티", Drive.count(s) < 60 && most < 90, "가장 많을 때 " + most + ", 지금 " + Drive.count(s)); Drive.ok("장식 엔티티·블록엔티티 0", Drive.decor(s) == 0, Drive.decor(s)); });
    }
    static void play(MinecraftServer s) {
        then(5, () -> { Fighter f = Drive.me(s); f.d.started = true; Drive.grow(f, 30, Sect.CHEONGSONG); f.p.setGameMode(GameType.ADVENTURE); Drive.guest(s, "한솔"); }); then(0, () -> Drive.group(s));
        Map<String, java.util.function.Consumer<MinecraftServer>> at = new LinkedHashMap<>(); at.put("market", Drive::market); at.put("town", Drive::town); at.put("smith", Drive::smith); at.put("pyo", Drive::pyo); at.forEach((k, f) -> { then(30, () -> Drive.to(Drive.me(s), Drive.who(k))); then(30, () -> f.accept(s)); }); then(5, () -> Drive.pyoEnd(s));
        for (int i = 0; i < 2; i++) { int r = i; then(30, () -> Drive.to(Drive.me(s), Drive.who("rift"))); then(40, () -> Drive.riftIn(s, r)); then(60, () -> Drive.riftLoot(s, r)); then(20, () -> Drive.riftOut(s, r)); for (int k = 0; k < 12; k++) then(20, () -> Drive.heal(s)); then(10, () -> Drive.riftEnd(s, r)); }
        then(30, () -> Drive.to(Drive.me(s), Drive.who("tower"))); then(20, () -> Drive.towerIn(s)); boolean[] done = {false}; for (int i = 0; i < 60; i++) then(0, () -> { if (!done[0]) { done[0] = Drive.towerStep(s); hold = 20; } }); then(20, () -> Drive.towerEnd(s)); then(0, () -> Drive.keep(s));
    }
    // ── 의뢰 전부를 진짜 땅에서 처음부터 끝까지
    static Vec3 lastAt; static double walk, walkMain; static Fighter me; static int qi, qn, qw; static String ql = ""; static final List<String> STUCK = new ArrayList<>();
    static void quest(MinecraftServer s) {
        ServerLevel l = s.overworld(); if (tick++ == 0) { t0 = System.nanoTime(); s.tickRateManager().requestGameToSprint(2000000); ServerPlayer p = FakePlayer.get(l, new GameProfile(UUID.nameUUIDFromBytes("막내".getBytes()), "막내")); BlockPos b = Game.marks().get("spawn"); p.snapTo(b.getX() + .5, b.getY(), b.getZ() + .5, 0, 0); p.setGameMode(GameType.ADVENTURE); if (!l.players().contains(p)) l.addNewPlayer(p); PlayerData d = new PlayerData(); d.uid = p.getUUID().toString(); d.name = "막내"; d.started = true; me = new Fighter(p, d); Game.F.put(p.getUUID(), me); Drive.grow(me, 1, null); return; }
        me.hp = me.st.hp; me.dead = false; Vec3 h = me.p.position(); if (lastAt != null) { double g = Math.hypot(h.x - lastAt.x, h.z - lastAt.z); if (g > 12) { walk += g; Story.Quest c = qi < Drive.quests().size() ? Story.Q.get(Drive.quests().get(qi)) : null; if (c != null && c.kind.equals("main")) walkMain += g; } } lastAt = h; if (qw-- > 0) return; List<String> all = Drive.quests(); if (qi >= all.size()) { Drive.ok("의뢰를 순서대로 모두 마침", STUCK.isEmpty(), me.d.done.size() + "개 " + STUCK + " " + me.d.lv + "성 " + me.d.won + "냥"); System.out.printf("VERIFY 정보 걸은 거리 %.0f칸, 그중 본편 %.0f칸%n", walk, walkMain); System.out.printf("ARENA 끝 %d틱 %.0f초 실패 %d%n", tick, (System.nanoTime() - t0) / 1e9, Drive.bad); end(Drive.bad == 0 ? 0 : 3); }
        String q = all.get(qi), r = Drive.step(me, q); if (r.isEmpty()) { System.out.printf("ARENA 의뢰 %s %d틱 %.0f초%n", q, tick, (System.nanoTime() - t0) / 1e9); qi++; qn = 0; return; } ql = r; if (qn == 20) System.out.println("ARENA 더딤 " + q + " " + r + " " + me.p.position()); if (++qn > 40) { STUCK.add(q + "(" + r + ")"); qi++; qn = 0; } qw = r.startsWith("진행") || r.startsWith("맡음") ? 0 : 24;
    }
    static void end(int c) { System.out.flush(); Runtime.getRuntime().halt(c); }
    static void add(String key, String kind, Sect s, int lv, String... ids) { Game1 g = new Game1(); g.key = key; g.kind = kind; g.sect = s; g.lv = lv; g.ids = ids; WAIT.add(g); }
    static BlockPos mid(int r) { return new BlockPos(4000 + r % 10 * 160 + 8, 64, 4000 + r / 10 * 160 + 8); }
    static void step(MinecraftServer s) {
        if (tick++ == 0) {
            t0 = System.nanoTime(); s.tickRateManager().requestGameToSprint(2000000); ServerLevel l = s.getLevel(Game.TOWER); String part = System.getenv("GURYONG_ARENA");
            for (int r = 0; r < ROOMS; r++) { BlockPos m = mid(r); for (int x = -22; x <= 22; x++) for (int z = -22; z <= 22; z++) { l.setBlock(m.offset(x, -1, z), Blocks.SMOOTH_STONE.defaultBlockState(), 2); if (Math.abs(x) == 22 || Math.abs(z) == 22) for (int y = 0; y < 5; y++) l.setBlock(m.offset(x, y, z), Blocks.SMOOTH_STONE.defaultBlockState(), 2); } }
            int i = 0; for (Mobs.Def d : Mobs.ALL.values()) { int lv = d.boss ? d.level : home(d.id); if (!part.equals("duel")) add("drill", "drill", Sect.values()[i % 5], lv, d.id); if (!part.equals("drill") && !d.boss) for (int k = 0; k < 2; k++) add("home", "duel", Sect.values()[(i + k * 2) % 5], lv, d.id); i++; }
            if (!part.equals("drill")) for (int lv : new int[]{10, 20, 40}) for (Sect k : Sect.values()) for (int e = 0; e < 3; e++) for (int n = 0; n < 3; n++) { String[] ids = new String[][]{{"seongmunmangnani"}, {"sandojeok", "sandojeok", "jukyeoprang"}, {lv < 20 ? "gwakchil" : "sangun"}}[e]; add(lv + "/" + e, "spar", k, lv, ids); if (e == 2) add(lv + "=boss", "duel", k, lv, ids); }
            System.out.println("ARENA 판 " + WAIT.size());
        }
        boolean busy = false; for (int r = 0; r < ROOMS; r++) { Game1 g = NOW[r]; if (g == null && !WAIT.isEmpty()) { g = NOW[r] = WAIT.poll(); g.room = r; open(s, g); } if (g == null) continue; busy = true; if (play(s, g)) { close(g); NOW[r] = null; } }
        if (!busy) { report(); System.out.printf("ARENA 끝 %d틱 %.0f초 실패 %d%n", tick, (System.nanoTime() - t0) / 1e9, Drive.bad); end(Drive.bad == 0 ? 0 : 3); }
    }
    static int home(String id) { for (var e : Foes.HOME.entrySet()) if (e.getValue().contains(id)) { Region g = Region.valueOf(e.getKey()); return g == Region.DEULPAN ? 5 : g == Region.CHEONGHA ? 2 : g.level; } return 10; }
    static void open(MinecraftServer s, Game1 g) {
        ServerLevel l = s.getLevel(Game.TOWER); String n = "수련생" + g.room; ServerPlayer p = FakePlayer.get(l, new GameProfile(UUID.nameUUIDFromBytes(n.getBytes()), n)); BlockPos m = mid(g.room); p.snapTo(m.getX() + .5, 64.1, m.getZ() + 6, 180, 0); p.setGameMode(GameType.ADVENTURE); if (!l.players().contains(p)) l.addNewPlayer(p);
        PlayerData d = new PlayerData(); d.uid = p.getUUID().toString(); d.name = n; d.started = true; g.f = new Fighter(p, d); Game.F.put(p.getUUID(), g.f); Drive.grow(g.f, g.lv, g.sect); g.f.gise = 0; g.f.combat = 100; g.last = g.f.hp; spawn(l, g); g.bot = new Drive.Bot(g.f, g.foes, 7);
    }
    static void spawn(ServerLevel l, Game1 g) { g.foes.clear(); BlockPos m = mid(g.room); for (int i = 0; i < g.ids.length; i++) { GMob o = Spawner.spawn(l, g.ids[i], new Vec3(m.getX() + .5 + i * 2 - g.ids.length + 1, 64.1, m.getZ() - 3), g.lv, g.kind.equals("spar") ? 8 : 1, false); o.noLoot = true; o.leash = 60; o.tag = "tower"; o.provoke(g.f.p); g.foes.add(o); } }
    static boolean play(MinecraftServer s, Game1 g) {
        g.t++; if (g.kind.equals("duel")) { if (g.bot.over() || g.t > 3600) { g.won = g.bot.won() && g.t <= 3600; g.sec = g.bot.t / 20.0; g.took = g.bot.took / g.bot.hp0; return true; } g.bot.tick(); if (System.getenv("TRACE") != null && g.key.equals("10=boss") && g.sect.name().equals(System.getenv("TRACE")) && g.t % 40 == 0) { GMob m = g.foes.getFirst(); System.out.printf("ARENA %s#%d t%d hp%.0f 적%.0f %s 거리%.1f 내공%.0f 자리%.1f,%.1f 시전%s%n", g.sect, g.room, g.t, g.f.hp / g.f.st.hp * 100, m.hp() / m.maxHp() * 100, m.current() == null ? "-" : m.current().id, m.distanceTo(g.f.p), g.f.qi, g.f.p.getX() - mid(g.room).getX(), g.f.p.getZ() - mid(g.room).getZ(), g.f.cast == null ? "-" : g.f.cast.id); } return false; }
        // 겨루기: 서로 쓰러지지 않게 채워 가며 초당 피해와 다치는 정도를 잰다
        if (g.kind.equals("spar")) { for (GMob m : g.foes) { double h = g.was.getOrDefault(m, (double) m.maxHp()); if (m.hp() < h) g.sec += (h - m.hp()) / m.maxHp() * 8 / 60; if (m.hp() < m.maxHp() * .75) m.hp(m.maxHp()); g.was.put(m, (double) m.hp()); } g.f.dead = false; g.f.hp = Math.max(g.f.hp, 1); g.bot.pill = 0; Skill c0 = g.f.cast; double h0 = g.foes.getFirst().hp(); g.bot.tick(); if (System.getenv("TRACE") != null && g.key.equals("40/0") && g.sect.name().equals(System.getenv("TRACE")) && g.t < 400) { GMob m = g.foes.getFirst(); if (g.f.cast != c0 || m.hp() != g.lastHp || g.t % 20 == 0) System.out.printf("ARENA %s t%d %s 거리%.1f 적hp%.0f 상태%s 적공격%s 높이%.1f%n", g.sect, g.t, g.f.cast == null ? "-" : g.f.cast.id, m.distanceTo(g.f.p), m.hp() / m.maxHp() * 100, m.has(GMob.DOWN) ? "무너짐" : "", m.current() == null ? "-" : m.current().id, m.getY()); g.lastHp = m.hp(); } g.f.hp = g.bot.last = g.f.st.hp; if (g.t < 1200) return false; g.took = g.bot.took / g.bot.hp0 / 60; return true; }
        // 겪어 보기: 죽지 않는 사람이 다가갔다 물러났다 하며 모든 공격을 부른다
        ServerLevel l = s.getLevel(Game.TOWER); GMob m = g.foes.getFirst(); if (g.f.hp < g.last - .01) g.hurt++; g.f.hp = g.last = g.f.st.hp; g.f.dead = false; if (m.gone()) { if (g.seen.size() >= m.def.atks.size() && g.hurt > 0) return true; spawn(l, g); m = g.foes.getFirst(); }
        if (m.current() != null) g.seen.add(m.current().id); if (g.t == 500 && (!m.def.rage.isEmpty() || m.def.boss)) m.struck(g.f.p, m.maxHp() * .55, 0, 0, g.f.p.position(), false); if (g.t == 900 && m.def.boss) m.struck(g.f.p, Math.max(1, m.hp() - m.maxHp() * .25), 0, 0, g.f.p.position(), false);
        double want = 1.5 + m.getBbWidth() / 2 + (m.def.boss ? 9 : 6.5) * (1 - Math.cos(g.t * .021)); if (m.current() == null) { BlockPos c = mid(g.room); double a = Math.atan2(m.getZ() - c.getZ(), m.getX() - c.getX()) + Math.PI; double x = m.getX() + Math.cos(a) * want, z = m.getZ() + Math.sin(a) * want; x = Math.clamp(x, c.getX() - 20, c.getX() + 20); z = Math.clamp(z, c.getZ() - 20, c.getZ() + 20); Vec3 o = g.f.p.position(); double dx = x - o.x, dz = z - o.z, q = Math.max(.01, Math.hypot(dx, dz)), v = Math.min(q, .3); g.f.p.snapTo(o.x + dx / q * v, 64.1, o.z + dz / q * v, Combat.yawTo(o, m.position()), 0); l.getChunkSource().move(g.f.p); }
        return g.t > 700 && g.seen.size() >= m.def.atks.size() && g.hurt > 0 || g.t > 9000;
    }
    static void close(Game1 g) { for (GMob m : g.foes) if (!m.isRemoved()) m.discard(); for (GMob m : g.f.p.level().getEntitiesOfClass(GMob.class, new net.minecraft.world.phys.AABB(mid(g.room)).inflate(60))) m.discard(); Game.F.remove(g.f.p.getUUID()); g.f.p.removeAllEffects(); DONE.add(g); }
    static void report() {
        List<String> miss = new ArrayList<>(); int n = 0; for (Game1 g : DONE) if (g.kind.equals("drill")) { n++; List<String> no = new ArrayList<>(); for (var a : Mobs.of(g.ids[0]).atks) if (!g.seen.contains(a.id)) no.add(a.id); if (!no.isEmpty()) miss.add(g.ids[0] + " 안 쓴 공격 " + no); if (g.hurt == 0) miss.add(g.ids[0] + " 한 번도 못 때림"); } if (n > 0) Drive.ok("적 " + n + "종이 가진 공격을 모두 쓰고 실제로 맞힘", miss.isEmpty(), miss);
        List<String> odd = new ArrayList<>(); double all = 0; int c = 0, lost = 0; Map<String, double[]> per = new LinkedHashMap<>(); for (Game1 g : DONE) if (g.key.equals("home")) { double[] o = per.computeIfAbsent(g.ids[0], k -> new double[4]); o[0]++; o[1] += g.sec; o[2] += g.took; if (!g.won) { o[3]++; lost++; } c++; all += g.sec; }
        for (var e : per.entrySet()) { double[] o = e.getValue(); boolean el = Mobs.of(e.getKey()).elite; double t = o[1] / o[0], h = o[2] / o[0]; if (o[3] == o[0] || t > (el ? 60 : 28) || h > (el ? 1.4 : .9)) odd.add(String.format("%s %.0f초 피해%.0f%% 짐%d", Mobs.of(e.getKey()).ko, t, h * 100, (int) o[3])); }
        if (c > 0) { Drive.ok("제 고을에서 만난 적이 버거우면 안 됨", odd.isEmpty(), String.format("평균 %.1f초, 짐 %d/%d ", all / c, lost, c) + odd); StringBuilder b = new StringBuilder(); per.entrySet().stream().sorted(Comparator.comparingDouble(e -> -e.getValue()[2] / e.getValue()[0])).limit(12).forEach(e -> b.append(String.format("%s %.0f초/%.0f%% ", Mobs.of(e.getKey()).ko, e.getValue()[1] / e.getValue()[0], e.getValue()[2] / e.getValue()[0] * 100))); System.out.println("VERIFY 정보 가장 아픈 적 " + b); }
        for (int lv : new int[]{10, 20, 40}) {
            double[][] v = new double[5][8]; for (Game1 g : DONE) { int q = g.sect.ordinal(); if (g.key.startsWith(lv + "/")) { int e = g.key.charAt(g.key.length() - 1) - '0'; v[q][e] += g.sec / 3; v[q][3 + e] += g.took / 3; } if (g.key.equals(lv + "=boss")) { v[q][6] += g.won ? 1 : 0; v[q][7] += g.sec / 3; } } if (v[0][0] == 0) continue;
            double[] av = new double[3]; for (double[] o : v) for (int e = 0; e < 3; e++) av[e] += o[e] / 5; double lo = 9, hi = 0; for (int q = 0; q < 5; q++) { double[] o = v[q]; double x = o[0] / av[0] * .2 + o[1] / av[1] * .3 + o[2] / av[2] * .5; lo = Math.min(lo, x); hi = Math.max(hi, x); System.out.printf("VERIFY 정보 %d성 %s 하나 %.1f초(초당 피해 %.1f%%) 셋 %.1f초(%.1f%%) 우두머리 %.0f초(%.1f%%) 화력 %.2f | 혼자 우두머리 %d/3 %.0f초%n", lv, Sect.values()[q].ko, 1 / o[0], o[3] * 100, 3 / o[1], o[4] * 100, 1 / o[2], o[5] * 100, x, (int) o[6], o[7]); }
            Drive.ok("실제 싸움 화력 편차 " + lv + "성", hi / lo < 1.3, String.format("%.0f%%", 100 * (hi / lo - 1)));
        }
    }
}
