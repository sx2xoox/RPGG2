package kr.guryong.core;

import java.util.*;

/** 생업 다섯 가지와 만드는 법. */
public final class Craft {
    public enum Job { YAKCHO("약초꾼", "풀과 버섯을 캔다"), GWANG("광부", "쇠와 옥을 캔다"), NAKSI("낚시꾼", "강과 바다에서 낚는다"), DAEJANG("대장장이", "장비를 두드려 만든다"), DALIM("약방지기", "약과 음식을 만든다"); public final String ko, desc; Job(String k, String d) { ko = k; desc = d; } }
    /** 본업은 50까지, 나머지는 15까지 오른다. 혼자 다 하지 못하니 서로 사고팔게 된다. */
    public static final int MAIN = 50, SIDE = 15;
    public static int need(int lv) { return 20 + lv * 9 + lv * lv; }
    /** out이 "@슬롯:등급티어"면 장비를 만든다. */
    public record Recipe(String id, Job job, int lv, String out, int n, Map<String, Integer> in, int won, String desc) { public boolean gear() { return out.startsWith("@"); } public Gear.Slot slot() { return Gear.Slot.valueOf(out.substring(1, out.indexOf(':'))); } public int ilvl() { return Integer.parseInt(out.substring(out.indexOf(':') + 1)); } public String ko() { return gear() ? Gear.title(slot(), null, ilvl()).replace(" 검", " 무기") : Items.ko(out); } }
    public static final Map<String, Recipe> ALL = new LinkedHashMap<>();
    static void r(Job j, int lv, String out, int n, int won, String desc, Object... in) { Map<String, Integer> m = new LinkedHashMap<>(); for (int i = 0; i < in.length; i += 2) m.put((String) in[i], (Integer) in[i + 1]); String id = out.replace("@", "g_").replace(':', '_').toLowerCase(); ALL.put(id, new Recipe(id, j, lv, out, n, m, won, desc)); }
    static {
        Job d = Job.DALIM, k = Job.DAEJANG;
        r(d, 1, "geumchang", 2, 4, "당귀를 짓찧어 만든다.", "dangui", 3); r(d, 1, "jumeok", 2, 6, "소금 간만 한 주먹밥.", "dangui", 1, "bungeo", 1); r(d, 4, "gwihyang", 1, 8, "부적 종이에 영지를 말아 태운다.", "jongi", 1, "yeongji", 1); r(d, 6, "maeun", 1, 12, "붕어와 쏘가리 뼈로 국물을 낸다.", "bungeo", 3, "yeongji", 1); r(d, 6, "eunoegui", 1, 12, "은어를 대꼬치에 꿰어 굽는다.", "eunoe", 2, "daenamu", 1); r(d, 9, "haedok", 2, 14, "독으로 독을 잡는다.", "dok", 1, "dangui", 3); r(d, 12, "chunggi", 2, 18, "영지 진액을 졸인다.", "yeongji", 3, "honbul", 1); r(d, 18, "yakseon", 1, 30, "붉은 삼을 넣고 하룻밤 곤다.", "hongsam", 2, "ssogari", 1); r(d, 24, "hwanhon", 1, 40, "설초의 찬 기운으로 숨을 붙든다.", "seolcho", 2, "hongsam", 1); r(d, 30, "domijjim", 1, 60, "일행과 둘러앉아 먹는다.", "bitdom", 1, "hongsam", 1, "eunoe", 1); r(d, 36, "jinbo", 1, 90, "귀화초를 아홉 번 찐다.", "gwihwa", 2, "seolcho", 1, "honbul", 1);
        r(k, 1, "@MUGI:4", 1, 20, "쓰는 사람 문파에 맞춰 벼린다.", "cheol", 6, "daenamu", 2); r(k, 2, "@SIN:4", 1, 12, "질긴 가죽으로 밑창을 댄다.", "gajuk", 4, "daenamu", 1); r(k, 3, "@JANGGAP:5", 1, 14, "손등에 쇳조각을 박는다.", "gajuk", 3, "cheol", 3); r(k, 4, "@OT:6", 1, 24, "겹쳐 누빈 옷.", "gajuk", 5, "jongi", 1); r(k, 5, "@PAE:6", 1, 20, "이름을 새긴 패.", "daenamu", 3, "cheongdong", 2); r(k, 6, "cheolsim", 1, 16, "장비를 단단하게 만드는 심.", "cheol", 4, "dolgaru", 1); r(k, 8, "singseok", 1, 20, "줄 하나를 바꾸는 숫돌.", "dolgaru", 2, "cheongdong", 2);
        r(k, 12, "@MUGI:14", 1, 60, "청동으로 날을 잡는다.", "cheol", 8, "cheongdong", 6, "songgot", 2); r(k, 14, "@OT:15", 1, 60, "비단 안감을 댄다.", "gajuk", 6, "bidan", 2); r(k, 16, "@JANGGAP:16", 1, 50, "송곳니를 박은 토시.", "gajuk", 5, "songgot", 3); r(k, 17, "@SIN:16", 1, 50, "여우털을 댄 신.", "gajuk", 5, "teol", 1); r(k, 18, "@PAE:17", 1, 60, "은을 입힌 패.", "eunpyeon", 2, "cheongdong", 4);
        r(k, 24, "@MUGI:27", 1, 150, "현철을 백 번 접는다.", "hyeoncheol", 8, "songgot", 3, "honbul", 2); r(k, 26, "@OT:28", 1, 140, "철갑 껍질을 엮는다.", "gapgak", 4, "bidan", 3); r(k, 28, "@JANGGAP:28", 1, 120, "손가락 마디마다 쇠를 씌운다.", "hyeoncheol", 4, "gapgak", 2); r(k, 29, "@SIN:28", 1, 120, "눈밭에서도 미끄러지지 않는다.", "teol", 3, "gapgak", 2); r(k, 30, "@PAE:29", 1, 130, "한옥을 깎아 만든다.", "hanok", 5, "eunpyeon", 3);
        r(k, 38, "@MUGI:42", 1, 400, "한옥 가루로 식힌다. 하루에 한 자루가 고작이다.", "hyeoncheol", 14, "hanok", 6, "yongjuk", 1); r(k, 40, "@OT:42", 1, 380, "이무기 비늘로 짠 옷.", "bineul", 1, "gapgak", 8, "bidan", 5); r(k, 42, "@PAE:44", 1, 380, "용의 무늬를 새긴다.", "bineul", 1, "hanok", 8, "eunpyeon", 6); r(k, 44, "yongjuk", 1, 120, "비늘을 곱게 간다.", "gapgak", 4, "hanok", 3, "gwihwa", 2);
    }
    /** 낚시로 무엇이 낚이는지. sea면 바다. */
    public static String fish(Random r, int lv, boolean sea, double good) { double q = r.nextDouble() * (1 + lv * .012 + good); if (lv >= 15 && q > (lv < 20 ? 1.27 : 1.42)) return "geumi"; if (sea && lv >= 14 && q > (lv < 24 ? 1.02 : .8)) return "bitdom"; if (lv >= 14 && q > .72) return "ssogari"; if (lv >= 5 && q > .45) return "eunoe"; return "bungeo"; }
}
