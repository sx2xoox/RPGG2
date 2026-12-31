package kr.guryong.core;

/** 다섯 문파. 숫자는 레벨 1 기준 배율이다. */
public enum Sect {
    CHEONGSONG("청송검문", "검", "베고 물러설 때를 아는 검. 처음 잡아도 손에 익는다.", 0x5fa58c, 1.10, 0.90, 1.18),
    HEUKCHEOL("흑철도방", "대도", "느리지만 맞으면 버틸 놈이 없다. 맞받아치는 맛으로 쓴다.", 0xc8743a, 1.20, 1.08, 1.20),
    BAEKRYEON("백련암", "권장", "곁에 선 사람까지 지킨다. 다친 동행을 추스르는 손.", 0xd9b45a, 1.12, 1.10, 1.12),
    BIYEON("비연각", "쌍단검", "빠르게 붙고 빠르게 빠진다. 뒤를 잡으면 이긴다.", 0x7d8fb8, 0.90, 0.83, 0.86),
    HYEONEUM("현음곡", "금", "먼 데서 발을 묶는다. 여럿을 상대할 때 빛난다.", 0x9a6fae, 1.02, 1.17, 1.02);
    public final String ko, weapon, desc; public final int color; public final double hp, atk, def;
    Sect(String ko, String weapon, String desc, int color, double hp, double atk, double def) { this.ko = ko; this.weapon = weapon; this.desc = desc; this.color = color; this.hp = hp; this.atk = atk; this.def = def; }
    public String key() { return name().toLowerCase(); }
    public static Sect of(String s) { for (Sect x : values()) if (x.name().equalsIgnoreCase(s)) return x; return null; }
}
