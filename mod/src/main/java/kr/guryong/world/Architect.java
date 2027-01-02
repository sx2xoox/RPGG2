package kr.guryong.world;

import static kr.guryong.world.Arch.*;
import java.util.*;
import kr.guryong.block.GBlocks;
import net.minecraft.core.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.*;

/** 강호 전체의 건축 배치. 한 번 계산해 두고 모든 청크가 나눠 쓴다. */
public final class Architect {
    static volatile Blueprint world;
    public static Blueprint get() { Blueprint b = world; if (b == null) synchronized (Architect.class) { b = world; if (b == null) world = b = new Architect().build(); } return b; }

    final Blueprint bp = new Blueprint(); final Arch a = new Arch(bp, 20260104L); final Random r = new Random(77);

    /** 도면 좌표 → 월드 좌표 옮김값. 지역마다 다르다. */
    int sx, sz; void frame(Region g) { sx = g == null ? 0 : g.dx(); sz = g == null ? 0 : g.dz(); }
    int top(int x, int z) { return Terrain.top(x + sx, z + sz); }
    double[] road(double x, double z) { return Terrain.road(x + sx, z + sz); }
    double riverDist(double x, double z) { return Terrain.riverDist(x + sx, z + sz); }
    double height(double x, double z) { return Terrain.height(x + sx, z + sz); }
    void set(int x, int y, int z, BlockState s) { bp.set(x + sx, y, z + sz, s); }
    BlockState get(int x, int y, int z) { return bp.get(x + sx, y, z + sz); }
    void reserve(int x0, int z0, int x1, int z1) { bp.reserve(x0 + sx, z0 + sz, x1 + sx, z1 + sz); }
    boolean isReserved(int x, int z) { return bp.isReserved(x + sx, z + sz); }
    void trail(int x, int z) { bp.path(x + sx, z + sz); }
    Arch at(int x, int y, int z, int rot) { return a.at(x + sx, y, z + sz, rot); }
    void mark(String k, int x, int y, int z) { bp.marks.put(k, new BlockPos(x + sx, y, z + sz)); }

    /** 발자국 안에서 가장 높은 땅 바로 위에 올린다. */
    Arch site(int x, int z, int hu, int hv, int rot, int plat) {
        if ((rot & 1) == 1) { int t = hu; hu = hv; hv = t; } int mx = 0, sum = 0, n = 0;
        for (int i = -hu; i <= hu; i += 2) for (int j = -hv; j <= hv; j += 2) { int t = top(x + i, z + j); mx = Math.max(mx, t); sum += t; n++; }
        return at(x, Math.max(Math.min(mx, sum / n + 2), Terrain.SEA + 2) + plat, z, rot);
    }
    int hall(int x, int z, int rot, Spec s) { site(x, z, s.bu * s.bay / 2 + 2, s.bv * s.bay / 2 + 2, rot, s.plat); int h = a.hall(s); footpath(a.wx(0, s.bv * s.bay / 2 + 4) - sx, a.wz(0, s.bv * s.bay / 2 + 4) - sz); return h; }
    /** 문 앞에서 가까운 길까지 난 샛길. */
    void footpath(double x, double z) {
        for (int k = 0; k < 60; k++) { double d = road(x, z)[0]; if (d < 3 || riverDist(x, z) < 13) return; double bx = 0, bz = 0, bd = 1e9; if (d > 90) return; for (int i = 0; i < 16; i++) { double t = i * Math.PI / 8, q = road(x + 2 * Math.cos(t), z + 2 * Math.sin(t))[0]; if (q < bd) { bd = q; bx = Math.cos(t); bz = Math.sin(t); } }
            double w = .5 * Math.sin(k * .5); int px = (int) Math.round(x - bz * w), pz = (int) Math.round(z + bx * w); for (int i = -1; i <= 1; i++) for (int j = -1; j <= 1; j++) if (Math.abs(i) + Math.abs(j) < 2) trail(px + i, pz + j); x += bx; z += bz; }
    }
    void home(int x, int z, int rot, int k) {
        Spec s = spec("민가" + k).col("brown").shape(k % 3 == 1 ? Shape.GABLE : Shape.PALJAK).size(2 + k % 3, 2, 3 + (k / 3) % 2, 3 + k % 2).ov(2).steep(.8 + .1 * (k % 4), k % 3 == 1 ? .3 : .8).win(k % 2 == 0 ? "chang_ddi" : "chang_grid").lantern(k % 4 == 0 ? "deungrong_blue" : "deungrong_red").wall(k % 2 == 0 ? "byeok_hoe" : "byeok_hwangto");
        if (k % 4 == 3) s.hut().steep(.9, 0);
        hall(x, z, rot, s); int hu = s.bu * s.bay / 2, hv = s.bv * s.bay / 2; furnish(hu, s.porch && hv >= 4 ? hv - 2 : hv, hv, k);
        int side = k % 2 == 0 ? 1 : -1, w = hu + 5 + k % 3; String wb = k % 2 == 0 ? "hwangto" : "gidan", cap = s.roof;
        a.wall(-w, -hv - 4, w, -hv - 4, 2, wb, cap); a.wall(side * w, -hv - 4, side * w, hv + 5 + k % 2, 2, wb, cap); a.wall(-side * w, -hv - 4, -side * w, hv - 1, 2, wb, cap);
        yard(side * (w - 2), hv + 2, k); 
    }
    /** 가까운 길 쪽을 바라보는 방향. */
    int face(int x, int z) { int best = 0; double bd = 1e9; for (int r = 0; r < 4; r++) { int dx = r == 1 ? -1 : r == 3 ? 1 : 0, dz = r == 0 ? 1 : r == 2 ? -1 : 0; double d = 0; for (int k = 6; k <= 30; k += 6) d += road(x + dx * k, z + dz * k)[0]; if (d < bd) { bd = d; best = r; } } return best; }
    void yard(int u, int v, int k) {
        String[][] set = {{"jangdok_big", "jangdok_set"}, {"gwejjak", "jimjak"}, {"jangdok_set", "doltap"}, {"suremae"}, {"pyeongsang"}}; String[] s = set[k % set.length]; int d = u > 0 ? 1 : 3;
        for (int i = 0; i < s.length; i++) a.onGround(u, v - i * 2, s[i], d); if (k % 2 == 1) a.onGround(u - Integer.signum(u), v - 5, "jangdok_big", d);
    }
    void furnish(int hu, int front, int hv, int k) {
        a.prop(-hu + 1, 0, -hv + 1, k % 2 == 0 ? "chaekjang" : "yakjang", 0); a.prop(-hu + 2, 0, -hv + 1, "gwejjak", 0); a.prop(hu - 1, 0, -hv + 1, "jangdok_big", 0); a.prop(0, 0, -hv + 2 + (front + hv) / 3, "soban", 0); a.prop(1, 0, -hv + 2 + (front + hv) / 3, "bangseok", 0); a.prop(-1, 0, -hv + 2 + (front + hv) / 3, "bangseok", 0);
        if (k % 3 != 1 && a.empty(1, 1, -hv + 1)) a.prop(1, 1, -hv + 1, "hojeop", 0); a.prop(hu - 1, a.empty(hu - 1, 3, front - 1) ? 2 : 1, front - 1, k % 2 == 0 ? "deungrong_red" : "deungrong_blue", 0); hang(hu - 1, front - 1);
    }
    /** 등롱은 반드시 위에 받치는 것이 있는 칸으로 옮긴다. */
    void hang(int u, int v) { for (int y = 1; y < 4; y++) { BlockState s = bp.get(a.wx(u, v), a.oy + y, a.wz(u, v)); if (s != null && GBlocks.ALL.containsValue(s.getBlock()) && s.is(GBlocks.get("deungrong_red")) | s.is(GBlocks.get("deungrong_blue"))) { int up = y; while (up < 9 && a.empty(u, up + 1, v)) up++; if (up != y && up < 9) { a.set(u, y, v, AIR); a.set(u, up, v, s); } return; } } }

