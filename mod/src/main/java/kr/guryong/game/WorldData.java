package kr.guryong.game;

import java.util.*;
import kr.guryong.core.*;

/** 서버 전체가 함께 쓰는 기록: 거래소, 나루 재건, 우두머리가 돌아오는 때. */
public final class WorldData {
    public static final class Sale { public long id, until; public String uid, seller, item; public Gear gear; public int n; public long price; }
    public List<Sale> sales = new ArrayList<>(); public long nextSale = 1; public Map<String, Long> mail = new HashMap<>(); public Map<String, List<Gear>> mailGear = new HashMap<>(); public Map<String, Map<String, Integer>> mailItem = new HashMap<>();
    public Map<String, Long> bossAt = new HashMap<>(), seen = new HashMap<>(); public int stage, topLv = 1; public Map<String, Integer> given = new HashMap<>(); public Map<String, Integer> mine = new HashMap<>(); public boolean waters;
    /** 우물과 탑 벽에 남는 이름. */
    public static final class Mark { public int stage, sec; public String who = ""; } public Map<String, Mark> shade = new TreeMap<>(); public long week; public Map<String, Integer> climb = new HashMap<>(); public LinkedHashMap<String, Integer> lastTop = new LinkedHashMap<>();
    public record Stage(String ko, String gain, Map<String, Integer> need) {}
    public static final List<Stage> STAGES = List.of(new Stage("나루 고치기", "용맥 비석을 오갈 때 삯이 들지 않는다", Map.of("daenamu", 160, "cheol", 120)), new Stage("새 우물 파기", "들판에서 쉴 때 두 배로 빨리 낫는다", Map.of("dolgaru", 60, "cheongdong", 100)), new Stage("약방 넓히기", "모든 가게가 물건값을 한 할 반 깎아 준다", Map.of("dangui", 240, "yeongji", 80)), new Stage("큰 고로 세우기", "장비를 단단하게 만드는 삯이 두 할 줄어든다", Map.of("hyeoncheol", 100, "songgot", 70)), new Stage("등대 밝히기", "모두가 경험을 다섯 푼 더 얻는다", Map.of("hanok", 60, "honbul", 60, "bidan", 40)),
        new Stage("묵은 밭 일구기", "채집하는 양이 한 할 늘어난다", Map.of("hongsam", 160, "gajuk", 300, "daenamu", 400)), new Stage("표국 마구간 짓기", "표행 삯이 세 할 늘어난다", Map.of("cheol", 600, "bidan", 160, "gajuk", 240)), new Stage("둑 다시 쌓기", "물그림자의 몫이 날마다 하나 더 쌓인다", Map.of("dolgaru", 260, "gapgak", 160, "hyeoncheol", 420)), new Stage("구덩이 난간 세우기", "귀문곡에 이 분 더 머물 수 있다", Map.of("gwihwa", 160, "hanok", 260, "honbul", 180)), new Stage("구룡제 열기", "모두의 공격력과 생명력이 3% 오른다", Map.of("maek", 120, "bineul", 40, "bitdom", 80, "yongjuk", 40)));
    public int active() { long w = System.currentTimeMillis() - 7L * 86400000; int n = 0; for (long t : seen.values()) if (t > w) n++; return Math.max(1, n); }
    /** 한 사람이 다 채우지 못한다. 여럿이 노는 서버에서는 품목마다 네 할까지. */
    public int cap(String item, int need) { return active() > 1 ? (int) Math.ceil(need * .4) : need; }
}
