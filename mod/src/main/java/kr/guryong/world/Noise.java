package kr.guryong.world;

/** 시드 고정 값 잡음. 세계는 언제나 같은 모양이다. */
public final class Noise {
    public static int hash(int x, int z, int s) { int h = x * 374761393 + z * 668265263 + s * 1274126177; h = (h ^ (h >>> 13)) * 1274126177; h ^= h >>> 16; h *= 0x5bd1e995; return h ^ (h >>> 15); }
    public static double rnd(int x, int z, int s) { return (hash(x, z, s) & 0x7fffffff) / 2147483647.0; }
    static double sm(double t) { return t * t * t * (t * (t * 6 - 15) + 10); }
    public static double val(double x, double z, int s) {
        int xi = (int) Math.floor(x), zi = (int) Math.floor(z); double fx = sm(x - xi), fz = sm(z - zi);
        double a = rnd(xi, zi, s), b = rnd(xi + 1, zi, s), c = rnd(xi, zi + 1, s), d = rnd(xi + 1, zi + 1, s);
        return (a + (b - a) * fx + (c - a) * fz + (a - b - c + d) * fx * fz) * 2 - 1;
    }
    /** 0~1 사이로 고르게 퍼지되 서너 칸씩 뭉치는 값. 바닥재를 섞을 때 낱칸 점박이가 생기지 않게 쓴다. */
    public static double patch(double x, double z, int s) { return .5 + .5 * Math.tanh(2.3 * fbm(x / 3.6, z / 3.6, 2, s)); }
    public static double fbm(double x, double z, int oct, int s) { double v = 0, a = .5, n = 0; for (int i = 0; i < oct; i++) { v += a * val(x, z, s + i * 17); n += a; a *= .5; double t = x * 1.6 + z * 1.2; z = z * 1.6 - x * 1.2; x = t; } return v / n; }
    public static double ridge(double x, double z, int oct, int s) { double v = 0, a = .5, n = 0; for (int i = 0; i < oct; i++) { double q = 1 - Math.abs(val(x, z, s + i * 17)); v += a * q * q; n += a; a *= .5; double t = x * 1.6 + z * 1.2; z = z * 1.6 - x * 1.2; x = t; } return v / n; }
    public static double smooth(double a, double b, double x) { double t = Math.max(0, Math.min(1, (x - a) / (b - a))); return t * t * (3 - 2 * t); }
    public static double lerp(double a, double b, double t) { return a + (b - a) * t; }
}