    /** 문루: 길을 가로지르는 두 기둥 문. */
    void gate(int x, int z, int rot, int half, String sign, boolean old) {
        String col = old ? "gidung_old" : "gidung_red"; at(x, top(x, z), z, rot); long h0 = bp.hash; bp.hash = 17; int H = 6;
        for (int s = -1; s <= 1; s += 2) for (int v = -1; v <= 1; v += 2) { int g = Math.min(0, a.ground(s * half, v)); for (int y = g - 1; y < 0; y++) a.set(s * half, y, v, "gidan"); for (int y = 0; y <= H; y++) { if (y < a.ground(s * half, v)) continue; a.set(s * half, y, v, col + (y == Math.max(0, a.ground(s * half, v)) ? "_cho" : y == H ? "_gong" : "")); } }
        for (int u = -half + 1; u < half; u++) for (int v = -1; v <= 1; v += 2) { a.panel(u, H, v, old ? "changbang_old" : "changbang", true); a.panel(u, H - 1, v, "deulbo", true); }
        for (int s = -1; s <= 1; s += 2) { a.panel(s * half, H, 0, "deulbo", false); }
        for (int u = -half + 1; u < half; u++) a.set(u, H, 0, "panja_red"); a.roof(old ? "giwa_moss" : "giwa", Shape.PALJAK, 0, 0, half + 3, 4, H + .9, 1, 1.3, 0, old ? .12 : 0);
        if (sign != null) a.prop(0, H - 1, 2, "hyeonpan_" + sign, 0); String l = old ? "deungrong_old" : "deungrong_red"; a.prop(-half + 2, H - 2, 1, l, 0); a.prop(half - 2, H - 2, 1, l, 0);
        reserve(x - half - 3, z - half - 3, x + half + 3, z + half + 3); bp.built.add(new Blueprint.Built("문루 " + sign, x + sx, a.oy, z + sz, half, 1, bp.hash)); bp.hash = h0 * 31 + bp.hash;
    }
    int pv, pg;
    void pavilion(String name, int x, int z, int rot, int half, String roof, boolean old) {
        int q = pv++ * 5 % 288, plat = 1 + q % 3, tilt = q / 3 % 4, fur = q / 12 % 6, open = q / 72 % 4; boolean brown = !old && (q & 1) == 1;
        Spec s = spec(name).roof(roof).shape(Shape.HIP).size(1, 1, half * 2, 4).ov(3).steep(1.0 + .15 * tilt, roof.equals("choga") ? 0 : 1.0 + .25 * (3 - tilt)).open().porch(false).plat(plat); if (brown) s.col("brown"); if (old) { s.ruin(.1); s.roof = roof; s.plat = plat; } hall(x, z, rot, s);
        String n = old ? "nangan_old" : "nangan_red", l = old ? "deungrong_old" : open % 2 == 0 ? "deungrong_red" : "deungrong_blue"; for (int k = -half + 1; k < half; k++) { if (open != 1) a.set(k, 0, -half, a.fence(n, false, true, false, true)); if (open != 2) a.set(-half, 0, k, a.fence(n, true, false, true, false)); if (open != 3) a.set(half, 0, k, a.fence(n, true, false, true, false)); }
        switch (fur) { case 0 -> { a.prop(0, 0, 0, "soban", 0); a.prop(1, 0, 0, "bangseok", 0); a.prop(-1, 0, 0, "bangseok", 0); } case 1 -> { a.prop(0, 0, -1, "soban", 1); a.prop(0, 0, 0, "bangseok", 0); a.prop(1, 0, -1, "jangdok_big", 0); } case 2 -> { a.prop(-1, 0, 0, "pyeongsang", 0); a.prop(1, 0, 1, "bangseok", 0); } case 3 -> { a.prop(0, 0, 0, "hwaro", 0); a.prop(1, 0, 0, "bangseok", 1); a.prop(0, 0, 1, "bangseok", 0); a.prop(-1, 0, 0, "bangseok", 3); } case 4 -> { a.prop(1, 0, 0, "soban", 0); a.prop(1, 0, 1, "bangseok", 0); a.prop(-1, 0, -1, "chaekjang", 0); } default -> { a.prop(-1, 0, -1, "jimjak", 0); a.prop(0, 0, 0, "bangseok", 0); a.prop(1, 0, 0, "bangseok", 0); } }
        a.prop(0, 4, 0, l, 0);
    }
    /** 길가 등. 고을 가까이는 촘촘하게, 들길은 드문드문. */
    void lampsAlong() {
        for (int ri = 0; ri < Terrain.PATHS.size(); ri++) { List<double[]> p = Terrain.PATHS.get(ri); int side = 1, last = 2;
            for (int i = 2; i + 2 < p.size(); i++) { double x = p.get(i)[0], z = p.get(i)[1]; Region g = Region.at(x, z); double core = g.r == 0 ? 9 : Math.hypot(x - g.x, z - g.z); int gap = core < 190 ? 4 : 11; if (i - last < gap || ri >= 22 && ri <= 25 || riverDist(x, z) < 26) continue;
                String id = switch (g) { case HEUKRYONG, GWIHYEOL, MUYEONG -> "seokdeung"; case HONGYEOP, DEULPAN -> core < 190 && g != Region.DEULPAN ? "deungdae" : (i & 1) == 0 ? "jangseung" : "deungdae"; case BUKSEOL -> (i & 1) == 0 ? "doltap" : "seokdeung"; default -> "deungdae"; };
                double dx = p.get(i + 1)[0] - p.get(i - 1)[0], dz = p.get(i + 1)[1] - p.get(i - 1)[1], l = Math.hypot(dx, dz), nx = -dz / l, nz = dx / l; side = -side; last = i;
                for (int k = 3; k < 10; k++) { int lx = (int) Math.round(x + nx * side * k), lz = (int) Math.round(z + nz * side * k); if (road(lx + .5, lz + .5)[0] < 3.6 || isReserved(lx, lz) || top(lx, lz) < 63) continue;
                    at(lx, top(lx, lz), lz, Math.abs(nx) > Math.abs(nz) ? (nx * side > 0 ? 1 : 3) : (nz * side > 0 ? 2 : 0)); if (id.equals("deungdae")) { a.set(0, 0, 0, Blocks.AIR.defaultBlockState()); a.prop(0, 1, 0, id, 0); } else a.prop(0, 0, 0, id, 0); reserve(lx - 1, lz - 1, lx + 1, lz + 1); break; } } }
    }
    void yongseok(String key, int x, int z, int rot) { at(x, top(x, z), z, rot); for (int u = -1; u <= 1; u++) for (int v = -1; v <= 1; v++) { a.set(u, -1, v, "panseok"); for (int y = 0; y < 4; y++) if (a.ground(u, v) > y) a.set(u, y, v, AIR); for (int y = a.ground(u, v); y < -1; y++) a.set(u, y, v, "gidan"); } a.prop(0, 0, 0, "yongseok", 0); a.mark("yong." + key, 0, 0, 2); reserve(x - 3, z - 3, x + 3, z + 3); }
    void npc(String id, int u, int y, int v) { a.mark("npc." + id, u, y, v); }
    void npcAt(String id, int x, int z) { mark("npc." + id, x, top(x, z), z); reserve(x - 2, z - 2, x + 2, z + 2); }

    Blueprint build() {
        frame(Region.CHEONGHA); town(); fields(); frame(null); harbor(); for (int[] q : Terrain.BRIDGES) bridge(q[0], q[1], q[2]); sx = -372; sz = 1096; banditCamp();
        frame(Region.JUKRIM); jukrim(); frame(Region.HONGYEOP); hongyeop(); frame(Region.MUYEONG); muyeong(); frame(Region.UNMONG); unmong(); frame(Region.BUKSEOL); bukseol(); frame(Region.HEUKRYONG); heukryong(); frame(Region.GWIMUN); gwimun(); frame(Region.TAPGOL); tapgol(); frame(null);
        new City(this).build(); new Sects(this).build(); maw(); lampsAlong(); dens(); new Wayside(this).build();
        for (Region g : Region.V) if (g.r > 0) bp.marks.putIfAbsent("yong." + g.name().toLowerCase(), new BlockPos(g.x, top(g.x, g.z), g.z));
        tidy(); Arch.joinColumns(bp);
        return bp;
    }

