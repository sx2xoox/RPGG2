package kr.guryong.world;

import static kr.guryong.world.Noise.*;
import java.util.*;

/** 높이·물길·길을 좌표만으로 계산한다. 청크 생성, 건축, 지도 화면이 같은 함수를 쓴다. */
public final class Terrain {
    public static final int SEA = 62, LIMIT = 760;
    static final double[][] RIVER = {{30, -820}, {30, -600}, {52, -480}, {24, -380}, {8, -290}, {-34, -170}, {-56, -70}, {-50, 20}, {-62, 120}, {-92, 230}, {-60, 330}, {-50, 430}, {-10, 560}, {20, 820}};
    static final double[][][] ROADS = {
        {{8, -8}, {12, -70}, {30, -180}, {70, -290}, {84, -390}, {86, -470}, {96, -540}}, {{8, -8}, {70, 4}, {180, 10}, {300, 34}, {420, 40}, {520, 66}},
        {{8, -8}, {-20, 0}, {-86, 0}, {-180, -24}, {-280, -20}, {-330, -90}, {-372, -120}, {-396, -70}, {-430, -20}, {-430, -44}}, {{8, -8}, {10, 70}, {26, 190}, {12, 300}, {-14, 400}, {-20, 440}},
        {{180, 10}, {262, -120}, {350, -270}, {410, -380}, {450, -440}}, {{-180, -24}, {-236, -170}, {-320, -310}, {-400, -410}, {-440, -450}},
        {{10, 70}, {120, 150}, {250, 270}, {360, 360}, {420, 420}, {470, 470}}, {{-86, 0}, {-170, 130}, {-290, 290}, {-390, 390}, {-440, 430}}};
    public record Pad(double x, double z, double r, double blend, double y) {}
    static final List<Pad> PADS = List.of(new Pad(-430, -78, 44, 26, 118), new Pad(-450, 440, 40, 30, 84), new Pad(450, -462, 30, 24, 128), new Pad(96, -548, 24, 18, 96), new Pad(430, 62, 22, 20, 82), new Pad(470, 470, 26, 16, 66), new Pad(-470, -486, 13, 9, 65), new Pad(392, 392, 14, 14, 74), new Pad(-20, 452, 22, 12, 64), new Pad(212, -96, 27, 14, 77), new Pad(540, 74, 24, 16, 84), new Pad(98, -424, 17, 9, 75), new Pad(452, -520, 24, 18, 134), new Pad(-440, -440, 12, 10, 67), new Pad(-466, 508, 16, 12, 84));

