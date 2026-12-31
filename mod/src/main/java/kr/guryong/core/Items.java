package kr.guryong.core;

import java.util.*;

/** 물품. 겹쳐 쌓이는 것은 모두 여기 있고, 장비는 Gear로 따로 다룬다. */
public final class Items {
    public enum Kind { JAERYO("재료"), YAK("약"), EUMSIK("음식"), GWIHAN("진귀한 것"), UIROE("의뢰품"); public final String ko; Kind(String k) { ko = k; } }
    public record Item(String id, String ko, Kind kind, int tier, int price, String desc, String icon, int color) {}
    public static final Map<String, Item> ALL = new LinkedHashMap<>();
    static void a(String id, String ko, Kind k, int tier, int price, String desc, String icon, int color) { ALL.put(id, new Item(id, ko, k, tier, price, desc, icon, color)); }
    public static Item of(String id) { return ALL.get(id); } public static String ko(String id) { Item i = ALL.get(id); return i == null ? id : i.ko; }
    static {
        Kind j = Kind.JAERYO, y = Kind.YAK, e = Kind.EUMSIK, g = Kind.GWIHAN, q = Kind.UIROE;
        a("dangui", "당귀", j, 0, 6, "들판 어디서나 자란다. 피를 돌게 한다.", "herb", 0x7f9a5a); a("yeongji", "영지", j, 1, 14, "죽은 참나무 밑동에 붙어 자란다.", "mush", 0xa8562a); a("hongsam", "붉은 삼", j, 2, 26, "단풍 골짜기 그늘에서만 캔다.", "root", 0xc4683a); a("seolcho", "설초", j, 3, 44, "눈 밑에서 파랗게 버틴다. 맨손으로 만지면 시리다.", "herb", 0x8fbccc); a("gwihwa", "귀화초", j, 3, 60, "귀문곡에서 핀다. 밤이면 희미하게 빛난다.", "flower", 0x9a7fc0);
        a("cheol", "무쇠 덩이", j, 0, 8, "대장간에서 제일 많이 찾는 쇠.", "ore", 0x8d8f94); a("cheongdong", "청동 덩이", j, 1, 15, "푸른 녹이 앉았다. 방울과 손잡이에 쓴다.", "ore", 0x5f9a86); a("hyeoncheol", "현철", j, 2, 34, "두드릴수록 검어진다.", "ore", 0x3f4450); a("hanok", "한옥", j, 3, 52, "손에 쥐면 서늘한 옥돌.", "gem", 0x9fd0cc);
        a("daenamu", "왕대", j, 0, 5, "곧고 단단한 대나무.", "wood", 0x8aa85a); a("gajuk", "질긴 가죽", j, 0, 9, "짐승을 잡고 얻은 가죽.", "hide", 0x9a7248); a("songgot", "짐승 송곳니", j, 1, 16, "갈아서 칼집 장식으로 쓴다.", "fang", 0xe2d8bc); a("teol", "여우 꼬리털", j, 2, 28, "붓을 매면 비싸게 팔린다.", "tail", 0xc85f30); a("bidan", "비단", j, 2, 30, "낙안성 상단이 들여온다.", "cloth", 0xb87a8a); a("jongi", "묵은 부적 종이", j, 1, 12, "귀신 붙은 것들이 흘리고 간다.", "paper", 0xd8bc6a); a("dolgaru", "장승 돌가루", j, 1, 14, "칼을 벼릴 때 숫돌에 뿌린다.", "dust", 0xa8a698); a("gapgak", "철갑 껍질", j, 3, 46, "웬만한 칼은 튕겨 낸다.", "shell", 0x565c66); a("bineul", "이무기 비늘", g, 4, 400, "불빛에 비추면 물결이 인다.", "scale", 0x4f8a86); a("honbul", "혼불 심지", j, 2, 32, "꺼진 등롱에서 꺼낸 심지. 아직 따뜻하다.", "flame", 0xe0a040); a("dok", "늪 독주머니", j, 1, 18, "터지지 않게 들고 다녀야 한다.", "sac", 0x7a9a4a); a("eunpyeon", "은 조각", j, 1, 40, "녹여서 새로 만든 흔적이 있다.", "ingot", 0xc8ccd0);
        a("singseok", "숫돌", j, 1, 60, "장비에 붙은 줄 하나를 갈아 낸다.", "stone", 0x8a8478); a("cheolsim", "철심", j, 1, 45, "장비를 한 단계 단단하게 만든다.", "ingot", 0x7a808a); a("yongjuk", "용린 가루", g, 4, 260, "높은 단계 강화에 꼭 들어간다.", "dust", 0x5fa58c); a("maek", "맥석 조각", g, 3, 180, "탑 위층에서 떨어진다. 경지를 닦는 데 쓴다.", "gem", 0xc9a24a);
        a("mulbineul", "물비늘", g, 4, 0, "물그림자가 흩어지며 남긴 비늘. 탑지기에게 모아 주면 유물로 바꿔 준다.", "scale", 0x7fb0c0); a("gagin", "벼림돌", g, 4, 420, "장비에 붙은 줄을 갈아 더 좋게 만든다. 나빠지는 일은 없다.", "stone", 0x5a7f78);
        a("bungeo", "붕어", j, 0, 7, "어디서나 잡히는 물고기.", "fish", 0xa89a6a); a("eunoe", "은어", j, 1, 18, "수박 냄새가 난다.", "fish", 0xb8c8b0); a("ssogari", "쏘가리", j, 2, 36, "가시가 매섭고 맛이 좋다.", "fish", 0xb08a4a); a("bitdom", "먹도미", j, 3, 58, "청하진 앞바다 깊은 데서 문다.", "fish", 0x4a4f5a); a("geumi", "금빛 잉어", g, 4, 300, "놓아주면 복이 온다는데, 아무도 놓아주지 않는다.", "fish", 0xe0b040);
        a("geumchang", "금창약", y, 0, 18, "생명을 바로 35% 채운다.", "pill", 0xa84a3a); a("hwanhon", "환혼단", y, 2, 90, "생명을 바로 60% 채우고 나쁜 기운을 씻는다.", "pill", 0xc87a3a); a("chunggi", "청기단", y, 1, 40, "내공을 바로 채운다.", "pill", 0x5a8fb0); a("haedok", "해독환", y, 1, 30, "독과 화상을 지우고 1분 동안 막는다.", "pill", 0x7a9a4a); a("gwihyang", "귀환 향", y, 1, 35, "피우면 마지막에 들른 용맥 비석으로 돌아간다. 귀문곡에서는 듣지 않는다.", "incense", 0xb87a4a); a("jinbo", "진보환", y, 3, 160, "10분 동안 공격력이 8% 오른다.", "pill", 0xb8453a);
        a("jumeok", "주먹밥", e, 0, 8, "5분 동안 생명이 천천히 찬다.", "rice", 0xe8e0cc); a("maeun", "매운탕", e, 1, 34, "15분 동안 최대 생명이 8% 늘어난다.", "bowl", 0xc85030); a("eunoegui", "은어구이", e, 1, 36, "15분 동안 내공이 15% 빨리 찬다.", "fish", 0xc08a4a); a("yakseon", "약선탕", e, 2, 80, "20분 동안 최대 생명 8%, 공격력 5%.", "bowl", 0x9a6a3a); a("domijjim", "도미찜", e, 3, 130, "30분 동안 경험을 10% 더 얻는다. 곁의 일행도 함께 먹는다.", "bowl", 0xd0a060);
        a("ingam", "젖은 인감", q, 0, 0, "표국 이름이 새겨져 있다. 물에 불어 획이 흐리다.", "seal", 0xa8322a); a("jangbu", "찢긴 장부", q, 0, 0, "날짜와 돈 액수 사이에 낯선 이름이 하나 있다.", "book", 0xc8b48a); a("pae1", "구룡패 조각", q, 0, 0, "용의 발톱 하나가 새겨진 돌. 이상하게 묵직하다.", "plaque", 0x5f8a7a); a("pyeonji", "서문강의 편지", q, 0, 0, "급히 쓴 글씨. 끝이 번졌다.", "paper", 0xe2d8bc); a("mokpae", "표국 목패", q, 0, 0, "서문강의 이름이 적힌 나무패.", "plaque", 0x8a6a42); a("hyangro", "무영사 향로 재", q, 0, 0, "여덟 해 묵은 재.", "dust", 0x9a948a); a("yeolsoe", "수문 열쇠", q, 0, 0, "손때가 까맣게 앉았다.", "key", 0x8a7a4a); a("dangi", "붉은 댕기", q, 0, 0, "막동이 누이가 잃어버렸다.", "cloth", 0xb8322a); a("jjim", "보따리", q, 0, 0, "표국 도장이 찍힌 배달 짐.", "sack", 0xa88a5a);
    }
    /** 채집물 블록 → 물품. */
    public static final Map<String, String> NODE = Map.of("yakcho_dangui", "dangui", "yakcho_seolcho", "seolcho", "yakcho_hongsam", "hongsam", "yakcho_yeongji", "yeongji", "yakcho_gwihwa", "gwihwa", "gwang_cheol", "cheol", "gwang_cheongdong", "cheongdong", "gwang_hanok", "hanok", "gwang_heuk", "hyeoncheol");
    public static int nodeLevel(String item) { return switch (item) { case "yeongji", "cheongdong" -> 5; case "hongsam", "hyeoncheol" -> 14; case "seolcho", "hanok", "gwihwa" -> 24; default -> 1; }; }
}
