package kr.guryong.world;

import static kr.guryong.world.Noise.*;
import java.util.*;

/** 높이·물길·길을 좌표만으로 계산한다. 청크 생성, 건축, 지도 화면이 같은 함수를 쓴다. */
public final class Terrain {
    public static final int SEA = 62, LIMIT = 2000;
    /** 귀문곡은 별도 차원이지만 같은 함수의 먼 좌표를 쓴다. */
    static boolean far(double x) { return x > 5000; }
    static double[] in(Region g, double x, double z) { return new double[]{x + g.dx(), z + g.dz()}; }
    static final Region CH = Region.CHEONGHA, JU = Region.JUKRIM, HO = Region.HONGYEOP, UN = Region.UNMONG, MU = Region.MUYEONG, BU = Region.BUKSEOL, HE = Region.HEUKRYONG, GW = Region.GWIMUN, TA = Region.TAPGOL, NA = Region.NAKAN;
    static final double[][] RIVER = {{130, -2060}, {100, -1700}, in(HO, 30, -600), in(HO, 52, -480), in(HO, 24, -380), in(HO, 8, -290), {20, -900}, {60, -770}, {60, -610}, {-20, -480}, {-90, -360}, {-70, -250}, {-34, -170}, {-56, -70}, {-50, 20}, {-62, 120}, {-92, 230}, {-180, 340}, {-150, 480}, {-70, 590}, {-70, 730}, {-130, 850}, {-200, 960}, in(UN, -60, 330), in(UN, -50, 430), in(UN, -10, 560), {-40, 1480}, {20, 1700}, {60, 2060}};
    static final double[][][] ROADS = {
        /* 0 북로   */ {{8, -8}, {12, -70}, {30, -180}, {90, -300}, {150, -420}, {170, -560}, {170, -640}, {175, -800}, {135, -930}, in(HO, 70, -290), in(HO, 84, -390), in(HO, 86, -470), in(HO, 96, -540)},
        /* 1 동로   */ {{8, -8}, {70, 4}, {180, 10}, {330, 50}, {500, 20}, {680, 74}, {850, 56}, in(JU, 300, 34), in(JU, 420, 40), in(JU, 520, 66)},
        /* 2 서로   */ {{8, -8}, {-20, 0}, {-86, 0}, {-180, -24}, {-330, -10}, {-500, -76}, {-680, -36}, {-860, -100}, in(MU, -280, -20), in(MU, -330, -90), in(MU, -372, -120), in(MU, -396, -70), in(MU, -430, -20), in(MU, -430, -44)},
        /* 3 남로   */ {{8, -8}, {10, 70}, {26, 190}, {44, 330}, {16, 480}, {36, 660}, {40, 780}, {-20, 900}, in(UN, 12, 300), in(UN, -14, 400), in(UN, -20, 440)},
        /* 4 북설길 */ {{180, 10}, {290, -110}, {420, -140}, {560, -330}, {640, -480}, {760, -660}, {900, -820}, {1040, -960}, in(BU, 350, -270), in(BU, 410, -380), in(BU, 450, -440)},
        /* 5 흑룡길 */ {{-180, -24}, {-260, -190}, {-360, -360}, {-470, -520}, {-640, -680}, {-800, -840}, {-960, -980}, in(HE, -320, -310), in(HE, -400, -410), in(HE, -440, -450)},
        /* 6 낙안길 */ {{10, 70}, {120, 150}, {270, 270}, {440, 380}, {600, 520}, {760, 700}, {900, 900}, {980, 1110}, {1060, 1178}, {1200, 1180}, {1330, 1182}},
        /* 7 탑골길 */ {{-86, 0}, {-170, 130}, {-300, 290}, {-440, 430}, {-600, 560}, {-780, 740}, {-940, 930}, in(TA, -290, 290), in(TA, -390, 390), in(TA, -440, 430)},
        /* 8 죽림-북설 */ {in(JU, 420, 40), {1250, -260}, {1200, -520}, {1290, -740}, {1230, -1000}, {1200, -1200}, in(BU, 450, -440)},
        /* 9 죽림-낙안 */ {in(JU, 420, 40), {1130, 280}, {1220, 460}, {1170, 640}, {1230, 840}, {1202, 1020}, {1200, 1180}},
        /* 10 귀문길 */ {{1330, 1182}, {1450, 1270}, {1560, 1400}, {1590, 1500}},
        /* 11 낙안-운몽 */ {{1200, 1180}, {1200, 1340}, {1040, 1440}, {820, 1400}, {600, 1460}, {380, 1370}, {180, 1300}, {20, 1230}, in(UN, -20, 440)},
        /* 12 남쪽 나루 */ {{36, 660}, {-10, 660}, {-140, 660}, {-300, 700}, {-460, 800}, {-700, 900}, {-940, 930}},
        /* 13 북쪽 나루 */ {{170, -640}, {110, -640}, {10, -640}, {-120, -620}, {-260, -590}, {-400, -560}, {-470, -520}},
        /* 14 탑골-무영 */ {in(TA, -440, 430), {-1330, 980}, {-1280, 760}, {-1340, 540}, {-1260, 320}, {-1370, 190}, in(MU, -430, -20)},
        /* 15 무영-흑룡 */ {in(MU, -330, -90), {-1140, -200}, {-1180, -500}, {-1120, -700}, {-1230, -900}, in(HE, -320, -310)},
        /* 16 홍엽-북설 */ {in(HO, 86, -470), {300, -1240}, {460, -1180}, {640, -1260}, {820, -1200}, {960, -1290}, in(BU, 410, -380)},
        /* 17~21 문파 가는 길 */ {{-400, -560}, {-436, -650}, {-420, -716}}, {{760, -660}, {826, -640}, {884, -600}}, {{-440, 430}, {-530, 400}, {-586, 416}}, {{690, 620}, {630, 680}, {570, 690}}, {{600, 1460}, {640, 1370}, {620, 1310}},
        /* 22~25 낙안성 골목 */ {{1088, 1118}, {1150, 1108}, {1240, 1122}, {1312, 1106}}, {{1088, 1246}, {1160, 1236}, {1250, 1250}, {1312, 1240}}, {{1126, 1086}, {1140, 1160}, {1122, 1230}, {1134, 1276}}, {{1276, 1086}, {1264, 1150}, {1282, 1220}, {1270, 1276}}};
    public record Pad(double x, double z, double r, double blend, double y) {}
    static Pad pad(Region g, double x, double z, double r, double blend, double y) { return new Pad(x + g.dx(), z + g.dz(), r, blend, y); }
    /** 문파 본산 자리: 청송검문, 흑철도방, 백련암, 비연각, 현음곡. */
    public static final int[][] SECTS = {{-420, -762}, {926, -572}, {-632, 420}, {524, 700}, {620, 1262}};
    static final List<Pad> PADS = List.of(pad(MU, -430, -78, 44, 26, 118), pad(TA, -450, 440, 40, 30, 84), pad(BU, 450, -462, 30, 24, 128), pad(HO, 96, -548, 24, 18, 96), pad(JU, 430, 62, 22, 20, 82), pad(GW, 470, 470, 26, 16, 66), pad(HE, -470, -486, 13, 9, 65), pad(GW, 388, 388, 18, 16, 74), pad(UN, -20, 452, 22, 12, 64), new Pad(470, -200, 27, 24, 82), pad(JU, 540, 74, 24, 16, 84), pad(HO, 98, -424, 17, 9, 75), pad(BU, 452, -520, 24, 18, 134), pad(HE, -440, -440, 12, 10, 67), pad(TA, -466, 508, 16, 12, 84),
        new Pad(1200, 1180, 164, 50, 73), new Pad(1590, 1500, 26, 24, 78), new Pad(-420, -762, 42, 34, 104), new Pad(926, -572, 40, 30, 88), new Pad(-632, 420, 40, 28, 78), new Pad(524, 700, 38, 26, 92), new Pad(620, 1262, 38, 30, 74));

