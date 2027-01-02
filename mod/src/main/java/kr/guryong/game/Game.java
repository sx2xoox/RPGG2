package kr.guryong.game;

import com.google.gson.*;
import java.io.IOException;
import java.nio.file.*;
import java.util.*;
import kr.guryong.Guryong;
import kr.guryong.block.GBlocks;
import kr.guryong.core.*;
import kr.guryong.entity.*;
import kr.guryong.net.Net;
import kr.guryong.world.*;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.*;
import net.fabricmc.fabric.api.networking.v1.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.*;
import net.minecraft.tags.*;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.level.*;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.storage.LevelResource;
import net.minecraft.world.phys.*;

/** 서버 쪽 중심. 들어오고 나가는 사람, 매 틱 돌아가는 일, 화면에서 온 부탁을 처리한다. */
public final class Game {
    public static final ResourceKey<Level> RIFT = ResourceKey.create(Registries.DIMENSION, Guryong.id("gwimun")), TOWER = ResourceKey.create(Registries.DIMENSION, Guryong.id("tap"));
    public static MinecraftServer server; public static WorldData world = new WorldData(); static final Map<UUID, Fighter> F = new LinkedHashMap<>(); static Map<String, BlockPos> marks; static final Random R = new Random(); static long tick;
    public static boolean isRift(Level l) { return l.dimension() == RIFT; } public static boolean isTower(Level l) { return l.dimension() == TOWER; } public static Collection<Fighter> all() { return F.values(); } public static Fighter f(ServerPlayer p) { return F.get(p.getUUID()); }
    public static Map<String, BlockPos> marks() { if (marks == null) { Map<String, BlockPos> m = new LinkedHashMap<>(Architect.get().marks); if (m.containsKey("npc.daesang")) m.putIfAbsent("npc.baekn", m.get("npc.daesang").offset(6, 0, 4)); if (m.containsKey("npc.dohyang")) m.putIfAbsent("npc.seomun", m.get("npc.dohyang").offset(3, 0, -3)); marks = m; } return marks; }
    static Path dir() { return server.getWorldPath(LevelResource.ROOT).resolve("guryong"); }
    static <T> T read(Path p, Class<T> c) { for (Path q : new Path[]{p, p.resolveSibling(p.getFileName() + ".bak")}) if (Files.exists(q)) try { T t = Net.G.fromJson(Files.readString(q), c); if (t != null) return t; } catch (Exception e) { Guryong.LOG.error("기록을 읽지 못했다: {}", q, e); } return null; }
    static void write(Path p, Object o) { try { Files.createDirectories(p.getParent()); Path t = p.resolveSibling(p.getFileName() + ".tmp"); Files.writeString(t, Net.G.toJson(o)); if (Files.exists(p)) Files.move(p, p.resolveSibling(p.getFileName() + ".bak"), StandardCopyOption.REPLACE_EXISTING); Files.move(t, p, StandardCopyOption.REPLACE_EXISTING); } catch (IOException e) { Guryong.LOG.error("기록을 쓰지 못했다: {}", p, e); } }
    public static void save(PlayerData d) { if (server != null && !d.uid.isEmpty()) write(dir().resolve("players/" + d.uid + ".json"), d); } static void saveAll() { for (Fighter f : all()) { f.d.hp = f.hp; f.d.qi = f.qi; save(f.d); } write(dir().resolve("world.json"), world); }

