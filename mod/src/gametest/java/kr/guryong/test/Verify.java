package kr.guryong.test;

import java.util.*;
import java.util.function.*;
import kr.guryong.core.*;
import kr.guryong.entity.*;
import kr.guryong.game.*;
import net.fabricmc.fabric.api.client.gametest.v1.context.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.phys.Vec3;

/** 진짜 서버에서 처음부터 끝까지 돌려 본다. GURYONG_VERIFY=quest|place|play|fight */
final class Verify {
    static void run(ClientGameTestContext c, TestSingleplayerContext w, String part) {
        w.getServer().runCommand("gamerule log_admin_commands false"); w.getServer().runCommand("gamerule send_command_feedback false"); c.getInput().resizeWindow(160, 90); w.getServer().runCommand("tick rate 100"); c.waitTicks(20); c.runOnClient(m -> m.gui.setScreen(null)); c.waitTicks(14); c.runOnClient(m -> m.gui.setScreen(null));
        switch (part) { case "quest" -> quest(c, w); case "place" -> place(c, w); case "play" -> play(c, w); case "fight" -> fight(c, w); default -> throw new IllegalArgumentException(part); }
        System.out.println("VERIFY 끝 " + part + " 실패 " + Drive.bad); if (Drive.bad > 0) throw new AssertionError("실패 " + Drive.bad);
    }
    static <T> T on(TestSingleplayerContext w, Function<MinecraftServer, T> f) { Object[] o = new Object[1]; w.getServer().runOnServer(s -> o[0] = f.apply(s)); @SuppressWarnings("unchecked") T t = (T) o[0]; return t; }
    static void quest(ClientGameTestContext c, TestSingleplayerContext w) {
        List<String> stuck = new ArrayList<>(); w.getServer().runOnServer(s -> { var f = Drive.me(s); f.d.started = true; Drive.grow(f, 1, null); });
        for (String q : Drive.quests()) { String last = ""; int n = 0; while (n++ < 90) { String r = on(w, s -> Drive.step(Drive.me(s), q)); if (r.isEmpty()) break; last = r; c.waitTicks(r.startsWith("진행") || r.startsWith("맡음") ? 1 : 24); } boolean done = on(w, s -> Drive.me(s).d.done.contains(q)); if (!done) stuck.add(q + "(" + last + ")"); }
        Drive.ok("의뢰를 순서대로 모두 마침", stuck.isEmpty(), on(w, s -> Drive.me(s).d.done.size()) + "개 " + stuck); w.getServer().runOnServer(s -> { var f = Drive.me(s); Drive.ok("의뢰만으로 받은 것", true, f.d.lv + "성 " + f.d.won + "냥 행낭 " + f.d.bag.size()); });
    }
    static void place(ClientGameTestContext c, TestSingleplayerContext w) {
        List<String> w1 = new ArrayList<>(); w.getServer().runOnServer(s -> Drive.grow(Drive.me(s), 60, Sect.CHEONGSONG)); w.getServer().runCommand("gamemode creative @a"); List<String> all = new ArrayList<>(Drive.spots("npc.")); all.addAll(Drive.spots("boss.")); all.addAll(Drive.spots("yong.")); int max = 0;
        for (String k : all) { if (on(w, s -> Drive.spots(k).isEmpty() || Game.marks().get(k).getX() > 5000)) continue; w.getServer().runOnServer(s -> { Drive.to(Drive.me(s), k); Game.world.bossAt.clear(); }); c.waitTicks(24); String r = on(w, s -> Drive.look(Drive.me(s), k)); if (!r.isEmpty()) { c.waitTicks(24); r = on(w, s -> Drive.look(Drive.me(s), k)); } if (!r.isEmpty()) w1.add(k + " " + r); max = Math.max(max, on(w, s -> Drive.count(s))); }
        Drive.ok("사람·우두머리·비석 자리 " + all.size() + "곳", w1.isEmpty(), w1); int m = max; w.getServer().runOnServer(s -> { Drive.ok("온 땅을 돌아도 쌓이지 않는 엔티티", Drive.count(s) < 60 && m < 90, "가장 많을 때 " + m + ", 지금 " + Drive.count(s)); Drive.ok("장식 엔티티·블록엔티티 0", Drive.decor(s) == 0, Drive.decor(s)); });
    }
    static void play(ClientGameTestContext c, TestSingleplayerContext w) {
        w.getServer().runOnServer(s -> { Drive.grow(Drive.me(s), 30, Sect.CHEONGSONG); Drive.guest(s, "한솔"); }); w.getServer().runOnServer(Drive::group);
        w.getServer().runOnServer(s -> Drive.to(Drive.me(s), Drive.who("market"))); c.waitTicks(30); w.getServer().runOnServer(Drive::market);
        w.getServer().runOnServer(s -> Drive.to(Drive.me(s), Drive.who("town"))); c.waitTicks(30); w.getServer().runOnServer(Drive::town);
        w.getServer().runOnServer(s -> Drive.to(Drive.me(s), Drive.who("smith"))); c.waitTicks(30); w.getServer().runOnServer(Drive::smith);
        w.getServer().runOnServer(s -> Drive.to(Drive.me(s), Drive.who("pyo"))); c.waitTicks(30); w.getServer().runOnServer(Drive::pyo); c.waitTicks(30); w.getServer().runOnServer(Drive::pyoEnd);
        for (int round = 0; round < 2; round++) { int r = round; w.getServer().runOnServer(s -> Drive.to(Drive.me(s), Drive.who("rift"))); c.waitTicks(30); w.getServer().runOnServer(s -> Drive.riftIn(s, r)); c.waitTicks(40); w.getServer().runOnServer(s -> Drive.riftLoot(s, r)); c.waitTicks(60); w.getServer().runOnServer(s -> Drive.riftOut(s, r)); for (int i = 0; i < 12; i++) { c.waitTicks(20); w.getServer().runOnServer(Drive::heal); } w.getServer().runOnServer(s -> Drive.riftEnd(s, r)); c.waitTicks(10); }
        w.getServer().runOnServer(s -> Drive.to(Drive.me(s), Drive.who("tower"))); c.waitTicks(30); w.getServer().runOnServer(Drive::towerIn); for (int i = 0; i < 60; i++) { c.waitTicks(20); if (on(w, Drive::towerStep)) break; } w.getServer().runOnServer(Drive::towerEnd); c.waitTicks(20); w.getServer().runOnServer(Drive::keep);
    }
    /** 문파마다 같은 적과 싸워 걸린 시간과 다친 정도를 잰다. */
    static void fight(ClientGameTestContext c, TestSingleplayerContext w) {
        int lv = Integer.parseInt(System.getenv().getOrDefault("GURYONG_LV", "20")); String[][] set = {{"heukgeon"}, {"sandojeok", "sandojeok", "jukyeoprang"}, {"sangun"}}; Map<Sect, double[]> r = new LinkedHashMap<>(); w.getServer().runOnServer(s -> Drive.to(Drive.me(s), "yong.cheongha")); c.waitTicks(30);
        for (Sect k : Sect.values()) { double[] o = new double[6]; r.put(k, o); for (int i = 0; i < 3; i++) for (int rep = 0; rep < (i == 2 ? 1 : 2); rep++) { int e = i; Drive.Bot b = on(w, s -> Drive.duel(s, k, lv, set[e])); int t = 0; while (t++ < 2600 && !b.over()) { w.getServer().runOnServer(s -> b.tick()); c.waitTick(); } o[i] += b.t / 20.0 / (i == 2 ? 1 : 2); o[3 + i] += (b.won() ? b.took / b.hp0 : 9) / (i == 2 ? 1 : 2); w.getServer().runOnServer(s -> Drive.wipe(s.overworld())); } }
        double[] av = new double[6]; for (double[] o : r.values()) for (int i = 0; i < 6; i++) av[i] += o[i] / 5; double lo = 9, hi = 0; for (var e : r.entrySet()) { double[] o = e.getValue(); double v = av[0] / o[0] * .3 + av[1] / o[1] * .3 + av[2] / o[2] * .4; lo = Math.min(lo, v); hi = Math.max(hi, v); System.out.printf("VERIFY 정보 %d성 %s 하나 %.1f초(%.0f%%) 셋 %.1f초(%.0f%%) 우두머리 %.1f초(%.0f%%) 빠르기 %.2f%n", lv, e.getKey().ko, o[0], o[3] * 100, o[1], o[4] * 100, o[2], o[5] * 100, v); }
        Drive.ok("실제 싸움 빠르기 편차 " + lv + "성", hi / lo < 1.35, String.format("%.0f%%", 100 * (hi / lo - 1)));
    }
}
