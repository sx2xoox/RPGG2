package kr.guryong.game;

import java.util.*;
import kr.guryong.core.*;
import kr.guryong.entity.GMob;
import kr.guryong.net.Net;
import kr.guryong.world.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.*;
import net.minecraft.world.phys.Vec3;

/** 귀문곡. 안에서 얻은 것은 향로를 다 태우고 나와야 내 것이 된다. */
public final class Rift {
    public static final int MINUTES = 14; public static final String[] TIER = {"얕은 골", "깊은 골", "바닥 없는 골"}; static final Map<String, Long> OPENED = new HashMap<>(); static final Random R = new Random();
    public static int level(int tier) { return switch (tier) { case 1 -> 26; case 2 -> 44; default -> 10; }; }
    /** 한가운데로 갈수록 거칠다. */
    public static int depth(double x, double z) { return (int) Math.max(0, (330 - Math.hypot(x - Region.GWIMUN.x, z - Region.GWIMUN.z)) / 55); }
    public static void enter(Fighter f, int tier) {
        if (f.d.inRift) return; int need = tier == 0 ? 8 : tier == 1 ? 24 : 40; if (f.d.lv < need) { Game.toast(f.p, TIER[tier] + "은 " + need + "성부터 들어갈 수 있다"); return; } if (tier > 0 && f.d.extracted < tier * 3) { Game.toast(f.p, "귀문곡에서 " + tier * 3 + "번은 살아 나와야 들여보내 준다"); return; }
        List<Fighter> g = new ArrayList<>(List.of(f)); if (f.party != null) for (Fighter x : f.party.near(f, 24)) if (!x.d.inRift && !x.down()) g.add(x); ServerLevel l = Game.server.getLevel(Game.RIFT); if (l == null) return; List<BlockPos> ex = exits(); BlockPos b = ex.get(R.nextInt(ex.size()));
        for (Fighter x : g) { x.d.inRift = true; x.d.riftTier = tier; x.d.riftEnd = System.currentTimeMillis() + MINUTES * 60000L; x.d.riftOut = ex.indexOf(b); x.stopChan(""); Vec3 v = Spawner.floor(l, b); x.p.teleportTo(l, v.x + R.nextInt(3) - 1, v.y + .1, v.z + R.nextInt(3) - 1, Set.of(), 0, 0, false); x.evade = 60; x.recalc(); x.hp = x.st.hp; x.dirty = true; Net.msg(x.p, "title", Net.o("a", "귀문곡", "b", TIER[tier] + " · 들어온 문은 닫혔다. 다른 향로를 찾아라")); }
    }
    static List<BlockPos> exits() { List<BlockPos> l = new ArrayList<>(); for (int i = 0; ; i++) { BlockPos b = Game.marks().get("exit." + i); if (b == null) return l; l.add(b); } }
    public static BlockPos exitNear(Fighter f, double r) { int i = 0; for (BlockPos b : exits()) { if (i != f.d.riftOut && b.distToCenterSqr(f.p.position()) < r * r) return b; i++; } return null; }
    public static String cacheNear(Fighter f, double r) { for (var e : Game.marks().entrySet()) if (e.getKey().startsWith("cache.") && e.getValue().distToCenterSqr(f.p.position()) < r * r && OPENED.getOrDefault(f.p.getUUID() + e.getKey(), 0L) < System.currentTimeMillis()) return e.getKey(); return null; }
    public static void burn(Fighter f) { Game.toast(f.p, "향이 피어오른다. 다 탈 때까지 버텨라"); BlockPos b = exitNear(f, 5); ServerLevel l = f.p.level(); f.channel("향로", "귀환 향이 타는 중", 220, () -> { List<Fighter> out = new ArrayList<>(List.of(f)); if (f.party != null) for (Fighter x : f.party.near(f, 9)) if (x.d.inRift && !x.down()) out.add(x); out.forEach(Rift::success); }); for (int i = 0; i < 4 + f.d.riftTier; i++) { Vec3 v = Spawner.stand(l, f.p.getX() + Math.cos(i * 1.6) * 15, f.p.getZ() + Math.sin(i * 1.6) * 15, f.p.getY()); if (v != null) { GMob m = Spawner.spawn(l, Spawner.pick(kr.guryong.world.Region.GWIMUN, 1), v, level(f.d.riftTier) + depth(f.p.getX(), f.p.getZ()), .8, false); if (m != null) { m.leash = 60; m.provoke(f.p); } } } }
    public static void open(Fighter f, String c) { f.channel("상자", "낡은 궤를 여는 중", 50, () -> { OPENED.put(f.p.getUUID() + c, System.currentTimeMillis() + MINUTES * 60000L); BlockPos b = Game.marks().get(c); int lv = level(f.d.riftTier) + depth(b.getX(), b.getZ()); double luck = 1.2 + f.d.riftTier * .8 + f.st.luck; Net.at(f.p, "cache", 0, 0, 0, 0, 0xc9a24a, ""); Loot.gear(f, lv, luck, 1); String[][] t = {{"jongi", "yeongji", "eunpyeon", "cheongdong"}, {"gwihwa", "hanok", "hyeoncheol", "honbul"}, {"gwihwa", "maek", "hanok", "gapgak"}}; for (int i = 0; i < 2; i++) Loot.item(f, t[f.d.riftTier][R.nextInt(4)], 1 + R.nextInt(3)); if (R.nextDouble() < .1 + .08 * f.d.riftTier) Loot.item(f, "yongjuk", 1); }); }
    static void success(Fighter f) { PlayerData d = f.d; int n = d.riftBag.size(); for (var e : d.riftItems.entrySet()) { d.add(e.getKey(), e.getValue()); n += e.getValue(); } for (Gear g : d.riftBag) if (d.bag.size() < PlayerData.BAG) d.bag.add(g); else d.won += Loot.price(g); d.extracted++; out(f); Quests.did(f, "extract", 1); Game.xp(f, (int) (Stats.xpNeed(d.lv) * .12)); Net.msg(f.p, "title", Net.o("a", "살아 나왔다", "b", n == 0 ? "빈손이지만 몸은 성하다" : "들고 나온 것 " + n + "점")); }
    public static void fail(Fighter f) { int n = f.d.riftBag.size() + f.d.riftItems.size(); out(f); Net.msg(f.p, "title", Net.o("a", "귀문에 두고 왔다", "b", n == 0 ? "잃은 것은 없다" : "주운 것 " + n + "가지를 잃었다")); }
    static void out(Fighter f) { f.d.inRift = false; f.d.riftBag.clear(); f.d.riftItems.clear(); f.chan = null; Net.msg(f.p, "chan", Net.o("t", 0)); BlockPos b = Game.marks().get("npc.noin"); ServerLevel l = Game.server.overworld(); Game.warp(f, l, b == null ? Game.marks().get("spawn") : b.offset(2, 0, 2)); f.recalc(); f.hp = f.st.hp; f.dirty = true; Game.save(f.d); }
    public static void tick(Fighter f) { if (!f.d.inRift || f.statT % 20 != 0) return; if (!Game.isRift(f.p.level())) { fail(f); return; } long left = f.d.riftEnd - System.currentTimeMillis(); if (left < 0) { Combat.raw(f.p, f.st.hp * .07, "burn"); if (f.statT % 100 == 0) Game.toast(f.p, "귀문이 닫혔다. 어서 향로를 찾아라"); } if (Math.hypot(f.p.getX() - Region.GWIMUN.x, f.p.getZ() - Region.GWIMUN.z) > 400) { BlockPos b = exits().get(f.d.riftOut); Game.warp(f, f.p.level(), b); } }
}
