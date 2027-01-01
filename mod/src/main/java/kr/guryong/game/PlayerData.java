package kr.guryong.game;

import java.util.*;
import kr.guryong.core.*;

/** 한 사람의 기록. JSON으로 그대로 저장한다. */
public final class PlayerData {
    public String uid = "", name = ""; public Sect sect; public int lv = 1, realm; public long xp, won = 30; public boolean started;
    public EnumMap<Gear.Slot, Gear> on = new EnumMap<>(Gear.Slot.class); public List<Gear> bag = new ArrayList<>(); public TreeMap<String, Integer> items = new TreeMap<>(); public String[] quick = {"geumchang", "jumeok", "chunggi"};
    /** 귀문곡에서 아직 들고 나오지 못한 것. */
    public List<Gear> riftBag = new ArrayList<>(); public TreeMap<String, Integer> riftItems = new TreeMap<>(); public boolean inRift; public long riftEnd; public int riftTier, riftOut;
    public LinkedHashMap<String, Integer> active = new LinkedHashMap<>(); public HashMap<String, Integer> prog = new HashMap<>(); public TreeSet<String> done = new TreeSet<>(); public String track = "";
    public EnumMap<Craft.Job, int[]> jobs = new EnumMap<>(Craft.Job.class); public Craft.Job mainJob; public TreeSet<String> yong = new TreeSet<>(); public String lastYong = "cheongha"; public TreeSet<String> seen = new TreeSet<>(); public TreeMap<String, Integer> kills = new TreeMap<>();
    public int towerBest, pyo, jobDay, riftDay; public long day; public String pyoTo = ""; public int pyoPay; public LinkedHashMap<String, Long> buffs = new LinkedHashMap<>(); public double hp = -1, qi = 100; public long played; public int deaths, extracted;
    /** 만렙 뒤의 것: 물그림자 단계, 하루 몫, 이 주에 오른 탑, 귀문곡 겹, 민원. */
    public TreeMap<String, Integer> shade = new TreeMap<>(); public int shades, share, weekTop, layer, riftLayer, insight, petDone, happenN, happened; public long happenDay, shareDay, week, petDay; public TreeSet<Integer> weekGot = new TreeSet<>(); public List<Integer> riftTwist = new ArrayList<>(); public LinkedHashMap<String, Integer> pets = new LinkedHashMap<>();
    /** 우두머리마다 진 횟수. 질수록 그 수가 눈에 익는다. */ public TreeMap<String, Integer> lost = new TreeMap<>(); public TreeSet<String> beat = new TreeSet<>();
    public static final int BAG = 60;
    public int count(String i) { return items.getOrDefault(i, 0); }
    public void add(String i, int n) { items.merge(i, n, Integer::sum); if (items.get(i) <= 0) items.remove(i); }
    public boolean has(Map<String, Integer> m, int k) { for (var e : m.entrySet()) if (count(e.getKey()) < e.getValue() * k) return false; return true; }
    public int[] job(Craft.Job j) { return jobs.computeIfAbsent(j, k -> new int[]{1, 0}); }
    public int jobCap(Craft.Job j) { return j == mainJob ? Craft.MAIN : Craft.SIDE; }
    public Gear gear(String uid) { for (Gear g : on.values()) if (g.uid.equals(uid)) return g; for (Gear g : bag) if (g.uid.equals(uid)) return g; return null; }
    public boolean quest(String id) { return active.containsKey(id); }
}