    record P(double x, double z, double y) {}
    static final Map<Long, List<P[]>> GRID = new HashMap<>();
    /** 부드럽게 이은 길의 점들(약 6칸 간격). */
    public static final List<List<double[]>> PATHS = new ArrayList<>();
    /** 긴 구간은 곧게 뻗지 않도록 중간 점을 옆으로 조금씩 민다. */
    static double[][] wander(double[][] p) {
        List<double[]> o = new ArrayList<>();
        for (int i = 0; i + 1 < p.length; i++) { o.add(p[i]); double dx = p[i + 1][0] - p[i][0], dz = p[i + 1][1] - p[i][1], l = Math.hypot(dx, dz); if (l < 140 || Math.abs(dz) < 1) continue; double k = 16 * val(p[i][0] / 50, p[i][1] / 50, 40); double mx = p[i][0] + dx / 2, mz = p[i][1] + dz / 2; if (riverDist(mx, mz) > 60) o.add(new double[]{mx - dz / l * k, mz + dx / l * k}); }
        o.add(p[p.length - 1]); return o.toArray(new double[0][]);
    }
    static {
        for (double[][] raw : ROADS) {
            double[][] road = wander(raw);
            List<double[]> pts = new ArrayList<>();
            for (int i = 0; i + 1 < road.length; i++) {   // Catmull-Rom으로 부드럽게
                double[] a = road[Math.max(0, i - 1)], b = road[i], c = road[i + 1], d = road[Math.min(road.length - 1, i + 2)]; int n = (int) (Math.hypot(c[0] - b[0], c[1] - b[1]) / 6) + 1;
                for (int k = 0; k < n; k++) { double t = k / (double) n; pts.add(new double[]{cr(a[0], b[0], c[0], d[0], t), cr(a[1], b[1], c[1], d[1], t)}); }
            }
            pts.add(road[road.length - 1]); PATHS.add(pts); double[] y = new double[pts.size()];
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
        if (x > 620 || x < -700) return Math.min(Math.abs(x - 170), Math.abs(x + 230));
        double wx = x + 7 * val(x / 40, z / 40, 71) + 26 * val(z / 95, 3, 73) * smooth(140, 240, Math.abs(z)), wz = z + 7 * val(x / 40, z / 40, 72), best = 1e9;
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
        double p = .8 * x + .6 * z, q = .8 * z - .6 * x, fine = fbm(x / 26, z / 26, 3, 9), range = .55 * ridge(p / 330, q / 330, 4, 2) + .45 * (.5 + .5 * fbm(p / 300, q / 300, 3, 3)), low = fbm(q / 210, p / 210, 3, 4);
        double sum = .05, h = .05 * (76 + 12 * fbm(p / 120, q / 120, 3, 1) + 66 * smooth(.5, .82, range) - 22 * smooth(.32, .52, -low) * (1 - smooth(.45, .6, range)) + 1.8 * fine);
        boolean far = far(x);
        for (Region g : Region.V) {
            if (g.r == 0 || Math.abs(x - g.x) > g.r * 1.6 || Math.abs(z - g.z) > g.r * 1.6) continue; double d = g.dist(x, z); if (d > g.r * 1.15) continue;
            double w = 1 - smooth(g.r * .62, g.r * 1.15, d), v = switch (g) {
                case CHEONGHA -> 68.4 + 1.6 * fbm(x / 60, z / 60, 2, 11) + .5 * fine;
                case JUKRIM -> 80 + 22 * fbm(p / 110, q / 110, 3, 12) + 2 * fine;
                case HONGYEOP -> { double rd = riverDist(x, z) + 7 * fbm(x / 22, z / 22, 3, 13); yield 65 + terrace(Math.max(0, Math.min(62, (rd - 26) * .82)), 17, .16) + 3 * fine + 5 * fbm(x / 50, z / 50, 2, 14) * smooth(30, 70, rd); }
                case UNMONG -> { double k = 62.3 + 2.2 * fbm(x / 34, z / 34, 3, 15), t = 0; int cx = (int) Math.floor(x / 44), cz = (int) Math.floor(z / 44);
                    for (int i = -1; i <= 1; i++) for (int j = -1; j <= 1; j++) { int a = cx + i, b = cz + j; if (rnd(a, b, 21) < .34) continue; double px = (a + .25 + .5 * rnd(a, b, 22)) * 44, pz = (b + .25 + .5 * rnd(a, b, 23)) * 44; if (road(px, pz)[0] < 24 || Math.hypot(px + 110, pz - 1202) < 52) continue;
                        double rr = 7 + 8 * rnd(a, b, 24), dd = Math.hypot(x - px, (z - pz) * (.8 + .4 * rnd(a, b, 25))) + 3.2 * fbm(x / 7, z / 7, 2, 26), top = 24 + 34 * rnd(a, b, 27); t = Math.max(t, top * (1 - smooth(rr * .62, rr * 1.18, dd)) + (dd < rr ? 3 * fine : 0)); }
                    yield k + t; }
                case MUYEONG -> 76 + 46 * (1 - smooth(30, 200, d)) + 40 * smooth(.42, .8, ridge(p / 160, q / 160, 3, 16)) * smooth(60, 190, d) + 2 * fine;
                case BUKSEOL -> 92 + 72 * ridge(p / 150, q / 150, 4, 17) * smooth(26, 110, d) + 18 * (1 - smooth(20, 140, d)) + 3 * fine;
                case HEUKRYONG -> { double e = Math.hypot(x - g.x, z - g.z) + 9 * fbm(x / 30, z / 30, 2, 18), rim = 50 * smooth(66, 98, e) * (1 - .62 * smooth(120, 200, e)), gate = 1 - smooth(14, 40, Math.abs((x - g.x) - (z - g.z)) / 1.414 + ((x - g.x) + (z - g.z) < 0 ? 999 : 0)); yield (e < 66 ? lerp(54, 66, smooth(52, 64, e)) : 66) + rim * (1 - gate) + 3 * fine + (14 * ridge(x / 40, z / 40, 2, 19) + 34 * smooth(.45, .8, ridge(x / 110, z / 110, 3, 21)) * smooth(130, 230, e)) * smooth(80, 110, e) * (1 - gate); }
                case GWIMUN -> { double e = Math.hypot(x - g.x, z - g.z), sp = ridge(x / 38, z / 38, 3, 20); yield 65 + 2 * fine + 30 * smooth(.56, .74, sp) * smooth(28, 48, e) * (1 - smooth(214, 234, e)) + 44 * smooth(226, 250, e + 6 * fine); }
                case NAKAN -> 74 + 14 * fbm(p / 110, q / 110, 3, 29) + 1.2 * fine;
                case TAPGOL -> 82 + 16 * fbm(p / 110, q / 110, 3, 28) + 1.5 * fine;
                default -> 72;
            };
            h += w * v; sum += w;
        }
        h /= sum;
        if (far) return h;
        double edge = Math.pow(Math.pow(Math.abs(x) / 100, 3.4) + Math.pow(Math.abs(z) / 100, 3.4), 1 / 3.4) * 100 + 190 * fbm(p / 340, q / 340, 2, 30) + 70 * fbm(p / 110, q / 110, 3, 34); h += smooth(1760, 1980, edge) * (62 + 58 * ridge(p / 150, q / 150, 4, 31));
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
        if (c == null) { if (CACHE.size() > 24000) CACHE.clear(); c = new float[256]; int x0 = x >> 4 << 4, z0 = z >> 4 << 4; for (int i = 0; i < 256; i++) c[i] = (float) height(x0 + (i & 15) + .5, z0 + (i >> 4) + .5); CACHE.put(k, c); }
        return c[(z & 15) << 4 | x & 15];
    }
    public static int top(int x, int z) { return (int) Math.floor(cell(x, z)); }
}
