package kr.guryong.game;

import it.unimi.dsi.fastutil.longs.*;
import java.util.*;
import kr.guryong.block.GBlocks;
import kr.guryong.core.*;
import kr.guryong.entity.*;
import kr.guryong.world.*;
import net.fabricmc.api.ModInitializer;
import net.minecraft.core.*;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.level.block.state.BlockState;

/** 화면도 서버도 없이 도는 검사. GURYONG_AUDIT=1 이면 결과를 찍고 끝낸다. */
public final class Audit implements ModInitializer {
    static int bad; static final List<String> OUT = new ArrayList<>();
    static void ok(String what, boolean v, Object more) { if (!v) bad++; String s = (v ? "통과 " : "실패 ") + what + (more == null ? "" : " · " + more); OUT.add(s); System.out.println("AUDIT " + s); }
    @Override public void onInitialize() { if (System.getenv("GURYONG_AUDIT") == null) return; if (GBlocks.ALL.isEmpty()) { GBlocks.init(); Ents.init(); } try { entities(); story(); balance(); craft(); build(); } catch (Throwable t) { t.printStackTrace(); bad++; } System.out.println("AUDIT 끝 실패 " + bad); System.out.flush(); Runtime.getRuntime().halt(bad == 0 ? 0 : 3); }

    static void entities() {
        int n = 0; List<String> w = new ArrayList<>(); for (var e : BuiltInRegistries.ENTITY_TYPE.entrySet()) if (e.getKey().identifier().getNamespace().equals("guryong")) n++;
        ok("자체 엔티티 종류", n == Mobs.ALL.size() + 1, n); ok("기본 몹을 물려받지 않음", GMob.class.getSuperclass() == PathfinderMob.class && Npc.class.getSuperclass() == PathfinderMob.class, "부모 " + GMob.class.getSuperclass().getSimpleName());
        ok("상자 화면(메뉴) 등록 없음", BuiltInRegistries.MENU.keySet().stream().noneMatch(k -> k.getNamespace().equals("guryong")), null); ok("장식용 블록엔티티 등록 없음", BuiltInRegistries.BLOCK_ENTITY_TYPE.keySet().stream().noneMatch(k -> k.getNamespace().equals("guryong")), null);
        for (var d : Mobs.ALL.values()) { if (Audit.class.getResource("/assets/guryong/rigs/" + d.id + ".json") == null && Audit.class.getResource("/guryong/rigs/" + d.id + ".json") == null) w.add(d.id); if (d.atks.size() < (d.boss ? 4 : 1)) w.add(d.id + " 공격 " + d.atks.size()); for (var a : d.atks) if (a.wind < 7) w.add(d.id + "/" + a.id + " 예고 " + a.wind); try (var in = Audit.class.getResourceAsStream("/assets/guryong/rigs/" + d.id + ".json")) { if (in != null) { var an = com.google.gson.JsonParser.parseReader(new java.io.InputStreamReader(in)).getAsJsonObject().getAsJsonObject("anims"); for (var a : d.atks) if (!an.has(a.anim)) w.add(d.id + " 없는 동작 " + a.anim); for (String z : List.of("idle", "walk", "stagger", "death")) if (!an.has(z)) w.add(d.id + " 없는 동작 " + z); } } catch (java.io.IOException e) { w.add(d.id); } for (var a : d.atks) if (a.hits.stream().anyMatch(h -> h.shape() == Skill.Shape.SHOT) && a.look.isEmpty()) w.add(d.id + " 날아가는 모양 없음 " + a.id); }
        for (var e : kr.guryong.core.Foes.HOME.entrySet()) if (e.getValue().size() != 8 || e.getValue().stream().noneMatch(i -> Mobs.of(i).elite) && !Set.of("GWIMUN").contains(e.getKey())) w.add(e.getKey() + " " + e.getValue().size()); if (kr.guryong.core.Foes.HOME.size() != 12) w.add("고을 " + kr.guryong.core.Foes.HOME.size());
        ok("모든 적이 제 모델과 예고 동작을 가짐", w.isEmpty(), w);
    }
    static void story() {
        List<String> w = new ArrayList<>(); Set<String> done = new HashSet<>(); var marks = Architect.get().marks;
        for (String n : Story.npcs().keySet()) if (!marks.containsKey("npc." + n) && !List.of("baekn", "seomun").contains(n)) w.add("자리 없는 사람 " + n);
        Set<String> made = new HashSet<>(); for (var d : Mobs.ALL.values()) for (var x : d.drops) made.add(x.item()); for (String i : List.of("dangui", "cheol", "daenamu", "bungeo", "yeongji", "seolcho", "hyeoncheol", "cheongdong", "hanok", "hongsam")) made.add(i); Random fr = new Random(4); for (int i = 0; i < 4000; i++) made.add(Craft.fish(fr, 15, i % 2 == 0, i % 3 == 0 ? .15 : 0));   // 본업이 아니어도 낚을 수 있어야 한다
        for (var q : Story.Q.values()) { if (Story.npc(q.giver) == null) w.add(q.id + " 맡기는 이 " + q.giver); for (String p : q.need) if (!Story.Q.containsKey(p)) w.add(q.id + " 앞 의뢰 " + p); for (var s : q.steps) switch (s.t) { case "talk", "give" -> { if (Story.npc(s.id) == null) w.add(q.id + " 사람 " + s.id); } case "kill", "boss" -> { if (Mobs.of(s.id) == null) w.add(q.id + " 적 " + s.id); else if (s.t.equals("boss") && !s.id.equals("keunmul") && !marks.containsKey("boss." + s.id)) w.add(q.id + " 우두머리 자리 " + s.id); else if (s.t.equals("kill") && kr.guryong.core.Foes.HOME.values().stream().noneMatch(t -> t.contains(s.id))) w.add(q.id + " 나오지 않는 적 " + s.id); } case "get" -> { if (!made.contains(s.id)) w.add(q.id + " 얻을 길 없는 물건 " + s.id); } case "go" -> { if (!marks.containsKey(s.id)) w.add(q.id + " 없는 곳 " + s.id); } default -> {} } }
        for (boolean go = true; go; ) { go = false; for (var q : Story.Q.values()) if (!done.contains(q.id) && done.containsAll(q.need)) { done.add(q.id); go = true; } } ok("의뢰 " + Story.Q.size() + "개가 모두 이어짐", w.isEmpty() && done.size() == Story.Q.size(), w);
        double need = 0, got = 0; for (int i = 1; i < 39; i++) need += Stats.xpNeed(i); for (var q : Story.Q.values()) if ((q.sect == null || q.sect.isEmpty()) && q.lv < 39) got += q.xp * Stats.xpNeed(q.lv); System.out.printf("AUDIT 정보 39성까지 경험치 가운데 의뢰 몫 %.0f%%%n", 100 * got / need);
    }
    static void balance() {
        for (int lv : new int[]{10, 20, 40, 60}) { var m = Sim.avg(lv); double lo = 9, hi = 0; StringBuilder b = new StringBuilder(); for (Sect s : Sect.values()) { double v = Sim.score(Sim.run(s, lv, Sim.kit(s, lv)), m); lo = Math.min(lo, v); hi = Math.max(hi, v); b.append(s.ko).append(String.format(" %.3f  ", v)); } ok("문파 종합 편차 " + lv + "성", hi / lo < 1.08, String.format("%.1f%% | %s", 100 * (hi / lo - 1), b)); }
    }
    static void craft() { List<String> w = new ArrayList<>(); for (var r : Craft.ALL.values()) { long c = r.won(); for (var e : r.in().entrySet()) { if (Items.of(e.getKey()) == null) { w.add(r.id() + ":" + e.getKey()); continue; } c += (long) Items.of(e.getKey()).price() * e.getValue(); } if (!r.gear()) { if (Items.of(r.out()) == null) w.add(r.id()); else if (Items.of(r.out()).price() * .4 * r.n() > c) w.add(r.id() + " 만들어 팔면 돈이 불어남"); } } ok("만드는 법 " + Craft.ALL.size() + "가지", w.isEmpty(), w); }

