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
    static final double[][][] RIVERS = {
        /* 설산에서 늪까지 */ {{640, -1420}, {520, -1330}, {380, -1290}, {200, -1270}, {80, -1170}, {10, -950}, {150, -760}, {440, -480}, {590, -230}, {590, -90}, {720, 200}, {790, 460}, {800, 760}, {838, 850}, {838, 910}, in(UN, -60, 330), in(UN, -50, 430), in(UN, -10, 560), {866, 1420}, {866, 1640}, {850, 1960}},
        /* 연못에서 청하진 */ {{-240, 470}, {-60, 700}, {160, 860}, {330, 1080}, in(CH, -34, -170), in(CH, -56, -70), in(CH, -50, 20), in(CH, -62, 120), {330, 1760}, {330, 1960}},
        /* 연못에서 서쪽 바다 */ {{-420, 500}, {-480, 780}, {-600, 960}, {-600, 1060}, {-650, 1400}, {-640, 1900}},
        /* 홍엽협 */ {{-970, -1380}, in(HO, 30, -600), in(HO, 52, -480), in(HO, 24, -380), in(HO, 8, -290), {-1150, -780}, {-1320, -640}, {-1700, -520}}};
    static final double[][] RBOX = new double[RIVERS.length][];
    static { for (int k = 0; k < RIVERS.length; k++) { double[] b = {1e9, 1e9, -1e9, -1e9}; for (double[] p : RIVERS[k]) { b[0] = Math.min(b[0], p[0]); b[1] = Math.min(b[1], p[1]); b[2] = Math.max(b[2], p[0]); b[3] = Math.max(b[3], p[1]); } RBOX[k] = b; } }
    /** 시안 지도에서 딴 해안선(그림 좌표). 가로 3.6배, 세로 5.6배 하면 월드 좌표다. */
    static final int[] COAST = {150,170, 105,240, 85,290, 95,350, 130,385, 175,380, 205,398, 160,408, 110,430, 85,480, 78,520, 95,570, 125,620, 150,665, 205,690, 225,735, 290,755, 350,755, 378,735, 395,740, 430,745, 480,735, 530,738, 575,742, 640,752, 700,750, 750,738, 780,735, 818,742, 850,735, 880,738, 885,765, 930,772, 985,758, 1025,725, 1012,685, 972,650, 968,630, 1000,615, 1045,600, 1052,560, 1080,520, 1085,470, 1060,430, 1020,405, 985,390, 995,370, 1030,330, 1055,300, 1035,260, 1012,230, 985,200, 1000,175, 1015,150, 960,125, 860,112, 740,100, 640,108, 560,102, 470,115, 390,122, 320,140, 240,150, 190,150};
    static final int CS = 16, CN = 280; static final float[][] SHORE = new float[CN + 1][CN + 1];
    static { int n = COAST.length / 2; for (int i = 0; i <= CN; i++) for (int j = 0; j <= CN; j++) { double x = (i - CN / 2) * CS, z = (j - CN / 2) * CS, d = 1e9; boolean in = false; for (int k = 0; k < n; k++) { int m = (k + 1) % n; double ax = (COAST[2 * k] - 567) * 3.6, az = (COAST[2 * k + 1] - 445) * 5.6, bx = (COAST[2 * m] - 567) * 3.6, bz = (COAST[2 * m + 1] - 445) * 5.6; d = Math.min(d, seg(x, z, ax, az, bx, bz)[0]); if (az > z != bz > z && x < (bx - ax) * (z - az) / (bz - az) + ax) in = !in; } SHORE[i][j] = (float) (in ? d : -d); } }
    /** 해안선까지 거리. 뭍이 양수, 바다가 음수. */
    public static double shore(double x, double z) {
        if (far(x)) return 999; double u = Math.max(0, Math.min(CN - .001, x / CS + CN / 2)), v = Math.max(0, Math.min(CN - .001, z / CS + CN / 2)); int i = (int) u, j = (int) v; double a = lerp(lerp(SHORE[i][j], SHORE[i + 1][j], u - i), lerp(SHORE[i][j + 1], SHORE[i + 1][j + 1], u - i), v - j);
        return Math.abs(a) > 160 ? a : a + 44 * fbm(x / 90, z / 90, 3, 51) + 9 * fbm(x / 17, z / 17, 2, 52);
    }
    /** 연꽃 못: 중심까지 비율(1이 물가). */
    static double lake(double x, double z) { return Math.hypot((x + 335) / 185, (z - 360) / 150) + .16 * fbm(x / 60, z / 60, 2, 53); }
    /** 다랑논 자리 {x, z, 반지름}. */
    public static final int[][] PADDY = {{250, -330, 130}, {-330, -420, 125}, {640, 560, 95}, {130, 1290, 120}, {-120, 1330, 110}, {1130, 1240, 100}, {-560, 640, 90}, {860, -420, 95}};
    static double paddy(double x, double z) { double m = 0; for (int[] p : PADDY) if (Math.abs(x - p[0]) < p[2] * 1.3 && Math.abs(z - p[1]) < p[2] * 1.3) m = Math.max(m, 1 - (Math.hypot(x - p[0], z - p[1]) / p[2] + .3 * fbm(x / 45, z / 45, 2, 54))); return m; }
    static final double[][][] ROADS = {
        /* 0 항구-낙안성 */ {in(CH, 8, -8), in(CH, 12, -70), in(CH, 30, -180), {470, 1100}, {450, 900}, {340, 730}, {226, 560}, {150, 380}, {40, 200}, {0, 20}, {0, -130}},
        /* 1 낙안성-북설령 */ {{0, -290}, {-40, -450}, {-70, -650}, {-100, -850}, {-120, -1000}, {-70, -1200}, {40, -1340}, {230, -1410}, in(BU, 350, -270), in(BU, 410, -380), in(BU, 450, -440)},
        /* 2 낙안성-홍엽협 */ {{0, -130}, {-170, -130}, {-330, -180}, {-500, -330}, {-640, -500}, {-760, -680}, {-850, -800}, in(HO, 70, -290), in(HO, 84, -390), in(HO, 86, -470), in(HO, 96, -540)},
        /* 3 낙안성-죽림 */ {{-330, -180}, {-560, -60}, {-720, 120}, {-850, 330}, {-960, 480}, {-1060, 556}, in(JU, 420, 40), {-1260, 566}, {-1370, 640}},
        /* 4 죽림-항구 */ {in(JU, 420, 40), {-1100, 700}, {-960, 860}, {-800, 980}, {-700, 1010}, {-600, 1010}, {-500, 1010}, {-330, 1040}, {-160, 1130}, {40, 1230}, {200, 1390}, {280, 1500}, in(CH, -86, 0), in(CH, -20, 0), in(CH, 8, -8)},
        /* 5 항구-탑골 */ {in(CH, 8, -8), in(CH, 70, 4), in(CH, 180, 10), {700, 1540}, {790, 1540}, {866, 1540}, {945, 1540}, {1080, 1500}, {1200, 1510}, {1290, 1552}, {1400, 1552}},
        /* 6 늪길 */ {{450, 900}, {600, 850}, {740, 880}, {838, 880}, {930, 884}, {960, 980}, in(UN, -14, 400), in(UN, -20, 440)},
        /* 7 늪-흑룡담 */ {{930, 884}, {1040, 780}, {1140, 660}, {1290, 700}, {1400, 650}, in(HE, -320, -310), in(HE, -400, -410), in(HE, -440, -450)},
        /* 8 흑룡담-탑골 */ {{1400, 650}, {1360, 850}, {1260, 1050}, {1320, 1250}, {1290, 1400}, {1200, 1510}},
        /* 9 낙안성-무영사 */ {{0, -130}, {170, -130}, {330, -150}, {500, -160}, {590, -160}, {680, -160}, {820, -260}, {940, -420}, {1000, -600}, {1080, -760}, {1190, -830}, in(MU, -430, -20), in(MU, -430, -44)},
        /* 10 동쪽 산길 */ {{680, -160}, {820, -140}, {960, -50}, {1000, 90}, {1080, 260}, {1100, 460}, {1140, 660}},
        /* 11 무영사-북설령 */ {{1080, -760}, {1000, -950}, {960, -1130}, {860, -1340}, {760, -1500}, {620, -1562}, in(BU, 450, -440)},
        /* 12 홍엽협-북설령 */ {in(HO, 84, -390), {-800, -1090}, {-640, -1180}, {-480, -1290}, {-300, -1350}, {-120, -1340}, {40, -1340}},
        /* 13 홍엽협-죽림 */ {{-850, -800}, {-900, -560}, {-980, -330}, {-1040, -100}, {-1100, 120}, {-1080, 350}, {-1060, 556}},
        /* 14 못가 */ {{40, 200}, {-50, 320}, {-100, 430}}, /* 15 귀문혈 */ {{226, 560}, {290, 545}, {352, 530}}, /* 16 부두 */ {in(CH, 8, -8), in(CH, 10, 70), in(CH, 16, 130), in(CH, 10, 172)},
        /* 17~21 문파 가는 길 */ {{-300, -1350}, {-336, -1270}, {-350, -1196}}, {{960, -50}, {1010, -84}, {1055, -96}}, {{-720, 120}, {-690, 190}, {-664, 226}}, {{-640, -1180}, {-650, -1240}, {-640, -1290}}, {{-800, 980}, {-790, 1060}, {-752, 1106}},
        /* 22~25 낙안성 골목 */ {{0, -290}, {0, -256}, {42, -248}, {76, -224}}, {{-112, -64}, {-40, -74}, {50, -60}, {112, -70}}, {{0, -256}, {-40, -252}, {-74, -224}, {-64, -150}, {-78, -80}, {-66, -34}}, {{76, -224}, {64, -160}, {82, -90}, {70, -34}}};
    /** 다리 자리 {x, z, 반길이}. 모두 동서로 놓인다. */
    public static final int[][] BRIDGES = {{355, 1512, 24}, {-600, 1010, 24}, {866, 1540, 26}, {838, 880, 24}, {590, -160, 24}};
    public record Pad(double x, double z, double r, double blend, double y) {}
    static Pad pad(Region g, double x, double z, double r, double blend, double y) { return new Pad(x + g.dx(), z + g.dz(), r, blend, y); }
    /** 문파 본산 자리: 청송검문, 흑철도방, 백련암, 비연각, 현음곡. */
    public static final int[][] SECTS = {{-350, -1150}, {1062, -142}, {-640, 268}, {-640, -1334}, {-745, 1152}};
    static final List<Pad> PADS = List.of(pad(MU, -430, -78, 44, 26, 118), pad(TA, -450, 440, 40, 30, 84), pad(TA, -440, 480, 46, 24, 84), pad(BU, 450, -462, 30, 24, 128), pad(HO, 96, -548, 24, 18, 84), pad(JU, 430, 62, 22, 20, 82), pad(GW, 470, 470, 26, 16, 66), pad(HE, -470, -486, 13, 9, 65), pad(GW, 388, 388, 18, 16, 74), pad(UN, -20, 452, 22, 12, 64), new Pad(-160, 1000, 27, 24, 82), pad(JU, 540, 74, 24, 16, 84), pad(HO, 98, -424, 17, 9, 75), pad(BU, 452, -520, 24, 18, 134), pad(HE, -440, -440, 12, 10, 67),
        new Pad(0, -130, 168, 46, 73), new Pad(-350, -1150, 42, 34, 112), new Pad(1062, -142, 38, 28, 90), new Pad(-640, 268, 40, 28, 74), new Pad(-640, -1334, 38, 26, 124), new Pad(-745, 1152, 38, 30, 78));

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
    static void lay(List<double[]> pts, double[] y) {
        for (int i = 0; i + 1 < pts.size(); i++) {
            P[] s = {new P(pts.get(i)[0], pts.get(i)[1], y[i]), new P(pts.get(i + 1)[0], pts.get(i + 1)[1], y[i + 1])}; Set<Long> seen = new HashSet<>();
            for (P p : s) for (int dx = -1; dx <= 1; dx++) for (int dz = -1; dz <= 1; dz++) { long k = key((int) Math.floor(p.x / 24) + dx, (int) Math.floor(p.z / 24) + dz); if (seen.add(k)) GRID.computeIfAbsent(k, q -> new ArrayList<>()).add(s); }
        }
    }
    static {
        for (double[][] raw : ROADS) {
            double[][] road = wander(raw); List<double[]> pts = new ArrayList<>();
            for (int i = 0; i + 1 < road.length; i++) {   // Catmull-Rom으로 부드럽게
                double[] a = road[Math.max(0, i - 1)], b = road[i], c = road[i + 1], d = road[Math.min(road.length - 1, i + 2)]; int n = (int) (Math.hypot(c[0] - b[0], c[1] - b[1]) / 6) + 1;
                for (int k = 0; k < n; k++) { double t = k / (double) n; pts.add(new double[]{cr(a[0], b[0], c[0], d[0], t), cr(a[1], b[1], c[1], d[1], t)}); }
            }
            pts.add(road[road.length - 1]); PATHS.add(pts);
        }
        for (List<double[]> p : PATHS) lay(p, new double[p.size()]);   // 지형이 길을 피할 수 있게 자리부터 깐다
        List<double[]> ys = new ArrayList<>();
        for (List<double[]> pts : PATHS) {
            int n = pts.size(); double[] y = new double[n]; for (int i = 0; i < n; i++) y[i] = Math.max(SEA + 2.2, padded(pts.get(i)[0], pts.get(i)[1], base(pts.get(i)[0], pts.get(i)[1])));
            double[] lo = y.clone(), hi = y.clone(); double g = 1.9;   // 여섯 칸에 두 칸 넘게 오르지 않는다
            for (int i = 1; i < n; i++) { lo[i] = Math.min(lo[i], lo[i - 1] + g); hi[i] = Math.max(hi[i], hi[i - 1] - g); }
            for (int i = n - 2; i >= 0; i--) { lo[i] = Math.min(lo[i], lo[i + 1] + g); hi[i] = Math.max(hi[i], hi[i + 1] - g); }
            for (int i = 0; i < n; i++) y[i] = (lo[i] + hi[i]) / 2;
            for (int it = 0; it < 10; it++) { double[] q = y.clone(); for (int i = 1; i + 1 < n; i++) y[i] = Math.max(SEA + 2.2, (q[i - 1] + 2 * q[i] + q[i + 1]) / 4); }
            ys.add(y);
        }
        GRID.clear(); for (int k = 0; k < PATHS.size(); k++) lay(PATHS.get(k), ys.get(k));
    }
    static double cr(double a, double b, double c, double d, double t) { return .5 * (2 * b + (c - a) * t + (2 * a - 5 * b + 4 * c - d) * t * t + (3 * b - a - 3 * c + d) * t * t * t); }
    static long key(int x, int z) { return ((long) x << 32) ^ (z & 0xffffffffL); }

    public static double riverDist(double x, double z) {
        if (far(x)) return 999; double calm = smooth(60, 170, Math.min(Math.hypot(x - 355, z - 1512), Math.hypot(x + 1000, z + 1065) - 320)); for (int[] b : BRIDGES) calm *= smooth(40, 120, Math.hypot(x - b[0], z - b[1]));
        double wx = x + 7 * val(x / 40, z / 40, 71) + calm * 30 * val(z / 85, 3, 73), wz = z + 7 * val(x / 40, z / 40, 72), best = 140;
        for (int k = 0; k < RIVERS.length; k++) { double[] b = RBOX[k]; if (x < b[0] - 150 || x > b[2] + 150 || z < b[1] - 150 || z > b[3] + 150) continue; double[][] r = RIVERS[k]; for (int i = 0; i + 1 < r.length; i++) best = Math.min(best, seg(wx, wz, r[i][0], r[i][1], r[i + 1][0], r[i + 1][1])[0]); }
        return best;
    }
    static double[] seg(double x, double z, double ax, double az, double bx, double bz) { double vx = bx - ax, vz = bz - az, t = Math.max(0, Math.min(1, ((x - ax) * vx + (z - az) * vz) / (vx * vx + vz * vz))); return new double[]{Math.hypot(x - ax - vx * t, z - az - vz * t), t}; }
    /** {길 중심까지 거리, 길 높이}. 멀면 거리 99. */
    public static double[] road(double x, double z) {
        double bd = 99, by = 0; List<P[]> l = GRID.get(key((int) Math.floor(x / 24), (int) Math.floor(z / 24)));
        if (l != null) for (P[] s : l) { double[] r = seg(x, z, s[0].x, s[0].z, s[1].x, s[1].z); if (r[0] < bd) { bd = r[0]; by = lerp(s[0].y, s[1].y, r[1]); } }
        return new double[]{bd, by};
    }
    static double cone(double x, double z, double cx, double cz, double h, double r) { double d = Math.hypot(x - cx, z - cz) + 7 * fbm(x / 18, z / 18, 2, 57); return d > r ? 0 : d < 9 ? h - 12 : h * Math.pow(1 - (d - 9) / (r - 9), 1.35); }
    static double lerp0(double a, double b, double t) { return a + (b - a) * t; }
    static double terrace(double h, double step, double sharp) { double k = h / step, f = Math.floor(k), t = k - f; return (f + smooth(.5 - sharp, .5 + sharp, t)) * step; }

    /** 홍엽협 돌기둥: {x, z, 반지름, 높이}. */
    public static double[] pillar(int a, int b) { return new double[]{(a + .3 + .4 * rnd(a, b, 122)) * 78, (b + .3 + .4 * rnd(a, b, 123)) * 78, 15 + 9 * rnd(a, b, 124), 34 + 36 * rnd(a, b, 125)}; }
    /** 지역별 원지형(물길 반영, 길 반영 전). */
    static double base(double x, double z) {
        double p = .8 * x + .6 * z, q = .8 * z - .6 * x, fine = fbm(x / 26, z / 26, 3, 9), range = .55 * ridge(p / 330, q / 330, 4, 2) + .45 * (.5 + .5 * fbm(p / 300, q / 300, 3, 3));
        double sum = .05, h = .05 * (76 + 12 * fbm(p / 120, q / 120, 3, 1) + 58 * smooth(.52, .84, range) + 1.8 * fine);
        boolean far = far(x);
        for (Region g : Region.V) {
            if (g.r == 0 || Math.abs(x - g.x) > g.r * 1.6 || Math.abs(z - g.z) > g.r * 1.6) continue; double d = g.dist(x, z); if (d > g.r * 1.15) continue;
            double w = 1 - smooth(g.r * .62, g.r * 1.15, d), v = switch (g) {
                case CHEONGHA -> 68.4 + 1.6 * fbm(x / 60, z / 60, 2, 11) + .5 * fine;
                case JUKRIM -> 80 + 22 * fbm(p / 110, q / 110, 3, 12) + 2 * fine;
                case HONGYEOP -> { double rd = riverDist(x, z) + 7 * fbm(x / 22, z / 22, 3, 13), near = smooth(30, 70, rd), t = 0; int cx = (int) Math.floor(x / 78), cz = (int) Math.floor(z / 78);
                    for (int i = -1; i <= 1; i++) for (int j = -1; j <= 1; j++) { int a = cx + i, b2 = cz + j; if (rnd(a, b2, 121) < .3) continue; double[] c = pillar(a, b2); if (road(c[0], c[1])[0] < c[2] + 12 || riverDist(c[0], c[1]) < c[2] + 14) continue; double dd = Math.hypot(x - c[0], z - c[1]) + 6 * fbm(x / 11, z / 11, 2, 126); t = Math.max(t, c[3] * (1 - smooth(c[2] * .8, c[2] * 1.12, dd)) + .22 * c[3] * (1 - smooth(c[2], c[2] * 1.7, dd))); }
                    yield 65 + terrace(Math.max(0, Math.min(38, (rd - 26) * .6)), 13, .16) + 3 * fine + 5 * fbm(x / 50, z / 50, 2, 14) * near + t; }
                case UNMONG -> { double k = 62.5 + 2.2 * fbm(x / 34, z / 34, 3, 15), t = 0; int cx = (int) Math.floor(x / 44), cz = (int) Math.floor(z / 44);
                    for (int i = -1; i <= 1; i++) for (int j = -1; j <= 1; j++) { int a = cx + i, b = cz + j; if (rnd(a, b, 21) < .66) continue; double px = (a + .25 + .5 * rnd(a, b, 22)) * 44, pz = (b + .25 + .5 * rnd(a, b, 23)) * 44; if (road(px, pz)[0] < 24 || Math.hypot(px - 933, pz - 1114) < 52 || Math.hypot(px - 835, pz - 1132) < 40) continue;
                        double rr = 7 + 8 * rnd(a, b, 24), dd = Math.hypot(x - px, (z - pz) * (.8 + .4 * rnd(a, b, 25))) + 3.2 * fbm(x / 7, z / 7, 2, 26), top = 24 + 34 * rnd(a, b, 27); t = Math.max(t, top * (1 - smooth(rr * .62, rr * 1.18, dd)) + (dd < rr ? 3 * fine : 0)); }
                    yield k + t; }
                case MUYEONG -> 76 + 46 * (1 - smooth(30, 200, d)) + 40 * smooth(.42, .8, ridge(p / 160, q / 160, 3, 16)) * smooth(60, 190, d) + 2 * fine;
                case BUKSEOL -> 92 + 72 * ridge(p / 150, q / 150, 4, 17) * smooth(26, 110, d) + 18 * (1 - smooth(20, 140, d)) + 3 * fine;
                case HEUKRYONG -> { double e = Math.hypot(x - g.x, z - g.z) + 9 * fbm(x / 30, z / 30, 2, 18), rim = 50 * smooth(66, 98, e) * (1 - .62 * smooth(120, 200, e)), gate = 1 - smooth(14, 40, Math.abs((x - g.x) - (z - g.z)) / 1.414 + ((x - g.x) + (z - g.z) < 0 ? 999 : 0)); yield (e < 66 ? lerp(54, 66, smooth(52, 64, e)) : 66) + rim * (1 - gate) + 3 * fine + (14 * ridge(x / 40, z / 40, 2, 19) + 34 * smooth(.45, .8, ridge(x / 110, z / 110, 3, 21)) * smooth(130, 230, e)) * smooth(80, 110, e) * (1 - gate) + cone(x, z, 1440, 235, 74, 96) + cone(x, z, 1170, 300, 40, 60); }
                case GWIMUN -> { double e = Math.hypot(x - g.x, z - g.z), sp = ridge(x / 38, z / 38, 3, 20); yield 65 + 2 * fine + 30 * smooth(.56, .74, sp) * smooth(28, 48, e) * (1 - smooth(214, 234, e)) + 44 * smooth(226, 250, e + 6 * fine); }
                case NAKAN -> 74 + 14 * fbm(p / 110, q / 110, 3, 29) + 1.2 * fine;
                case GWIHYEOL -> { double e = Math.hypot(x - g.x, z - g.z), up = 82 + 7 * (1 - smooth(70, 120, e)) + 2 * fine + 4 * ridge(x / 26, z / 26, 2, 58) * smooth(66, 84, e); if (e > 64) yield up; if (e < 17) yield 21; double an = Math.atan2(z - g.z, x - g.x) / (2 * Math.PI) + .5, k = Math.floor((62 - e) / 11 + an), tt = Math.max(0, k - an); yield Math.max(21, 88.5 - 16.5 * tt); }
                case TAPGOL -> 82 + 16 * fbm(p / 110, q / 110, 3, 28) + 1.5 * fine;
                default -> 72;
            };
            h += w * v; sum += w;
        }
        h /= sum;
        if (far) return h; boolean hole = Math.hypot(x - 425, z - 530) < 66; if (hole) return h;
        double north = smooth(-1330, -1720, z + 60 * fbm(p / 160, q / 160, 2, 43)) * smooth(-900, -500, x) * smooth(20, 130, Math.hypot(x - 500, (z + 1600) * .8)); h += north * (18 + 88 * smooth(.35, .85, ridge(p / 230, q / 230, 4, 44)));
        double pd = paddy(x, z); if (pd > 0) h = lerp(h, Math.floor(h / 2) * 2 + .4, smooth(0, .12, pd));
        double lk = lake(x, z); if (lk < 1.5) h = lerp(lk < 1 ? 60.4 - 5 * smooth(1, .4, lk) : 64.6, h, lk < 1 ? 0 : smooth(1.03, 1.5, lk));
        double sd = shore(x, z); h = sd < 0 ? lerp(58, 42, smooth(0, -70, sd)) + 2 * fine : lerp(63.4, h, smooth(3, h > 78 ? 26 : 60, sd));
        double rd = riverDist(x, z), wd = 9 + 2.5 * val(x / 50, z / 50, 33); if (sd > -40) h = lerp(Math.min(h, rd < wd ? 57.5 + 1.2 * fine : 64.2), h, smooth(wd - 3, wd + 15, rd) * (rd < wd - 3 ? 0 : 1));
        return h;
    }
    static double padded(double x, double z, double h) { for (Pad p : PADS) { double d = Math.hypot(x - p.x, z - p.z); if (d < p.r + p.blend) h = lerp(p.y + .5, h, smooth(p.r, p.r + p.blend, d)); } return h; }
    /** 최종 지면 높이(소수). 내림값이 맨 위 흙 블록의 윗면. */
    public static double height(double x, double z) {
        double h = base(x, z), rd = riverDist(x, z);
        h = padded(x, z, h);
        if (Math.hypot(x - 425, z - 530) < 66) return h; double[] r = road(x, z); double bank = 13 + Math.min(9, Math.abs(r[1] - h) * .5); if (r[0] < bank && rd > 10) h = lerp(r[1], h, Math.max(smooth(3.4, bank, r[0]), 1 - smooth(10, 15, rd)));
        double pl = Math.hypot(x - 415, z - 1504); if (pl < 28) h = lerp(Plaza.A, h, smooth(19, 28, pl)); double sq = Math.hypot(x, z + 130); if (sq < 32) h = lerp(Plaza.B, h, smooth(20, 32, sq));   // 광장은 평평하다
        return Math.max(20, h);
    }
    /** 광장 높이는 둘레 땅의 평균에 맞춘다. */
    static final class Plaza { static final double A = ring(415, 1504, 29), B = ring(0, -130, 33); static double ring(double x, double z, double r) { double s = 0; for (int i = 0; i < 24; i++) s += height(x + r * Math.cos(i * .2618), z + r * Math.sin(i * .2618)); return Math.floor(s / 24) + .2; } }
    static final java.util.concurrent.ConcurrentHashMap<Long, float[]> CACHE = new java.util.concurrent.ConcurrentHashMap<>();
    /** 칸 중심 높이. 청크 단위로 기억해 둔다. */
    public static double cell(int x, int z) {
        long k = key(x >> 4, z >> 4); float[] c = CACHE.get(k);
        if (c == null) { if (CACHE.size() > 24000) CACHE.clear(); c = new float[256]; int x0 = x >> 4 << 4, z0 = z >> 4 << 4; for (int i = 0; i < 256; i++) c[i] = (float) height(x0 + (i & 15) + .5, z0 + (i >> 4) + .5); CACHE.put(k, c); }
        return c[(z & 15) << 4 | x & 15];
    }
    public static int top(int x, int z) { return (int) Math.floor(cell(x, z)); }
}
