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
public class Tower {
    static final Tower[] ROOMS = new Tower[8]; static final Random R = new Random(); final int room; final List<Fighter> who = new ArrayList<>(); int floor, wait = 60; final List<GMob> mobs = new ArrayList<>(); static final Region[] CLIMB = {Region.DEULPAN, Region.JUKRIM, Region.TAPGOL, Region.GWIHYEOL, Region.UNMONG, Region.NAKAN, Region.HONGYEOP, Region.MUYEONG, Region.BUKSEOL, Region.HEUKRYONG};
    Tower(int r) { room = r; } BlockPos mid() { return new BlockPos(room * 256 + 8, 64, 8); }
    static int raw(int fl) { return 6 + fl * 2 / 3 + Math.max(0, fl - 60) / 3; }
    /** 예순둘을 넘는 층은 적의 수준 대신 적의 힘이 오른다. */
    public static int level(int fl) { return Math.min(62, raw(fl)); } static double over(int fl) { return Math.max(0, raw(fl) - 62); }
    /** 이 주의 탑은 가장 높은 층에서 스무 층 아래부터 오른다. */
    static int weekFrom(PlayerData d) { return Math.max(1, (d.towerBest - 20) / 5 * 5 + 1); }
    static boolean open(Fighter f, java.util.function.IntFunction<Tower> make) { if (of(f) != null || f.d.inRift) return false; for (int i = 0; i < 8; i++) if (ROOMS[i] == null) { Tower t = ROOMS[i] = make.apply(i); t.who.add(f); if (f.party != null) for (Fighter x : f.party.near(f, 24)) if (!x.down() && !x.d.inRift && of(x) == null) t.who.add(x); ServerLevel l = Game.server.getLevel(Game.TOWER); for (Fighter x : t.who) { x.stopChan(""); t.put(x, l, t.who.indexOf(x)); x.recalc(); x.hp = x.st.hp; x.dirty = true; } return true; } Game.toast(f.p, "탑이 가득 찼다. 조금 뒤에 다시 와라"); return false; }
    public static void enter(Fighter f, int from) { int fl = Math.max(1, Math.min(from, f.d.towerBest / 5 * 5 + 1)); open(f, i -> { Tower t = new Tower(i); t.floor = fl - 1; return t; }); }
    public static Tower of(Fighter f) { for (Tower t : ROOMS) if (t != null && t.who.contains(f)) return t; return null; }
    void put(Fighter f, ServerLevel l, int i) { f.p.teleportTo(l, mid().getX() + .5 + R.nextInt(5) - 2, 64.1, 20, Set.of(), 180, 0, false); } String lost() { return "탑에서 밀려났다"; }
    String label() { return "가장 높이 오른 층"; }
    public static void leave(Fighter f, String why) { Tower t = of(f); if (t != null) t.who.remove(f); BlockPos b = Game.marks().get("npc.tapjigi"); Game.warp(f, Game.server.overworld(), b == null ? Game.marks().get("spawn") : b.offset(0, 0, 2)); f.recalc(); f.hp = Math.max(f.hp, f.st.hp * .5); if (!why.isEmpty()) Net.msg(f.p, "title", Net.o("a", why, "b", t instanceof Shade || t instanceof Deep ? t.label() : "가장 높이 오른 층 " + f.d.towerBest)); Net.msg(f.p, "tower", Net.o("floor", 0)); Game.bossOff(f); }
    void clean() { ServerLevel l = Game.server.getLevel(Game.TOWER); for (GMob m : l.getEntitiesOfClass(GMob.class, new net.minecraft.world.phys.AABB(mid()).inflate(60))) if (!m.gone()) m.discard(); }
    public static void tickAll() { for (int i = 0; i < 8; i++) if (ROOMS[i] != null) { Tower t = ROOMS[i]; t.who.removeIf(f -> f.p.hasDisconnected() || !Game.isTower(f.p.level())); if (t.who.isEmpty()) { t.mobs.forEach(GMob::discard); t.clean(); ROOMS[i] = null; } else t.tick(); } }
    int rule() { return this instanceof Shade ? -1 : Week.rule(floor); } double mend() { return rule() == 4 ? .5 : 1; } double breath() { return rule() == 7 ? .55 : 1; }
    void tick() {
        if (rule() == 5) for (GMob m : mobs) if (m.gone() && !m.def.boss) Combat.pool((ServerLevel) m.level(), m.position(), 2.6, 120, Stats.mobAtk(level(floor)) * .35, 0x7a9a4a, false);
        if (rule() == 6 && !mobs.isEmpty()) for (Fighter f : who) if (f.statT % 20 == 0 && Math.hypot(f.p.getX() - mid().getX() - .5, f.p.getZ() - 8.5) > 11) Combat.raw(f.p, f.st.hp * .05, "burn");
        mobs.removeIf(GMob::gone); if (!mobs.isEmpty()) return; if (wait > 0) { if (--wait == 0) next(); return; }
        if (floor > 0) cleared(); else wait = 1;
    }
    void cleared() {
        Week.turn(Game.world); for (Fighter f : who) {
            PlayerData d = f.d; if (f.down()) f.revive(); Week.turn(d); d.weekTop = Math.max(d.weekTop, floor); if (d.weekTop > Game.world.climb.getOrDefault(d.name, 0)) Game.world.climb.put(d.name, d.weekTop);
            if (floor > d.towerBest) { d.towerBest = floor; if (floor % 5 == 0) { Loot.item(f, "maek", 1 + floor / 20); Loot.gear(f, level(floor), .8 + floor * .03 + f.st.luck, 1); } }
            boolean week = floor % 5 == 0 && floor > 10 && d.weekGot.add(floor); if (week) { Loot.item(f, "maek", 1 + floor / 15); if (floor % 10 == 0) Loot.item(f, "gagin", 1 + floor / 50); if (floor >= 50) Loot.item(f, "mulbineul", floor / 25); }
            Quests.check(f); Quests.did(f, "floor", 1); Game.xp(f, (int) (Stats.mobXp(level(floor), d.lv) * (floor % 5 == 0 ? 14 : 5))); d.won += 4 + floor; f.heal(f.st.hp * .3, true); f.dirty = true; Net.msg(f.p, "title", Net.o("a", floor + "층을 넘었다", "b", week ? "이 주의 몫을 받았다" : floor % 5 == 0 ? "탑지기에게 말하면 여기서부터 다시 오를 수 있다" : "잠시 뒤 다음 층이 열린다"));
        }
        wait = 90;
    }
    void next() {
        floor++; ServerLevel l = Game.server.getLevel(Game.TOWER); int lv = level(floor), n = who.size(), r = rule(); String rule = r < 0 ? "" : Week.RULE[r]; boolean peak = floor % 60 == 0; if (peak) lv = 60; double hp = (1 + .55 * (n - 1)) * (r == 2 ? 1.35 : 1) * (1 + .05 * over(floor));
        for (Fighter f : who) { Net.msg(f.p, "title", Net.o("a", floor + "층", "b", rule)); Net.msg(f.p, "tower", Net.o("name", floor + "층", "rule", rule)); if (r == 0) f.burn(Stats.mobAtk(lv) * .06, 200); }
        if (peak) add(l, "mumyeong", lv, hp, 0, false); else if (floor % 5 == 0) { String[] b = {"gwakchil", "heosudaejang", "jukmang", "haetae", "dukkeobi", "sangyeo", "sangun", "macheonung", "muyeong", "munjigi", "baek"}; add(l, b[floor / 5 % b.length], lv, hp * .45, 0, false); } else { Region g = CLIMB[(floor + floor / 7) % CLIMB.length]; List<String> h = Foes.HOME.get(g.name()).stream().filter(i -> !Mobs.of(i).elite).toList(); String[] s = {h.get(R.nextInt(h.size())), h.get(R.nextInt(h.size()))}; int k = 4 + Math.min(4, floor / 12) + n; for (int i = 0; i < k; i++) add(l, s[i % 3 == 2 ? 1 : 0], lv, hp * .8, i + 1, r == 3 && i == 0); }
        for (GMob m : mobs) { m.might *= 1 + .035 * over(floor); if (r == 1) m.quick = .78; if (r == 8) m.chill = true; if (r == 9) m.echo = true; }
    }
    GMob add(ServerLevel l, String id, int lv, double hp, int i, boolean elite) { double a = i * 1.3 + floor, r = i == 0 ? 0 : 10; GMob m = Spawner.spawn(l, id, new Vec3(mid().getX() + .5 + Math.cos(a) * r, 64.1, mid().getZ() + .5 + Math.sin(a) * r), lv, hp, elite); if (m != null) { m.leash = 80; m.tag = "tower"; if (this instanceof Shade) m.flag(GMob.SHADE, true); m.noLoot = floor % 5 != 0; m.provoke(who.get(i % who.size()).p); mobs.add(m); } return m; }
}
