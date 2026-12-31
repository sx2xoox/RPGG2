package kr.guryong.game;

import java.util.*;
import kr.guryong.core.*;
import kr.guryong.entity.GMob;
import kr.guryong.net.Net;
import kr.guryong.world.Region;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.*;
import net.minecraft.world.phys.Vec3;

/** 구룡탑. 끝이 없다. 층마다 무리나 우두머리가 나오고, 열 층마다 탑의 버릇이 하나씩 붙는다. */
public final class Tower {
    static final Tower[] ROOMS = new Tower[8]; static final Random R = new Random(); final int room; final List<Fighter> who = new ArrayList<>(); int floor, wait = 60, wave; final List<GMob> mobs = new ArrayList<>(); static final Region[] CLIMB = {Region.DEULPAN, Region.JUKRIM, Region.TAPGOL, Region.GWIHYEOL, Region.UNMONG, Region.NAKAN, Region.HONGYEOP, Region.MUYEONG, Region.BUKSEOL, Region.HEUKRYONG}; static final String[] RULE = {"", "불씨가 옮겨붙는다", "적이 더 빠르다", "적이 더 단단하다", "정예가 섞인다"};
    Tower(int r) { room = r; } BlockPos mid() { return new BlockPos(room * 256 + 8, 64, 8); }
    public static int level(int fl) { return 6 + fl * 2 / 3 + Math.max(0, fl - 60) / 3; }
    public static void enter(Fighter f, int from) { int fl = Math.max(1, Math.min(from, f.d.towerBest / 5 * 5 + 1)); for (int i = 0; i < 8; i++) if (ROOMS[i] == null) { Tower t = ROOMS[i] = new Tower(i); t.floor = fl - 1; t.who.add(f); if (f.party != null) for (Fighter x : f.party.near(f, 24)) if (!x.down() && !x.d.inRift) t.who.add(x); ServerLevel l = Game.server.getLevel(Game.TOWER); for (Fighter x : t.who) { x.stopChan(""); x.p.teleportTo(l, t.mid().getX() + .5 + R.nextInt(5) - 2, 64.1, 20, Set.of(), 180, 0, false); x.recalc(); x.hp = x.st.hp; x.dirty = true; } return; } Game.toast(f.p, "탑이 가득 찼다. 조금 뒤에 다시 와라"); }
    public static Tower of(Fighter f) { for (Tower t : ROOMS) if (t != null && t.who.contains(f)) return t; return null; }
    public static void leave(Fighter f, String why) { Tower t = of(f); if (t != null) t.who.remove(f); BlockPos b = Game.marks().get("npc.tapjigi"); Game.warp(f, Game.server.overworld(), b == null ? Game.marks().get("spawn") : b.offset(0, 0, 2)); f.recalc(); f.hp = Math.max(f.hp, f.st.hp * .5); if (!why.isEmpty()) Net.msg(f.p, "title", Net.o("a", why, "b", "가장 높이 오른 층 " + f.d.towerBest)); Net.msg(f.p, "tower", Net.o("floor", 0)); }
    public static void tickAll() { for (int i = 0; i < 8; i++) if (ROOMS[i] != null) { ROOMS[i].who.removeIf(f -> f.p.hasDisconnected() || !Game.isTower(f.p.level())); if (ROOMS[i].who.isEmpty()) { ROOMS[i].mobs.forEach(GMob::discard); ROOMS[i] = null; } else ROOMS[i].tick(); } }
    void tick() {
        mobs.removeIf(GMob::gone); if (!mobs.isEmpty()) return; if (wait > 0) { if (--wait == 0) next(); return; }
        if (floor > 0) { for (Fighter f : who) { if (f.down()) f.revive(); if (floor > f.d.towerBest) { f.d.towerBest = floor; if (floor % 5 == 0) { Loot.item(f, "maek", 1 + floor / 20); Loot.gear(f, level(floor), .8 + floor * .03 + f.st.luck, 1); } } Quests.at(f, "tower", floor); Game.xp(f, (int) (Stats.mobXp(level(floor), f.d.lv) * (floor % 5 == 0 ? 14 : 5))); f.d.won += 4 + floor; f.heal(f.st.hp * .3, true); f.dirty = true; Net.msg(f.p, "title", Net.o("a", floor + "층을 넘었다", "b", floor % 5 == 0 ? "탑지기에게 말하면 여기서부터 다시 오를 수 있다" : "잠시 뒤 다음 층이 열린다")); } }
        wait = 90;
    }
    void next() {
        floor++; ServerLevel l = Game.server.getLevel(Game.TOWER); int lv = level(floor), n = who.size(); String rule = floor > 10 ? RULE[1 + floor / 10 % 4] : ""; double hp = (1 + .55 * (n - 1)) * (rule.equals(RULE[3]) ? 1.35 : 1);
        for (Fighter f : who) { Net.msg(f.p, "title", Net.o("a", floor + "층", "b", rule)); Net.msg(f.p, "tower", Net.o("floor", floor, "rule", rule)); if (rule.equals(RULE[1])) f.burn(Stats.mobAtk(lv) * .06, 200); }
        if (floor % 5 == 0) { String[] b = {"gwakchil", "jukmang", "dukkeobi", "sangun", "muyeong", "baek", "munjigi"}; add(l, b[floor / 5 % b.length], lv, hp * .45, 0, false); } else { Region g = CLIMB[(floor + floor / 7) % CLIMB.length]; List<String> h = Foes.HOME.get(g.name()).stream().filter(i -> !Mobs.of(i).elite).toList(); String[] s = {h.get(R.nextInt(h.size())), h.get(R.nextInt(h.size()))}; int k = 4 + Math.min(4, floor / 12) + n; for (int i = 0; i < k; i++) add(l, s[i % 3 == 2 ? 1 : 0], lv, hp * .8, i + 1, rule.equals(RULE[4]) && i == 0); }
    }
    void add(ServerLevel l, String id, int lv, double hp, int i, boolean elite) { double a = i * 1.3 + floor, r = i == 0 ? 0 : 10; GMob m = Spawner.spawn(l, id, new Vec3(mid().getX() + .5 + Math.cos(a) * r, 64.1, 8.5 + Math.sin(a) * r), lv, hp, elite); if (m != null) { m.leash = 80; m.tag = "tower"; m.noLoot = floor % 5 != 0; m.provoke(who.get(i % who.size()).p); mobs.add(m); } }
}