    static void build() {
        Blueprint bp = Architect.get(); Map<String, Integer> ent = new TreeMap<>(); LongOpenHashSet all = new LongOpenHashSet(); LongArrayList q = new LongArrayList();
        for (var c : bp.chunks.values()) for (var e : c.long2ObjectEntrySet()) { BlockState s = e.getValue(); if (s.hasBlockEntity()) ent.merge(s.getBlock().toString(), 1, Integer::sum); if (!s.isAir() && s.getFluidState().isEmpty()) all.add(e.getLongKey()); }
        ok("장식 엔티티·블록엔티티 0", ent.isEmpty(), "놓인 블록 " + all.size() + " " + ent);
        LongOpenHashSet seen = new LongOpenHashSet(); for (LongIterator it = all.iterator(); it.hasNext(); ) { long k = it.nextLong(); if (BlockPos.getY(k) <= Terrain.top(BlockPos.getX(k), BlockPos.getZ(k)) + 1) { seen.add(k); q.add(k); } }
        while (!q.isEmpty()) { long k = q.removeLong(q.size() - 1); int x = BlockPos.getX(k), y = BlockPos.getY(k), z = BlockPos.getZ(k); for (int dx = -1; dx < 2; dx++) for (int dy = -1; dy < 2; dy++) for (int dz = -1; dz < 2; dz++) { long n = BlockPos.asLong(x + dx, y + dy, z + dz); if (all.contains(n) && seen.add(n)) q.add(n); } }
        List<String> f = new ArrayList<>(); for (LongIterator it = all.iterator(); it.hasNext(); ) { long k0 = it.nextLong(); if (!seen.add(k0)) continue; q.add(k0); int n = 0; int[] lo = {99999, 999, 99999}, hi = {-99999, -999, -99999}; while (!q.isEmpty()) { long k = q.removeLong(q.size() - 1); n++; int[] p = {BlockPos.getX(k), BlockPos.getY(k), BlockPos.getZ(k)}; for (int i = 0; i < 3; i++) { lo[i] = Math.min(lo[i], p[i]); hi[i] = Math.max(hi[i], p[i]); } for (int dx = -1; dx < 2; dx++) for (int dy = -1; dy < 2; dy++) for (int dz = -1; dz < 2; dz++) { long m = BlockPos.asLong(p[0] + dx, p[1] + dy, p[2] + dz); if (all.contains(m) && seen.add(m)) q.add(m); } } if (lo[1] <= Terrain.SEA + 1 && Terrain.top((lo[0] + hi[0]) / 2, (lo[2] + hi[2]) / 2) < Terrain.SEA) continue; f.add(n + "칸 " + Arrays.toString(lo) + "~" + Arrays.toString(hi) + " " + at(bp, k0)); } ok("공중에 뜬 덩어리 없음", f.isEmpty(), f.size() + " " + f);
        Map<String, Integer> loose = new TreeMap<>(); Map<String, String> ex = new TreeMap<>(); for (LongIterator it = all.iterator(); it.hasNext(); ) { long k = it.nextLong(); int x = BlockPos.getX(k), y = BlockPos.getY(k), z = BlockPos.getZ(k); BlockState s = bp.get(x, y, z); if (!(s.getBlock() instanceof GBlocks.Prop)) continue; if (y <= Terrain.top(x, z) + 1 || at(bp, k).startsWith("bae@")) continue; boolean h = false; for (Direction d : Direction.values()) h |= all.contains(BlockPos.asLong(x + d.getStepX(), y + d.getStepY(), z + d.getStepZ())); String id = BuiltInRegistries.BLOCK.getKey(s.getBlock()).getPath(); if (!h && id.startsWith("mulle_")) for (int c = 0; c < 4; c++) if (bp.get(x, y + (c < 2 ? 1 : -1), z + (c % 2 == 0 ? 1 : -1)) instanceof BlockState hub) h |= BuiltInRegistries.BLOCK.getKey(hub.getBlock()).getPath().equals("mulle"); if (!h) { loose.merge(id, 1, Integer::sum); ex.putIfAbsent(id, x + "," + y + "," + z); } } ok("받침 없는 소품 없음", loose.isEmpty(), loose + " " + ex);
        Map<Long, List<String>> same = new HashMap<>(); int n = 0; for (var b : bp.built) { n++; long h = 7; for (int dx = -b.rx() - 1; dx <= b.rx() + 1; dx++) for (int dz = -b.rz() - 1; dz <= b.rz() + 1; dz++) for (int dy = -1; dy < 22; dy++) { BlockState s = bp.get(b.x() + dx, b.y() + dy, b.z() + dz); h = h * 1000003 + (s == null || s.isAir() ? 0 : net.minecraft.world.level.block.Block.getId(s)); } same.computeIfAbsent(h, k -> new ArrayList<>()).add(b.name() + "@" + b.x() + "," + b.z()); }
        List<List<String>> dup = same.values().stream().filter(l -> l.size() > 1).toList(); ok("똑같은 건물 없음", dup.isEmpty(), "건물 " + n + " 겹침 " + dup.stream().mapToInt(List::size).sum() + " " + dup.stream().limit(8).toList());
        Map<String, Integer> gap = new TreeMap<>(); for (Region g : Region.values()) if (g.r > 0 && g != Region.GWIMUN) gap.put(g.ko, (int) bp.built.stream().filter(b -> Math.hypot(b.x() - g.x, b.z() - g.z) < g.r).count()); System.out.println("AUDIT 정보 지역별 건물 " + gap);
        int hole = 0, tot = 0; for (int x = -1800; x <= 1800; x += 40) for (int z = -1800; z <= 1800; z += 40) { if (Terrain.top(x, z) <= Terrain.SEA + 1) continue; tot++; boolean near = false; for (int i = -7; i <= 7 && !near; i++) for (int j = -7; j <= 7 && !near; j++) near = bp.chunks.containsKey(((long) ((x >> 4) + i) << 32) ^ (((z >> 4) + j) & 0xffffffffL)); if (!near) hole++; } ok("백 걸음 안에 볼거리가 있는 땅", hole < tot * .2, String.format("%.0f%%", 100.0 * (tot - hole) / tot));
    }
    static String at(Blueprint b, long k) { int x = BlockPos.getX(k), y = BlockPos.getY(k), z = BlockPos.getZ(k); return BuiltInRegistries.BLOCK.getKey(b.get(x, y, z).getBlock()).getPath() + "@" + x + "," + y + "," + z + "(땅 " + Terrain.top(x, z) + ")"; }
}
