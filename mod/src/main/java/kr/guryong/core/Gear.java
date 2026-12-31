package kr.guryong.core;

import java.util.*;

/** 장비 하나. 등급이 오를수록 붙는 줄이 늘고, 같은 등급이라도 값은 제각각이다. */
public final class Gear {
    public enum Slot { MUGI("무기"), OT("의복"), JANGGAP("장갑"), SIN("신발"), PAE("허리패"); public final String ko; Slot(String k) { ko = k; } }
    public enum Grade { BEOM("범품", 0xb8ad98, 0, 1.0), YANG("양품", 0x7fa06a, 1, 1.12), SANG("상품", 0x6f97b8, 2, 1.26), MYEONG("명품", 0xc98f3f, 3, 1.42), SIN("신품", 0xb8453a, 4, 1.60); public final String ko; public final int color, lines; public final double mul; Grade(String k, int c, int l, double m) { ko = k; color = c; lines = l; mul = m; } }
    /** 붙는 줄. unit: 레벨 1당 늘어나는 폭 없이, 품질(0.6~1)만으로 정해지는 비율 옵션이다. */
    public enum Opt {
        ATK("공격력", .10, "%"), HP("생명력", .12, "%"), DEF("방어력", .14, "%"), CRIT("치명 확률", .07, "%"), CDMG("치명 피해", .18, "%"), HASTE("무공 회복", .08, "%"), QI("내공 회복", .16, "%"), LEECH("흡혈", .025, "%"), BOSS("우두머리 피해", .12, "%"), MANY("무리 피해", .12, "%"), DODGE("경공 회복", .15, "%"), LUCK("전리품 운", .14, "%"), GATHER("채집량", .20, "%"), GUARD("받는 피해 감소", .05, "%"), GISE("기세 획득", .14, "%");
        public final String ko, unit; public final double max; Opt(String k, double m, String u) { ko = k; max = m; unit = u; }
    }
    public String uid = "", name = ""; public Slot slot; public Grade grade; public Sect sect; public int ilvl, plus; public LinkedHashMap<Opt, Double> opts = new LinkedHashMap<>(); public String maker = "", set = ""; public boolean locked;

    static final String[][] NAMES = {{"무쇠", "청강", "현철", "한옥", "용린"}, {"검", "대도", "권갑", "쌍단검", "칠현금"}, {"무명 도포", "비단 도포", "가죽 전포", "은사 장삼", "용문 전포"}, {"헝겊 토시", "가죽 토시", "철편 토시", "한옥 완갑", "용린 완갑"}, {"짚신", "가죽신", "운혜", "설피", "답운화"}, {"나무패", "옥패", "은패", "금패", "구룡패"}};
    public static String title(Slot s, Sect sect, int ilvl) { int t = Math.min(4, ilvl / 12); return switch (s) { case MUGI -> NAMES[0][t] + " " + NAMES[1][sect == null ? 0 : sect.ordinal()]; case OT -> NAMES[2][t]; case JANGGAP -> NAMES[3][t]; case SIN -> NAMES[4][t]; case PAE -> NAMES[5][t]; }; }
    /** luck 0이면 기본 확률. 우두머리·깊은 층일수록 높다. */
    public static Grade rollGrade(Random r, double luck) { double q = r.nextDouble() / (1 + luck); return q < .004 ? Grade.SIN : q < .03 ? Grade.MYEONG : q < .13 ? Grade.SANG : q < .42 ? Grade.YANG : Grade.BEOM; }
    public static Gear roll(Random r, Slot s, Sect sect, int ilvl, Grade g) {
        Gear a = new Gear(); a.uid = Long.toString(r.nextLong() & Long.MAX_VALUE, 36); a.slot = s; a.grade = g; a.sect = s == Slot.MUGI ? sect : null; a.ilvl = Math.max(1, ilvl); a.name = title(s, sect, a.ilvl);
        List<Opt> pool = new ArrayList<>(List.of(Opt.values())); Collections.shuffle(pool, r); for (int i = 0; i < g.lines; i++) a.opts.put(pool.get(i), quality(r, g)); return a;
    }
    /** 품질: 신품이라도 최고값은 드물다. */
    static double quality(Random r, Grade g) { double q = Math.max(r.nextDouble(), g.ordinal() >= 3 ? r.nextDouble() : 0); return Math.round((.5 + .5 * q) * 1000) / 1000.0; }
    public void reroll(Random r, Opt old) { double q = quality(r, grade); List<Opt> pool = new ArrayList<>(List.of(Opt.values())); pool.removeAll(opts.keySet()); Opt n = pool.get(r.nextInt(pool.size())); LinkedHashMap<Opt, Double> m = new LinkedHashMap<>(); for (var e : opts.entrySet()) if (e.getKey() == old) m.put(n, q); else m.put(e.getKey(), e.getValue()); opts = m; }
    /** 줄 하나를 갈아 낸다. 떨어지는 일은 없고, 좋아질수록 조금씩 오른다. */
    public boolean hone(Random r, Opt o) { Double q = opts.get(o); if (q == null || q >= 1) return false; opts.put(o, Math.min(1, Math.round((q + (.02 + .05 * r.nextDouble()) * (q > .9 ? .6 : 1)) * 1000) / 1000.0)); return true; }
    public static int honeCost(double q) { return q >= .9 ? 3 : q >= .75 ? 2 : 1; }
    public double val(Opt o) { return opts.getOrDefault(o, 0.0) * o.max; }
    /** 기본 능력: 무기 공격, 의복 방어·생명, 장갑 공격 조금, 신발 방어 조금, 패 생명. */
    public double power() { return (1 + ilvl) * grade.mul * (1 + .06 * plus); }
    public int score() { double o = 0; for (double v : opts.values()) o += v; return (int) Math.round(power() * 10 * (1 + .09 * o)); }
}
