package kr.guryong.world;

import static kr.guryong.world.Arch.*;
import java.util.*;
import kr.guryong.block.GBlocks;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.*;

/** 지역과 지역 사이: 주막, 정자, 관문, 산촌, 물레방앗간, 멀리서 보이는 표지. */
final class Wayside {
    final Architect t; final Arch a; int n = 0; final Map<String, Integer> tally = new TreeMap<>(); static final List<int[]> LANDMARKS = new ArrayList<>();
    Wayside(Architect t) { this.t = t; a = t.a; }
    double rnd(int s) { return Noise.rnd(n, s, 160); }
    int ri(int s, int m) { return (int) (rnd(s) * m); }

    void build() {
        t.frame(null); String last = "";
        for (int ri = 0; ri < Terrain.PATHS.size(); ri++) { if (ri >= 17) break; List<double[]> p = Terrain.PATHS.get(ri);
            for (int i = 10 + ri % 7; i < p.size() - 8; i += 19 + ri(1, 8)) { n++; double x = p.get(i)[0], z = p.get(i)[1], dx = p.get(i + 1)[0] - x, dz = p.get(i + 1)[1] - z, l = Math.hypot(dx, dz); dx /= l; dz /= l; if (core(x, z)) continue;
                boolean done = false; for (int tr = 0; tr < 10 && !done; tr++) { String k = pick(x, z, tr); if (k.equals(last)) continue; int side = (n + tr) % 2 == 0 ? 1 : -1;
                    if (k.equals("관문")) { if (Math.max(Math.abs(dx), Math.abs(dz)) < .93 || !flat(x, z, 6, 4)) continue; int gx = (int) Math.round(x), gz = (int) Math.round(z); if (reservedNear(gx, gz, 8)) continue; t.gate(gx, gz, Math.abs(dz) > Math.abs(dx) ? 0 : 1, 5 + n % 2, null, n % 3 == 0); done = true; }
                    else { double off = 15 + 5 * rnd(20 + tr) + tr % 5 * 2; int px = (int) Math.round(x - dz * side * off), pz = (int) Math.round(z + dx * side * off); done = place(k, px, pz); }
                    if (done) { last = k; tally.merge(k, 1, Integer::sum); LANDMARKS.add(new int[]{(int) x, (int) z}); } } } }
        mills();
        // 길 밖의 표지: 봉우리 정자, 큰 나무, 선돌
        for (int cx = -11; cx <= 11; cx++) for (int cz = -11; cz <= 11; cz++) { n++; int x = (int) ((cx + .15 + .7 * rnd(2)) * 165), z = (int) ((cz + .15 + .7 * rnd(3)) * 165); if (Terrain.shore(x, z) < 40 || core(x, z) || Terrain.road(x, z)[0] < 40 || rnd(4) < .22) continue;
            int bx = x, bz = z, by = 0; for (int i = -28; i <= 28; i += 7) for (int j = -28; j <= 28; j += 7) { int y = Terrain.top(x + i, z + j); if (y > by) { by = y; bx = x + i; bz = z + j; } }
            boolean peak = by > 96 && by - Terrain.top(x + 40, z) > 8; String[] order = peak ? new String[]{"봉우리 정자", "석탑", "선돌"} : new String[]{"큰 나무", "산촌", "폐가", "사당", "선돌", "석탑", "큰 나무"}; int s = peak ? 0 : ri(5, 7);
            for (int q = 0; q < order.length; q++) { String k = order[(s + q) % order.length]; if (place(k, peak ? bx : x, peak ? bz : z)) { tally.merge(k, 1, Integer::sum); LANDMARKS.add(new int[]{x, z}); break; } } }
        kr.guryong.Guryong.LOG.info("길가와 들판의 건물 {}", tally);
    }
    boolean core(double x, double z) { if (Terrain.riverDist(x, z) < 34 || Terrain.shore(x, z) < 26 || Math.hypot(x - 425, z - 530) < 105 || Terrain.lake(x, z) < 1.2) return true; Region g = Region.at(x, z); if (g.r == 0) return false; double d = Math.hypot(x - g.x, z - g.z); return d < switch (g) { case NAKAN -> 175; case CHEONGHA -> 165; case HEUKRYONG -> 115; case UNMONG -> 90; case BUKSEOL, MUYEONG, TAPGOL -> 95; default -> 80; }; }
    String pick(double x, double z, int tr) { Region g = Region.at(x, z); String[] s = switch (g) { case HEUKRYONG, GWIHYEOL -> new String[]{"폐가", "돌무더기", "석탑", "관문", "선돌"}; case BUKSEOL -> new String[]{"주막", "돌무더기", "정자", "사당", "석탑", "관문"}; case UNMONG -> new String[]{"정자", "돌무더기", "폐가", "큰 나무"}; case MUYEONG -> new String[]{"석탑", "사당", "폐가", "돌무더기", "관문", "정자"}; default -> new String[]{"주막", "정자", "산촌", "우물터", "돌무더기", "관문", "사당", "큰 나무", "석탑"}; }; return s[(ri(6, 90) + tr * 7 + n) % s.length]; }
    static boolean flat(double x, double z, int r, int tol) { int lo = 999, hi = 0; for (int i = -r; i <= r; i += Math.max(1, r / 2)) for (int j = -r; j <= r; j += Math.max(1, r / 2)) { int y = Terrain.top((int) x + i, (int) z + j); lo = Math.min(lo, y); hi = Math.max(hi, y); } return lo > 63 && hi - lo <= tol; }
    boolean reservedNear(int x, int z, int r) { for (int i = -r; i <= r; i += 2) for (int j = -r; j <= r; j += 2) if (t.isReserved(x + i, z + j)) return true; return false; }
    boolean free(int x, int z, int r, int tol) { if (!flat(x, z, r, tol) || reservedNear(x, z, r) || Terrain.riverDist(x, z) < 20) return false; for (int i = -r; i <= r; i += 4) for (int j = -r; j <= r; j += 4) if (Terrain.road(x + i, z + j)[0] < 3.2) return false; return true; }
    void g(int x, int z, String id, int d) { if (t.isReserved(x, z) || Terrain.road(x, z)[0] < 3.4) return; t.at(x, t.top(x, z), z, 0); a.onGround(0, 0, id, d); }

