package kr.guryong.world;

/** 지역 정의. (x, z)는 월드 중심점, (ox, oz)는 건축 도면이 쓰는 안쪽 좌표의 중심점. */
public enum Region {
    CHEONGHA("청하진", "강과 바다가 만나는 나루", 407, 1512, 0, 0, 260, 1), DEULPAN("너른 들", "마른 논이 이어진다", 0, 0, 0, 0, 0, 3),
    JUKRIM("소소죽림", "바람이 불면 대가 운다", -1140, 560, 420, 30, 540, 6), HONGYEOP("홍엽협", "사철 붉은 돌기둥 골짜기", -1000, -1065, 40, -430, 520, 18),
    UNMONG("운몽택", "안개 낀 늪", 893, 1092, -60, 430, 300, 12), MUYEONG("무영사 터", "스님들이 떠난 지 여덟 해", 1180, -980, -430, -60, 430, 24),
    BUKSEOL("북설령", "눈이 녹지 않는 고개", 500, -1570, 450, -450, 560, 30), HEUKRYONG("흑룡담", "못이 있던 자리에 불이 끓는다", 1307, 420, -460, -470, 440, 36),
    GWIMUN("귀문곡", "들어간 만큼 나오지 않는 골짜기", 9000, 9000, 470, 470, 330, 10), TAPGOL("탑골", "구룡탑 아랫마을", 1343, 1512, -450, 440, 320, 8),
    NAKAN("낙안성", "기러기도 쉬어 간다는 큰 성", 0, -130, 0, 0, 260, 14), GWIHYEOL("귀문혈", "바닥이 보이지 않는 구덩이", 425, 530, 0, 0, 165, 10);
    public final String ko, sub; public final int x, z, ox, oz, r, level;
    Region(String ko, String sub, int x, int z, int ox, int oz, int r, int level) { this.ko = ko; this.sub = sub; this.x = x; this.z = z; this.ox = ox; this.oz = oz; this.r = r; this.level = level; }
    static final Region[] V = values();
    /** 경계가 동그랗게 보이지 않도록 바깥쪽만 크게 휘어 잰 중심 거리. */
    public double dist(double x, double z) {
        double dx = x - this.x, dz = z - this.z, d = Math.hypot(dx, dz), far = r > 0 && this != GWIMUN ? Noise.smooth(110, 330, d) : 0; if (far == 0) return d;
        double a = (.8 * x + .6 * z), b = (.8 * z - .6 * x); dx += far * (150 * Noise.fbm(a / 250, b / 250, 2, 5) + 60 * Noise.fbm(a / 75, b / 75, 2, 7)); dz += far * (150 * Noise.fbm(a / 250, b / 250, 2, 6) + 60 * Noise.fbm(a / 75, b / 75, 2, 8)); return Math.hypot(dx, dz);
    }
    public static Region at(double x, double z) {
        Region best = DEULPAN; double bd = 1; if (z < -1300 && x < 3000 && z + 150 * Noise.fbm(x / 170, z / 170, 3, 41) < -1460 && x + 90 * Noise.fbm(x / 120, z / 120, 2, 42) > -700) return BUKSEOL;
        for (Region g : V) if (g.r > 0) { if (Math.abs(x - g.x) > g.r * 1.45 || Math.abs(z - g.z) > g.r * 1.45) continue; double d = g.dist(x, z) / g.r; if (d < bd) { bd = d; best = g; } }
        return best;
    }
    public int dx() { return x - ox; } public int dz() { return z - oz; }
}
