package kr.guryong.core;

import java.util.*;

/** 레벨과 장비로 정해지는 능력치. */
public final class Stats {
    public static final int CAP = 60;
    public double hp, atk, def, crit = .08, cdmg = 1.5, haste, qi = 1, leech, boss, many, dodge, luck, gather, guard, gise; public java.util.Set<String> four = new TreeSet<>(); public boolean four(String b) { return four.contains(b); }
    public static double curve(int lv) { return 1 + .135 * (lv - 1) + .0021 * (lv - 1) * (lv - 1); }
    public static Stats of(Sect s, int lv, int realm, Collection<Gear> gear) {
        Stats t = new Stats(); double c = curve(lv), w = 0, ot = 0, g = 0, sh = 0, p = 0; Map<Gear.Opt, Double> o = new EnumMap<>(Gear.Opt.class);
        for (Gear x : gear) { if (x == null) continue; double v = Math.min(x.power(), (lv + 4) * 2.2); switch (x.slot) { case MUGI -> w += v; case OT -> ot += v; case JANGGAP -> g += v; case SIN -> sh += v; case PAE -> p += v; } for (Gear.Opt k : x.opts.keySet()) o.merge(k, x.val(k), Double::sum); }
        double sh0 = s == null ? 1 : s.hp, sd = s == null ? 1 : s.def, r = 1 + .004 * Math.min(200, realm);
        t.atk = (s == null ? 1 : s.atk) * (10 * c + 1.35 * w + .45 * g) * (1 + o(o, Gear.Opt.ATK)) * r; t.hp = (120 * c + 9 * ot + 7 * p) * sh0 * (1 + o(o, Gear.Opt.HP)) * r; t.def = (8 * c + 1.0 * ot + .8 * sh) * sd * (1 + o(o, Gear.Opt.DEF)) * r;
        t.crit += o(o, Gear.Opt.CRIT) + (s == Sect.BIYEON ? .10 : 0); t.cdmg += o(o, Gear.Opt.CDMG); t.haste = Math.min(.35, o(o, Gear.Opt.HASTE)); t.qi += o(o, Gear.Opt.QI); t.leech = Math.min(.08, o(o, Gear.Opt.LEECH)); t.boss = o(o, Gear.Opt.BOSS); t.many = o(o, Gear.Opt.MANY); t.dodge = Math.min(.45, o(o, Gear.Opt.DODGE)); t.luck = o(o, Gear.Opt.LUCK); t.gather = o(o, Gear.Opt.GATHER); t.guard = Math.min(.2, o(o, Gear.Opt.GUARD)); t.gise = o(o, Gear.Opt.GISE);
        Relic.worn(gear).forEach((b, n) -> { if (n >= 4) t.four.add(b); if (n >= 2) switch (b) { case "gwakchil" -> t.hp *= 1.08; case "jukmang" -> t.leech += .015; case "dukkeobi" -> t.def *= 1.12; case "sangun" -> t.crit += .05; case "muyeong" -> t.guard += .04; case "baek" -> t.haste += .06; case "munjigi" -> t.boss += .08; case "heosudaejang" -> t.qi += .15; case "haetae" -> { t.guard += .03; t.hp *= 1.04; } case "sangyeo" -> t.many += .10; case "macheonung" -> t.cdmg += .12; case "keunmul" -> { t.hp *= 1.05; t.def *= 1.05; } case "mumyeong" -> { t.atk *= 1.04; t.crit += .02; } default -> t.atk *= 1.06; } }); return t;
    }
    static double o(Map<Gear.Opt, Double> m, Gear.Opt k) { return m.getOrDefault(k, 0.0); }
    /** 방어로 줄어드는 비율. 때리는 쪽 레벨이 높을수록 덜 막힌다. */
    public static double reduce(double def, int attackerLv) { double k = 34 * curve(attackerLv); return k / (k + Math.max(0, def)); }
    public static double mobHp(int lv) { return 62 * curve(lv) * (1 + .022 * lv); } public static double mobAtk(int lv) { return 15 * curve(lv) * (1 + .006 * lv); } public static double mobDef(int lv) { return 6 * curve(lv); }
    public static long xpNeed(int lv) { return Math.round(70 * Math.pow(lv, 1.72) + 60); }
    public static int mobXp(int lv, int playerLv) { double d = lv - playerLv, f = d < -8 ? Math.max(.05, 1 + (d + 8) * .16) : Math.min(1.25, 1 + .05 * Math.max(0, d)); return (int) Math.max(1, Math.round((9 + 3.4 * lv) * f)); }
}
