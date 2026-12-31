package kr.guryong.game;

import com.google.gson.*;
import java.util.*;
import kr.guryong.core.*;
import kr.guryong.entity.GMob;
import kr.guryong.net.Net;
import net.minecraft.world.phys.Vec3;

/** 탑 밑 우물에 비친 물그림자. 싸웠던 우두머리가 열 단계까지 버릇을 더해 가며 다시 나온다. */
public final class Shade extends Tower {
    final String boss; final int stage; int t; boolean split, over; GMob main;
    Shade(int r, String b, int st) { super(r); boss = b; stage = st; wait = 50; }
    public static final int NEED = 57;
    public static int best(PlayerData d, String b) { return d.shade.getOrDefault(b, 0); }
    static boolean can(PlayerData d) { return d.lv >= NEED && d.done.contains("m9_5"); }
    /** 물은 본 것만 비춘다. 큰물과 무명은 한 번 이긴 뒤에야 비친다. */
    public static boolean seen(PlayerData d, String b) { return switch (b) { case "keunmul" -> d.kills.getOrDefault(b, 0) > 0; case "mumyeong" -> d.towerBest >= 60; default -> true; }; }
    public static void enter(Fighter f, String b, int st) {
        if (Relic.of(b) == null || !can(f.d) || !seen(f.d, b)) return; st = Math.max(1, Math.min(st, Math.min(Relic.STAGES, best(f.d, b) + 1))); int s = st; if (!open(f, i -> new Shade(i, b, s))) return;
        for (Fighter x : of(f).who) Net.msg(x.p, "tower", Net.o("name", "물그림자 " + s + "단계", "rule", Relic.HABIT[s]));
    }
    @Override String label() { return Mobs.of(boss).ko + " " + stage + "단계"; }
    @Override void next() {
        floor = 1; t = 0; int n = who.size(); main = add(Game.server.getLevel(Game.TOWER), boss, 60, Relic.hp(boss, stage) * (1 + .6 * (n - 1)), 0, false); if (main == null) return; dress(main, stage); if (stage >= 7) main.phase = 2; if (stage >= 10) main.rise = 1;
        for (Fighter f : who) Net.msg(f.p, "title", Net.o("a", Mobs.of(boss).ko, "b", stage + "단계 · " + Relic.HABIT[stage]));
    }
    static void dress(GMob m, int st) { m.flag(GMob.SHADE, true); m.noLoot = true; m.might = Relic.might(m.def.id, st); m.more.addAll(Mobs.water(st)); m.echo = st >= 4; if (st >= 9) m.quick = .85; }
    @Override void tick() {
        if (over) { if (--wait <= 0) for (Fighter f : new ArrayList<>(who)) leave(f, ""); return; }
        if (main != null) { t++; if (stage >= 8 && !split && !main.gone() && main.hp() < main.maxHp() * .5) { split = true; List<String> l = new ArrayList<>(Relic.ALL.keySet()); l.removeAll(List.of(boss, "keunmul", "mumyeong")); GMob m = add(Game.server.getLevel(Game.TOWER), l.get(R.nextInt(l.size())), 60, Relic.hp("", stage) * .28 * (1 + .6 * (who.size() - 1)), 1, false); if (m != null) { dress(m, 1); for (Fighter f : who) Game.toast(f.p, "물속에서 " + m.def.ko + "의 그림자가 따라 나왔다"); } } }
        super.tick();
    }
    @Override double mend() { return stage >= 5 ? .5 : 1; }
    @Override void cleared() {
        over = true; wait = 160; clean(); int sec = t / 20; WorldData w = Game.world; WorldData.Mark o = w.shade.get(boss); boolean record = o == null || stage > o.stage || stage == o.stage && sec < o.sec;
        if (record) { WorldData.Mark m = new WorldData.Mark(); m.stage = stage; m.sec = sec; m.who = String.join(", ", who.stream().map(f -> f.d.name).toList()); w.shade.put(boss, m); }
        for (Fighter f : who) {
            PlayerData d = f.d; Week.turn(d); if (f.down()) f.revive(); int was = best(d, boss); boolean first = stage > was, full = first || d.share > 0; if (first) d.shade.put(boss, stage); else if (full) d.share--; d.shades++;
            Loot.item(f, "mulbineul", first ? 8 + stage * 2 : full ? 3 + stage : 1); d.won += (full ? 260 : 80) + stage * 40L; if (full) { Loot.item(f, "maek", 1 + stage / 2 + (first ? 2 : 0)); if (R.nextDouble() < .12 * stage) Loot.item(f, "gagin", 1); if (R.nextDouble() < .35) Loot.item(f, "yongjuk", 1); if (first || R.nextDouble() < .40 + .04 * stage) Loot.give(f, Relic.make(R, boss, Gear.Slot.values()[R.nextInt(5)], d.sect == null ? Sect.CHEONGSONG : d.sect, stage)); }
            Game.xp(f, (int) (Stats.xpNeed(60) * (full ? .10 : .04))); Quests.check(f); Quests.did(f, "shade", 1); f.dirty = true; Net.msg(f.p, "title", Net.o("a", stage + "단계를 넘었다", "b", time(sec) + (record ? " · 우물에 남은 가장 빠른 기록" : full ? "" : " · 남은 몫이 없어 조금만 얻었다"))); Game.save(d);
        }
    }
    static String time(int s) { return s / 60 + "분 " + s % 60 + "초"; }
    /** 유물 바꾸기. 다섯째 단계를 넘긴 상대의 것만 고를 수 있다. */
    static void trade(Fighter f, String b, String slot) { PlayerData d = f.d; if (Relic.of(b) == null || best(d, b) < 5) return; if (d.count("mulbineul") < Relic.PRICE) { Game.toast(f.p, "물비늘이 모자란다"); return; } if (d.bag.size() >= PlayerData.BAG) { Game.toast(f.p, "행낭이 찼다"); return; } d.add("mulbineul", -Relic.PRICE); Loot.give(f, Relic.make(R, b, Gear.Slot.valueOf(slot), d.sect == null ? Sect.CHEONGSONG : d.sect, best(d, b))); f.dirty = true; look(f, 0); }
    static void look(Fighter f, int page) {
        PlayerData d = f.d; WorldData w = Game.world; Week.turn(d); Week.turn(w); f.dirty = true; JsonObject rec = new JsonObject(); w.shade.forEach((k, m) -> rec.addProperty(k, m.stage + "단계 " + time(m.sec) + " · " + m.who)); JsonArray band = new JsonArray(); for (int i = 0; i < 5; i++) band.add(Net.o("from", 11 + i * 10, "rule", Week.RULE[Week.rule(11 + i * 10)])); JsonArray top = new JsonArray(), last = new JsonArray();
        w.climb.entrySet().stream().sorted((a, b) -> b.getValue() - a.getValue()).limit(6).forEach(e -> top.add(Net.o("n", e.getKey(), "f", e.getValue()))); w.lastTop.forEach((k, v) -> last.add(Net.o("n", k, "f", v))); Net.msg(f.p, "well", Net.o("page", page, "open", can(d), "rec", rec, "band", band, "top", top, "last", last, "left", Week.left(), "from", weekFrom(d)));
    }
}
