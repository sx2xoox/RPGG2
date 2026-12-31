package kr.guryong.core;

import java.util.*;

/** 유물. 우두머리의 물그림자를 이기면 나오는 한 벌이다. 두 점과 네 점에서 힘이 붙는다. */
public final class Relic {
    public record Set(String boss, String pre, int color, String two, String four) {}
    public static final Map<String, Set> ALL = new LinkedHashMap<>();
    static void r(String b, String pre, int c, String two, String four) { ALL.put(b, new Set(b, pre, c, two, four)); }
    static {
        r("gwakchil", "산채", 0xd8a878, "생명력 8%", "생명이 절반 아래로 내려가면 피해를 16% 더 준다.");
        r("jukmang", "죽망", 0xa8d088, "흡혈 1.5%", "치명으로 맞힌 적이 4초 동안 공격력의 60%를 나눠 입는다.");
        r("dukkeobi", "삼목", 0xc8b060, "방어력 12%", "맞으면 최대 생명 14%만큼 보호막이 생긴다. 8초에 한 번.");
        r("sangun", "산군", 0xf0a070, "치명 확률 5%", "경공을 쓰고 3초 안에 펼친 무공이 25% 더 아프다.");
        r("muyeong", "목불", 0xc0a080, "받는 피해 4% 감소", "쓰러질 일격을 버티고 생명 30%로 일어선다. 3분에 한 번.");
        r("baek", "국주", 0x98b8d8, "무공 회복 6%", "공격을 피하면 다음 일격이 반드시 치명으로 들어간다. 4초에 한 번.");
        r("munjigi", "귀문", 0xb098d0, "우두머리 피해 8%", "자세가 무너진 적에게 주는 피해가 20% 늘어난다.");
        r("imugi", "이무기", 0x88c8b8, "공격력 6%", "오의를 펼친 뒤 기세가 30 남는다.");
        r("heosudaejang", "허수", 0xd8c070, "내공 회복 15%", "치명으로 맞히면 낫 바람이 한 번 더 벤다. 피해의 절반. 2초에 한 번.");
        r("haetae", "해태", 0xb8bcae, "받는 피해 3% 감소, 생명력 4%", "앞이 아닌 쪽에서 치면 14% 더 아프다.");
        r("sangyeo", "꽃상여", 0xe8a0a8, "여럿을 칠 때 피해 10%", "열네 번 맞힐 때마다 요령이 울려 생명 3%를 돌려받는다.");
        r("macheonung", "흑건", 0x8c8894, "치명 피해 12%", "경공을 쓰고 3초 동안 기본 공격이 30% 더 아프다.");
        r("keunmul", "큰물", 0x68b8d0, "생명력 5%, 방어력 5%", "오의로 친 자리에 물결이 덧친다. 피해의 25%.");
        r("mumyeong", "무명", 0xe0dcd0, "공격력 4%, 치명 확률 2%", "열 번째 일격은 반드시 치명으로 들어간다.");
    }
    public static Set of(String b) { return b == null ? null : ALL.get(b); }
    static final String[] WEAR = {"", "전포", "완갑", "답운화", "패"};
    public static Gear make(Random r, String boss, Gear.Slot s, Sect sect, int stage) {
        Gear g = Gear.roll(r, s, sect, 62, r.nextDouble() < .10 + .06 * stage ? Gear.Grade.SIN : Gear.Grade.MYEONG); g.set = boss; String n = Gear.title(s, sect, 62); g.name = of(boss).pre + " " + (s == Gear.Slot.MUGI ? n.substring(n.indexOf(' ') + 1) : WEAR[s.ordinal()]); return g;
    }
    public static Map<String, Integer> worn(Collection<Gear> on) { Map<String, Integer> m = new TreeMap<>(); for (Gear g : on) if (g != null && of(g.set) != null) m.merge(g.set, 1, Integer::sum); return m; }

    // ── 물그림자의 버릇. 단계가 오르면 앞의 것에 하나씩 더해진다.
    public static final int STAGES = 10; public static final String[] HABIT = {"", "비친 그대로다", "발밑에서 물기둥이 솟는다", "물결이 네 갈래로 갈라진다", "친 자리에 한 박자 늦게 물결이 또 친다", "상처가 반만 아문다", "물이 안과 밖을 번갈아 덮는다", "처음부터 성이 나 있다", "반쯤 지면 다른 그림자가 따라 나온다", "그림자가 더 빨리 움직인다", "쓰러져도 한 번은 다시 일어선다"};
    public static double hp(String boss, int st) { return (switch (boss) { case "imugi" -> .8; case "keunmul", "mumyeong" -> .75; default -> 1; }) * (.95 + .09 * (st - 1)); } /** 원래 센 상대는 눌러 주고 순한 상대는 북돋아, 어느 그림자를 골라도 같은 단계가 비슷하게 버겁다. */
    static final Map<String, Double> EVEN = Map.ofEntries(Map.entry("gwakchil", 2.3), Map.entry("jukmang", 1.75), Map.entry("dukkeobi", .9), Map.entry("sangun", 1.2), Map.entry("muyeong", 1.55), Map.entry("baek", .77), Map.entry("munjigi", 1.9), Map.entry("imugi", .42), Map.entry("heosudaejang", 1.5), Map.entry("haetae", 1.4), Map.entry("sangyeo", 1.3), Map.entry("macheonung", 1.0), Map.entry("keunmul", .6), Map.entry("mumyeong", .6));
    public static double might(String boss, int st) { return EVEN.getOrDefault(boss, 1.0) * (.88 + .055 * (st - 1)); }
    /** 유물 하나를 골라 받는 값. */
    public static final int PRICE = 40;
}
