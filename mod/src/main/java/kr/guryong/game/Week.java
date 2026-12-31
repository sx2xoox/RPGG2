package kr.guryong.game;

import java.util.*;
import kr.guryong.core.*;
import kr.guryong.net.Net;

/** 날과 주가 바뀌는 일. 날은 우리 시각 자정에, 주는 월요일에 넘어간다. */
public final class Week {
    public static long day() { return Math.floorDiv(System.currentTimeMillis() + 9 * 3600000L, 86400000L); } public static long week() { return Math.floorDiv(day() + 3, 7L); }
    public static int left() { return (int) (7 - Math.floorMod(day() + 3, 7L)); }
    /** 날마다 넷씩 쌓이고 열둘까지 모인다. 며칠 쉬어도 몫이 남는다. */
    public static final int SHARE = 4, SHARE_MAX = 12;
    static void turn(PlayerData d) {
        long t = day(); if (d.shareDay == 0) { d.shareDay = t; d.share = SHARE_MAX; } else if (t > d.shareDay) { d.share = Math.max(d.share, (int) Math.min(SHARE_MAX, d.share + (t - d.shareDay) * (SHARE + (Game.world.stage >= 8 ? 1 : 0)))); d.shareDay = t; }
        if (d.week != week()) { d.week = week(); d.weekTop = 0; d.weekGot.clear(); }
    }
    static void turn(WorldData w) { if (w.week != week()) { w.week = week(); w.lastTop = new LinkedHashMap<>(); w.climb.entrySet().stream().sorted((a, b) -> b.getValue() - a.getValue()).limit(5).forEach(e -> w.lastTop.put(e.getKey(), e.getValue())); w.climb.clear(); } }

    // ── 탑의 버릇. 주마다 다섯 가지가 뽑혀 열 층씩 돌아간다.
    public static final String[] RULE = {"불씨가 옮겨붙는다", "적이 더 빠르다", "적이 더 단단하다", "정예가 섞인다", "상처가 반만 아문다", "쓰러진 자리에 독이 고인다", "방 가장자리가 불탄다", "내공이 더디게 찬다", "맞으면 발이 무거워진다", "친 자리에 물결이 또 친다"};
    public static int rule(int floor) { if (floor <= 10) return -1; List<Integer> l = new ArrayList<>(); for (int i = 0; i < RULE.length; i++) l.add(i); Collections.shuffle(l, new Random(week() * 7919L)); return l.get((floor - 1) / 10 % 5); }
}