    record P(double x, double z, double y) {}
    static final Map<Long, List<P[]>> GRID = new HashMap<>();
    static {
        for (double[][] road : ROADS) {
            List<double[]> pts = new ArrayList<>();
            for (int i = 0; i + 1 < road.length; i++) {   // Catmull-Rom으로 부드럽게
                double[] a = road[Math.max(0, i - 1)], b = road[i], c = road[i + 1], d = road[Math.min(road.length - 1, i + 2)]; int n = (int) (Math.hypot(c[0] - b[0], c[1] - b[1]) / 6) + 1;
                for (int k = 0; k < n; k++) { double t = k / (double) n; pts.add(new double[]{cr(a[0], b[0], c[0], d[0], t), cr(a[1], b[1], c[1], d[1], t)}); }
            }
            pts.add(road[road.length - 1]); double[] y = new double[pts.size()];
            for (int i = 0; i < y.length; i++) y[i] = Math.max(SEA + 2.2, padded(pts.get(i)[0], pts.get(i)[1], base(pts.get(i)[0], pts.get(i)[1])));
            for (int it = 0; it < 14; it++) { double[] q = y.clone(); for (int i = 1; i + 1 < y.length; i++) y[i] = Math.max(SEA + 2.2, (q[i - 1] + 2 * q[i] + q[i + 1]) / 4); }
            for (int i = 0; i + 1 < y.length; i++) {
                P[] s = {new P(pts.get(i)[0], pts.get(i)[1], y[i]), new P(pts.get(i + 1)[0], pts.get(i + 1)[1], y[i + 1])};
                Set<Long> seen = new HashSet<>();
                for (P p : s) for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) { long k = key((int) Math.floor(p.x / 24) + dx, (int) Math.floor(p.z / 24) + dz); if (seen.add(k)) GRID.computeIfAbsent(k, q -> new ArrayList<>()).add(s); }
            }
        }
    }
    static double cr(double a, double b, double c, double d, double t) { return .5 * (2 * b + (c - a) * t + (2 * a - 5 * b + 4 * c - d) * t * t + (3 * b - a - 3 * c + d) * t * t * t); }
    static long key(int x, int z) { return ((long) x << 32) ^ (z & 0xffffffffL); }

    public static double riverDist(double x, double z) {
        double wx = x + 7 * val(x / 40, z / 40, 71), wz = z + 7 * val(x / 40, z / 40, 72), best = 1e9;
        for (int i = 0; i + 1 < RIVER.length; i++) best = Math.min(best, seg(wx, wz, RIVER[i][0], RIVER[i][1], RIVER[i + 1][0], RIVER[i + 1][1])[0]);
        return best;
    }
    static double[] seg(double x, double z, double ax, double az, double bx, double bz) { double vx = bx - ax, vz = bz - az, t = Math.max(0, Math.min(1, ((x - ax) * vx + (z - az) * vz) / (vx * vx + vz * vz))); return new double[]{Math.hypot(x - ax - vx * t, z - az - vz * t), t}; }
    /** {길 중심까지 거리, 길 높이}. 멀면 거리 99. */
    public static double[] road(double x, double z) {
        double bd = 99, by = 0; List<P[]> l = GRID.get(key((int) Math.floor(x / 24), (int) Math.floor(z / 24)));
        if (l != null) for (P[] s : l) { double[] r = seg(x, z, s[0].x, s[0].z, s[1].x, s[1].z); if (r[0] < bd) { bd = r[0]; by = lerp(s[0].y, s[1].y, r[1]); } }
        return new double[]{bd, by};
    }
    static double lerp0(double a, double b, double t) { return a + (b - a) * t; }
    static double terrace(double h, double step, double sharp) { double k = h / step, f = Math.floor(k), t = k - f; return (f + smooth(.5 - sharp, .5 + sharp, t)) * step; }

    /** 지역별 원지형(물길 반영, 길 반영 전). */
    static double base(double x, double z) {
        double wx = x + 78 * fbm(x / 130, z / 130, 3, 5), wz = z + 78 * fbm(x / 130, z / 130, 3, 6), fine = fbm(x / 26, z / 26, 3, 9);
        double sum = .05, h = .05 * (74 + 10 * fbm(x / 120, z / 120, 3, 1) + 26 * smooth(.55, .85, ridge(x / 170, z / 170, 2, 2)) + 1.6 * fine);
        for (Region g : Region.V) {
            if (g.r == 0) continue; double q = g == Region.GWIMUN || g == Region.HEUKRYONG ? .25 : 1, d = Math.hypot(lerp(x, wx, q) - g.x, lerp(z, wz, q) - g.z); if (d > g.r * 1.15) continue;
            double w = 1 - smooth(g.r * .62, g.r * 1.15, d), v = switch (g) {
                case CHEONGHA -> 68.4 + 1.6 * fbm(x / 60, z / 60, 2, 11) + .5 * fine;
                case JUKRIM -> 80 + 13 * fbm(x / 80, z / 80, 3, 12) + 2 * fine;
                case HONGYEOP -> { double rd = riverDist(x, z) + 7 * fbm(x / 22, z / 22, 3, 13); yield 65 + terrace(Math.max(0, Math.min(62, (rd - 26) * .82)), 17, .16) + 3 * fine + 5 * fbm(x / 50, z / 50, 2, 14) * smooth(30, 70, rd); }
                case UNMONG -> { double k = 62.3 + 2.2 * fbm(x / 34, z / 34, 3, 15), t = 0; int cx = (int) Math.floor(x / 44), cz = (int) Math.floor(z / 44);
                    for (int i = -1; i <= 1; i++) for (int j = -1; j <= 1; j++) { int a = cx + i, b = cz + j; if (rnd(a, b, 21) < .34) continue; double px = (a + .25 + .5 * rnd(a, b, 22)) * 44, pz = (b + .25 + .5 * rnd(a, b, 23)) * 44; if (road(px, pz)[0] < 24 || Math.hypot(px + 20, pz - 452) < 52) continue;
                        double rr = 7 + 8 * rnd(a, b, 24), dd = Math.hypot(x - px, (z - pz) * (.8 + .4 * rnd(a, b, 25))) + 3.2 * fbm(x / 7, z / 7, 2, 26), top = 24 + 34 * rnd(a, b, 27); t = Math.max(t, top * (1 - smooth(rr * .62, rr * 1.18, dd)) + (dd < rr ? 3 * fine : 0)); }
                    yield k + t; }
                case MUYEONG -> 76 + 46 * (1 - smooth(30, 185, d)) + 15 * ridge(x / 70, z / 70, 3, 16) * smooth(40, 90, d) + 2 * fine;
                case BUKSEOL -> 92 + 62 * ridge(x / 105, z / 105, 4, 17) * smooth(26, 110, d) + 18 * (1 - smooth(20, 140, d)) + 3 * fine;
                case HEUKRYONG -> { double e = Math.hypot(x - g.x, z - g.z) + 9 * fbm(x / 30, z / 30, 2, 18), rim = 50 * smooth(66, 98, e) * (1 - .62 * smooth(120, 200, e)), gate = 1 - smooth(14, 40, Math.abs((x - g.x) - (z - g.z)) / 1.414 + ((x - g.x) + (z - g.z) < 0 ? 999 : 0)); yield (e < 66 ? lerp(54, 66, smooth(52, 64, e)) : 66) + rim * (1 - gate) + 3 * fine + 14 * ridge(x / 40, z / 40, 2, 19) * smooth(80, 110, e) * (1 - gate); }
                case GWIMUN -> { double e = Math.hypot(x - g.x, z - g.z), sp = ridge(x / 38, z / 38, 3, 20); yield 65 + 2 * fine + 30 * smooth(.56, .74, sp) * smooth(28, 48, e) * (1 - smooth(130, 150, e)) + 38 * smooth(142, 165, e + 6 * fine); }
                case TAPGOL -> 82 + 9 * fbm(x / 70, z / 70, 3, 28) + 1.5 * fine;
                default -> 72;
            };
            h += w * v; sum += w;
        }
        h /= sum;
        double edge = Math.max(Math.abs(x), Math.abs(z)) + 70 * fbm(x / 110, z / 110, 3, 30); h += smooth(655, 775, edge) * (52 + 46 * ridge(x / 80, z / 80, 4, 31));
        double rd = riverDist(x, z), wd = 9 + 2.5 * val(x / 50, z / 50, 33); h = lerp(Math.min(h, rd < wd ? 57.5 + 1.2 * fine : 64.2), h, smooth(wd - 3, wd + 15, rd) * (rd < wd - 3 ? 0 : 1));
        return h;
    }
    static double padded(double x, double z, double h) { for (Pad p : PADS) { double d = Math.hypot(x - p.x, z - p.z); if (d < p.r + p.blend) h = lerp(p.y + .5, h, smooth(p.r, p.r + p.blend, d)); } return h; }
    /** 최종 지면 높이(소수). 내림값이 맨 위 흙 블록의 윗면. */
    public static double height(double x, double z) {
        double h = base(x, z), rd = riverDist(x, z);
        h = padded(x, z, h);
        double[] r = road(x, z); if (r[0] < 13 && rd > 10) h = lerp(r[1], h, Math.max(smooth(3.4, 13, r[0]), 1 - smooth(10, 15, rd)));
        return Math.max(40, h);
    }
    static final java.util.concurrent.ConcurrentHashMap<Long, float[]> CACHE = new java.util.concurrent.ConcurrentHashMap<>();
    /** 칸 중심 높이. 청크 단위로 기억해 둔다. */
    public static double cell(int x, int z) {
        long k = key(x >> 4, z >> 4); float[] c = CACHE.get(k);
        if (c == null) { if (CACHE.size() > 6000) CACHE.clear(); c = new float[256]; int x0 = x >> 4 << 4, z0 = z >> 4 << 4; for (int i = 0; i < 256; i++) c[i] = (float) height(x0 + (i & 15) + .5, z0 + (i >> 4) + .5); CACHE.put(k, c); }
        return c[(z & 15) << 4 | x & 15];
    }
    public static int top(int x, int z) { return (int) Math.floor(cell(x, z)); }
}
