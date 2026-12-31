package kr.guryong.core;

import java.util.*;

/** 무공 한 가지. 전투, 연출, 설명 화면, 시뮬레이션이 모두 이 값을 읽는다. */
public final class Skill {
    public enum Shape { ARC, LINE, CIRCLE, SHOT, TARGET, SELF }
    /** at: 시작 뒤 몇 틱에 맞는지. range 앞쪽 거리, wide 각도(ARC)·폭(LINE)·탄 굵기(SHOT). */
    public record Hit(int at, Shape shape, double range, double wide, double mult, double knock, double lift, int stagger) {}
    public final String id, ko, desc; public final Sect sect; public final int slot; // 0 기본, 1~4 무공, 5 오의, 6 경공
    public int step, cost, cd, time, level = 1; public double push, up; public String pose = "slash1", fx = ""; public final List<Hit> hits = new ArrayList<>(); public final Map<String, Double> eff = new LinkedHashMap<>();
    Skill(Sect s, int slot, String id, String ko, String desc) { sect = s; this.slot = slot; this.id = id; this.ko = ko; this.desc = desc; }
    Skill use(int cost, double cdSec, int time, String pose, String fx) { this.cost = cost; cd = (int) Math.round(cdSec * 20); this.time = time; this.pose = pose; this.fx = fx; return this; }
    Skill hit(int at, Shape s, double range, double wide, double mult, double knock, int stagger) { hits.add(new Hit(at, s, range, wide, mult, knock, 0, stagger)); return this; }
    Skill lift(double l) { Hit h = hits.removeLast(); hits.add(new Hit(h.at, h.shape, h.range, h.wide, h.mult, h.knock, l, h.stagger)); return this; }
    Skill many(int from, int gap, int n, Shape s, double range, double wide, double mult, double knock, int stagger) { for (int i = 0; i < n; i++) hit(from + gap * i, s, range, wide, mult, knock, stagger); return this; }
    Skill move(double push, double up) { this.push = push; this.up = up; return this; }
    Skill eff(String k, double v) { eff.put(k, v); return this; }
    Skill lv(int l) { level = l; return this; } Skill step(int s) { step = s; return this; }
    public double e(String k) { return eff.getOrDefault(k, 0.0); }
    public double total() { double t = 0; for (Hit h : hits) t += h.mult; return t; }
}
