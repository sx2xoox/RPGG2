package kr.guryong.world;

/** 지역 정의. 좌표는 블록 단위 중심점. */
public enum Region {
    CHEONGHA("청하진", "물길이 모이던 나루 고을", 0, 0, 175, 1), DEULPAN("너른 들", "마른 논이 이어진다", 0, 0, 0, 1),
    JUKRIM("소소죽림", "바람이 불면 대가 운다", 420, 30, 225, 6), HONGYEOP("홍엽협", "사철 붉은 골짜기", 40, -430, 225, 12),
    UNMONG("운몽택", "안개 낀 늪과 돌기둥", -60, 430, 225, 18), MUYEONG("무영사 터", "스님들이 떠난 지 여덟 해", -430, -60, 215, 24),
    BUKSEOL("북설령", "눈이 녹지 않는 고개", 450, -450, 235, 30), HEUKRYONG("흑룡담", "물소리가 끊긴 못", -460, -470, 215, 36),
    GWIMUN("귀문곡", "들어간 만큼 나오지 않는 골짜기", 470, 470, 215, 10), TAPGOL("탑골", "구룡탑 아랫마을", -450, 440, 190, 8);
    public final String ko, sub; public final int x, z, r, level;
    Region(String ko, String sub, int x, int z, int r, int level) { this.ko = ko; this.sub = sub; this.x = x; this.z = z; this.r = r; this.level = level; }
    static final Region[] V = values();
    public static Region at(double x, double z) {
        Region best = DEULPAN; double bd = 1;
        for (Region g : V) if (g.r > 0) { double d = Math.hypot(x - g.x, z - g.z) / g.r; if (d < bd) { bd = d; best = g; } }
        return best;
    }
}
