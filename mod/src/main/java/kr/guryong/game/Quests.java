package kr.guryong.game;

import com.google.gson.*;
import java.util.*;
import kr.guryong.core.*;
import kr.guryong.game.Story.*;
import kr.guryong.net.Net;
import net.minecraft.core.BlockPos;

/** 의뢰 진행. */
public final class Quests {
    static Step cur(Fighter f, Quest q) { Integer i = f.d.active.get(q.id); return i == null || i >= q.steps.size() ? null : q.steps.get(i); }
    public static boolean open(PlayerData d, Quest q) { return !d.done.contains(q.id) && !d.quest(q.id) && d.done.containsAll(q.need) && (q.sect == null || q.sect.isEmpty() || d.sect != null && d.sect.name().equals(q.sect)); }
    static Quest offer(Fighter f, String npc) { Quest b = null; for (Quest q : Story.Q.values()) if (q.giver.equals(npc) && open(f.d, q) && f.d.lv >= q.lv && (b == null || q.kind.equals("main"))) b = q; return b; }
    /** 사람마다 머리 위에 뜨는 표시: 1 새 의뢰, 2 마무리. */
    static JsonObject marks(Fighter f) { JsonObject o = new JsonObject(); for (String n : Story.npcs().keySet()) if (offer(f, n) != null) o.addProperty(n, 1); for (String id : f.d.active.keySet()) { Quest q = Story.Q.get(id); if (q == null) continue; Step s = cur(f, q); if (s != null && (s.t.equals("talk") || s.t.equals("give") && f.d.count(s.item) >= s.n)) o.addProperty(s.id, 2); } return o; }
    public static boolean visible(PlayerData d, String npc) { return switch (npc) { case "baekn" -> !d.done.contains("m6_2"); case "seomun" -> d.quest("m7_1") || d.done.contains("m7_1"); default -> true; }; }
    static JsonArray lines(NpcDef n, List<String> say) { JsonArray a = new JsonArray(); for (String s : say) { int i = s.indexOf('|'); a.add(Net.o("who", i < 0 ? n.name : s.substring(0, i), "text", i < 0 ? s : s.substring(i + 1))); } return a; }
    public static void talk(Fighter f, String id) {
        NpcDef n = Story.npc(id); if (n == null) { Net.msg(f.p, "dlg", Net.o("npc", id, "name", "마을 사람", "role", "", "lines", List.of(Net.o("who", "마을 사람", "text", Story.town().get(new Random().nextInt(Story.town().size())))), "acts", new JsonArray())); return; }
        for (String qid : new ArrayList<>(f.d.active.keySet())) { Quest q = Story.Q.get(qid); Step s = q == null ? null : cur(f, q); if (s != null && s.id != null && s.id.equals(id) && (s.t.equals("talk") || s.t.equals("give") && f.d.count(s.item) >= s.n)) { if (s.t.equals("give")) f.d.add(s.item, -s.n); JsonArray l = lines(n, s.say); JsonObject done = advance(f, q); JsonObject o = Net.o("npc", id, "name", n.name, "role", n.role, "lines", l, "acts", new JsonArray()); if (done != null) o.add("reward", done); Net.msg(f.p, "dlg", o); return; } }
        Quest q = offer(f, id); JsonArray acts = new JsonArray(); if (q != null) { acts.add(Net.o("op", "quest.accept", "id", q.id, "label", "맡겠습니다.")); acts.add(Net.o("op", "", "label", q.later)); Net.msg(f.p, "dlg", Net.o("npc", id, "name", n.name, "role", n.role, "quest", q.title, "kind", q.kind, "lines", lines(n, q.accept), "acts", acts)); return; }
        serv(f, id, n.serv, acts); acts.add(Net.o("op", "", "label", "가 보겠습니다.")); List<String> pick = new ArrayList<>(n.idle.get(new Random().nextInt(n.idle.size()))); for (Quest w : Story.Q.values()) if (w.giver.equals(id) && w.kind.equals("main") && open(f.d, w) && f.d.lv < w.lv) pick = List.of("할 이야기가 있는데, 지금 몸으로는 무리겠어. " + w.lv + "성쯤 되면 다시 오게."); Net.msg(f.p, "dlg", Net.o("npc", id, "name", n.name, "role", n.role, "lines", lines(n, pick), "acts", acts));
    }
    static void serv(Fighter f, String id, String s, JsonArray a) {
        if (s == null) return; if (s.startsWith("sect:")) { Sect x = Sect.of(s.substring(5)); if (f.d.sect != x && (f.d.quest("m3_2") || f.d.done.contains("m3_2"))) a.add(Net.o("op", "sect.look", "id", x.name(), "label", f.d.sect == null ? "문하에 들고 싶습니다." : "문파를 옮기고 싶습니다. (500냥)")); if (f.d.sect == x) a.add(Net.o("op", "open", "id", "skill", "label", "무공을 여쭙고 싶습니다.")); return; }
        switch (s) { case "food", "med", "shop", "smith" -> { a.add(Net.o("op", "shop", "id", id, "label", "물건을 보겠습니다.")); if (s.equals("smith")) { a.add(Net.o("op", "open", "id", "craft", "label", "직접 두드려 보겠습니다.")); a.add(Net.o("op", "open", "id", "forge", "label", "장비를 손보겠습니다.")); } if (s.equals("med") || s.equals("food")) a.add(Net.o("op", "open", "id", "craft", "label", "만드는 자리를 빌리겠습니다.")); } case "market" -> a.add(Net.o("op", "market", "label", "거래소를 보겠습니다.")); case "town" -> a.add(Net.o("op", "town", "label", "나루 재건을 거들겠습니다.")); case "pyo" -> a.add(Net.o("op", "pyo", "label", f.d.pyoTo.isEmpty() ? "배달할 짐이 있습니까." : "짐을 포기하겠습니다.")); case "rift" -> { for (int i = 0; i < 3; i++) a.add(Net.o("op", "rift.enter", "id", "" + i, "label", Rift.TIER[i] + "로 들어가겠습니다. (" + new int[]{8, 24, 40}[i] + "성부터)")); } case "tower" -> { a.add(Net.o("op", "tower.enter", "id", "1", "label", "처음부터 오르겠습니다.")); if (f.d.towerBest >= 5) a.add(Net.o("op", "tower.enter", "id", "" + (f.d.towerBest / 5 * 5 + 1), "label", (f.d.towerBest / 5 * 5 + 1) + "층부터 오르겠습니다.")); a.add(Net.o("op", "open", "id", "realm", "label", "경지를 닦겠습니다.")); } case "train", "fish" -> a.add(Net.o("op", "open", "id", s.equals("train") ? "skill" : "job", "label", s.equals("train") ? "무공을 다시 보겠습니다." : "생업 이야기를 듣겠습니다.")); default -> {} }
    }
    public static void accept(Fighter f, String id) { Quest q = Story.Q.get(id); if (q == null || !open(f.d, q) || f.d.lv < q.lv) return; f.d.active.put(id, 0); f.d.prog.put(id, 0); if (q.kind.equals("main") || f.d.track.isEmpty()) f.d.track = id; f.dirty = true; Net.msg(f.p, "title", Net.o("a", q.title, "b", q.kind.equals("main") ? q.ch + "장 · " + Story.chapters().get(q.ch) : "의뢰를 맡았다", "k", "quest")); if (id.equals("m3_2") && f.d.sect != null) did(f, "sect", 1); check(f); }
    /** 다음 단계로. 끝났으면 보상 내용을 돌려준다. */
    static JsonObject advance(Fighter f, Quest q) {
        int i = f.d.active.get(q.id) + 1; f.dirty = true; f.d.prog.put(q.id, 0); if (i < q.steps.size()) { f.d.active.put(q.id, i); check(f); return null; }
        f.d.active.remove(q.id); f.d.prog.remove(q.id); f.d.done.add(q.id); int xp = (int) (q.xp * Stats.xpNeed(Math.max(q.lv, Math.min(f.d.lv, q.lv + 3)))); f.d.won += q.won; for (var e : q.items.entrySet()) f.d.add(e.getKey(), e.getValue()); Gear g = null; if (q.gear != null && !q.gear.isEmpty()) { g = Gear.roll(new Random(), Gear.Slot.valueOf(q.gear), f.d.sect == null ? Sect.CHEONGSONG : f.d.sect, q.lv + 2, q.kind.equals("main") && q.lv > 15 ? Gear.Grade.SANG : Gear.Grade.YANG); f.d.bag.add(g); }
        Game.xp(f, xp); if (q.id.equals("m8_2")) { Game.world.waters = true; for (Fighter x : Game.all()) Net.msg(x.p, "title", Net.o("a", "물이 돌아왔다", "b", f.d.name + "이(가) 흑룡담에 돌을 얹었다")); }
        if (f.d.track.equals(q.id)) f.d.track = f.d.active.isEmpty() ? "" : f.d.active.keySet().iterator().next(); Game.save(f.d); JsonObject o = Net.o("title", q.title, "xp", xp, "won", q.won, "items", q.items); if (g != null) o.add("gear", Net.G.toJsonTree(g)); return o;
    }
    static void bump(Fighter f, String t, String id, int n, boolean max) { for (String qid : new ArrayList<>(f.d.active.keySet())) { Quest q = Story.Q.get(qid); Step s = q == null ? null : cur(f, q); if (s == null || !s.t.equals(t) || !s.id.equals(id)) continue; int v = max ? Math.max(f.d.prog.getOrDefault(qid, 0), n) : f.d.prog.getOrDefault(qid, 0) + n; f.d.prog.put(qid, v); f.dirty = true; if (v >= s.n) { Game.toast(f.p, "마침 · " + s.hint); advance(f, q); } } }
    public static void killed(Fighter f, String mob, boolean boss) { bump(f, "kill", mob, 1, false); if (boss) bump(f, "boss", mob, 1, false); } public static void did(Fighter f, String what, int n) { bump(f, "do", what, n, false); } public static void at(Fighter f, String what, int v) { bump(f, "do", what, v, true); }
    /** 들고 있는 물건과 서 있는 자리로 끝나는 단계. */
    public static void check(Fighter f) {
        for (String qid : new ArrayList<>(f.d.active.keySet())) { Quest q = Story.Q.get(qid); Step s = q == null ? null : cur(f, q); if (s == null) continue; if (s.t.equals("get")) { int c = f.d.count(s.id); if (f.d.prog.getOrDefault(qid, 0) != Math.min(c, s.n)) { f.d.prog.put(qid, Math.min(c, s.n)); f.dirty = true; } if (c >= s.n) advance(f, q); }
            else if (s.t.equals("go")) { BlockPos b = Game.marks().get(s.id); if (b != null && f.p.level() == Game.server.overworld() && Math.hypot(b.getX() - f.p.getX(), b.getZ() - f.p.getZ()) < s.r) { if (!s.say.isEmpty()) Net.msg(f.p, "dlg", Net.o("npc", "", "name", "", "role", "", "lines", lines(new NpcDef(), s.say), "acts", new JsonArray())); advance(f, q); } } }
    }
    /** 지금 잡아야 하는 적들. 그 고을에 가면 조금 더 자주 나온다. */
    static List<String> hunting(Fighter f) { List<String> r = new ArrayList<>(); for (String id : f.d.active.keySet()) { Quest q = Story.Q.get(id); Step s = q == null ? null : cur(f, q); if (s != null && s.t.equals("kill")) r.add(s.id); } return r; }
    /** 지금 할 일이 있는 곳. 지도와 화면 화살표가 쓴다. */
    static BlockPos where(Fighter f, Quest q) { Step s = cur(f, q); if (s == null) return null; String k = switch (s.t) { case "talk", "give" -> "npc." + s.id; case "boss" -> "boss." + s.id; case "go" -> s.id; default -> null; }; if (k != null) return Game.marks().get(k); if (s.t.equals("kill")) return Spawner.haunt(s.id, q.lv); return s.id.equals("tower") ? Game.marks().get("npc.tapjigi") : s.id.equals("extract") ? Game.marks().get("npc.noin") : null; }
}
