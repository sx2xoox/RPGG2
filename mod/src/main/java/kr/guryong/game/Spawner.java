package kr.guryong.game;

import java.util.*;
import kr.guryong.core.*;
import kr.guryong.entity.*;
import kr.guryong.world.*;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.*;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.*;

/** 사람 둘레에만 적을 채우고, 사람이 떠나면 거둔다. 마을 사람과 우두머리도 가까이 갈 때만 나타난다. */
public final class Spawner {
    static final Random R = new Random(); static final Map<String, Npc> NPCS = new HashMap<>(); static final Map<String, GMob> BOSS = new HashMap<>(); public static final int CAP = 14;
    /** 어디 가야 만나는지. 너른 들에 사는 것은 청하진에서 알맞게 떨어진 길목을 알려 준다. */
    public static BlockPos haunt(String mob, int lv) { for (var e : Foes.HOME.entrySet()) if (e.getValue().contains(mob)) { Region g = Region.valueOf(e.getKey()); if (g != Region.DEULPAN) return g == Region.CHEONGHA ? new BlockPos(g.x - 130, 80, g.z - 170) : new BlockPos(g.x, 80, g.z); double d = 250 + 115 * Math.max(0, lv - 1), a = Math.atan2(-1.1, -.7); return new BlockPos((int) (Region.CHEONGHA.x + Math.cos(a) * d), 80, (int) (Region.CHEONGHA.z + Math.sin(a) * d)); } return null; }
    /** 그 고을에 사는 것 하나. 정예는 열다섯에 하나꼴이고, 옅은 곳에서는 더 드물다. */
    public static String pick(Region g, int lv) { List<String> h = Foes.HOME.get(g.name()); boolean want = R.nextInt(lv < 4 ? 24 : 15) == 0; List<String> c = h.stream().filter(i -> Mobs.of(i).elite == want).toList(); return c.get(R.nextInt(c.size())); }
    public static Region region(ServerLevel l, double x, double z) { return Game.isTower(l) ? Region.TAPGOL : Game.isRift(l) ? Region.GWIMUN : Region.at(x, z); }
    /** 지역 수준. 들판은 청하진에서 멀수록 거칠어진다. */
    public static int levelAt(ServerLevel l, double x, double z) { Region g = region(l, x, z); if (g != Region.DEULPAN) return g.level; double d = Math.hypot(x - Region.CHEONGHA.x, z - Region.CHEONGHA.z); return (int) Math.min(26, 1 + Math.max(0, d - 240) / 115); }
    public static void reset() { NPCS.clear(); BOSS.clear(); }
    public static GMob spawn(ServerLevel l, String id, Vec3 at, int lv, double hp, boolean elite) { var t = Ents.MOBS.get(id); if (t == null) return null; elite |= Mobs.of(id).elite; GMob m = new GMob(t, l, Mobs.of(id)); m.snapTo(at.x, at.y, at.z, R.nextFloat() * 360, 0); m.setup(lv, hp, elite); return l.addFreshEntity(m) ? m : null; }
    static boolean safe(double x, double z) { Region g = Region.at(x, z); return g == Region.CHEONGHA && Math.hypot(x - g.x, z - g.z) < 175 || g == Region.NAKAN && Math.abs(x) < 158 && Math.abs(z + 130) < 148 || g == Region.TAPGOL && Math.hypot(x - g.x, z - g.z) < 60; }
    static boolean nearPeople(double x, double z, double r) { for (var e : Architect.get().marks.entrySet()) if ((e.getKey().startsWith("npc.") || e.getKey().startsWith("yong.")) && Math.hypot(e.getValue().getX() - x, e.getValue().getZ() - z) < r) return true; return false; }
    public static void tick(ServerLevel l) {
        long now = l.getGameTime(); if (Game.isTower(l)) return; List<ServerPlayer> ps = l.players().stream().filter(p -> !p.isSpectator() && Game.f(p) != null).toList(); if (now % 20 == 0) { places(l, ps); for (GMob m : l.getEntities(net.minecraft.world.level.entity.EntityTypeTest.forClass(GMob.class), x -> true)) { double d = 1e9; for (ServerPlayer p : ps) d = Math.min(d, p.distanceTo(m)); if (d > (m.def.boss ? 130 : 88)) { if (m.def.boss) BOSS.remove(m.def.id, m); m.discard(); } } }
        if (now % 15 != 0) return; for (ServerPlayer p : ps) {
            int n = l.getEntitiesOfClass(GMob.class, p.getBoundingBox().inflate(60, 40, 60)).size(); if (n >= CAP) continue; double a = R.nextDouble() * 6.28, r = 26 + R.nextDouble() * 26, x = p.getX() + Math.cos(a) * r, z = p.getZ() + Math.sin(a) * r; if (!Game.isRift(l) && (safe(x, z) || nearPeople(x, z, 26))) continue;
            Region g = region(l, x, z); int lv = Math.max(1, (Game.isRift(l) ? Rift.level(Game.f(p).d.riftTier) + Rift.depth(x, z) : levelAt(l, x, z)) + R.nextInt(3) - 1); String id = pick(g, lv); List<String> w = Quests.hunting(Game.f(p)); w.retainAll(Foes.HOME.get(g.name())); if (!w.isEmpty() && R.nextInt(100) < 45) id = w.get(R.nextInt(w.size())); Mobs.Def d = Mobs.of(id); boolean up = Game.isRift(l) && Rift.twist(Game.f(p), 5) && R.nextInt(5) == 0; int k = d.elite ? 1 : 1 + R.nextInt(Math.max(d.pack, d.hp < 1.2 ? 2 : 1));
            for (int i = 0; i < k; i++) { Vec3 v = stand(l, x + R.nextInt(5) - 2, z + R.nextInt(5) - 2, p.getY()); if (v == null) continue; GMob m = spawn(l, id, v, lv, 1, up && i == 0); if (m != null) { m.leash = 30; if (Game.isRift(l)) Rift.harden(m, Game.f(p)); } } }
    }
    static Vec3 stand(ServerLevel l, double x, double z, double nearY) { int bx = (int) Math.floor(x), bz = (int) Math.floor(z); if (!l.hasChunk(bx >> 4, bz >> 4)) return null; int y = l.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, bx, bz); BlockPos b = new BlockPos(bx, y, bz); if (!l.getFluidState(b.below()).isEmpty() || !l.getFluidState(b).isEmpty() || Math.abs(y - nearY) > 26) return null; if (!Game.isRift(l) && Architect.get().isReserved(bx, bz)) return null; if (!l.noCollision(new AABB(bx, y + .1, bz, bx + 1, y + 2.4, bz + 1))) return null; return new Vec3(bx + .5, y, bz + .5); }
    /** 이름 붙은 자리: 사람과 우두머리. */
    static void places(ServerLevel l, List<ServerPlayer> ps) {
        Map<String, BlockPos> marks = Game.marks(); for (var e : marks.entrySet()) {
            String k = e.getKey(); BlockPos b = e.getValue(); boolean n = k.startsWith("npc."), s = k.startsWith("boss."); if (!n && !s || (b.getX() > 5000) != Game.isRift(l)) continue; double d = 1e9; for (ServerPlayer p : ps) d = Math.min(d, Math.hypot(p.getX() - b.getX(), p.getZ() - b.getZ())); if (d > (s ? 62 : 72) || !l.hasChunk(b.getX() >> 4, b.getZ() >> 4)) { if (n && d > 110) { Npc o = NPCS.remove(k); if (o != null) o.discard(); } continue; } String id = k.substring(k.indexOf('.') + 1);
            if (n) { Npc o = NPCS.get(k); if (o != null && !o.isRemoved()) continue; NPCS.put(k, person(l, id, b, Story.npc(id) == null ? "idle" : Story.npc(id).pose, Story.npc(id) != null && Story.npc(id).walk)); }
            else { GMob o = BOSS.get(id); if (o != null && !o.isRemoved() || Game.world.bossAt.getOrDefault(id, 0L) > System.currentTimeMillis() || Mobs.of(id) == null) continue; Vec3 v = floor(l, b, Mobs.of(id).w + .3, Mobs.of(id).h); int lv = id.equals("munjigi") ? Math.max(20, ps.stream().mapToInt(p -> Rift.level(Game.f(p).d.riftTier)).max().orElse(20) + 4) : Mobs.of(id).level; GMob m = spawn(l, id, v, lv, 1, false); if (m != null) { m.leash = 30; if (Game.isRift(l)) ps.stream().map(Game::f).max(Comparator.comparingInt(f -> f.d.riftLayer)).ifPresent(f -> Rift.harden(m, f)); BOSS.put(id, m); } } }
        String[] towns = {"yong.cheongha", "yong.nakan", "yong.tapgol"}; for (int t = 0; t < 3; t++) { BlockPos c = marks.get(towns[t]); if (c == null || Game.isRift(l)) continue; boolean near = false; for (ServerPlayer p : ps) near |= Math.hypot(p.getX() - c.getX(), p.getZ() - c.getZ()) < 80; int max = t == 1 ? 9 : t == 0 ? 7 : 4; for (int i = 0; i < max; i++) { String k = "town" + t + "_" + i; Npc o = NPCS.get(k); if (!near) { if (o != null) { o.discard(); NPCS.remove(k); } continue; } if (o != null && !o.isRemoved()) continue; double a = i * 2.4 + t, r = 7 + i * 4; Vec3 v = null; for (int q = 0; q < 6 && v == null; q++) v = stand2(l, c.getX() + Math.cos(a + q) * r, c.getZ() + Math.sin(a + q) * r); if (v != null) NPCS.put(k, person(l, "town" + (i + t) % 6, BlockPos.containing(v), "idle", true)); } }
    }
    static Vec3 stand2(ServerLevel l, double x, double z) { int bx = (int) Math.floor(x), bz = (int) Math.floor(z); if (!l.hasChunk(bx >> 4, bz >> 4)) return null; int y = l.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, bx, bz); return Math.abs(y - Terrain.top(bx, bz)) > 1 || !l.getFluidState(new BlockPos(bx, y - 1, bz)).isEmpty() ? null : new Vec3(bx + .5, y, bz + .5); }
    /** 자리의 바닥. 막혀 있으면 가까운 빈자리를 찾는다. */
    static Vec3 floor(ServerLevel l, BlockPos b) { return floor(l, b, .7, 2); }
    static Vec3 floor(ServerLevel l, BlockPos b, double w, double h) { double e = w / 2; for (int r = 0; r < 9; r++) for (int dx = -r; dx <= r; dx++) for (int dz = -r; dz <= r; dz++) if (Math.max(Math.abs(dx), Math.abs(dz)) == r) for (int dy : new int[]{0, 1, -1, 2, -2, 3, -3}) { BlockPos q = b.offset(dx, dy, dz); if (!l.getBlockState(q.below()).getCollisionShape(l, q.below()).isEmpty() && l.getFluidState(q).isEmpty() && l.noCollision(new AABB(q.getX() + .5 - e, q.getY() + .15, q.getZ() + .5 - e, q.getX() + .5 + e, q.getY() + h, q.getZ() + .5 + e))) return new Vec3(q.getX() + .5, q.getY(), q.getZ() + .5); } return Vec3.atBottomCenterOf(b); }
    static Npc person(ServerLevel l, String who, BlockPos b, String pose, boolean walk) { Npc n = new Npc(Ents.NPC, l); Vec3 v = floor(l, b); n.home = BlockPos.containing(v); n.walks = walk; n.face = faceOut(l, n.home); n.set(who, pose); n.snapTo(v.x, v.y, v.z, n.face, 0); n.yBodyRot = n.yHeadRot = n.face; l.addFreshEntity(n); return n; }
    /** 벽을 등지고 트인 쪽을 본다. */
    static float faceOut(ServerLevel l, BlockPos b) { int best = -1; float f = 0; for (int i = 0; i < 8; i++) { double a = Math.toRadians(i * 45); int n = 0; while (n < 12 && l.getBlockState(BlockPos.containing(b.getX() + .5 - Math.sin(a) * n, b.getY() + 1, b.getZ() + .5 + Math.cos(a) * n)).getCollisionShape(l, b).isEmpty()) n++; if (n > best) { best = n; f = i * 45; } } return f; }
    public static GMob boss(String id) { GMob m = BOSS.get(id); return m == null || m.isRemoved() ? null : m; }
}