    public static void init() {
        ServerLifecycleEvents.SERVER_STARTED.register(s -> { server = s; trimmed.clear(); F.clear(); Combat.clear(); Spawner.reset(); Happen.clear(); Arrays.fill(Tower.ROOMS, null); WorldData w = read(dir().resolve("world.json"), WorldData.class); world = w == null ? new WorldData() : w; if (s.overworld().getChunkSource().getGenerator() instanceof GanghoGenerator) rules(s); });
        ServerLifecycleEvents.SERVER_STOPPING.register(s -> { saveAll(); F.clear(); });
        ServerPlayConnectionEvents.JOIN.register((h, sender, s) -> join(h.getPlayer())); ServerPlayConnectionEvents.DISCONNECT.register((h, s) -> quit(h.getPlayer()));
        ServerTickEvents.END_SERVER_TICK.register(s -> tick());
        ServerPlayNetworking.registerGlobalReceiver(Net.Act.T, (a, c) -> act(c.player(), a)); ServerPlayNetworking.registerGlobalReceiver(Net.Msg.T, (m, c) -> { Fighter f = f(c.player()); if (f != null) try { Desk.handle(f, m.op(), m.json()); } catch (RuntimeException e) { Guryong.LOG.warn("잘못된 부탁 {}: {}", m.op(), e.toString()); } });
        ServerLivingEntityEvents.ALLOW_DAMAGE.register((e, src, amt) -> { if (!(e instanceof ServerPlayer p)) return true; Fighter f = f(p); if (f == null || p.isCreative()) return true; if (src.is(DamageTypes.FELL_OUT_OF_WORLD)) { die(f); return false; } if (src.is(DamageTypes.GENERIC_KILL)) { f.hp = 0; die(f); return false; } if (src.is(DamageTypes.IN_WALL)) return false; if (src.is(DamageTypeTags.IS_FALL)) { double h = amt; if (h > 18) Combat.raw(p, f.st.hp * Math.min(.6, (h - 18) * .02), "hurt"); return false; } if (src.getEntity() != null) return false; if (p.tickCount % 10 == 0) Combat.raw(p, f.st.hp * Math.min(.25, amt / 20 * .6), "burn"); return false; });
    }
    static void rules(MinecraftServer s) {
        var g = s.getGameRules(); g.set(GameRules.SPAWN_MOBS, false, s); g.set(GameRules.SPAWN_MONSTERS, false, s); g.set(GameRules.SPAWN_PATROLS, false, s); g.set(GameRules.SPAWN_PHANTOMS, false, s); g.set(GameRules.SPAWN_WANDERING_TRADERS, false, s); g.set(GameRules.KEEP_INVENTORY, true, s); g.set(GameRules.MOB_GRIEFING, false, s); g.set(GameRules.FIRE_SPREAD_RADIUS_AROUND_PLAYER, 0, s); g.set(GameRules.RANDOM_TICK_SPEED, 0, s); g.set(GameRules.IMMEDIATE_RESPAWN, true, s); g.set(GameRules.SHOW_ADVANCEMENT_MESSAGES, false, s); g.set(GameRules.LOCATOR_BAR, false, s); g.set(GameRules.NATURAL_HEALTH_REGENERATION, false, s); g.set(GameRules.PLAYER_MOVEMENT_CHECK, false, s); g.set(GameRules.RAIDS, false, s); g.set(GameRules.PVP, false, s);
        var b = s.overworld().getWorldBorder(); b.setCenter(0, 0); b.setSize(4300); Architect.get();
    }
    static void join(ServerPlayer p) {
        PlayerData d = read(dir().resolve("players/" + p.getUUID() + ".json"), PlayerData.class); if (d == null) d = new PlayerData(); d.uid = p.getUUID().toString(); d.name = p.getGameProfile().name(); for (Craft.Job j : Craft.Job.values()) d.job(j); Fighter f = new Fighter(p, d); F.put(p.getUUID(), f); world.seen.put(d.uid, System.currentTimeMillis()); p.setInvisible(false);
        if (!(server.overworld().getChunkSource().getGenerator() instanceof GanghoGenerator)) return; if (!p.isCreative() && !p.isSpectator()) p.setGameMode(GameType.ADVENTURE); if (!d.started) warp(f, server.overworld(), marks().get("npc.dallae").offset(1, 0, 2)); else if (d.inRift && !isRift(p.level())) Rift.fail(f); else if (isTower(p.level())) Tower.leave(f, "");
    }
    static void quit(ServerPlayer p) { Fighter f = F.get(p.getUUID()); if (f == null || f.p != p) return; F.remove(p.getUUID()); Party.leave(f); f.d.hp = f.down() ? 1 : f.hp; f.d.qi = f.qi; save(f.d); }
    public static void warp(Fighter f, ServerLevel l, BlockPos b) { Vec3 v = l.hasChunk(b.getX() >> 4, b.getZ() >> 4) || l.getChunk(b) != null ? Spawner.floor(l, b) : Vec3.atBottomCenterOf(b); f.stopChan(""); f.p.fallDistance = 0; f.p.teleportTo(l, v.x, v.y + .05, v.z, Set.of(), f.p.getYRot(), 0, false); f.evade = 40; }
    public static void toast(ServerPlayer p, String s) { Net.msg(p, "toast", Net.o("t", s)); }
    static void act(ServerPlayer p, Net.Act a) { Fighter f = f(p); if (f == null || p.isSpectator()) return; switch (a.op()) { case Net.BASIC -> f.use(0, a.yaw(), a.pitch()); case Net.SKILL -> f.use(a.a(), a.yaw(), a.pitch()); case Net.DASH -> f.dash(a.yaw()); case Net.JUMP -> f.airJump(); case Net.USE -> { if (System.currentTimeMillis() - f.lastUse < 180) return; f.lastUse = System.currentTimeMillis(); Desk.use(f); } case Net.EAT -> { if (a.a() >= 0 && a.a() < 3) Desk.eat(f, f.d.quick[a.a()]); } default -> {} } }
    static void tick() {
        if (server == null) return; tick++; Combat.tick(); Tower.tickAll(); for (ServerLevel l : server.getAllLevels()) if (l == server.overworld() ? l.getChunkSource().getGenerator() instanceof GanghoGenerator : isRift(l)) { Spawner.tick(l); if (l == server.overworld()) Happen.tick(l); }
        for (Fighter f : new ArrayList<>(all())) { ServerPlayer p = f.p; if (p.isRemoved() && !p.hasDisconnected()) { ServerPlayer n = server.getPlayerList().getPlayer(p.getUUID()); if (n != null && n != p) { Fighter g = new Fighter(n, f.d); g.hp = g.st.hp; F.put(n.getUUID(), g); continue; } } if (f.dead) fallen(f); f.tick(); Rift.tick(f); f.d.played++; if (tick % 20 == 0) { p.getFoodData().setFoodLevel(20); p.setHealth(p.getMaxHealth()); region(f); Quests.check(f); if (world.stage >= 2 && f.combat == 0 && !f.down()) f.hp = Math.min(f.st.hp, f.hp + f.st.hp * .012); } if (tick % 4 == 0) state(f); if (tick % 6 == 0) hint(f); if (f.dirty && tick % 5 == 0) { f.dirty = false; sync(f); } }
        if (tick % 1200 == 0) { Week.turn(world); saveAll(); }
    }
    static void region(Fighter f) {
        Region g = Spawner.region(f.p.level(), f.p.getX(), f.p.getZ()); if (!g.ko.equals(f.region)) { boolean first = f.region.isEmpty(); f.region = g.ko; if (g != Region.DEULPAN || !first) Net.msg(f.p, "region", Net.o("a", isTower(f.p.level()) ? "구룡탑" : g.ko, "b", isTower(f.p.level()) ? "층마다 다른 것이 산다" : g.sub, "lv", Spawner.levelAt(f.p.level(), f.p.getX(), f.p.getZ()))); if (f.d.seen.add(g.name()) && g != Region.DEULPAN) xp(f, (int) (Stats.xpNeed(Math.min(f.d.lv, g.level)) * .12)); f.recalc(); }
        if (f.p.level() == server.overworld()) for (var e : marks().entrySet()) if (e.getKey().startsWith("yong.") && e.getValue().distToCenterSqr(f.p.position()) < 90) { String k = e.getKey().substring(5); trim(server.overworld(), e.getValue()); if (f.d.yong.add(k)) { Net.msg(f.p, "title", Net.o("a", yongName(k), "b", "용맥 비석이 손길을 기억한다")); f.dirty = true; } f.d.lastYong = k; }
        if (!f.d.pyoTo.isEmpty() && f.statT % 7 == 0) Desk.ambush(f);
    }
    public static String yongName(String k) { for (Region g : Region.values()) if (g.name().equalsIgnoreCase(k)) return g.ko; Sect s = Sect.of(k); return s != null ? s.ko : k; }
    static void state(Fighter f) {
        JsonArray cd = new JsonArray(); for (int i = 1; i < 5; i++) cd.add(f.cd[i]); JsonArray pt = new JsonArray(); if (f.party != null) for (Fighter x : f.party.who) if (x != f) pt.add(Net.o("n", x.d.name, "lv", x.d.lv, "hp", Math.round(x.hp), "m", Math.round(x.st.hp), "x", (int) x.p.getX(), "z", (int) x.p.getZ(), "same", x.p.level() == f.p.level(), "sect", x.d.sect == null ? "" : x.d.sect.name(), "down", x.down()));
        JsonObject o = Net.o("hp", Math.round(f.hp), "max", Math.round(f.st.hp), "qi", (int) f.qi, "gi", (int) f.gise, "sh", Math.round(f.shield), "cd", cd, "ch", f.charges, "pt", pt, "lv", f.effLv, "bt", f.combat > 0 ? 1 : 0, "hide", f.hideT, "buff", f.buffT); if (f.d.inRift) { o.addProperty("rift", Math.max(0, (f.d.riftEnd - System.currentTimeMillis()) / 1000)); o.addProperty("rn", f.d.riftBag.size() + f.d.riftItems.size()); if (!f.d.riftTwist.isEmpty()) o.addProperty("tw", String.join(" · ", f.d.riftTwist.stream().map(i -> Rift.TWIST[i]).toList())); } if (f.down()) o.addProperty("down", f.downT); Net.msg(f.p, "st", o);
    }
    static void hint(Fighter f) { Desk.Use u = f.down() || f.chan != null ? null : Desk.find(f); String h = u == null ? "" : u.label(); if (!h.equals(f.hint)) { f.hint = h; Net.msg(f.p, "hint", Net.o("t", h)); } }
    static void sync(Fighter f) {
        JsonObject o = Net.G.toJsonTree(f.d).getAsJsonObject(); o.add("marks", Quests.marks(f)); o.addProperty("need", f.d.lv >= Stats.CAP ? Stats.xpNeed(Stats.CAP) / 2 : Stats.xpNeed(f.d.lv)); o.add("stats", Net.G.toJsonTree(Stats.of(f.d.sect, f.d.lv, f.d.realm, f.d.on.values()))); JsonObject w = new JsonObject(); for (String q : f.d.active.keySet()) { Story.Quest z = Story.Q.get(q); BlockPos b = z == null ? null : Quests.where(f, z); if (b != null) w.add(q, Net.G.toJsonTree(new int[]{b.getX(), b.getY(), b.getZ()})); } o.add("where", w); o.addProperty("stage", world.stage); JsonObject y = new JsonObject(); for (var e : marks().entrySet()) if (e.getKey().startsWith("yong.") && e.getValue().getX() < 5000) y.add(e.getKey().substring(5), Net.G.toJsonTree(new int[]{e.getValue().getX(), e.getValue().getY(), e.getValue().getZ()})); o.add("yongAt", y); if (!f.d.pyoTo.isEmpty()) { BlockPos b = marks().get("npc." + f.d.pyoTo); o.add("pyoAt", Net.G.toJsonTree(new int[]{b.getX(), b.getY(), b.getZ()})); } Net.msg(f.p, "pd", o);
        Net.near(f.p.level(), f.p.getX(), f.p.getY(), f.p.getZ(), 128, new Net.Fx("sect", f.p.getId(), 0, 0, 0, 0, 0, 0, 0, f.d.lv, 0, f.d.sect == null ? "" : f.d.sect.name()));
        for (Fighter x : all()) if (x != f && x.p.level() == f.p.level()) Net.fx(f.p, new Net.Fx("sect", x.p.getId(), 0, 0, 0, 0, 0, 0, 0, x.d.lv, 0, x.d.sect == null ? "" : x.d.sect.name()));
    }
    public static void xp(Fighter f, int n) {
        PlayerData d = f.d; if (d.lv >= Stats.CAP) { insight(f, n); return; } double m = 1 + (d.lv < world.topLv - 3 ? .35 : 0) + (f.on("domijjim") ? .1 : 0) + (world.stage >= 5 ? .05 : 0); d.xp += Math.round(n * m); boolean up = false; while (d.lv < Stats.CAP && d.xp >= Stats.xpNeed(d.lv)) { d.xp -= Stats.xpNeed(d.lv); d.lv++; up = true; } f.dirty = true;
        if (up) { f.recalc(); f.hp = f.st.hp; f.qi = 100; world.topLv = Math.max(world.topLv, d.lv); Net.at(f.p, "levelup", d.lv, 0, 0, 0, 0xc9a24a, ""); String s = ""; if (d.sect != null) for (int i = 1; i < 6; i++) if (Skills.at(d.sect, i, 0).level == d.lv) s = Skills.at(d.sect, i, 0).ko + "을(를) 익혔다"; Net.msg(f.p, "title", Net.o("a", d.lv + "성", "b", s, "k", "level")); }
    }
    /** 예순에 이른 뒤의 경험은 맥석으로 여문다. */
    static void insight(Fighter f, int n) { PlayerData d = f.d; d.xp += Math.round(n * (1 + (f.on("domijjim") ? .1 : 0) + (world.stage >= 5 ? .05 : 0))); long need = Stats.xpNeed(Stats.CAP) / 2; while (d.xp >= need) { d.xp -= need; d.insight++; d.add("maek", 1); Net.msg(f.p, "loot", Net.o("id", "maek", "n", 1, "rift", false)); if (d.insight % 10 == 1) toast(f.p, "쌓인 경험이 맥석으로 여물었다"); } f.dirty = true; }
    static void bossOff(Fighter f) { Net.msg(f.p, "boss", Net.o("id", 0, "n", "", "t", "")); }
    public static void mobDead(GMob m, ServerPlayer by) {
        ServerLevel l = (ServerLevel) m.level(); for (Fighter f : all()) { if (f.p.level() != l || f.p.distanceTo(m) > 60) continue; boolean hit = m.dealt.containsKey(f.p.getUUID()); if (!hit && f.party != null) for (Fighter x : f.party.who) hit |= m.dealt.containsKey(x.p.getUUID()); if (!hit) continue;
            int n = f.party == null ? 1 : f.party.near(f, 60).size() + 1; if (!m.noLoot) { xp(f, (int) Math.max(1, Stats.mobXp(m.lv(), f.lv()) * m.def.xp * (m.elite() ? 3 : 1) * (n > 1 ? .75 + .05 * n : 1))); Loot.drop(f, m); f.d.kills.merge(m.def.id, 1, Integer::sum); } if (m.def.boss) { boolean first = f.d.beat.add(m.def.id) && f.d.kills.getOrDefault(m.def.id, 0) <= 1; f.d.lost.remove(m.def.id); Net.msg(f.p, "fell", Net.o("id", m.getId(), "n", m.def.ko, "t", m.def.title, "sec", Math.max(1, (m.tickCount - m.since) / 20), "first", first && !m.has(GMob.SHADE) ? 1 : 0)); } Quests.killed(f, m.def.id, m.def.boss && !m.tag.equals("tower")); f.gise = Math.min(100, f.gise + 3); f.dirty = true; }
        if (m.def.id.equals("mumyeong") && m.tag.equals("tower") && !m.has(GMob.SHADE)) Net.near(l, m.getX(), m.getY(), m.getZ(), 48, new Net.Fx("say", m.getId(), 0, 0, 0, 0, 0, 0, 0, 160, 0, m.def.outro));
        if (m.def.boss && !m.tag.equals("tower")) { world.bossAt.put(m.def.id, System.currentTimeMillis() + 8 * 60000); bossMsg(m, false); if (!m.def.outro.isEmpty()) Net.near(l, m.getX(), m.getY(), m.getZ(), 48, new Net.Fx("say", m.getId(), 0, 0, 0, 0, 0, 0, 0, 120, 0, m.def.outro)); for (GMob a : Combat.mobs(l, m.position(), 60)) if (a.tag.equals("add:" + m.getId())) a.discard(); }
    }
    public static void bossStart(GMob m) { ServerLevel l = (ServerLevel) m.level(); int n = 0; for (ServerPlayer p : l.players()) if (p.distanceTo(m) < 48 && f(p) != null) n++; if (!m.tag.equals("tower")) m.crowd(n); m.since = m.tickCount; bossMsg(m, true); if (!m.tag.equals("tower")) { Net.at(m, "atk", 20, 34, 0, 0, 0, m.def.cry); Net.at(m, "enter", 0, 0, 0, 50, 0xb8322a, ""); } if (!m.def.intro.isEmpty() && !m.has(GMob.SHADE)) Net.near(l, m.getX(), m.getY(), m.getZ(), 48, new Net.Fx("say", m.getId(), 0, 0, 0, 0, 0, 0, 0, 80, 0, m.def.intro)); }
    public static void bossReset(GMob m) { bossMsg(m, false); } static void bossMsg(GMob m, boolean on) { for (ServerPlayer p : ((ServerLevel) m.level()).players()) if (p.distanceTo(m) < 80) Net.msg(p, "boss", Net.o("id", on ? m.getId() : 0, "n", m.def.ko, "t", m.def.title, "in", on && !m.tag.equals("tower") ? 1 : 0)); }
    /** 맞는 계산이 도는 중에 사람을 옮기면 목록이 꼬인다. 표시만 해 두고 다음 차례에 옮긴다. */
    public static void die(Fighter f) { f.dead = true; f.hp = Math.min(f.hp, 0); f.cast = null; }
    static void fallen(Fighter f) {
        f.dead = false; for (GMob m : Combat.mobs(f.p.level(), f.p.position(), 46)) if (m.def.boss && m.fighting() && !m.has(GMob.SHADE)) { int n = Math.min(5, f.d.lost.merge(m.def.id, 1, Integer::sum)); f.d.lost.put(m.def.id, n); toast(f.p, m.def.ko + "의 수가 눈에 익는다 (" + n + "/5)"); break; }
        f.d.deaths++; f.downT = -1; f.cast = null; f.burnT = 0; f.p.removeAllEffects(); f.p.setDeltaMovement(Vec3.ZERO); Net.msg(f.p, "down", Net.o("t", 0)); Net.at(f.p, "pose", 0, 0, 0, 0, 0, ""); f.hp = f.st.hp;
        if (Tower.of(f) != null) { Tower.leave(f, Tower.of(f).lost()); f.hp = f.st.hp; return; } if (f.d.inRift) { Rift.fail(f); return; } long lose = Math.min(200, f.d.won / 20); f.d.won -= lose; BlockPos b = marks().get("yong." + f.d.lastYong); warp(f, server.overworld(), b == null ? marks().get("spawn") : b.offset(2, 0, 2)); if (!f.d.pyoTo.isEmpty()) { f.d.pyoTo = ""; f.d.add("jjim", -f.d.count("jjim")); toast(f.p, "들고 있던 짐을 잃어버렸다"); } Net.msg(f.p, "title", Net.o("a", "정신을 잃었다", "b", lose > 0 ? "주머니에서 " + lose + "냥이 비었다" : "용맥 비석 앞에서 눈을 떴다")); f.dirty = true;
    }
    static final Set<BlockPos> trimmed = new HashSet<>();
    /** 예전에 만들어진 세계에서는 비석 위로 잎이 덮여 있을 수 있다. 사람 키 둘레의 잎만 걷는다. */
    static void trim(net.minecraft.server.level.ServerLevel l, BlockPos c) {
        if (!trimmed.add(c.immutable())) return;
        for (BlockPos p : BlockPos.betweenClosed(c.offset(-4, 0, -4), c.offset(4, 4, 4))) if (l.getBlockState(p).getBlock() instanceof GBlocks.Leaf) { l.removeBlock(p, false); if (l.getBlockState(p.above()).is(net.minecraft.world.level.block.Blocks.SNOW)) l.removeBlock(p.above(), false); }
    }
}
