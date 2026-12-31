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

    /** 발자국 안에서 가장 높은 땅 바로 위에 올린다. */
    Arch site(int x, int z, int hu, int hv, int rot, int plat) {
        if ((rot & 1) == 1) { int t = hu; hu = hv; hv = t; } int mx = 0, sum = 0, n = 0;
        for (int i = -hu; i <= hu; i += 2) for (int j = -hv; j <= hv; j += 2) { int t = Terrain.top(x + i, z + j); mx = Math.max(mx, t); sum += t; n++; }
        return a.at(x, Math.max(Math.min(mx, sum / n + 2), Terrain.SEA + 2) + plat, z, rot);
    }
    int hall(int x, int z, int rot, Spec s) { site(x, z, s.bu * s.bay / 2 + 2, s.bv * s.bay / 2 + 2, rot, s.plat); int h = a.hall(s); footpath(a.wx(0, s.bv * s.bay / 2 + 4), a.wz(0, s.bv * s.bay / 2 + 4)); return h; }
    /** 문 앞에서 가까운 길까지 난 샛길. */
    void footpath(double x, double z) {
        for (int k = 0; k < 60; k++) { double d = Terrain.road(x, z)[0]; if (d < 3 || Terrain.riverDist(x, z) < 13) return; double bx = 0, bz = 0, bd = 1e9; if (d > 90) { bx = 8 - x; bz = -8 - z; double l = Math.hypot(bx, bz); if (l > 170) return; bx /= l; bz /= l; } else for (int i = 0; i < 16; i++) { double t = i * Math.PI / 8, q = Terrain.road(x + 2 * Math.cos(t), z + 2 * Math.sin(t))[0]; if (q < bd) { bd = q; bx = Math.cos(t); bz = Math.sin(t); } }
            double w = .5 * Math.sin(k * .5); int px = (int) Math.round(x - bz * w), pz = (int) Math.round(z + bx * w); for (int i = -1; i <= 1; i++) for (int j = -1; j <= 1; j++) if (Math.abs(i) + Math.abs(j) < 2) bp.path(px + i, pz + j); x += bx; z += bz; }
    }
    void home(int x, int z, int rot, int k) {
        Spec s = spec("민가" + k).col("brown").shape(k % 3 == 1 ? Shape.GABLE : Shape.PALJAK).size(2 + k % 3, 2, 3 + (k / 3) % 2, 3 + k % 2).ov(2).steep(.8 + .1 * (k % 4), k % 3 == 1 ? .3 : .8).win(k % 2 == 0 ? "chang_ddi" : "chang_grid").lantern(k % 4 == 0 ? "deungrong_blue" : "deungrong_red").wall(k % 2 == 0 ? "byeok_hoe" : "byeok_hwangto");
        if (k % 4 == 3) s.hut().steep(.9, 0);
        hall(x, z, rot, s); int hu = s.bu * s.bay / 2, hv = s.bv * s.bay / 2; furnish(hu, s.porch && hv >= 4 ? hv - 2 : hv, hv, k);
        int side = k % 2 == 0 ? 1 : -1, w = hu + 5 + k % 3; String wb = k % 2 == 0 ? "hwangto" : "gidan", cap = s.roof;
        a.wall(-w, -hv - 4, w, -hv - 4, 2, wb, cap); a.wall(side * w, -hv - 4, side * w, hv + 5 + k % 2, 2, wb, cap); a.wall(-side * w, -hv - 4, -side * w, hv - 1, 2, wb, cap);
        yard(side * (w - 2), hv + 2, k); 
    }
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
        String col = old ? "gidung_old" : "gidung_red"; a.at(x, Terrain.top(x, z), z, rot); long h0 = bp.hash; bp.hash = 17; int H = 6;
        for (int s = -1; s <= 1; s += 2) for (int v = -1; v <= 1; v += 2) { int g = Math.min(0, a.ground(s * half, v)); for (int y = g - 1; y < 0; y++) a.set(s * half, y, v, "gidan"); for (int y = 0; y <= H; y++) { if (y < a.ground(s * half, v)) continue; a.set(s * half, y, v, col + (y == Math.max(0, a.ground(s * half, v)) ? "_cho" : y == H ? "_gong" : "")); } }
        for (int u = -half + 1; u < half; u++) for (int v = -1; v <= 1; v += 2) { a.panel(u, H, v, old ? "changbang_old" : "changbang", true); a.panel(u, H - 1, v, "deulbo", true); }
        for (int s = -1; s <= 1; s += 2) { a.panel(s * half, H, 0, "deulbo", false); }
        for (int u = -half + 1; u < half; u++) a.set(u, H, 0, "panja_red"); a.roof(old ? "giwa_moss" : "giwa", Shape.PALJAK, 0, 0, half + 3, 4, H + .9, 1, 1.3, 0, old ? .12 : 0);
        if (sign != null) a.prop(0, H - 1, 2, "hyeonpan_" + sign, 0); String l = old ? "deungrong_old" : "deungrong_red"; a.prop(-half + 2, H - 2, 1, l, 0); a.prop(half - 2, H - 2, 1, l, 0);
        bp.reserve(x - half - 3, z - half - 3, x + half + 3, z + half + 3); bp.built.add(new Blueprint.Built("문루 " + sign, x, a.oy, z, half, 1, bp.hash)); bp.hash = h0 * 31 + bp.hash;
    }
    void pavilion(String name, int x, int z, int rot, int half, String roof, boolean old) {
        Spec s = spec(name).roof(roof).shape(Shape.HIP).size(1, 1, half * 2, 4).ov(3).steep(1.25, 1.5).open().porch(false); if (old) { s.ruin(.1); s.roof = roof; } hall(x, z, rot, s);
        String n = old ? "nangan_old" : "nangan_red"; for (int k = -half + 1; k < half; k++) { a.set(k, 0, -half, a.fence(n, false, true, false, true)); a.set(-half, 0, k, a.fence(n, true, false, true, false)); a.set(half, 0, k, a.fence(n, true, false, true, false)); }
        a.prop(0, 0, 0, "soban", 0); a.prop(1, 0, 0, "bangseok", 0); a.prop(-1, 0, 0, "bangseok", 0); a.prop(0, 4, 0, old ? "deungrong_old" : "deungrong_red", 0);
    }
    void lampsAlong(int road, double from, double to, String id) {
        double[][] p = Terrain.ROADS[road]; int side = 1;
        for (int i = 0; i + 1 < p.length; i++) { double len = Math.hypot(p[i + 1][0] - p[i][0], p[i + 1][1] - p[i][1]), nx = -(p[i + 1][1] - p[i][1]) / len, nz = (p[i + 1][0] - p[i][0]) / len;
            for (double t = 9; t < len; t += 26) { double x = Terrain.lerp0(p[i][0], p[i + 1][0], t / len), z = Terrain.lerp0(p[i][1], p[i + 1][1], t / len), dc = Math.hypot(x, z); if (dc < from || dc > to || Terrain.riverDist(x, z) < 22) continue; side = -side;
                for (int k = 3; k < 10; k++) { int lx = (int) Math.round(x + nx * side * k), lz = (int) Math.round(z + nz * side * k); if (Terrain.road(lx + .5, lz + .5)[0] < 3.6 || bp.isReserved(lx, lz)) continue;
                    a.at(lx, Terrain.top(lx, lz), lz, Math.abs(nx) > Math.abs(nz) ? (nx * side > 0 ? 1 : 3) : (nz * side > 0 ? 2 : 0)); if (id.equals("deungdae")) { a.set(0, 0, 0, Blocks.AIR.defaultBlockState()); a.prop(0, 1, 0, id, 0); } else a.prop(0, 0, 0, id, 0); bp.reserve(lx - 1, lz - 1, lx + 1, lz + 1); break; } } }
    }
    void yongseok(String key, int x, int z, int rot) { a.at(x, Terrain.top(x, z), z, rot); for (int u = -1; u <= 1; u++) for (int v = -1; v <= 1; v++) { a.set(u, -1, v, "panseok"); for (int y = 0; y < 4; y++) if (a.ground(u, v) > y) a.set(u, y, v, AIR); for (int y = a.ground(u, v); y < -1; y++) a.set(u, y, v, "gidan"); } a.prop(0, 0, 0, "yongseok", 0); a.mark("yong." + key, 0, 0, 2); bp.reserve(x - 3, z - 3, x + 3, z + 3); }
    void npc(String id, int u, int y, int v) { a.mark("npc." + id, u, y, v); }
    void npcAt(String id, int x, int z) { bp.marks.put("npc." + id, new BlockPos(x, Terrain.top(x, z), z)); bp.reserve(x - 2, z - 2, x + 2, z + 2); }

    Blueprint build() {
        town(); fields(); banditCamp(); jukrim(); hongyeop(); muyeong(); unmong(); bukseol(); heukryong(); gwimun(); tapgol();
        for (int i = 0; i < Terrain.ROADS.length; i++) lampsAlong(i, 50, 215, "deungdae"); lampsAlong(3, 215, 380, "seokdeung"); lampsAlong(2, 300, 460, "seokdeung"); lampsAlong(0, 215, 460, "jangseung"); lampsAlong(4, 330, 600, "doltap");
        for (Region g : Region.V) if (g.r > 0) bp.marks.putIfAbsent("yong." + g.name().toLowerCase(), new BlockPos(g.x, Terrain.top(g.x, g.z), g.z));
        Arch.joinColumns(bp);
        return bp;
    }

    void town() {
        // 객잔: 두 층, 다섯 칸
        hall(36, -32, 0, spec("청하객잔").size(5, 3, 4, 4).stories(2).sign("gaekjan").ov(3).steep(1, 1.3)); npc("dallae", -2, 0, -2); a.prop(-7, 0, -4, "jangdok_big", 0); a.prop(-6, 0, -4, "jangdok_set", 0); a.prop(-8, 0, -4, "gwejjak", 0); a.prop(8, 0, -5, "chaekjang", 0); a.prop(7, 0, -5, "yakjang", 0);
        for (int[] t : new int[][]{{-6, 0}, {5, -2}, {6, 2}}) { a.prop(t[0], 0, t[1], "soban", t[0] & 3); a.prop(t[0] + 1, 0, t[1], "bangseok", 0); a.prop(t[0] - 1, 0, t[1], "bangseok", 0); a.prop(t[0], 0, t[1] + 1, "bangseok", 0); } a.prop(-5, 4, 0, "deungrong_red", 0); a.prop(5, 4, 0, "deungrong_red", 0); a.onGround(-8, 10, "pyeongsang", 0); a.onGround(8, 10, "pyeongsang", 0); a.onGround(-13, 8, "gitbal_juk", 0);
        // 표국: 담장 안에 본채와 곁채
        hall(-22, -50, 0, spec("청하표국 본채").size(5, 2, 4, 4).sign("pyoguk").steep(1.05, 1.2)); npc("seohaeng", 0, 0, 0); furnish(10, 2, 4, 4); hall(-37, -36, 3, spec("청하표국 곁채").size(3, 1, 4, 3).col("brown").shape(Shape.GABLE).ov(2).steep(.9, .3).porch(false)); a.prop(0, 0, -1, "geomga", 0); a.prop(-4, 0, -1, "gwejjak", 0);
        a.at(-22, Terrain.top(-22, -40), -40, 0); a.wall(-20, -20, 18, -20, 3, "hoe", "giwa"); a.wall(-20, -20, -20, 18, 3, "hoe", "giwa"); a.wall(18, -20, 18, 18, 3, "hoe", "giwa"); a.wall(-20, 18, -5, 18, 3, "hoe", "giwa"); a.wall(5, 18, 18, 18, 3, "hoe", "giwa"); a.onGround(8, 6, "suremae", 1); a.onGround(12, 11, "jimjak", 1); a.onGround(13, 8, "gwejjak", 2); a.onGround(-4, 15, "haetae", 0); a.onGround(4, 15, "haetae", 0); a.onGround(-9, 10, "geomga", 3); gate(-22, -22, 0, 4, null, false); a.onGround(-6, 3, "gitbal_pyo", 0);
        // 대장간: 트인 헛간
        hall(34, 20, 1, spec("대장간").size(3, 2, 4, 4).col("brown").open().shape(Shape.GABLE).steep(.95, .4).floor("bakseok").sign("daejang")); a.prop(-3, 0, -2, "hwaro", 0); a.prop(-2, 0, -2, "hwaro", 0); a.prop(1, 0, -1, "moru", 0); a.prop(4, 0, -3, "geomga", 0); a.prop(5, 0, 1, "gwejjak", 3); a.prop(-5, 0, 0, "jangdok_big", 0); npc("makdong", 0, 0, 1); for (int y = 0; y < 3; y++) for (int u = -5; u <= -1; u++) a.set(u, y, -4, y == 2 ? "gidan" : "gidan");
        hall(36, 46, 1, spec("환시").size(3, 3, 4, 4).sign("geoyeseo").win("chang_grid").roof("cheonggiwa").shape(Shape.HIP).steep(1.1, 1.4)); npc("geumok", 0, 0, -1); a.prop(-4, 0, -4, "chaekjang", 0); a.prop(-3, 0, -4, "chaekjang", 0); a.prop(4, 0, -4, "gwejjak", 0); a.prop(2, 0, 0, "soban", 0);
        hall(-16, 22, 3, spec("약방").size(3, 2, 4, 4).col("brown").sign("yakbang").win("chang_grid").lantern("deungrong_blue")); npc("okbun", 0, 0, -1); for (int u = -4; u <= 4; u++) if (u != 0) { a.prop(u, 0, -3, "yakjang", 0); if (u % 2 == 0) a.prop(u, 1, -3, "yakjang", 0); } a.onGround(9, 6, "jangdok_set", 0); a.onGround(-8, 7, "jangdok_big", 0);
        hall(-18, 48, 3, spec("나루주막").hut().size(3, 2, 3, 3).ov(2).sign("juga")); npc("pilsu", 1, 0, 0); furnish(4, 3, 3, 7); a.onGround(-6, 8, "pyeongsang", 0); a.onGround(5, 9, "pyeongsang", 1); a.onGround(8, 5, "gitbal_juk", 0); a.onGround(-9, 3, "jangdok_set", 0);
        int[][] homes = {{38, -64, 0}, {-8, -84, 3}, {42, -92, 1}, {66, -30, 0}, {72, 24, 2}, {100, -22, 0}, {104, 28, 2}, {38, 74, 1}, {-20, 78, 3}, {44, 100, 1}, {-14, 104, 3}, {132, -20, 0}};
        for (int i = 0; i < homes.length; i++) home(homes[i][0], homes[i][1], homes[i][2], i);
        int[][] shops = {{-10, -106, 3}, {28, 62, 1}, {30, -104, 1}, {-8, 62, 3}, {52, 22, 2}, {84, 20, 2}, {86, -20, 0}, {56, -18, 0}}; String[] roofs = {"giwa", "choga", "cheonggiwa", "giwa"};
        for (int i = 0; i < shops.length; i++) { Spec s = spec("점포" + i).roof(roofs[i % 4]).shape(i % 2 == 0 ? Shape.GABLE : Shape.HIP).size(2 + i % 2, 1, 3 + i % 3, 3).ov(2).steep(.8 + .1 * i, .4).col("brown").wall(i % 3 == 0 ? "byeok_hwangto" : "byeok_hoe").win(i % 2 == 0 ? "chang_grid" : "chang_ddi").porch(false); if (roofs[i % 4].equals("choga")) s.lift = 0; hall(shops[i][0], shops[i][1], shops[i][2], s); int hu = s.bu * s.bay / 2; a.prop(-hu + 1, 0, 0, i % 2 == 0 ? "gwejjak" : "jangdok_big", 3); a.prop(hu - 1, 0, 0, i % 3 == 0 ? "chaekjang" : "jimjak", 1); a.onGround(-hu, 6, new String[]{"jangdok_set", "gitbal_juk", "gwejjak", "suremae"}[i % 4], 0); a.onGround(hu, 5, new String[]{"pyeongsang", "jangdok_big", "jimjak", "gitbal_mu"}[i % 4], 0); }
        pavilion("망하정", -30, 16, 1, 3, "cheonggiwa", false); npc("cheonga", 1, 0, 1);
        bridge(); dock(-36, 34); gate(17, -112, 0, 5, "ilju", false); gate(152, 9, 1, 5, "ilju", false); gate(17, 122, 2, 5, "ilju", false);
        a.at(8, Terrain.top(8, -8), -8, 0); a.onGround(-9, -7, "umul", 0); a.onGround(10, -7, "jwapan_red", 0); a.onGround(12, 6, "jwapan_indigo", 1); a.onGround(-9, 7, "jwapan_jade", 3); a.onGround(-10, 1, "gitbal_yong", 0); a.onGround(6, -11, "seokdeung", 0); a.onGround(-5, -11, "seokdeung", 0); npcAt("chunbae", 16, -13); npcAt("bokdol", 0, 2); yongseok("cheongha", 20, 0, 1); bp.marks.put("spawn", new BlockPos(8, Terrain.top(8, -4), -4));
        // 수련장
        a.at(68, Terrain.top(68, 62), 62, 1); for (int u = -8; u <= 8; u++) for (int v = -7; v <= 7; v++) if (Math.hypot(u / 8.5, v / 7.5) < 1) a.set(u, a.ground(u, v) - 1, v, "bakseok"); a.onGround(-7, -7, "geomga", 0); a.onGround(-4, -8, "geomga", 0); a.onGround(8, -6, "buk", 0); a.onGround(-9, 0, "gitbal_mu", 0); a.onGround(9, 0, "gitbal_mu", 0); bp.reserve(56, 52, 80, 72); npcAt("yeokdo", 62, 62);
    }
    /** 홍예다리: 물 위로 휘는 돌다리와 세 개의 물구멍. */
    void bridge() {
        int x0 = -76, x1 = -28; double yA = Terrain.height(x0, 0), yB = Terrain.height(x1, 0); long h0 = bp.hash; bp.hash = 17;
        for (int x = x0; x <= x1; x++) { double t = (x - x0) / (double) (x1 - x0), y = Noise.lerp(yA, yB, t) + 4.4 * Math.sin(Math.PI * t); int yi = (int) Math.floor(y); boolean half = y - yi >= .5;
            for (int z = -3; z <= 3; z++) { int g = Terrain.top(x, z); if (Math.abs(z) < 3 || true) { for (int d = 0; d < 3; d++) if (yi - 1 - d >= g - 1) bp.set(x, yi - 1 - d, z, b(d == 0 ? "bakseok" : "gidan_moss")); if (half) bp.set(x, yi, z, b("panseok_slab")); else if (yi < g) for (int k = yi; k < g; k++) bp.set(x, k, z, AIR); }
                double c = Math.abs(((x - x0 + 6) % 14) - 6.5); if (c > 4.6) for (int k = yi - 4; k >= g - 1; k--) bp.set(x, k, z, b("gidan_moss")); else if (c > 3) bp.set(x, yi - 4, z, b("gidan_moss")); }
            for (int z = -3; z <= 3; z += 6) { a.at(x, yi + (half ? 1 : 0), z, 0); if (x % 6 == 0) { a.set(0, 0, 0, "panseok"); } else bp.set(x, a.oy, z, b("nangan_red").setValue(FenceBlock.EAST, true).setValue(FenceBlock.WEST, true)); if (x % 12 == 0) a.prop(0, 1, 0, "seokdeung", z < 0 ? 2 : 0); } }
        bp.reserve(x0 - 2, -5, x1 + 2, 5); bp.built.add(new Blueprint.Built("홍예교", -52, 66, 0, 24, 3, bp.hash)); bp.hash = h0;
    }
    void dock(int x, int z) {
        for (int k = 0; k < 14; k++) for (int w = -1; w <= 1; w++) { int px = x - k, pz = z + w; if (Terrain.top(px, pz) > 64) continue; bp.set(px, 63, pz, b("maru")); if (k % 4 == 3 && w != 0) { for (int y = 64; y >= Terrain.top(px, pz) - 1; y--) bp.set(px, y, pz, b("gidung_brown")); } }
        a.at(x - 10, 62, z + 4, 1); a.prop(0, 0, 0, "bae", 0); a.at(x - 9, 64, z, 1); a.prop(0, 0, 0, "jimjak", 0); bp.reserve(x - 16, z - 4, x + 2, z + 6); npcAt("eobu", x + 2, z + 3);
    }
    /** 물이 끊긴 다랑논. */
    void fields() {
        for (int[] f : new int[][]{{150, 60, 26, 18}, {186, 82, 20, 16}, {-120, 50, 22, 20}, {-116, -60, 24, 16}, {60, 160, 20, 22}}) for (int i = -f[2]; i <= f[2]; i++) for (int j = -f[3]; j <= f[3]; j++) {
            int x = f[0] + i, z = f[1] + j; if (Math.hypot(i / (double) f[2], j / (double) f[3]) > 1 + .16 * Noise.val(x / 7.0, z / 7.0, 60) || Terrain.road(x, z)[0] < 6 || bp.isReserved(x, z)) continue; int y = Terrain.top(x, z); double e = Terrain.height(x + .5, z + .5) + 1.2 * Noise.val(x / 16.0, z / 16.0, 61); boolean bank = Math.floorMod((int) Math.floor(e * 1.4), 3) == 0 && Math.floorMod((int) Math.floor((e + .12) * 1.4), 3) == 0 && false || Math.floorMod(x + (int) (3 * Noise.val(z / 9.0, 0, 62)), 11) == 0 || Math.floorMod(z + (int) (3 * Noise.val(x / 9.0, 5, 63)), 9) == 0;
            bp.set(x, y - 1, z, (bank ? Blocks.COARSE_DIRT : Noise.rnd(x, z, 64) < .4 ? Blocks.MUD : Blocks.PACKED_MUD).defaultBlockState()); if (!bank && Noise.rnd(x, z, 65) < .3) bp.set(x, y, z, b("eoksae")); }
    }
    void banditCamp() {
        int cx = 212, cz = -96; a.at(cx, Terrain.top(cx, cz), cz, 1);
        for (int k = 0; k < 150; k++) { double t = k / 150.0 * Math.PI * 2; int u = (int) Math.round(23 * Math.cos(t)), v = (int) Math.round(23 * Math.sin(t)); if (v > 20) continue; int g = a.ground(u, v), h = 4 + (Noise.hash(u, v, 5) & 1); for (int y = g - 1; y < g + h; y++) a.set(u, y, v, "gidung_old"); bp.reserve(a.wx(u, v), a.wz(u, v), a.wx(u, v), a.wz(u, v)); }
        for (int[] t : new int[][]{{-13, -9, 0}, {-15, 4, 3}, {13, -8, 0}, {15, 5, 1}}) { a.at(cx, Terrain.top(cx, cz), cz, 1); int x = a.wx(t[0], t[1]), z = a.wz(t[0], t[1]); hall(x, z, 1 + t[2], spec("산채 막사" + t[0]).hut().size(2, 1, 3, 3).ov(1).porch(false).plat(0).floor("maru_old").steep(1.2, 0)); a.prop(-2, 0, 0, "jimjak", 0); a.prop(2, 0, 0, "gwejjak", 0); }
        a.at(cx, Terrain.top(cx, cz), cz, 1); a.onGround(-3, -17, "gwejjak", 0); a.onGround(-1, -18, "jimjak", 0); a.onGround(2, -17, "suremae", 1); a.onGround(6, -16, "geomga", 0); a.onGround(-7, -16, "buk", 0); a.onGround(-7, 18, "hwaro", 0); a.onGround(7, 18, "hwaro", 0); a.onGround(-9, 13, "gitbal_mu", 0); bp.reserve(cx - 26, cz - 26, cx + 26, cz + 26); a.mark("boss.gwakchil", 0, 0, -4);
    }
    void jukrim() {
        hall(430, 58, 0, spec("죽림장").size(3, 2, 4, 4).col("brown").wall("byeok_hwangto").win("chang_grid").steep(1.1, 1.4).lantern("deungrong_blue")); npc("jukheon", 0, 0, 0); furnish(6, 2, 4, 2); hall(415, 74, 3, spec("죽림 헛간").hut().size(2, 1, 4, 3).ov(2).porch(false)); a.prop(0, 0, 0, "gwejjak", 0); a.prop(-2, 0, 0, "jimjak", 1);
        pavilion("청풍정", 446, 76, 1, 2, "giwa", false); yongseok("jukrim", 418, 50, 0); a.at(430, Terrain.top(430, 70), 70, 0); a.onGround(-4, 2, "seokdeung", 0); a.onGround(4, 2, "seokdeung", 0); a.onGround(8, -1, "jangdok_set", 0); a.onGround(-9, 6, "doltap", 0); ring(540, 74, 21, "bakseok_moss"); bp.marks.put("boss.jukmang", new BlockPos(540, Terrain.top(540, 74), 74));
    }
    void ring(int x, int z, int rad, String stone) { for (int i = -rad; i <= rad; i++) for (int j = -rad; j <= rad; j++) { double d = Math.hypot(i, j) + 1.6 * Noise.val((x + i) / 4.0, (z + j) / 4.0, 70); if (d < rad) { int px = x + i, pz = z + j; if (Noise.rnd(px, pz, 71) < .55 - .5 * d / rad || Math.abs(d - rad + 3) < .8) bp.set(px, Terrain.top(px, pz) - 1, pz, b(stone)); } } bp.reserve(x - rad, z - rad, x + rad, z + rad); }
    void hongyeop() {
        hall(100, -424, 1, spec("홍엽산장").size(3, 3, 4, 4).stories(2).sign("sanjang").steep(1.05, 1.5)); npc("danhong", 0, 0, -1); a.prop(-4, 0, -4, "chaekjang", 0); a.prop(3, 0, -4, "gwejjak", 0); a.prop(2, 0, 1, "soban", 0); a.prop(3, 0, 1, "bangseok", 0);
        pavilion("단애정", 74, -350, 1, 3, "giwa", false); yongseok("hongyeop", 92, -408, 1); gate(66, -286, 0, 5, null, false); ring(96, -548, 21, "bakseok"); bp.marks.put("boss.sangun", new BlockPos(96, Terrain.top(96, -548), -548)); a.at(96, Terrain.top(96, -548), -548, 0); a.onGround(-14, -13, "doltap", 0); a.onGround(13, -14, "doltap", 0); a.onGround(0, -19, "jangseung", 0);
    }
    void muyeong() {
        int cx = -430, cz = -78; gate(-430, -32, 0, 5, "muyeong", true);
        hall(cx, cz - 26, 0, spec("무영사 대웅전").size(7, 4, 4, 6).ruin(.24).sign("muyeong").steep(1, 1.7)); a.prop(0, 0, -6, "hyangro", 0); a.prop(-4, 0, -6, "buk", 0); a.prop(4, 0, -6, "haetae", 0); a.prop(-10, 0, -6, "chaekjang", 0);
        hall(cx - 28, cz, 3, spec("무영사 요사채").size(4, 2, 4, 4).ruin(.34)); npc("hyegwang", 0, 0, 0); a.prop(2, 0, -2, "soban", 0); a.prop(-5, 0, -2, "chaekjang", 0); a.prop(1, 0, -2, "bangseok", 0); hall(cx + 28, cz + 4, 1, spec("무영사 종루").size(2, 2, 4, 5).ruin(.18).open().shape(Shape.HIP).porch(false)); a.prop(0, 0, 0, "buk", 0); pagoda(cx - 15, cz + 14, 5); pagoda(cx + 16, cz + 20, 3);
        for (int i = -17; i <= 17; i++) for (int j = -14; j <= 42; j++) { int x = cx + i, z = cz + j; if (bp.isReserved(x, z) || Noise.rnd(x, z, 80) > .78 - Math.abs(i) / 60.0) continue; int t = Terrain.top(x, z); bp.set(x, t - 1, z, b(Noise.rnd(x, z, 81) < .5 ? "bakseok_moss" : "panseok_moss")); }
        a.at(cx, Terrain.top(cx, cz), cz, 0); for (int k = 0; k < 4; k++) { a.onGround(-7, -8 + k * 9, "seokdeung", 0); a.onGround(7, -8 + k * 9, "seokdeung", 0); } a.onGround(0, -9, "hyangro", 0); bp.reserve(cx - 19, cz - 16, cx + 19, cz + 40); yongseok("muyeong", cx + 13, cz + 36, 1); a.at(cx, Terrain.top(cx, cz), cz, 0); a.mark("boss.muyeong", 0, 0, 6); pavilion("와운정", -330, -112, 2, 2, "giwa_moss", true);
    }
    void pagoda(int x, int z, int n) {
        a.at(x, Terrain.top(x, z) + 1, z, 0); long h0 = bp.hash; bp.hash = 17; a.platform(3, 3, 1, "gidan_moss"); int y = 0;
        for (int k = 0; k < n; k++) { int w = k == 0 ? 1 : k < n - 1 ? 1 : 0; for (int yy = 0; yy < (k == 0 ? 2 : 1); yy++, y++) for (int u = -w; u <= w; u++) for (int v = -w; v <= w; v++) a.set(u, y, v, "gidan_moss"); int o = w + 1; for (int u = -o; u <= o; u++) for (int v = -o; v <= o; v++) { if (Math.abs(u) == o && Math.abs(v) == o && k % 2 == 1) { a.slab(u, y, v, "panseok_moss_slab", false); continue; } a.slab(u, y, v, "panseok_moss_slab", Math.abs(u) == o || Math.abs(v) == o ? false : false); } y++; }
        a.set(0, y - 1, 0, "panseok_moss"); a.prop(0, y, 0, "jeolbyeong", 0); bp.built.add(new Blueprint.Built("석탑" + n, x, a.oy, z, 3, 3, bp.hash)); bp.hash = h0; bp.reserve(x - 4, z - 4, x + 4, z + 4);
    }
    void unmong() {
        int cx = -20, cz = 452; int[][] huts = {{-14, -8, 3, 0}, {12, -12, 0, 1}, {14, 10, 1, 3}, {-12, 14, 2, 2}};
        for (int[] h : huts) { int x = cx + h[0], z = cz + h[1]; a.at(x, 67, z, h[2]); Spec s = spec("수상가옥" + h[3]).hut().size(2 + (h[3] & 1), 2, 3, 3).ov(2).porch(false).plat(0).floor("maru_old"); s.roof = h[3] == 1 ? "giwa_moss" : "choga"; s.wall = "byeok_panja"; int hu = s.bu * 3 / 2 + 2, hv = 5;
            stilts(hu, hv); s.stone = "maru_old"; hallOnStilts(s, hu, hv); furnish(s.bu * 3 / 2, 3, 3, h[3]); if (h[3] == 1) npc("mansu", 0, 0, 0); }
        walk(cx - 8, cz - 8, cx + 8, cz - 8); walk(cx, cz - 14, cx, cz + 12); walk(cx - 8, cz + 11, cx + 9, cz + 11); a.at(cx - 5, 62, cz + 4, 0); yongseok("unmong", cx - 4, cz - 24, 0); a.at(cx + 5, 67, cz - 7, 0); a.prop(0, 0, 0, "deungrong_blue", 0); a.set(0, 0, 0, "gidung_brown"); a.set(0, 1, 0, "gidung_brown"); a.prop(0, 2, 0, "seokdeung", 0); bp.reserve(cx - 24, cz - 24, cx + 24, cz + 24);
        int bx = -118, bz = 470; for (int i = -20; i <= 20; i++) for (int j = -20; j <= 20; j++) if (Math.hypot(i, j) + 2 * Noise.val(i / 5.0, j / 5.0, 72) < 19) { int t = Terrain.top(bx + i, bz + j); for (int y = Math.min(t, 62) - 1; y < 63; y++) bp.set(bx + i, y, bz + j, (y == 62 ? Noise.rnd(i, j, 73) < .5 ? Blocks.MUD : Blocks.MOSS_BLOCK : Blocks.CLAY).defaultBlockState()); for (int y = 63; y < t; y++) bp.set(bx + i, y, bz + j, AIR); } bp.reserve(bx - 21, bz - 21, bx + 21, bz + 21); bp.marks.put("boss.dukkeobi", new BlockPos(bx, 63, bz)); path(cx - 14, cz + 2, bx + 16, bz);
    }
    void path(int x0, int z0, int x1, int z1) { int n = Math.max(Math.abs(x1 - x0), Math.abs(z1 - z0)); for (int i = 0; i <= n; i++) { int x = x0 + (x1 - x0) * i / n, z = z0 + (int) Math.round((z1 - z0) * i / (double) n + 5 * Math.sin(i / 13.0)); for (int w = -1; w <= 1; w++) { int g = Terrain.top(x, z + w); if (g < 63) { bp.set(x, 62, z + w, b("maru_old")); if (i % 5 == 0 && w != 0) for (int y = 61; y >= g - 1; y--) bp.set(x, y, z + w, b("gidung_old")); } else if (g < 74) bp.set(x, g - 1, z + w, Blocks.DIRT_PATH.defaultBlockState()); } bp.reserve(x - 1, z - 2, x + 1, z + 2); } }
    void stilts(int hu, int hv) { for (int u = -hu; u <= hu; u++) for (int v = -hv; v <= hv; v++) { a.set(u, -1, v, "maru_old"); if ((u == -hu || u == hu || u == 0) && (v == -hv || v == hv || v == 0)) for (int y = -2; y >= a.ground(u, v) - 1; y--) a.set(u, y, v, "gidung_old"); } }
    void hallOnStilts(Spec s, int hu, int hv) {
        long h0 = bp.hash; bp.hash = 17; int cu = s.bu * s.bay / 2, cv = s.bv * s.bay / 2; a.clear(hu, hv, 10); a.story(s, 0, cu, cv, 0, true); a.roof(s.roof, s.shape, 0, 0, cu + s.ov, cv + s.ov, s.h + .9, 1.1, 0, 0, 0);
        for (int u = -hu; u <= hu; u++) for (int v = -hv; v <= hv; v++) if ((Math.abs(u) == hu || Math.abs(v) == hv) && !(v == hv && Math.abs(u) < 2)) a.set(u, 0, v, a.rail("nangan_old", Math.abs(u) == hu, Math.abs(v) == hv, u > 0, v > 0));
        for (int k = 1; k < 9; k++) { int g = a.ground(0, hv + k); if (g >= -k + 1) break; for (int u = -1; u <= 1; u++) { a.stair(u, -k, hv + k, "maru_old_stairs", 2); if (g < -k) a.set(u, -k - 1, hv + k, "maru_old"); } if (-k <= -4) break; }
        bp.built.add(new Blueprint.Built(s.name, a.ox, a.oy, a.oz, cu, cv, bp.hash)); bp.hash = h0;
    }
    void walk(int x0, int z0, int x1, int z1) { for (int x = Math.min(x0, x1); x <= Math.max(x0, x1); x++) for (int z = Math.min(z0, z1); z <= Math.max(z0, z1); z++) for (int w = 0; w < 2; w++) { int px = x + (z0 == z1 ? 0 : w), pz = z + (z0 == z1 ? w : 0), g = Terrain.top(px, pz); if (g > 64) continue; bp.set(px, 64, pz, b("maru_old")); for (int y = 65; y < 67; y++) if (bp.get(px, y, pz) == null) bp.set(px, y, pz, AIR); if ((x + z) % 5 == 0) for (int y = 63; y >= g - 1; y--) bp.set(px, y, pz, b("gidung_old")); } }
    void bukseol() {
        hall(450, -468, 0, spec("북설당").size(5, 3, 4, 5).sign("bukseol").steep(1.25, 1.4).roof("cheonggiwa").col("brown").wall("byeok_panja")); npc("yeonhwa", 0, 0, 0); furnish(10, 4, 6, 6); a.prop(-4, 0, -3, "hwaro", 0); a.prop(5, 0, -4, "geomga", 0);
        hall(472, -450, 1, spec("북설당 행랑").size(3, 1, 4, 3).col("brown").shape(Shape.GABLE).ov(2).steep(1.3, .2).porch(false)); a.prop(-3, 0, 0, "jimjak", 0); a.prop(3, 0, 0, "jangdok_big", 0); yongseok("bukseol", 436, -444, 0); a.at(450, Terrain.top(450, -452), -452, 0); a.onGround(-5, 3, "seokdeung", 0); a.onGround(5, 3, "seokdeung", 0); a.onGround(-9, 1, "gitbal_yong", 0); ring(452, -520, 21, "panseok"); bp.marks.put("boss.baek", new BlockPos(452, Terrain.top(452, -520), -520)); a.at(452, Terrain.top(452, -520), -520, 0); a.onGround(-15, -12, "seokdeung", 0); a.onGround(15, -12, "seokdeung", 0); a.onGround(-15, 12, "seokdeung", 0); a.onGround(15, 12, "seokdeung", 0);
    }
    void heukryong() {
        pavilion("용왕각", -470, -486, 0, 3, "giwa_moss", true); a.mark("npc.yongwang", 0, 0, -2); walk(-471, -472, -471, -440); yongseok("heukryong", -434, -434, 1); npcAt("dohyang", -440, -440); gate(-414, -416, 3, 5, null, true);
        int bx = -492, bz = -455; for (int i = -17; i <= 17; i++) for (int j = -17; j <= 17; j++) if (Math.hypot(i, j) + 2 * Noise.val(i / 5.0, j / 5.0, 74) < 16.5) { int g = Terrain.top(bx + i, bz + j); for (int y = g - 1; y < 63; y++) bp.set(bx + i, y, bz + j, y == 62 ? b("bakseok_moss") : Blocks.BASALT.defaultBlockState()); for (int y = 63; y < g; y++) bp.set(bx + i, y, bz + j, AIR); } bp.reserve(bx - 18, bz - 18, bx + 18, bz + 18); walk(-477, -455, -472, -455); bp.marks.put("boss.imugi", new BlockPos(bx, 63, bz));
    }
    void gwimun() {
        gate(388, 388, 1, 5, "gwimun", true); npcAt("noin", 380, 392); yongseok("gwimun", 376, 384, 0); ring(470, 470, 23, "bakseok_moss"); bp.marks.put("boss.munjigi", new BlockPos(470, Terrain.top(470, 470), 470));
        int n = 0; for (int[] p : new int[][]{{430, 520}, {540, 440}, {500, 560}, {560, 520}}) { int[] q = low(p[0], p[1]); a.at(q[0], Terrain.top(q[0], q[1]) + 1, q[1], n); a.clear(4, 4, 6); a.platform(3, 3, 1, "gidan_moss"); a.steps(0, 3, 1, 0, "gidan_moss"); a.prop(0, 0, 0, "gwihwan", 0); a.prop(-3, 0, -3, "seokdeung", 0); a.prop(3, 0, -3, "seokdeung", 0); a.mark("exit." + n++, 0, 0, 2); }
        for (int k = 0; k < 9; k++) { double t = k * 2.399; int[] q = low((int) (470 + (44 + k * 9) * Math.cos(t)), (int) (470 + (44 + k * 9) * Math.sin(t))); if (bp.isReserved(q[0], q[1])) continue; int kind = k % 3; if (kind == 0) hall(q[0], q[1], k, spec("귀문 폐가" + k).size(2 + k % 2, 2, 3 + k % 2, 3 + k / 5).ruin(.36 + .03 * k).ov(2)); else if (kind == 1) pavilion("귀문 정자" + k, q[0], q[1], k, 2 + k / 5, "giwa_moss", true); else pagoda(q[0], q[1], 2 + k / 3); bp.marks.put("cache." + k, new BlockPos(q[0], Terrain.top(q[0], q[1]) + 1, q[1])); }
    }
    int[] low(int x, int z) { int[] b = {x, z}; int by = 999; for (int i = -14; i <= 14; i += 2) for (int j = -14; j <= 14; j += 2) { int m = 0; for (int[] d : new int[][]{{0, 0}, {4, 0}, {-4, 0}, {0, 4}, {0, -4}}) m = Math.max(m, Terrain.top(x + i + d[0], z + j + d[1])); if (m < by && m > 62) { by = m; b = new int[]{x + i, z + j}; } } return b; }
    void tapgol() {
        int x = -450, z = 428; a.at(x, Terrain.top(x, z) + 2, z, 0); long h0 = bp.hash; bp.hash = 17; a.clear(13, 13, 5); a.platform(12, 12, 2, "gidan"); a.steps(0, 12, 3, 0, "gidan"); int y = 0; Spec s = spec("구룡탑").size(4, 4, 4, 5).sign("guryongtap").porch(false);
        for (int st = 0; st < 9; st++) { int h = new int[]{9, 9, 8, 8, 7, 7, 6, 6, 5}[st]; s.h = st == 0 ? 5 : st == 1 ? 4 : 3; s.bay = h % 4 == 0 ? 4 : h % 3 == 0 ? 3 : h == 7 ? 7 : 5; if (st > 0) s.sign = null; a.story(s, y, h, h, st, st == 8); int e = y + s.h + 1; boolean last = st == 8; if (last) a.roof("cheonggiwa", Shape.HIP, 0, 0, h + 3, h + 3, e - .1, 1.5, 1.3, 0, 0); else a.roof("cheonggiwa", Shape.HIP, 0, 0, h + 3, h + 3, e - .1, .5, 1.3, 4, 0); y = e + (last ? 0 : 1); }
        bp.built.add(new Blueprint.Built("구룡탑", x, a.oy, z, 8, 8, bp.hash)); bp.hash = h0; a.at(x, Terrain.top(x, z) + 2, z, 0); npc("tapjigi", 0, 0, 14 - 18); a.onGround(-5, 17, "haetae", 0); a.onGround(5, 17, "haetae", 0); a.onGround(-9, 18, "gitbal_yong", 0); a.onGround(9, 18, "gitbal_yong", 0); yongseok("tapgol", x + 14, z + 18, 1);
        hall(-478, 456, 3, spec("탑골 객사").size(4, 2, 4, 4).col("brown").steep(1, 1.1)); furnish(8, 2, 4, 5); hall(-424, 470, 1, spec("탑골 공방").size(3, 2, 4, 4).open().col("brown").shape(Shape.GABLE).steep(.9, .3).floor("bakseok")); a.prop(0, 0, -2, "moru", 0); a.prop(-3, 0, -2, "hwaro", 0); npc("jangin", 1, 0, 0); home(-466, 508, 2, 8); home(-420, 500, 1, 13);
    }
    /** 구룡탑 안쪽: 별도 차원에 층마다 쓰는 여덟 개의 방. */
    public static Blueprint tower() {
        Blueprint bp = new Blueprint(); Arch a = new Arch(bp, 9);
        for (int s = 0; s < 8; s++) { a.at(s * 256 + 8, 64, 8, 0); int R = 21;
            for (int u = -R - 2; u <= R + 2; u++) for (int v = -R - 2; v <= R + 2; v++) { double d = Math.max(Math.max(Math.abs(u), Math.abs(v)), (Math.abs(u) + Math.abs(v)) * .72); if (d > R + 1.5) continue; a.set(u, -2, v, "gidan"); a.set(u, -1, v, Math.abs(d - 14) < .8 || Math.abs(d - 5) < .7 ? "panseok" : Math.abs(d - 9.5) < .5 ? "bakseok" : "maru"); a.set(u, 11, v, "panja");
                if (d > R - .5) for (int y = 0; y < 11; y++) a.set(u, y, v, y < 2 ? "gidan" : y == 2 || y == 8 ? "panja_red" : (Math.abs(u) + Math.abs(v)) % 7 == 0 || y > 8 ? "panja" : "hoe"); }
            for (int k = 0; k < 8; k++) { double t = Math.PI / 4 * k + Math.PI / 8; int u = (int) Math.round(16.5 * Math.cos(t)), v = (int) Math.round(16.5 * Math.sin(t)); for (int y = 0; y <= 10; y++) a.set(u, y, v, "gidung_red" + (y == 0 ? "_cho" : y == 10 ? "_gong" : "")); int lu = (int) Math.round(12 * Math.cos(t)), lv = (int) Math.round(12 * Math.sin(t)); a.prop(lu, 10, lv, "deungrong_red", 0); a.prop((int) Math.round(18.5 * Math.cos(t + .39)), 0, (int) Math.round(18.5 * Math.sin(t + .39)), k % 2 == 0 ? "seokdeung" : "hyangro", 0); }
            a.prop(0, 10, 0, "deungrong_blue", 0); }
        Arch.joinColumns(bp);
        return bp;
    }
}