    boolean place(String k, int x, int z) {
        Region reg = Region.at(x, z); String[] roofs = {"giwa", "choga", "giwa", "cheonggiwa"}; boolean cold = reg == Region.BUKSEOL; int rot = t.face(x, z);
        switch (k) {
            case "주막" -> { if (!free(x, z, 9, 5)) return false; Spec s = spec("길가 주막" + n).size(2 + ri(7, 2), 2, 3 + ri(8, 2), 3).ov(2).col("brown").steep(.85 + .3 * rnd(9), .6).sign("juga"); if (!cold && rnd(10) < .6) { s.hut(); } else s.shape(rnd(11) < .5 ? Shape.PALJAK : Shape.GABLE).wall(cold ? "byeok_panja" : "byeok_hwangto"); t.hall(x, z, rot, s); int hu = s.bu * s.bay / 2, hv = s.bv * s.bay / 2; t.furnish(hu, s.porch && hv >= 4 ? hv - 2 : hv, hv, n % 9); a.onGround(-hu, hv + 5, "pyeongsang", 0); a.onGround(hu, hv + 6, n % 2 == 0 ? "pyeongsang" : "jangdok_set", 1); a.onGround(hu + 4, hv + 2, "gitbal_juk", 0); a.onGround(-hu - 4, 0, n % 3 == 0 ? "suremae" : "jangdok_big", 1); t.bp.marks.put("jumak." + n, new net.minecraft.core.BlockPos(a.wx(0, 0), a.oy, a.wz(0, 0))); }
            case "정자", "봉우리 정자" -> { boolean pk = k.startsWith("봉"); if (!free(x, z, pk ? 5 : 7, pk ? 7 : 5)) return false; boolean old = reg == Region.MUYEONG || reg == Region.UNMONG || rnd(12) < .2; t.pavilion(k + n, x, z, rot, 2 + ri(13, 2), old ? "giwa_moss" : roofs[ri(14, 4)], old); a.onGround(5 + ri(15, 2), 6, n % 2 == 0 ? "seokdeung" : "doltap", 0); }
            case "산촌" -> { if (!free(x, z, 14, 6)) return false; t.home(x, z, rot, 70 + n); int c = rot == 0 || rot == 2 ? 1 : 0; for (int s = -1; s <= 1; s += 2) { int px = x + s * 32 * c, pz = z + s * 32 * (1 - c); if (free(px, pz, 13, 6)) t.home(px, pz, t.face(px, pz), 71 + n * 3 + s); } }
            case "우물터" -> { if (!free(x, z, 5, 3)) return false; g(x, z, "umul", 0); g(x - 4, z + 2, "pyeongsang", rot); g(x + 4, z - 1, "jangdok_big", 0); g(x + 3, z + 4, "deungdae".equals("") ? "" : "seokdeung", rot); for (int i = -3; i <= 3; i++) for (int j = -3; j <= 3; j++) if (Math.hypot(i, j) < 3.6 + Noise.rnd(x + i, z + j, 5)) t.set(x + i, t.top(x + i, z + j) - 1, z + j, b("bakseok")); }
            case "돌무더기" -> { if (!free(x, z, 4, 5)) return false; int m = 3 + ri(16, 4); for (int i = 0; i < m; i++) { double q = i * 2.4 + rnd(17) * 6; g(x + (int) Math.round(Math.cos(q) * (1 + i * .9)), z + (int) Math.round(Math.sin(q) * (1 + i * .9)), i == 0 ? "jangseung" : i == 3 ? "seokdeung" : "doltap", i & 3); } }
            case "사당" -> { if (!free(x, z, 7, 5)) return false; Spec s = spec("사당" + n).size(1 + ri(18, 2) * 2, 1, ri(29, 2) == 0 ? 5 : 3, 3 + ri(30, 2)).col(new String[]{"red", "brown", "old"}[ri(31, 3)]).shape(rnd(19) < .5 ? Shape.PALJAK : Shape.GABLE).ov(2).steep(1.1 + .3 * rnd(20), 1).porch(false).wall(new String[]{"byeok_hoe", "byeok_panja", "byeok_hwangto"}[n % 3]).win(n % 5 < 3 ? "chang_ddi" : "chang_grid"); if (reg == Region.MUYEONG) s.ruin(.12); t.hall(x, z, rot, s); int hv = s.bay / 2; a.prop(0, 0, -hv + 1, "hyangro", 0); a.prop(n % 2 == 0 ? 1 : -1, 0, -hv + 1, new String[]{"chaekjang", "gwejjak", "jangdok_big"}[n % 3], 0); a.onGround(-3 - n % 2, hv + 6, "seokdeung", 0); a.onGround(3, hv + 6, "seokdeung", 0); a.onGround(4 + ri(24, 3), hv + 3 + ri(25, 3), "jangseung", 0); if (n % 4 != 0) a.onGround(-6 + ri(26, 2), hv + 2 + ri(27, 4), new String[]{"jangdok_big", "gwejjak", "seokdeung"}[ri(28, 3)], 0); }
            case "석탑" -> { if (!free(x, z, 5, 5)) return false; t.pagoda(x, z, 3 + ri(21, 5)); g(x + 6, z + 2, "seokdeung", 0); }
            case "폐가" -> { if (!free(x, z, 8, 5)) return false; t.hall(x, z, rot, spec("폐가" + n).size(2 + ri(22, 2), 2, 3 + ri(23, 2), 3).ruin(.25 + .25 * rnd(24)).ov(2)); a.onGround(-5, 7, "jangdok_big", 0); }
            case "선돌" -> { if (!free(x, z, 9, 8)) return false; int m = 5 + ri(25, 4); for (int i = 0; i < m; i++) { double q = i * 6.283 / m + .3 * Noise.rnd(n, i, 26), r = 6 + 2 * Noise.rnd(n, i, 27); int px = x + (int) Math.round(r * Math.cos(q)), pz = z + (int) Math.round(r * Math.sin(q)), h = 2 + (int) (5 * Noise.rnd(n, i, 28)), y0 = t.top(px, pz); for (int y = y0 - 2; y < y0 + h; y++) { t.set(px, y, pz, b("gidan_moss")); if (y < y0 + h / 2) t.set(px + 1, y, pz, b("gidan_moss")); } t.set(px, y0 + h, pz, b("panseok_moss_slab")); t.reserve(px - 1, pz - 1, px + 2, pz + 1); } g(x, z, "yongseok".isEmpty() ? "" : "hyangro", 0); }
            case "큰 나무" -> { if (!free(x, z, 6, 5)) return false; bigTree(x, z); }
            default -> { return false; }
        }
        return true;
    }
    /** 마을 어귀의 당산나무. 멀리서도 보인다. */
    void bigTree(int x, int z) {
        int y = t.top(x, z), h = 13 + ri(30, 6); double px = x, pz = z; var log = Blocks.DARK_OAK_LOG.defaultBlockState(); String leaf = new String[]{"danpung_yellow", "neutip", "neutip", "maehwa", "beodeul"}[ri(31, 5)];
        Flora.Out o = (i, j, k, s, soft) -> { var e = t.get(i, j, k); if (!soft || e == null) t.set(i, j, k, s); };
        for (int k = -3; k < h; k++) { double r = k < 2 ? 2.4 : k < h / 2 ? 1.6 : 1; for (int i = -2; i <= 2; i++) for (int j = -2; j <= 2; j++) if (Math.hypot(i, j) <= r) t.set((int) Math.round(px) + i, y + k, (int) Math.round(pz) + j, log); if (k > 2) { px += .22 * Math.sin(k * .7 + n); pz += .22 * Math.cos(k * .6 + n); } }
        for (int i = 0; i < 7; i++) { double q = i * .9 + n, len = 5 + 3 * Noise.rnd(n, i, 32); int by = y + h - 5 + i % 4; for (double m = 0; m <= len; m += .8) t.set((int) Math.round(px + Math.cos(q) * m), by + (int) (m * .45), (int) Math.round(pz + Math.sin(q) * m), log); Flora.blob((int) Math.round(px + Math.cos(q) * len), by + 3, (int) Math.round(pz + Math.sin(q) * len), 4.2, 2.6, n + i, b(leaf), b(leaf), o); }
        Flora.blob((int) Math.round(px), y + h + 2, (int) Math.round(pz), 5, 3.4, n, b(leaf), b(leaf), o); t.reserve(x - 5, z - 5, x + 5, z + 5);
        for (int i = 0; i < 9; i++) { double q = i * .698; int gx = x + (int) Math.round(4 * Math.cos(q)), gz = z + (int) Math.round(4 * Math.sin(q)), gy = t.top(gx, gz); if (t.get(gx, gy, gz) == null) t.set(gx, gy, gz, b("panseok_moss_slab")); } t.at(x, y, z, 0); a.prop(0, a.ground(0, 5), 5, "jangseung", 0); t.bp.built.add(new Blueprint.Built("당산나무" + n, x, y, z, 4, 4, n * 7919L));
    }
    /** 강가 물레방앗간. */
    void mills() {
        int k = 0; for (double[][] r : Terrain.RIVERS) for (int i = 0; i + 1 < r.length; i++) { n++; double mx = (r[i][0] + r[i + 1][0]) / 2, mz = (r[i][1] + r[i + 1][1]) / 2; Region g = Region.at(mx, mz); if (g == Region.UNMONG || g == Region.HONGYEOP || g == Region.HEUKRYONG || Terrain.shore(mx, mz) < 50) continue;
            for (int s = -1; s <= 1; s += 2) { int x = (int) mx, z = (int) mz, c = 0; while (c++ < 60 && Terrain.riverDist(x, z) > 14) x += s; while (c++ < 90 && Terrain.riverDist(x, z) < 14.5) x += s; if (Terrain.top(x, z) < 63 || Terrain.top(x + s * 8, z) > 72 || t.isReserved(x + s * 8, z) || Terrain.road(x + s * 8, z)[0] < 9) continue;
                int hx = x + s * 5, face = s > 0 ? 3 : 1; t.hall(hx, z, face, spec("물레방앗간" + k).size(2, 1, 4 + k % 2, 3).col("brown").wall("byeok_panja").shape(k % 2 == 0 ? Shape.GABLE : Shape.HIP).roof(k % 3 == 0 ? "choga" : "giwa").ov(2).steep(1 + .1 * (k % 4), .3 + .3 * (k / 4)).porch(false)); a.prop(-2, 0, 0, "jimjak", 0); a.prop(2, 0, 0, "gwejjak", 0);
                int wx = x; while (Terrain.top(wx, z) > 61 && Math.abs(wx - x) < 14) wx -= s; wx -= s; int hub = 64;   // 바퀴는 물살 방향으로 서고, 굴대는 방앗간 벽까지 이어진다
                Direction f = s > 0 ? Direction.EAST : Direction.WEST; t.set(wx, hub, z, b("mulle").setValue(GBlocks.Prop.FACING, f)); int[][] quad = {{1, 1}, {1, -1}, {-1, -1}, {-1, 1}};
                for (int q = 0; q < 4; q++) t.set(wx, hub + quad[q][1], z + quad[q][0] * -s, b("mulle_" + q).setValue(GBlocks.Prop.FACING, f));
                for (int q = wx + s; q != hx - s * 3; q += s) { if (Terrain.top(q, z) > hub) break; t.set(q, hub, z, b("deulbo").setValue(GBlocks.Panel.AXIS, Direction.Axis.X)); if (Math.abs(q - wx) == 1) for (int y = hub - 1; y >= Terrain.top(q, z) - 1; y--) t.set(q, y, z, b("gidung_brown")); } t.reserve(wx - 4, z - 5, wx + 4, z + 5); k++; break; } if (k >= 9) return; }
    }
}
