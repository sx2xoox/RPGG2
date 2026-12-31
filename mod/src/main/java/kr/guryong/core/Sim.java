package kr.guryong.core;

import java.util.*;

/** 문파끼리 세기를 재는 모의 전투. 난수 없이 기댓값으로 잰다. */
public final class Sim {
    public record Out(double solo, double three, double ehp, double support) {}
    /** targets: 적 수. 범위에 드는 적은 넓은 무공일수록 많다. */
    public static double dps(Sect s, int lv, int targets, Collection<Gear> gear, int ticks) {
        Stats st = Stats.of(s, lv, 0, gear); double qi = 100, gise = 0, dmg = 0, burn = 0, buffAtk = 0; int burnT = 0, buffT = 0, step = 0; boolean mark = false; int[] cd = new int[7]; double melee = switch (s) { case CHEONGSONG -> 0.90; case HEUKCHEOL -> 0.75; case BAEKRYEON -> 0.74; case BIYEON -> 0.99; case HYEONEUM -> 0.76; };   // 피하고 쫓느라 손을 놓는 시간. 실제 전투(Arena)에서 잰 값이다
        for (int t = 0; t < ticks; ) {
            Skill k = null; double bv = 0;
            for (int i = 0; i < 6; i++) { Skill q = Skills.at(s, i, i == 0 ? step : 0); if (q.level > lv || i > 0 && i < 5 && (cd[i] > t || qi < q.cost) || i == 5 && gise < 100) continue; double v = value(q, targets, st) / Math.max(4, q.time); if (i == 5) v *= 3; if (q.e("atkup") > 0) v = buffT <= t ? 99 : 0; if (q.e("mark") > 0) v = 50; if (q.e("guard") > 0) v = q.e("counter") * .62 / 13; if (v > bv) { bv = v; k = q; } }
            int time = Math.max(4, (int) Math.round(k.time * (buffT > t ? 1 - .08 : 1))); if (k.e("guard") > 0) time = 13;   // 맞는 순간 되받아친다
            double a = st.atk * (buffT > t ? 1 + buffAtk : 1), crit = 1 + st.crit * (st.cdmg - 1), d = value(k, targets, st) * a * crit; if (k.e("guard") > 0) d = k.e("counter") * .62 * a * crit; if (mark && !k.hits.isEmpty()) { d *= 1 + (st.cdmg * 1.35 - crit) / crit * Math.min(1, 1.3 / k.hits.size()); mark = false; } if (k.e("mark") > 0) mark = true;
            dmg += d * melee; if (k.e("burn") > 0) { burn = k.e("burn") * a; burnT = t + 80; } if (k.e("atkup") > 0) { buffAtk = k.e("atkup"); buffT = t + (int) (k.e("buff") * 20); }
            if (k.slot > 0 && k.slot < 5) { qi -= k.cost; cd[k.slot] = t + (int) (k.cd * (1 - st.haste)); } if (k.slot == 5) gise = 0; else gise += k.slot == 0 ? 2.4 : 5; step = k.slot == 0 ? step + 1 : 0;
            for (int i = 0; i < time; i++) { if (burnT > t) dmg += burn / 20 * Math.min(targets, 3); qi = Math.min(100, qi + .36 * st.qi); t++; }
        }
        return dmg / (ticks / 20.0);
    }
    static double value(Skill k, int targets, Stats st) { double v = 0; for (Skill.Hit h : k.hits) v += h.mult() * reach(h, targets); return v; }
    static double reach(Skill.Hit h, int n) { if (n == 1) return 1; double c = switch (h.shape()) { case CIRCLE -> h.range() / 4.2; case ARC -> h.range() * h.wide() / 480; case LINE -> .55 + h.wide() * h.range() / 34; case SHOT -> .45 + h.wide() * .26; case TARGET -> h.wide() / 4.4; default -> 0; }; return Math.max(1, Math.min(n, 1 + (n - 1) * Math.min(1, c * .8))); }
    public static Out run(Sect s, int lv, Collection<Gear> g) {
        Stats st = Stats.of(s, lv, 0, g); double ehp = st.hp / Stats.reduce(st.def, lv), sup = 0;
        for (int i = 1; i < 6; i++) { Skill k = Skills.at(s, i, 0); if (k.level > lv) continue; double cd = i == 5 ? 34 : k.cd / 20.0; sup += (k.e("heal") + k.e("shield") + k.e("field") * 6 + k.e("armor") * .4) * 100 / cd + (k.e("slow") + 1.6 * k.e("root") + 1.8 * k.e("stun")) * 2.2 / cd + k.e("atkup") * 100 * k.e("buff") / cd * .35 + k.e("guard") * 12 / cd; }
        return new Out(dps(s, lv, 1, g, 2400), dps(s, lv, 3, g, 2400), ehp, sup);
    }
    /** 종합: 혼자, 셋, 버티기, 거들기를 6:2:1.4:0.6으로 묶는다. */
    public static double score(Out o, Out avg) { return .60 * o.solo / avg.solo + .20 * o.three / avg.three + .14 * o.ehp / avg.ehp + .06 * o.support / Math.max(.01, avg.support); }
    public static List<Gear> kit(Sect s, int lv) { List<Gear> l = new ArrayList<>(); for (Gear.Slot x : Gear.Slot.values()) { Gear g = new Gear(); g.slot = x; g.grade = Gear.Grade.YANG; g.sect = s; g.ilvl = lv; l.add(g); } return l; }
    public static Out avg(int lv) { double a = 0, b = 0, c = 0, d = 0; for (Sect s : Sect.values()) { Out o = run(s, lv, kit(s, lv)); a += o.solo; b += o.three; c += o.ehp; d += o.support; } return new Out(a / 5, b / 5, c / 5, d / 5); }
    public static void main(String[] a) {
        for (int lv : new int[]{1, 5, 10, 20, 40, 60}) { Out m = avg(lv); System.out.printf("%n레벨 %d%n", lv); for (Sect s : Sect.values()) { Out o = run(s, lv, kit(s, lv)); System.out.printf("%-6s 혼자 %6.1f(%+3.0f%%) 셋 %6.1f(%+3.0f%%) 버티기 %6.0f(%+3.0f%%) 거들기 %4.1f 종합 %.3f | 한 마리 %.1f초 %n", s.ko, o.solo, 100 * (o.solo / m.solo - 1), o.three, 100 * (o.three / m.three - 1), o.ehp, 100 * (o.ehp / m.ehp - 1), o.support, score(o, m), Stats.mobHp(lv) / (o.solo * Stats.reduce(Stats.mobDef(lv), lv))); } }
    }
}