    void shop(String name, int x, int z, int rot, int i) { String[] roofs = {"giwa", "choga", "cheonggiwa", "giwa"};
        Spec s = spec(name).roof(roofs[i % 4]).shape(i % 2 == 0 ? Shape.GABLE : Shape.HIP).size(2 + i % 2, 1, 3 + i % 3, 3).ov(2).steep(.8 + .1 * (i % 8), .4).col("brown").wall(i % 3 == 0 ? "byeok_hwangto" : "byeok_hoe").win(i % 2 == 0 ? "chang_grid" : "chang_ddi").porch(false); if (roofs[i % 4].equals("choga")) s.lift = 0; hall(x, z, rot, s); int hu = s.bu * s.bay / 2; a.prop(-hu + 1, 0, 0, i % 2 == 0 ? "gwejjak" : "jangdok_big", 3); a.prop(hu - 1, 0, 0, i % 3 == 0 ? "chaekjang" : "jimjak", 1); a.onGround(-hu, 6, new String[]{"jangdok_set", "gitbal_juk", "gwejjak", "suremae"}[i % 4], 0); a.onGround(hu, 5, new String[]{"pyeongsang", "jangdok_big", "jimjak", "gitbal_mu"}[i % 4], 0); 
    }
    void town() {
        // 객잔: 두 층, 다섯 칸
        hall(36, -32, 0, spec("청하객잔").size(5, 3, 4, 4).stories(2).sign("gaekjan").ov(3).steep(1, 1.3)); npc("dallae", -2, 0, -2); a.prop(-7, 0, -4, "jangdok_big", 0); a.prop(-6, 0, -4, "jangdok_set", 0); a.prop(-8, 0, -4, "gwejjak", 0); a.prop(8, 0, -5, "chaekjang", 0); a.prop(7, 0, -5, "yakjang", 0);
        for (int[] t : new int[][]{{-6, 0}, {5, -2}, {6, 2}}) { a.prop(t[0], 0, t[1], "soban", t[0] & 3); a.prop(t[0] + 1, 0, t[1], "bangseok", 0); a.prop(t[0] - 1, 0, t[1], "bangseok", 0); a.prop(t[0], 0, t[1] + 1, "bangseok", 0); } a.prop(-5, 4, 0, "deungrong_red", 0); a.prop(5, 4, 0, "deungrong_red", 0); a.onGround(-8, 10, "pyeongsang", 0); a.onGround(8, 10, "pyeongsang", 0); a.onGround(-13, 8, "gitbal_juk", 0);
        // 표국: 담장 안에 본채와 곁채
        hall(-22, -50, 0, spec("청하표국 본채").size(5, 2, 4, 4).sign("pyoguk").steep(1.05, 1.2)); npc("seohaeng", 0, 0, 0); furnish(10, 2, 4, 4); hall(-37, -36, 3, spec("청하표국 곁채").size(3, 1, 4, 3).col("brown").shape(Shape.GABLE).ov(2).steep(.9, .3).porch(false)); a.prop(0, 0, -1, "geomga", 0); a.prop(-4, 0, -1, "gwejjak", 0);
        at(-22, top(-22, -40), -40, 0); a.wall(-20, -20, 18, -20, 3, "hoe", "giwa"); a.wall(-20, -20, -20, 18, 3, "hoe", "giwa"); a.wall(18, -20, 18, 18, 3, "hoe", "giwa"); a.wall(-20, 18, -5, 18, 3, "hoe", "giwa"); a.wall(5, 18, 18, 18, 3, "hoe", "giwa"); a.onGround(8, 6, "suremae", 1); a.onGround(12, 11, "jimjak", 1); a.onGround(13, 8, "gwejjak", 2); a.onGround(-4, 15, "haetae", 0); a.onGround(4, 15, "haetae", 0); a.onGround(-9, 10, "geomga", 3); gate(-22, -22, 0, 4, null, false); a.onGround(-6, 3, "gitbal_pyo", 0);
        // 대장간: 트인 헛간
        hall(34, 20, 1, spec("대장간").size(3, 2, 4, 4).col("brown").open().shape(Shape.GABLE).steep(.95, .4).floor("bakseok").sign("daejang")); a.prop(-3, 0, -2, "hwaro", 0); a.prop(-2, 0, -2, "hwaro", 0); a.prop(1, 0, -1, "moru", 0); a.prop(4, 0, -3, "geomga", 0); a.prop(5, 0, 1, "gwejjak", 3); a.prop(-5, 0, 0, "jangdok_big", 0); npc("makdong", 0, 0, 1); for (int y = 0; y < 3; y++) for (int u = -5; u <= -1; u++) a.set(u, y, -4, y == 2 ? "gidan" : "gidan");
        hall(36, 46, 1, spec("환시").size(3, 3, 4, 4).sign("geoyeseo").win("chang_grid").roof("cheonggiwa").shape(Shape.HIP).steep(1.1, 1.4)); npc("geumok", 0, 0, -1); a.prop(-4, 0, -4, "chaekjang", 0); a.prop(-3, 0, -4, "chaekjang", 0); a.prop(4, 0, -4, "gwejjak", 0); a.prop(2, 0, 0, "soban", 0);
        hall(-16, 22, 3, spec("약방").size(3, 2, 4, 4).col("brown").sign("yakbang").win("chang_grid").lantern("deungrong_blue")); npc("okbun", 0, 0, -1); for (int u = -4; u <= 4; u++) if (u != 0) { a.prop(u, 0, -3, "yakjang", 0); if (u % 2 == 0) a.prop(u, 1, -3, "yakjang", 0); } a.onGround(9, 6, "jangdok_set", 0); a.onGround(-8, 7, "jangdok_big", 0);
        hall(-18, 48, 3, spec("나루주막").hut().size(3, 2, 3, 3).ov(2).sign("juga")); npc("pilsu", 1, 0, 0); furnish(4, 3, 3, 7); a.onGround(-6, 8, "pyeongsang", 0); a.onGround(5, 9, "pyeongsang", 1); a.onGround(8, 5, "gitbal_juk", 0); a.onGround(-9, 3, "jangdok_set", 0);
        int[][] homes = {{38, -64, 0}, {-8, -84, 3}, {42, -92, 1}, {66, -30, 0}, {72, 24, 2}, {100, -22, 0}, {104, 28, 2}, {38, 74, 1}, {-20, 78, 3}, {44, 100, 1}, {-14, 104, 3}, {132, -20, 0}, {48, 130, 1}, {74, 92, 2}, {-18, 138, 3}, {50, 160, 1}, {78, 124, 3}, {-20, 164, 3}, {76, 60, 1}, {106, 62, 0}, {-112, 26, 0}, {-122, -26, 2}, {-92, 40, 1}, {104, 100, 1}};
        for (int i = 0; i < homes.length; i++) home(homes[i][0], homes[i][1], homes[i][2], i);
        int[][] shops = {{-10, -106, 3}, {28, 62, 1}, {30, -104, 1}, {-8, 62, 3}, {52, 22, 2}, {84, 20, 2}, {86, -20, 0}, {56, -18, 0}};
        for (int i = 0; i < shops.length; i++) shop("점포" + i, shops[i][0], shops[i][1], shops[i][2], i);
        pavilion("망하정", -30, 16, 1, 3, "cheonggiwa", false); npc("cheonga", 1, 0, 1);
        dock(-36, 34); gate(17, -112, 0, 5, "ilju", false); gate(152, 9, 1, 5, "ilju", false); gate(17, 122, 2, 5, "ilju", false);
        at(8, top(8, -8), -8, 0); a.onGround(-9, -7, "umul", 0); a.onGround(10, -7, "jwapan_red", 0); a.onGround(12, 6, "jwapan_indigo", 1); a.onGround(-9, 7, "jwapan_jade", 3); a.onGround(-10, 1, "gitbal_yong", 0); a.onGround(6, -11, "seokdeung", 0); a.onGround(-5, -11, "seokdeung", 0); npcAt("chunbae", 16, -13); npcAt("bokdol", 0, 2); yongseok("cheongha", 20, 0, 1); mark("spawn", 8, top(8, -4), -4);
        // 수련장
        at(68, top(68, 62), 62, 1); for (int u = -8; u <= 8; u++) for (int v = -7; v <= 7; v++) if (Math.hypot(u / 8.5, v / 7.5) < 1) a.set(u, a.ground(u, v) - 1, v, "bakseok"); a.onGround(-7, -7, "geomga", 0); a.onGround(-4, -8, "geomga", 0); a.onGround(8, -6, "buk", 0); a.onGround(-9, 0, "gitbal_mu", 0); a.onGround(9, 0, "gitbal_mu", 0); reserve(56, 52, 80, 72); npcAt("yeokdo", 62, 62);
    }
    /** 홍예다리: 물 위로 휘는 돌다리와 세 개의 물구멍. */
    void bridge(int cx, int cz, int half0) {
        int x0 = cx - half0, x1 = cx + half0; double yA = height(x0, cz), yB = height(x1, cz); long h0 = bp.hash; bp.hash = 17;
        for (int x = x0; x <= x1; x++) { double t = (x - x0) / (double) (x1 - x0), y = Noise.lerp(yA, yB, t) + 4.4 * Math.sin(Math.PI * t); int yi = (int) Math.floor(y); boolean half = y - yi >= .5;
            for (int z = -3; z <= 3; z++) { int g = top(x, cz + z); if (Math.abs(z) < 3 || true) { for (int d = 0; d < 3; d++) if (yi - 1 - d >= g - 1) set(x, yi - 1 - d, cz + z, b(d == 0 ? "bakseok" : "gidan_moss")); if (half) set(x, yi, cz + z, b("panseok_slab")); else if (yi < g) for (int k = yi; k < g; k++) set(x, k, cz + z, AIR); }
                double c = Math.abs(((x - x0 + 6) % 14) - 6.5); if (c > 4.6) for (int k = yi - 4; k >= g - 1; k--) set(x, k, cz + z, b("gidan_moss")); else if (c > 3) set(x, yi - 4, cz + z, b("gidan_moss")); }
            for (int z = -3; z <= 3; z += 6) { at(x, yi + (half ? 1 : 0), cz + z, 0); if (x % 6 == 0) { a.set(0, 0, 0, "panseok"); } else set(x, a.oy, cz + z, b("nangan_red").setValue(FenceBlock.EAST, true).setValue(FenceBlock.WEST, true)); if (x % 12 == 0) a.prop(0, 1, 0, "seokdeung", z < 0 ? 2 : 0); } }
        reserve(x0 - 2, cz - 5, x1 + 2, cz + 5); bp.built.add(new Blueprint.Built("홍예교 " + cx, cx, 66, cz, half0, 3, bp.hash)); bp.hash = h0;
    }
    void dock(int x, int z) {
        for (int k = 0; k < 14; k++) for (int w = -1; w <= 1; w++) { int px = x - k, pz = z + w; if (top(px, pz) > 64) continue; set(px, 63, pz, b("maru")); if (k % 4 == 3 && w != 0) { for (int y = 64; y >= top(px, pz) - 1; y--) set(px, y, pz, b("gidung_brown")); } }
        at(x - 10, 62, z + 4, 1); a.prop(0, 0, 0, "bae", 0); at(x - 9, 64, z, 1); a.prop(0, 0, 0, "jimjak", 0); reserve(x - 16, z - 4, x + 2, z + 6); npcAt("eobu", x + 2, z + 3);
    }
    /** 물이 끊긴 다랑논. */
    void fields() {
        for (int[] f : new int[][]{{150, 60, 26, 18}, {186, 82, 20, 16}, {-120, 50, 22, 20}, {-116, -60, 24, 16}, {60, 160, 20, 22}}) for (int i = -f[2]; i <= f[2]; i++) for (int j = -f[3]; j <= f[3]; j++) {
            int x = f[0] + i, z = f[1] + j; if (Math.hypot(i / (double) f[2], j / (double) f[3]) > 1 + .16 * Noise.val(x / 7.0, z / 7.0, 60) || road(x, z)[0] < 6 || isReserved(x, z)) continue; int y = top(x, z); double e = height(x + .5, z + .5) + 1.2 * Noise.val(x / 16.0, z / 16.0, 61); boolean bank = Math.floorMod((int) Math.floor(e * 1.4), 3) == 0 && Math.floorMod((int) Math.floor((e + .12) * 1.4), 3) == 0 && false || Math.floorMod(x + (int) (3 * Noise.val(z / 9.0, 0, 62)), 11) == 0 || Math.floorMod(z + (int) (3 * Noise.val(x / 9.0, 5, 63)), 9) == 0;
            set(x, y - 1, z, (bank ? Blocks.COARSE_DIRT : Noise.patch(x, z, 64) < .4 ? Blocks.MUD : Blocks.PACKED_MUD).defaultBlockState()); if (!bank && Noise.rnd(x, z, 65) < .3) set(x, y, z, b("eoksae")); }
    }
    void banditCamp() {
        int cx = 212, cz = -96; at(cx, top(cx, cz), cz, 1);
        for (int k = 0; k < 150; k++) { double t = k / 150.0 * Math.PI * 2; int u = (int) Math.round(23 * Math.cos(t)), v = (int) Math.round(23 * Math.sin(t)); if (v > 20) continue; int g = a.ground(u, v), h = 4 + (Noise.hash(u, v, 5) & 1); for (int y = g - 1; y < g + h; y++) a.set(u, y, v, "gidung_old"); bp.reserve(a.wx(u, v), a.wz(u, v), a.wx(u, v), a.wz(u, v)); }
        for (int[] t : new int[][]{{-13, -9, 0}, {-15, 4, 3}, {13, -8, 0}, {15, 5, 1}}) { at(cx, top(cx, cz), cz, 1); int x = a.wx(t[0], t[1]) - sx, z = a.wz(t[0], t[1]) - sz; hall(x, z, 1 + t[2], spec("산채 막사" + t[0]).hut().size(2, 1, 3, 3).ov(1).porch(false).plat(0).floor("maru_old").steep(1.2, 0)); a.prop(-2, 0, 0, "jimjak", 0); a.prop(2, 0, 0, "gwejjak", 0); }
        at(cx, top(cx, cz), cz, 1); a.onGround(-3, -17, "gwejjak", 0); a.onGround(-1, -18, "jimjak", 0); a.onGround(2, -17, "suremae", 1); a.onGround(6, -16, "geomga", 0); a.onGround(-7, -16, "buk", 0); a.onGround(-7, 18, "hwaro", 0); a.onGround(7, 18, "hwaro", 0); a.onGround(-9, 13, "gitbal_mu", 0); reserve(cx - 26, cz - 26, cx + 26, cz + 26); a.mark("boss.gwakchil", 0, 0, -4);
    }
    void jukrim() {
        hall(430, 58, 0, spec("죽림장").size(3, 2, 4, 4).col("brown").wall("byeok_hwangto").win("chang_grid").steep(1.1, 1.4).lantern("deungrong_blue")); npc("jukheon", 0, 0, 0); furnish(6, 2, 4, 2); hall(415, 74, 3, spec("죽림 헛간").hut().size(2, 1, 4, 3).ov(2).porch(false)); a.prop(0, 0, 0, "gwejjak", 0); a.prop(-2, 0, 0, "jimjak", 1);
        pavilion("청풍정", 446, 76, 1, 2, "giwa", false); yongseok("jukrim", 418, 50, 0); at(430, top(430, 70), 70, 0); a.onGround(-4, 2, "seokdeung", 0); a.onGround(4, 2, "seokdeung", 0); a.onGround(8, -1, "jangdok_set", 0); a.onGround(-9, 6, "doltap", 0); ring(540, 74, 21, "bakseok_moss"); mark("boss.jukmang", 540, top(540, 74), 74);
    }
    void ring(int x, int z, int rad, String stone) { for (int i = -rad; i <= rad; i++) for (int j = -rad; j <= rad; j++) { double d = Math.hypot(i, j) + 1.6 * Noise.val((x + i) / 4.0, (z + j) / 4.0, 70); if (d < rad) { int px = x + i, pz = z + j; if (Noise.patch(px, pz, 71) < .80 - .58 * d / rad || Math.abs(d - rad + 3) < .8) set(px, top(px, pz) - 1, pz, b(stone)); } } reserve(x - rad, z - rad, x + rad, z + rad); }
    void hongyeop() {
        hall(100, -424, 1, spec("홍엽산장").size(3, 3, 4, 4).stories(2).sign("sanjang").steep(1.05, 1.5)); npc("danhong", 0, 0, -1); a.prop(-4, 0, -4, "chaekjang", 0); a.prop(3, 0, -4, "gwejjak", 0); a.prop(2, 0, 1, "soban", 0); a.prop(3, 0, 1, "bangseok", 0);
        pavilion("단애정", 74, -350, 1, 3, "giwa", false); yongseok("hongyeop", 92, -408, 1); gate(66, -286, 0, 5, null, false); ring(96, -548, 21, "bakseok"); pillars(); mark("boss.sangun", 96, top(96, -548), -548); at(96, top(96, -548), -548, 0); a.onGround(-14, -13, "doltap", 0); a.onGround(13, -14, "doltap", 0); a.onGround(0, -19, "jangseung", 0);
    }
    /** 홍엽협 돌기둥 위의 정자와 그 사이를 잇는 출렁다리. */
    void pillars() {
        int ox = sx, oz = sz; sx = sz = 0; List<double[]> ps = new ArrayList<>(); Region g = Region.HONGYEOP;
        for (int i = -23; i < -5; i++) for (int j = -22; j < -5; j++) { if (Noise.rnd(i, j, 121) < .3) continue; double[] c = Terrain.pillar(i, j); if (g.dist(c[0], c[1]) > g.r * .74 || Terrain.road(c[0], c[1])[0] < c[2] + 12 || Terrain.riverDist(c[0], c[1]) < c[2] + 14) continue; ps.add(c); }
        int n = 0, m = 0; for (int i = 0; i < ps.size(); i++) for (int j = i + 1; j < ps.size(); j++) { double[] p = ps.get(i), q = ps.get(j); double d = Math.hypot(p[0] - q[0], p[1] - q[1]); int y0 = top((int) p[0], (int) p[1]), y1 = top((int) q[0], (int) q[1]); if (d > 96 || Math.abs(y0 - y1) > d * .22 || Noise.rnd(i, j, 141) < .3) continue; double ux = (q[0] - p[0]) / d, uz = (q[1] - p[1]) / d; int[] e = edge(p, ux, uz), f = edge(q, -ux, -uz); if (ropeBridge(e[0], e[1], f[0], f[1])) { n++; if (Noise.rnd(i, j, 142) < .6) jando(p[0], p[1], p[2], Noise.rnd(i, j, 143) * 6.28, y0); } }
        for (int i = 0; i < ps.size(); i += 4) { double[] p = ps.get(i); int x = (int) p[0], z = (int) p[1]; if (isReserved(x, z)) continue; pavilion("홍엽 돌기둥 정자" + i, x, z, i & 3, 2 + m % 2, m % 3 == 0 ? "cheonggiwa" : "giwa", false); m++; }
        sx = ox; sz = oz; frame(null); waterfall(-1062, -1010, 1, 0, 2); waterfall(-1040, -1160, 1, 0, 3); sx = ox; sz = oz;
    }
    int[] edge(double[] p, double ux, double uz) { int t = top((int) p[0], (int) p[1]); double r = 4; while (r < p[2] * 1.2 && top((int) Math.round(p[0] + ux * (r + 1)), (int) Math.round(p[1] + uz * (r + 1))) > t - 4) r++; r -= 2; return new int[]{(int) Math.round(p[0] + ux * r), (int) Math.round(p[1] + uz * r)}; }
    void muyeong() {
        int cx = -430, cz = -78; gate(-430, -32, 0, 5, "muyeong", true);
        hall(cx, cz - 26, 0, spec("무영사 대웅전").size(7, 4, 4, 6).ruin(.24).sign("muyeong").steep(1, 1.7)); a.prop(0, 0, -6, "hyangro", 0); a.prop(-4, 0, -6, "buk", 0); a.prop(4, 0, -6, "haetae", 0); a.prop(-10, 0, -6, "chaekjang", 0);
        hall(cx - 28, cz, 3, spec("무영사 요사채").size(4, 2, 4, 4).ruin(.34)); npc("hyegwang", 0, 0, 0); a.prop(2, 0, -2, "soban", 0); a.prop(-5, 0, -2, "chaekjang", 0); a.prop(1, 0, -2, "bangseok", 0); hall(cx + 28, cz + 4, 1, spec("무영사 종루").size(2, 2, 4, 5).ruin(.18).open().shape(Shape.HIP).porch(false)); a.prop(0, 0, 0, "buk", 0); pagoda(cx - 15, cz + 14, 5); pagoda(cx + 16, cz + 20, 3);
        for (int i = -17; i <= 17; i++) for (int j = -14; j <= 42; j++) { int x = cx + i, z = cz + j; if (isReserved(x, z) || Noise.patch(x, z, 80) > .78 - Math.abs(i) / 60.0) continue; int t = top(x, z); set(x, t - 1, z, b(Noise.patch(x, z, 81) < .5 ? "bakseok_moss" : "panseok_moss")); }
        at(cx, top(cx, cz), cz, 0); for (int k = 0; k < 4; k++) { a.onGround(-7, -8 + k * 9, "seokdeung", 0); a.onGround(7, -8 + k * 9, "seokdeung", 0); } a.onGround(0, -9, "hyangro", 0); reserve(cx - 19, cz - 16, cx + 19, cz + 40); yongseok("muyeong", cx + 13, cz + 36, 1); at(cx, top(cx, cz), cz, 0); a.mark("boss.muyeong", 0, 0, 6); pavilion("와운정", -330, -112, 2, 2, "giwa_moss", true);
    }
    /** 돌탑. 층마다 폭과 떨어져 나간 모서리가 다르다. */
    void pagoda(int x, int z, int n) {
        int q = pg++, base = 2 + q % 2 + (n > 4 ? 1 : 0); boolean moss = q % 3 != 1; String body = moss ? "gidan_moss" : "gidan", cap = moss ? "panseok_moss_slab" : "panseok_slab"; at(x, top(x, z) + 1, z, 0); long h0 = bp.hash; bp.hash = 17; a.platform(base, base, 1, body); int y = 0;
        for (int k = 0; k < n; k++) { int w = k < Math.max(1, n - 1 - q / 2 % 2) ? 1 : 0; for (int yy = 0; yy < (k == 0 ? 2 : 1); yy++, y++) for (int u = -w; u <= w; u++) for (int v = -w; v <= w; v++) a.set(u, y, v, body); int o = w + 1; for (int u = -o; u <= o; u++) for (int v = -o; v <= o; v++) { boolean c = Math.abs(u) == o && Math.abs(v) == o; if (c && Noise.rnd(x * 5 + (u > 0 ? 1 : 0), z * 5 + (v > 0 ? 1 : 0), 60 + k) < .3) continue; a.slab(u, y, v, cap, false); } y++; }
        a.set(0, y - 1, 0, moss ? "panseok_moss" : "panseok"); a.prop(0, y, 0, "jeolbyeong", 0); String[] by = {"hyangro", "doltap", "seokdeung", "jeolbyeong"}; int side = q / 4 % 2 == 0 ? 1 : -1; a.onGround(side * (base + 1), base + 1, by[q % 4], 0); if (q % 5 < 2) a.onGround(-side * (base + 1), base + 2, by[(q + 1) % 4], 0);
        bp.built.add(new Blueprint.Built("석탑" + n, x + sx, a.oy, z + sz, 3, 3, bp.hash)); bp.hash = h0; reserve(x - 4, z - 4, x + 4, z + 4);
    }
    /** 무너진 처마 밑에 남은 등이나 조각은 위 들보에 다시 걸거나 치운다. */
    void tidy() {
        List<BlockPos> l = new ArrayList<>(); for (var c : bp.chunks.values()) for (var e : c.long2ObjectEntrySet()) { BlockState s = e.getValue(); if (s.isAir() || !s.getFluidState().isEmpty() || s.is(GBlocks.get("bae"))) continue; BlockPos p = BlockPos.of(e.getLongKey()); if (p.getY() <= Terrain.top(p.getX(), p.getZ()) + 1) continue; boolean lamp = name(s).startsWith("deungrong"), h = false; for (int dx = -1; dx < 2 && !h; dx++) for (int dy = -1; dy < 2 && !h; dy++) for (int dz = -1; dz < 2 && !h; dz++) if ((dx | dy | dz) != 0 && (!lamp || Math.abs(dx) + Math.abs(dy) + Math.abs(dz) == 1)) h = solid(p.offset(dx, dy, dz)); if (!h) l.add(p); }
        for (BlockPos p : l) { BlockState s = bp.get(p.getX(), p.getY(), p.getZ()); bp.set(p.getX(), p.getY(), p.getZ(), AIR); if (name(s).startsWith("deungrong")) for (int k = 1; k < 6; k++) if (solid(p.above(k))) { if (k > 1) bp.set(p.getX(), p.getY() + k - 1, p.getZ(), s); break; } }
    }
    boolean solid(BlockPos p) { BlockState s = bp.get(p.getX(), p.getY(), p.getZ()); return s != null && !s.isAir() && s.getFluidState().isEmpty(); } static String name(BlockState s) { return net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(s.getBlock()).getPath(); }
    void unmong() {
        int cx = -20, cz = 452; int[][] huts = {{-14, -8, 3, 0}, {12, -12, 0, 1}, {14, 10, 1, 3}, {-12, 14, 2, 2}};
        for (int[] h : huts) { int x = cx + h[0], z = cz + h[1]; at(x, 67, z, h[2]); Spec s = spec("수상가옥" + h[3]).hut().size(2 + (h[3] & 1), 2, 3, 3).ov(2).porch(false).plat(0).floor("maru_old"); s.roof = h[3] == 1 ? "giwa_moss" : "choga"; s.wall = "byeok_panja"; int hu = s.bu * 3 / 2 + 2, hv = 5;
            stilts(hu, hv); s.stone = "maru_old"; hallOnStilts(s, hu, hv); furnish(s.bu * 3 / 2, 3, 3, h[3]); if (h[3] == 1) npc("mansu", 0, 0, 0); }
        walk(cx - 8, cz - 8, cx + 8, cz - 8); walk(cx, cz - 14, cx, cz + 12); walk(cx - 8, cz + 11, cx + 9, cz + 11); at(cx - 5, 62, cz + 4, 0); yongseok("unmong", cx - 4, cz - 24, 0); at(cx + 5, 67, cz - 7, 0); a.prop(0, 0, 0, "deungrong_blue", 0); a.set(0, 0, 0, "gidung_brown"); a.set(0, 1, 0, "gidung_brown"); a.prop(0, 2, 0, "seokdeung", 0); reserve(cx - 24, cz - 24, cx + 24, cz + 24);
        int bx = -118, bz = 470; for (int i = -20; i <= 20; i++) for (int j = -20; j <= 20; j++) if (Math.hypot(i, j) + 2 * Noise.val(i / 5.0, j / 5.0, 72) < 19) { int t = top(bx + i, bz + j); for (int y = Math.min(t, 62) - 1; y < 63; y++) set(bx + i, y, bz + j, (y == 62 ? Noise.patch(i, j, 73) < .45 ? Blocks.MUD : Blocks.MOSS_BLOCK : Blocks.CLAY).defaultBlockState()); for (int y = 63; y < t; y++) set(bx + i, y, bz + j, AIR); } reserve(bx - 21, bz - 21, bx + 21, bz + 21); mark("boss.dukkeobi", bx, 63, bz); path(cx - 14, cz + 2, bx + 16, bz);
    }
    void path(int x0, int z0, int x1, int z1) { int n = Math.max(Math.abs(x1 - x0), Math.abs(z1 - z0)); for (int i = 0; i <= n; i++) { int x = x0 + (x1 - x0) * i / n, z = z0 + (int) Math.round((z1 - z0) * i / (double) n + 5 * Math.sin(i / 13.0)); for (int w = -1; w <= 1; w++) { int g = top(x, z + w); if (g < 63) { set(x, 62, z + w, b("maru_old")); if (i % 5 == 0 && w != 0) for (int y = 61; y >= g - 1; y--) set(x, y, z + w, b("gidung_old")); } else if (g < 74) set(x, g - 1, z + w, Blocks.DIRT_PATH.defaultBlockState()); } reserve(x - 1, z - 2, x + 1, z + 2); } }
    void stilts(int hu, int hv) { for (int u = -hu; u <= hu; u++) for (int v = -hv; v <= hv; v++) { a.set(u, -1, v, "maru_old"); if ((u == -hu || u == hu || u == 0) && (v == -hv || v == hv || v == 0)) for (int y = -2; y >= a.ground(u, v) - 1; y--) a.set(u, y, v, "gidung_old"); } }
    void hallOnStilts(Spec s, int hu, int hv) {
        long h0 = bp.hash; bp.hash = 17; int cu = s.bu * s.bay / 2, cv = s.bv * s.bay / 2; a.clear(hu, hv, 10); a.story(s, 0, cu, cv, 0, true); a.roof(s.roof, s.shape, 0, 0, cu + s.ov, cv + s.ov, s.h + .9, 1.1, 0, 0, 0);
        for (int u = -hu; u <= hu; u++) for (int v = -hv; v <= hv; v++) if ((Math.abs(u) == hu || Math.abs(v) == hv) && !(v == hv && Math.abs(u) < 2)) a.set(u, 0, v, a.rail("nangan_old", Math.abs(u) == hu, Math.abs(v) == hv, u > 0, v > 0));
        for (int k = 1; k < 9; k++) { int g = a.ground(0, hv + k); if (g >= -k + 1) break; for (int u = -1; u <= 1; u++) { a.stair(u, -k, hv + k, "maru_old_stairs", 2); if (g < -k) a.set(u, -k - 1, hv + k, "maru_old"); } if (-k <= -4) break; }
        bp.built.add(new Blueprint.Built(s.name, a.ox, a.oy, a.oz, cu, cv, bp.hash)); bp.hash = h0;
    }
    void walk(int x0, int z0, int x1, int z1) { for (int x = Math.min(x0, x1); x <= Math.max(x0, x1); x++) for (int z = Math.min(z0, z1); z <= Math.max(z0, z1); z++) for (int w = 0; w < 2; w++) { int px = x + (z0 == z1 ? 0 : w), pz = z + (z0 == z1 ? w : 0), g = top(px, pz); if (g > 64) continue; set(px, 64, pz, b("maru_old")); for (int y = 65; y < 67; y++) if (get(px, y, pz) == null) set(px, y, pz, AIR); if ((x + z) % 5 == 0) for (int y = 63; y >= g - 1; y--) set(px, y, pz, b("gidung_old")); } }
    void bukseol() {
        hall(450, -468, 0, spec("북설당").size(5, 3, 4, 5).sign("bukseol").steep(1.25, 1.4).roof("cheonggiwa").col("brown").wall("byeok_panja")); npc("yeonhwa", 0, 0, 0); furnish(10, 4, 6, 6); a.prop(-4, 0, -3, "hwaro", 0); a.prop(5, 0, -4, "geomga", 0);
        hall(472, -450, 1, spec("북설당 행랑").size(3, 1, 4, 3).col("brown").shape(Shape.GABLE).ov(2).steep(1.3, .2).porch(false)); a.prop(-3, 0, 0, "jimjak", 0); a.prop(3, 0, 0, "jangdok_big", 0); yongseok("bukseol", 436, -444, 0); at(450, top(450, -452), -452, 0); a.onGround(-5, 3, "seokdeung", 0); a.onGround(5, 3, "seokdeung", 0); a.onGround(-9, 1, "gitbal_yong", 0); ring(452, -520, 21, "panseok"); mark("boss.baek", 452, top(452, -520), -520); at(452, top(452, -520), -520, 0); a.onGround(-15, -12, "seokdeung", 0); a.onGround(15, -12, "seokdeung", 0); a.onGround(-15, 12, "seokdeung", 0); a.onGround(15, 12, "seokdeung", 0);
    }
    void heukryong() {
        pavilion("용왕각", -470, -486, 0, 3, "giwa_moss", true); a.mark("npc.yongwang", 0, 0, -2); stoneWalk(-471, -472, -471, -440); yongseok("heukryong", -434, -434, 1); npcAt("dohyang", -440, -440); gate(-414, -416, 3, 5, null, true);
        int bx = -492, bz = -455; for (int i = -17; i <= 17; i++) for (int j = -17; j <= 17; j++) if (Math.hypot(i, j) + 2 * Noise.val(i / 5.0, j / 5.0, 74) < 16.5) { int g = top(bx + i, bz + j); for (int y = g - 1; y < 63; y++) set(bx + i, y, bz + j, y == 62 ? b("bakseok_moss") : Blocks.BASALT.defaultBlockState()); for (int y = 63; y < g; y++) set(bx + i, y, bz + j, AIR); } reserve(bx - 18, bz - 18, bx + 18, bz + 18); stoneWalk(-477, -455, -472, -455); mark("boss.imugi", bx, 63, bz);
    }
    interface Skin { BlockState at(int u, int v, double d); }
    /** 둘레가 트이고 고른 땅을 찾아 다진다. 바닥은 skin이 정하고, 비워 두면 둘레 땅빛을 그대로 쓴다. 돌려주는 값은 {x, 바닥 높이, z}. */
    int[] plain(int wx, int wz, int rad, int reach, Skin skin) {
        int bx = wx, bz = wz, R = rad + 8; double bs = 1e9; for (int i = -reach; i <= reach; i += 6) for (int j = -reach; j <= reach; j += 6) { int x = wx + i, z = wz + j; double rd = road(x, z)[0], s = Math.hypot(i, j) * .06 + Math.max(0, rd - 56) * .3; if (rd < rad + 9 || riverDist(x, z) < rad + 22 || Terrain.shore(x, z) < rad + 22) continue; int lo = 999, hi = 0; boolean bad = false; for (int k = 0; k < 49 && !bad; k++) { double q = k == 0 ? 0 : (k % 3 == 0 ? 1.3 : k % 3 == 1 ? 1 : .6) * rad, t = k * .3927; int px = x + (int) (q * Math.cos(t)), pz = z + (int) (q * Math.sin(t)), g = top(px, pz); bad = isReserved(px, pz) || Terrain.paddy(px, pz) > .02 || g < 65; lo = Math.min(lo, g); hi = Math.max(hi, g); } if (bad) continue; s += (hi - lo) * 1.6; if (s < bs) { bs = s; bx = x; bz = z; } }
        int[] h = new int[25]; int n = 0; for (int i = -2; i <= 2; i++) for (int j = -2; j <= 2; j++) h[n++] = top(bx + i * rad / 3, bz + j * rad / 3); Arrays.sort(h); int y = h[12]; at(bx, y, bz, 0);
        for (int u = -R; u <= R; u++) for (int v = -R; v <= R; v++) { int x = bx + u, z = bz + v; double d = Math.hypot(u, v), e = d + 2.4 * Noise.val(x / 6.0, z / 6.0, 76); int g = top(x, z), w = e < rad ? y : (int) Math.round(y + (g - y) * Math.min(1, (e - rad) / 7)); if (e >= rad + 7) continue; BlockState b = d < rad + 1 ? skin.at(u, v, d) : null; if (b == null) b = Region.at(x, z) == Region.GWIHYEOL ? Noise.patch(x, z, 98) < .5 ? b("gidan_moss") : Blocks.GRAVEL.defaultBlockState() : Blocks.GRASS_BLOCK.defaultBlockState(); for (int q = w; q < g; q++) set(x, q, z, AIR); for (int q = Math.min(g, w) - 1; q < w; q++) set(x, q, z, q == w - 1 ? b : Blocks.DIRT.defaultBlockState()); }
        reserve(bx - rad - 2, bz - rad - 2, bx + rad + 2, bz + rad + 2); return new int[]{bx, y, bz};
    }
    double nz(int u, int v, int k) { return Noise.patch(u + 700, v + 700, k); }
    /** 비어 있던 네 고을의 우두머리 자리. 빈 논, 탑 마당, 무덤 사이, 기마대 진영. */
    void dens() {
        frame(null); BlockState mud = Blocks.PACKED_MUD.defaultBlockState(), soil = Blocks.COARSE_DIRT.defaultBlockState(), path = Blocks.DIRT_PATH.defaultBlockState(), root = Blocks.DIRT.defaultBlockState();
        // 벼를 다 베고 고랑만 남은 논. 볏가리와 허수아비가 둘레에 서 있다
        int[] c = plain(120, 930, 19, 96, (u, v, d) -> d + 5 * nz(u, v, 78) > 21 ? null : Math.floorMod(u, 5) == 0 ? mud : Math.floorMod(u, 5) == 2 ? root : soil);
        for (int u = -19; u <= 19; u++) for (int v = -19; v <= 19; v++) { double d = Math.hypot(u, v); if (d > 11 && d < 18.5 && Math.floorMod(u, 5) == 2 && Noise.rnd(u, v, 81) < .55) a.set(u, 0, v, "byeo"); else if (d >= 17 && d < 20 && Noise.rnd(u, v, 82) < .3) a.set(u, 0, v, "eoksae"); }
        for (double[] r : new double[][]{{-.5, 16, 3}, {-1.0, 17, 2}, {-2.5, 16, 3}, {2.6, 16.5, 2}, {.75, 17, 2}}) { int u = (int) (r[1] * Math.cos(r[0])), v = (int) (r[1] * Math.sin(r[0])), q = (int) r[2]; for (int i = 1 - q; i < q; i++) for (int l = 1 - q; l < q; l++) for (int y = 0; y < q; y++) if (Math.abs(i) + Math.abs(l) < 2 * q - 2) a.set(u + i, y, v + l, "hwangto"); a.roof("choga", Shape.HIP, u, v, q, q, q - .1, 1.6, 0, 0, 0); }
        for (double t : new double[]{-1.6, 3.1, .15, 1.9}) { int u = (int) (13.5 * Math.cos(t)), v = (int) (13.5 * Math.sin(t)); for (int y = 0; y < 3; y++) a.set(u, y, v, "gidung_old"); a.set(u - 1, 2, v, "maru_old_slab"); a.set(u + 1, 2, v, "maru_old_slab"); a.roof("choga", Shape.HIP, u, v, 1, 1, 3, .7, 0, 0, 0); }
        a.prop(-15, 0, 8, "suremae", 1); a.prop(-13, 0, 10, "jimjak", 0); mark("boss.heosudaejang", c[0], c[1], c[2]); footpath(c[0], c[2] + 21);
        // 무너진 탑 마당. 받침 한 쌍 가운데 하나가 비어 있다
        c = plain(1440, 1420, 20, 90, (u, v, d) -> { int m = Math.max(Math.abs(u), Math.abs(v)); if (m > 14 || nz(u, v, 78) < .2) return null; return m == 14 || m == 7 || u == 0 || v == 0 ? b("panseok_moss") : b(nz(u, v, 79) < .3 ? "gidan_moss" : "bakseok_moss"); });
        for (int k = -2; k <= 2; k++) for (int q = -1; q <= 1; q += 2) { int h = (int) (Noise.rnd(k, q, 83) * 6); if (k == 0) { a.prop(q * 13, 0, 0, "seokdeung", q < 0 ? 3 : 1); continue; } a.set(q * 12, 0, k * 5, "gidan_moss"); if (h == 0) { for (int y = 0; y < 4; y++) a.set(q * (12 - y), 0, k * 5 + 1, "gidan_moss"); } else for (int y = 1; y <= h; y++) a.set(q * 12, y, k * 5, "gidan_moss"); }
        for (int q = -1; q <= 1; q += 2) { for (int u = -1; u <= 1; u++) for (int v = -1; v <= 1; v++) { a.set(q * 6 + u, 0, 15 + v, "panseok_moss"); a.set(q * 6 + u, 1, 15 + v, u == 0 && v == 0 ? "gidan_moss" : "panseok_moss_slab"); } if (q > 0) a.prop(6, 2, 15, "haetae", 0); }
        for (int y = 0, r = 4; y < 9; y++) { if (y % 3 == 2) r--; for (int u = -r; u <= r; u++) for (int v = -r; v <= r; v++) { boolean lip = y % 3 == 2; if (y > 4 && u + v > 9 - y) continue; int e = lip ? r + 1 : r; a.set(u, y, v - 17, lip ? "panseok_moss" : "gidan_moss"); if (lip) for (int w = -e; w <= e; w++) if (Math.abs(u) == r && Math.abs(v) == r) { a.set(w, y, -17 - e, "panseok_moss_slab"); if (y < 5) { a.set(w, y, -17 + e, "panseok_moss_slab"); a.set(e, y, -17 + w, "panseok_moss_slab"); a.set(-e, y, -17 + w, "panseok_moss_slab"); } } } }
        a.prop(3, 0, -11, "doltap", 0); a.prop(-5, 0, -10, "doltap", 1); a.prop(16, 0, 9, "doltap", 2); mark("boss.haetae", c[0], c[1], c[2]); footpath(c[0], c[2] + 22);
        // 주인 없는 무덤 사이로 난 상엿길
        c = plain(520, 640, 20, 110, (u, v, d) -> Math.abs(u + 2.5 * Math.sin(v / 6.0)) < 2.4 ? path : d + 6 * nz(u, v, 78) > 22 ? null : nz(u, v, 79) < .35 ? root : nz(u, v, 79) < .6 ? Blocks.PODZOL.defaultBlockState() : soil);
        int k0 = 0; for (double[] r : new double[][]{{-.35, 17, 3}, {.35, 17.5, 2.4}, {-1.05, 17, 2.6}, {2.2, 16.5, 2.4}, {2.85, 17, 3.2}, {-2.75, 17, 2.4}, {-2.1, 17.5, 3}, {1.0, 17, 2.2}}) { int u = (int) (r[1] * Math.cos(r[0])), v = (int) (r[1] * Math.sin(r[0])); double q = r[2]; for (int i = -4; i <= 4; i++) for (int l = -4; l <= 4; l++) for (int y = 0; y < 3; y++) if (Math.hypot(Math.hypot(i, l), y * 1.35) < q) a.set(u + i, y, v + l, Math.hypot(Math.hypot(i, l), (y + 1) * 1.35) < q ? Blocks.DIRT.defaultBlockState() : Blocks.GRASS_BLOCK.defaultBlockState()); int f = u > 0 ? -1 : 1, e = u + f * ((int) q + 2); a.set(e, 0, v, "panseok"); if (k0 % 3 != 1) a.set(e, 1, v, "gidan_moss"); if (k0 % 2 == 0) a.prop(e + f, 0, v, "hyangro", f > 0 ? 3 : 1); k0++; }
        for (int v = -18; v <= 18; v += 6) { int u = (int) Math.round(-2.5 * Math.sin(v / 6.0)); if (Math.abs(v) > 11) { a.prop(u - 4, 0, v, "gitbal_juk", 0); a.prop(u + 4, 0, v, "gitbal_juk", 0); } } a.prop(7, 0, 17, "seokdeung", 0); a.prop(-7, 0, -18, "seokdeung", 0); mark("boss.sangyeo", c[0], c[1], c[2]); footpath(c[0], c[2] + 22);
        // 통나무 울을 두른 기마대 진영
        c = plain(60, 150, 23, 120, (u, v, d) -> d > 22.5 ? null : Math.abs(d - 11) < .9 || Math.abs(d - 13.6) < .8 || Math.abs(u) < 2.5 && v > 11 ? mud : nz(u, v, 78) < .22 ? path : nz(u, v, 78) < .3 ? root : soil);
        for (int k = 0; k < 150; k++) { double t = k * Math.PI / 75; int u = (int) Math.round(22 * Math.cos(t)), v = (int) Math.round(22 * Math.sin(t)); if (v > 19 && Math.abs(u) < 5) continue; int h = 3 + Math.floorMod(u * 3 + v * 5, 3) / 2; for (int y = -3; y < h; y++) a.set(u, y, v, "gidung_old"); if (Math.floorMod(u + v, 7) == 0) a.set(u, h, v, "maru_old_slab"); }
        for (int q = -1; q <= 1; q += 2) { for (int y = 0; y < 6; y++) a.set(q * 5, y, 22, "gidung_old"); a.prop(q * 7, 0, 18, "gitbal_mu", 0); a.prop(q * 4, 0, 19, "hwaro", 0); } for (int u = -5; u <= 5; u++) a.set(u, 6, 22, "maru_old");
        for (int[] r : new int[][]{{-14, -10, 3, 4}, {-5, -17, 4, 3}, {6, -17, 4, 3}, {16, 3, 3, 4}}) { for (int i = 1 - r[2]; i < r[2]; i++) for (int l = 1 - r[3]; l < r[3]; l++) { boolean eu = Math.abs(i) == r[2] - 1, ev = Math.abs(l) == r[3] - 1; if (!eu && !ev || (r[2] > r[3] ? l == r[3] - 1 && Math.abs(i) < 2 : i == (r[0] < 0 ? r[2] - 1 : 1 - r[2]) && Math.abs(l) < 2)) continue; for (int y = 0; y < 3; y++) a.set(r[0] + i, y, r[1] + l, eu && ev ? "gidung_old" : "panja"); } a.roof("choga", Shape.GABLE, r[0], r[1], r[2] + 1, r[3] + 1, 2.9, 1.1, 0, 0, 0); }
        for (int u = 12; u <= 16; u++) for (int v = -14; v <= -10; v++) { boolean e = (u == 12 || u == 16) && (v == -14 || v == -10); if (e) for (int y = 0; y < 9; y++) a.set(u, y, v, "gidung_old"); a.set(u, 6, v, "maru_old"); } a.roof("choga", Shape.HIP, 14, -12, 3, 3, 9, .8, 0, 0, 0); a.prop(14, 7, -12, "buk", 0);
        a.prop(-17, 0, 0, "geomga", 3); a.prop(-17, 0, 3, "geomga", 3); a.prop(-17, 0, 7, "jimjak", 0); a.prop(-16, 0, 9, "gwejjak", 0); a.prop(0, 0, -14, "hwaro", 0); a.prop(12, 0, 14, "suremae", 2); a.prop(1, 0, -19, "gitbal_mu", 0); mark("boss.macheonung", c[0], c[1], c[2]); footpath(c[0], c[2] + 26);
    }
    /** 귀문혈: 구덩이로 드는 문과 노인이 앉은 자리. 안쪽은 다른 차원이다. */
    void maw() {
        frame(null); gate(336, 532, 1, 5, "gwimun", true); ring(330, 548, 5, "bakseok_moss"); npcAt("noin", 330, 548); yongseok("gwihyeol", 324, 524, 1); at(330, top(330, 548), 548, 0);
        a.onGround(2, -1, "hwaro", 0); a.onGround(-2, 2, "jimjak", 0); a.onGround(-3, -2, "gwejjak", 1); a.onGround(0, -4, "hyangro", 0); a.onGround(5, 4, "jangseung", 1); a.onGround(5, -4, "jangseung", 1);
        for (int k = 0; k < 9; k++) { double t = 2.2 + k * .22; int x = (int) (425 + 72 * Math.cos(t)), z = (int) (530 + 72 * Math.sin(t)); if (Math.abs(z - 532) < 9) continue; at(x, top(x, z), z, 0); a.onGround(0, 0, k % 3 == 0 ? "hyangro" : k % 3 == 1 ? "seokdeung" : "doltap", k & 3); }
    }
    void gwimun() {
        gate(388, 388, 1, 5, "gwimun", true); ring(470, 470, 23, "bakseok_moss"); mark("boss.munjigi", 470, top(470, 470), 470);
        int n = 0; for (int[] p : new int[][]{{430, 560}, {580, 440}, {500, 610}, {610, 560}, {420, 330}, {330, 520}}) { int[] q = low(p[0], p[1]); at(q[0], top(q[0], q[1]) + 1, q[1], n); a.clear(4, 4, 6); a.platform(3, 3, 1, "gidan_moss"); a.steps(0, 3, 1, 0, "gidan_moss"); a.prop(0, 0, 0, "gwihwan", 0); a.prop(-3, 0, -3, "seokdeung", 0); a.prop(3, 0, -3, "seokdeung", 0); a.mark("exit." + n++, 0, 0, 2); }
        for (int k = 0; k < 18; k++) { double t = k * 2.399; int[] q = low((int) (470 + (44 + k * 8.4) * Math.cos(t)), (int) (470 + (44 + k * 8.4) * Math.sin(t))); if (isReserved(q[0], q[1])) continue; int kind = k % 3; if (kind == 0) hall(q[0], q[1], k, spec("귀문 폐가" + k).size(2 + k % 2, 2, 3 + k % 2, 3 + k / 9).ruin(.34 + .015 * k).ov(2)); else if (kind == 1) pavilion("귀문 정자" + k, q[0], q[1], k, 2 + k / 9, "giwa_moss", true); else pagoda(q[0], q[1], 2 + k / 4); mark("cache." + k, q[0], top(q[0], q[1]) + 1, q[1]); }
    }
    int[] low(int x, int z) { int[] b = {x, z}; int by = 999; for (int i = -14; i <= 14; i += 2) for (int j = -14; j <= 14; j += 2) { int m = 0; for (int[] d : new int[][]{{0, 0}, {4, 0}, {-4, 0}, {0, 4}, {0, -4}}) m = Math.max(m, top(x + i + d[0], z + j + d[1])); if (m < by && m > 62) { by = m; b = new int[]{x + i, z + j}; } } return b; }
    void tapgol() {
        int x = -450, z = 428; at(x, top(x, z) + 2, z, 0); long h0 = bp.hash; bp.hash = 17; a.clear(13, 13, 5); a.platform(12, 12, 2, "gidan"); a.steps(0, 12, 3, 0, "gidan"); int y = 0; Spec s = spec("구룡탑").size(4, 4, 4, 5).sign("guryongtap").porch(false);
        for (int st = 0; st < 9; st++) { int h = new int[]{9, 9, 8, 8, 7, 7, 6, 6, 5}[st]; s.h = st == 0 ? 5 : st == 1 ? 4 : 3; s.bay = h % 4 == 0 ? 4 : h % 3 == 0 ? 3 : h == 7 ? 7 : 5; if (st > 0) s.sign = null; a.story(s, y, h, h, st, st == 8); int e = y + s.h + 1; boolean last = st == 8; if (last) a.roof("cheonggiwa", Shape.HIP, 0, 0, h + 3, h + 3, e - .1, 1.5, 1.3, 0, 0); else a.roof("cheonggiwa", Shape.HIP, 0, 0, h + 3, h + 3, e - .1, .5, 1.3, 4, 0); y = e + (last ? 0 : 1); }
        bp.built.add(new Blueprint.Built("구룡탑", x + sx, a.oy, z + sz, 8, 8, bp.hash)); bp.hash = h0; at(x, top(x, z) + 2, z, 0); npc("tapjigi", 0, 0, 14 - 18); a.onGround(-5, 17, "haetae", 0); a.onGround(5, 17, "haetae", 0); a.onGround(-9, 18, "gitbal_yong", 0); a.onGround(9, 18, "gitbal_yong", 0); yongseok("tapgol", x + 14, z + 18, 1);
        hall(-478, 456, 3, spec("탑골 객사").size(4, 2, 4, 4).col("brown").steep(1, 1.1)); furnish(8, 2, 4, 5); hall(-424, 470, 1, spec("탑골 공방").size(3, 2, 4, 4).open().col("brown").shape(Shape.GABLE).steep(.9, .3).floor("bakseok")); a.prop(0, 0, -2, "moru", 0); a.prop(-3, 0, -2, "hwaro", 0); npc("jangin", 1, 0, 0); home(-466, 508, 2, 8); home(-420, 500, 1, 13);
    }
    void stoneWalk(int x0, int z0, int x1, int z1) { for (int x = Math.min(x0, x1); x <= Math.max(x0, x1) + (x0 == x1 ? 1 : 0); x++) for (int z = Math.min(z0, z1); z <= Math.max(z0, z1) + (z0 == z1 ? 1 : 0); z++) { int g = top(x, z); if (g > 64) continue; for (int y = g - 1; y < 64; y++) set(x, y, z, b(y == 63 ? "panseok_moss" : "gidan_moss")); } }
    /** 청하진 남쪽 바닷가: 물가를 따라 늘어선 뱃집과 잔교. */
    void harbor() {
        int k = 0; for (int x = 250; x <= 590; x += 27 + (k * 7) % 9) { k++; if (Math.abs(x - 330) < 26 || Math.abs(x - 417) < 12) continue; int z = 1560; while (z < 1900 && top(x, z) > 62) z++; if (z >= 1900) continue; int px = x, pz = z;
            if (k % 3 != 0) { int hz = pz - 1; at(px, 66, hz, k % 2 == 0 ? 0 : 2); Spec s = spec("뱃집" + k).hut().size(2 + k % 2, 2, 3, 3).ov(2).porch(false).plat(0).floor("maru_old"); if (k % 4 == 1) { s.roof = "giwa"; s.shape = Shape.GABLE; } s.wall = k % 2 == 0 ? "byeok_panja" : "byeok_hwangto"; s.stone = "maru_old"; int hu = s.bu * 3 / 2 + 2, hv = 5; stilts(hu, hv); hallOnStilts(s, hu, hv); furnish(s.bu * 3 / 2, 3, 3, k); bp.reserve(px - 10, hz - 9, px + 10, hz + 9); }
            else pier(px, pz - 3, 18 + k % 4 * 5, k); }
        int z = 1600; while (top(417, z) > 62) z++; pier(417, z - 3, 40, 1); junk(436, z + 34, 1); junk(372, z + 60, 3); junk(520, z + 78, 0);
        for (int i = 0; i < 6; i++) { at(410 + i * 3, top(410 + i * 3, z - 12 - i % 2 * 3), z - 12 - i % 2 * 3, i & 3); a.prop(0, 0, 0, i % 2 == 0 ? "gwejjak" : "jimjak", 0); }
    }
    void pier(int x, int z, int len, int k) {
        for (int i = 0; i < len; i++) for (int w = -1; w <= 1; w++) { int g = top(x + w, z + i); if (g > 64) continue; set(x + w, 63, z + i, b("maru_old")); if (i % 5 == 4 && w != 0) for (int y = 64 + (i % 10 == 4 ? 1 : 0); y >= g - 1; y--) set(x + w, y, z + i, b("gidung_brown")); }
        if (k % 2 == 1) for (int i = len - 6; i < len; i++) for (int w = -4; w <= 4; w++) if (Math.abs(w) > 1) { set(x + w, 63, z + i, b("maru_old")); if (Math.abs(w) == 4 && i % 5 == 4) for (int y = 64; y >= top(x + w, z + i) - 1; y--) set(x + w, y, z + i, b("gidung_brown")); }
        at(x + 3, 62, z + len / 2, 0); a.prop(0, 0, 0, "bae", 0); at(x, 64, z + len - 2, 0); a.prop(-1, 0, 0, "jimjak", 0); if (k % 3 == 0) a.prop(1, 0, -3, "gwejjak", 0); bp.reserve(x - 5, z, x + 5, z + len);
    }
    /** 돛 둘 단 큰 배. 뱃전은 앞뒤로 들린다. */
    void junk(int x, int z, int rot) {
        at(x, 61, z, rot); int L = 13;
        for (int v = -L; v <= L; v++) { double t = v / (double) L; int hw = (int) Math.round(3.6 * Math.pow(1 - Math.pow(Math.abs(t), 3), .6)), up = (int) Math.round(2.6 * t * t + (v < 0 ? 1.4 * t * t : 0));
            for (int y = 0; y <= 2 + up; y++) { int w = Math.min(hw, 1 + y); if (y < up - 1) continue; for (int u = -w; u <= w; u++) { boolean rim = Math.abs(u) == w; if (rim || y == Math.max(0, up - 1)) a.set(u, y, v, rim ? "panja" : "maru_old"); else if (y == 1 + up) a.set(u, y, v, "maru"); else a.set(u, y, v, AIR); } } }
        for (int[] m : new int[][]{{-5, 11}, {5, 14}}) { for (int y = 2; y < m[1] + 2; y++) a.set(0, y, m[0], "gidung_brown"); for (int y = 5; y < m[1]; y++) for (int u = -4 + (y > m[1] - 3 ? 1 : 0); u <= 4; u++) if (u != 0) a.panel(u, y, m[0], y % 3 == 2 ? "deulbo" : "byeok_hwangto", true); }
        a.prop(0, 5, -L + 1, "deungrong_red", 0); a.set(0, 6, -L + 1, "deulbo");
    }
    /** 출렁다리: 두 벼랑 사이 가운데가 처지는 줄다리. */
    boolean ropeBridge(int x0, int z0, int x1, int z1) {
        boolean ax = Math.abs(x1 - x0) >= Math.abs(z1 - z0); int n = ax ? Math.abs(x1 - x0) : Math.abs(z1 - z0); if (n < 8) return false; int y0 = top(x0, z0), y1 = top(x1, z1); double sag = n * .1;
        for (int i = 0; i <= n; i++) { double t = i / (double) n, h = y0 + (y1 - y0) * t - 4 * sag * t * (1 - t); int cx = (int) Math.round(x0 + (x1 - x0) * t), cz = (int) Math.round(z0 + (z1 - z0) * t); if (i > 3 && i < n - 3 && top(cx, cz) > h + 2) return false; }
        for (int i = 0; i <= n; i++) { double t = i / (double) n, h = y0 + (y1 - y0) * t - 4 * sag * t * (1 - t); int cx = (int) Math.round(x0 + (x1 - x0) * t), cz = (int) Math.round(z0 + (z1 - z0) * t), y = (int) Math.floor(h * 2) / 2; boolean half = ((int) Math.floor(h * 2) & 1) == 1;
            for (int w = -1; w <= 1; w++) { int px = ax ? cx : cx + w, pz = ax ? cz + w : cz; if (top(px, pz) >= y + 1) { for (int q = y; q < Math.min(y + 3, top(px, pz)); q++) if (i > 1 && i < n - 1) set(px, q, pz, AIR); if (top(px, pz) > y + 1) continue; }
                set(px, y - (half ? 0 : 1), pz, b("maru_old_slab").setValue(SlabBlock.TYPE, half ? SlabType.BOTTOM : SlabType.TOP)); if (w != 0) set(px, y + (half ? 1 : 0), pz, b("julnangan").setValue(GBlocks.Panel.AXIS, ax ? Direction.Axis.X : Direction.Axis.Z)); } }
        for (int[] e : new int[][]{{x0, z0}, {x1, z1}}) for (int w = -2; w <= 2; w += 4) { int px = ax ? e[0] : e[0] + w, pz = ax ? e[1] + w : e[1], g = top(px, pz); for (int y = g - 1; y < g + 3; y++) set(px, y, pz, b("gidung_brown")); }
        return true;
    }
    /** 잔도: 돌기둥 벼랑을 감고 오르는 나무 길. */
    void jando(double cx, double cz, double rad, double a0, int yEnd) {
        double an = a0, y = top((int) Math.round(cx + (rad + 4) * Math.cos(an)), (int) Math.round(cz + (rad + 4) * Math.sin(an)));
        for (int k = 0; k < 700 && y < yEnd; k++) { double ca = Math.cos(an), sa = Math.sin(an), r = rad * 1.3; while (r > rad * .5 && Terrain.top((int) Math.round(cx + r * ca), (int) Math.round(cz + r * sa)) < y + 1) r -= .5;
            boolean half = y - Math.floor(y) >= .5; int yi = (int) Math.floor(y);
            for (double q = r - .6; q <= r + 2.6; q += .7) { int px = (int) Math.round(cx + q * ca), pz = (int) Math.round(cz + q * sa); BlockState o = get(px, yi, pz); if (o != null && !o.isAir() || get(px, yi - 1, pz) != null && !get(px, yi - 1, pz).isAir()) continue; set(px, yi - (half ? 0 : 1), pz, b("maru_old_slab").setValue(SlabBlock.TYPE, half ? SlabType.BOTTOM : SlabType.TOP)); for (int c = 1; c < 4; c++) if (get(px, yi - (half ? 0 : 1) + c, pz) == null && top(px, pz) > yi - (half ? 0 : 1) + c) set(px, yi - (half ? 0 : 1) + c, pz, AIR); }
            if (k % 9 == 0) { int px = (int) Math.round(cx + (r + 2.4) * ca), pz = (int) Math.round(cz + (r + 2.4) * sa); for (int d = 1; d < 4; d++) { int qx = (int) Math.round(cx + (r + 2.4 - d * .9) * ca), qz = (int) Math.round(cz + (r + 2.4 - d * .9) * sa); if (get(qx, yi - 1 - d, qz) == null) set(qx, yi - 1 - d, qz, b("gidung_brown")); } }
            an += .9 / (r + 1); y += .28; }
    }
    /** 벼랑 끝에서 떨어지는 물줄기. */
    void waterfall(int x, int z, int dx, int dz, int w) {
        for (int k = -w; k <= w; k++) { int px = x + (dz != 0 ? k : 0), pz = z + (dx != 0 ? k : 0), t = top(px, pz), i = 0; while (i < 14 && top(px + dx * i, pz + dz * i) > t - 6) i++; if (i >= 14) continue; int fx = px + dx * i, fz = pz + dz * i, low = Math.max(top(fx, fz), Terrain.SEA);
            for (int j = 0; j < i; j++) { int g = top(px + dx * j, pz + dz * j); set(px + dx * j, Math.min(g, t) - 1, pz + dz * j, Blocks.WATER.defaultBlockState()); for (int y = Math.min(g, t); y < g; y++) set(px + dx * j, y, pz + dz * j, AIR); } for (int y = low; y < t; y++) set(fx, y, fz, Blocks.WATER.defaultBlockState().setValue(LiquidBlock.LEVEL, 8)); }
    }
    /** 구룡탑 안쪽: 별도 차원에 층마다 쓰는 여덟 개의 방. */
    public static Blueprint tower() {
        Blueprint bp = new Blueprint(); Arch a = new Arch(bp, 9);
        for (int s = 0; s < 8; s++) { a.at(s * 256 + 8, 64, 8, 0); int R = 21;
            for (int u = -R - 2; u <= R + 2; u++) for (int v = -R - 2; v <= R + 2; v++) { double d = Math.max(Math.max(Math.abs(u), Math.abs(v)), (Math.abs(u) + Math.abs(v)) * .72); if (d > R + 1.5) continue; a.set(u, -2, v, "gidan"); a.set(u, -1, v, Math.abs(d - 14) < .8 || Math.abs(d - 5) < .7 ? "panseok" : Math.abs(d - 9.5) < .5 ? "bakseok" : "maru"); a.set(u, 11, v, "panja");
                if (d > R - .5) for (int y = 0; y < 11; y++) a.set(u, y, v, y < 2 ? "gidan" : y == 2 || y == 8 ? "panja_red" : (Math.abs(u) + Math.abs(v)) % 7 == 0 || y > 8 ? "panja" : "hoe"); }
            for (int k = 0; k < 8; k++) { double t = Math.PI / 4 * k + Math.PI / 8; int u = (int) Math.round(16.5 * Math.cos(t)), v = (int) Math.round(16.5 * Math.sin(t)); for (int y = 0; y <= 10; y++) a.set(u, y, v, "gidung_red" + (y == 0 ? "_cho" : y == 10 ? "_gong" : "")); int lu = (int) Math.round(12 * Math.cos(t)), lv = (int) Math.round(12 * Math.sin(t)); a.prop(lu, 10, lv, "deungrong_red", 0); a.prop((int) Math.round(18.5 * Math.cos(t + .39)), 0, (int) Math.round(18.5 * Math.sin(t + .39)), k % 2 == 0 ? "seokdeung" : "hyangro", 0); }
            a.prop(0, 10, 0, "deungrong_blue", 0); }
        for (int s = 0; s < 8; s++) village(bp, a, s * 256 + 8, kr.guryong.game.Deep.Z);
        Arch.joinColumns(bp);
        return bp;
    }
    /** 우물 밑 잠긴 마을: 이끼 낀 우물 벽 안에 반쯤 묻힌 집과 등을 단 뗏목. */
    static void village(Blueprint bp, Arch a, int cx, int cz) {
        int W = kr.guryong.game.Deep.WALL, D = kr.guryong.game.Deep.DECK; a.at(cx, 64, cz, 0);
        for (int u = -W - 3; u <= W + 3; u++) for (int v = -W - 3; v <= W + 3; v++) { double d = Math.hypot(u, v); if (d > W + 2.6) continue; double n = Noise.patch(u + 500, v + 500, 80); for (int y = -5; y < 0; y++) a.set(u, y, v, y < -1 ? b("gidan_moss") : n < .3 ? Blocks.MUD.defaultBlockState() : n < .5 ? Blocks.CLAY.defaultBlockState() : n < .72 ? b("bakseok_moss") : Blocks.GRAVEL.defaultBlockState());
            if (d >= W) for (int y = 0; y < 26; y++) a.set(u, y, v, y % 7 == 6 ? "panseok_moss" : y < 17 || (Math.abs(u) * 7 + Math.abs(v) * 3 + y) % 11 > 2 ? "gidan_moss" : "gidan"); }
        for (int k = 0; k < 5; k++) { double t = -Math.PI / 2 + (k + .5) * Math.PI * 2 / 5; int x = (int) Math.round(20 * Math.cos(t)), z = (int) Math.round(20 * Math.sin(t)); a.at(cx + x, 61 + k % 2, cz + z, k % 2); Spec s = spec("잠긴 집" + k).size(2, 1, 3, 3).ruin(.1 + .04 * k).ov(2).porch(false).plat(0).shape(k % 2 == 0 ? Shape.PALJAK : Shape.GABLE).steep(.9 + .1 * k, .4); s.roof = k % 2 == 0 ? "giwa_moss" : "choga"; a.story(s, 0, 3, 2, 0, true); a.roof(s.roof, s.shape, 0, 0, 5, 4, 3.9, 1.1, .4, 0, .1); }
        for (int[] r : kr.guryong.game.Deep.RAFT) { a.at(cx + r[0], 64, cz + r[1], 0); for (int u = -3; u <= 3; u++) for (int v = -2; v <= 2; v++) { for (int y = 0; y < 12; y++) a.set(u, y, v, AIR); a.set(u, D - 1, v, "maru_old"); if (Math.abs(u) == 3 && Math.abs(v) == 2) a.set(u, 0, v, "gidung_old"); }
            int su = Integer.signum(-r[0]), sv = r[0] == 0 ? 1 : 0; for (int w = -1; w <= 1; w++) for (int q = 0; q < 2; q++) { int u = su != 0 ? su * (4 + q) : w, v = su != 0 ? w : 3 + q; if (q == 0) { a.set(u, 0, v, "maru_old"); a.set(u, 1, v, "maru_old_slab"); } else a.set(u, 0, v, "maru_old_slab"); }
            a.set(0, D, 0, "gidung_old"); a.set(0, D + 1, 0, "gidung_old"); a.prop(0, D + 2, 0, "deungrong_old", 0); }
        a.at(cx, 64, cz, 0);
    }
}
