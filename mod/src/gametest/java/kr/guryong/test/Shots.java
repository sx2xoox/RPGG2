package kr.guryong.test;

import java.nio.file.*;
import java.util.*;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.*;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.*;
import net.minecraft.world.level.GameType;

/** 지정한 시점에서 화면을 찍는다. -Dguryong.shots="이름,x,y,z,yaw,pitch;..." */
public class Shots implements FabricClientGameTest {
    @Override public void runTest(ClientGameTestContext c) {
        String spec = System.getenv().getOrDefault("GURYONG_SHOTS", "town,8,95,60,180,30");
        c.runOnClient(m -> { m.options.renderDistance().set(Integer.parseInt(System.getenv().getOrDefault("GURYONG_RD", "10"))); if (System.getenv("GURYONG_HUD") == null) m.gui.hud.toggle(); m.options.framerateLimit().set(260); m.options.cloudStatus().set(net.minecraft.client.CloudStatus.OFF); });
        try (TestSingleplayerContext w = c.worldBuilder().setUseConsistentSettings(false).adjustSettings(s -> { var reg = s.getSettings().worldgenLoadContext().lookupOrThrow(Registries.WORLD_PRESET); s.setWorldType(new net.minecraft.client.gui.screens.worldselection.WorldCreationUiState.WorldTypeEntry(reg.getOrThrow(ResourceKey.create(Registries.WORLD_PRESET, Identifier.parse("guryong:gangho"))))); s.setGameMode(net.minecraft.client.gui.screens.worldselection.WorldCreationUiState.SelectedGameMode.CREATIVE); }).create()) {
            w.getServer().runCommand("gamemode " + System.getenv().getOrDefault("GURYONG_GM", "spectator") + " @a"); w.getServer().runCommand("time set 5000"); w.getServer().runCommand("weather clear");
            c.getInput().resizeWindow(320, 180); long f0 = System.nanoTime(); c.waitTicks(10); System.out.println("SHOT frame(320x180) " + (System.nanoTime() - f0) / 10_000_000 + "ms");
            if (System.getenv("GURYONG_VERIFY") != null) { Verify.run(c, w, System.getenv("GURYONG_VERIFY")); return; }
            for (String s : spec.split(";")) { if (s.startsWith("#")) { step(c, w, s.substring(1).split(" ")); continue; } if (s.startsWith("!")) { w.getServer().runCommand(s.substring(1)); continue; } if (s.startsWith("@")) { c.waitTicks(Integer.parseInt(s.substring(1))); c.takeScreenshot("t" + s.substring(1)); continue; } c.getInput().resizeWindow(320, 180); String[] a = s.split(","); w.getServer().runCommand("tp @a " + a[1] + " " + a[2] + " " + a[3] + " " + a[4] + " " + a[5]); long t0 = System.currentTimeMillis(); c.waitTicks(3); int still = 0, seen = -1; for (int k = 0; k < Integer.parseInt(System.getenv().getOrDefault("GURYONG_WAIT", "400")) && (still < 25 || k < 230); k++) { c.waitTick(); int n = c.computeOnClient(m -> m.levelRenderer.hasRenderedAllSections() ? m.level.getChunkSource().getLoadedChunksCount() : -2); if (n == seen && n > 0) still++; else still = 0; seen = n; } System.out.println("SHOT chunks " + seen); System.out.println("SHOT " + a[0] + " " + (System.currentTimeMillis() - t0) + "ms"); c.getInput().resizeWindow(1280, 720); c.waitTicks(2); c.takeScreenshot(a[0]); }
        }
    }
    /** 화면과 전투를 손으로 하듯 불러 본다. */
    static void step(ClientGameTestContext c, TestSingleplayerContext w, String[] a) {
        switch (a[0]) {
            case "clear" -> c.runOnClient(m -> m.gui.hud.getChat().clearMessages(true)); case "close" -> c.runOnClient(m -> m.gui.setScreen(null)); case "act" -> c.runOnClient(m -> kr.guryong.client.Keys.act(Integer.parseInt(a[1]), Integer.parseInt(a[2]))); case "ask" -> c.runOnClient(m -> { Object[] o = new Object[a.length - 2]; System.arraycopy(a, 2, o, 0, o.length); kr.guryong.client.Keys.ask(a[1], o); });
            case "msg" -> c.runOnClient(m -> kr.guryong.client.Wire.debug(a[1], String.join(" ", java.util.Arrays.copyOfRange(a, 2, a.length)))); case "book" -> c.runOnClient(m -> kr.guryong.client.Wire.debug("book", a[1])); case "forge" -> c.runOnClient(m -> kr.guryong.client.Wire.debug("forge", ""));
            case "shot" -> { c.waitTicks(Integer.parseInt(a[2])); c.takeScreenshot(a[1]); } case "wait" -> c.waitTicks(Integer.parseInt(a[1]));
            case "set" -> w.getServer().runOnServer(s -> { var f = kr.guryong.game.Game.f(s.getPlayerList().getPlayers().getFirst()); f.d.sect = kr.guryong.core.Sect.of(a[1]); f.d.lv = Integer.parseInt(a[2]); f.d.won = 12840; var r = new java.util.Random(7); for (var sl : kr.guryong.core.Gear.Slot.values()) f.d.on.put(sl, kr.guryong.core.Gear.roll(r, sl, f.d.sect, f.d.lv, kr.guryong.core.Gear.Grade.values()[r.nextInt(2, 5)])); f.d.bag.clear(); for (int i = 0; i < 34; i++) f.d.bag.add(kr.guryong.core.Gear.roll(r, kr.guryong.core.Gear.Slot.values()[i % 5], f.d.sect, r.nextInt(4, f.d.lv + 3), kr.guryong.core.Gear.rollGrade(r, 6))); int k = 3; for (String i : kr.guryong.core.Items.ALL.keySet()) f.d.items.put(i, k = k * 7 % 53 + 1); f.recalc(); f.hp = f.st.hp; f.qi = 100; f.gise = 100; f.dirty = true; });
            case "foes" -> { while (w.getServer().computeOnServer(s -> s.overworld().getGameTime() % 20) != 0) c.waitTick(); w.getServer().runOnServer(s -> { var p = s.getPlayerList().getPlayers().getFirst(); var l = p.level(); l.getEntitiesOfClass(kr.guryong.entity.GMob.class, p.getBoundingBox().inflate(200)).forEach(net.minecraft.world.entity.Entity::discard); int i = 0; for (String id : kr.guryong.core.Foes.HOME.get(a[1])) { double x = 8 + (i % 4 - 1.5) * 3.7, z = 0 - (i / 4) * 4.5; int base = 200; if (i / 4 == 1) for (int dx = -2; dx <= 2; dx++) for (int dz = -2; dz <= 2; dz++) l.setBlock(new net.minecraft.core.BlockPos((int) x + dx, 201, (int) z + dz), net.minecraft.world.level.block.Blocks.SMOOTH_SANDSTONE.defaultBlockState(), 2); var m = kr.guryong.game.Spawner.spawn(l, id, new net.minecraft.world.phys.Vec3(x, base + (i / 4 == 1 ? 2 : 1), z), 10, 1, false); m.setNoAi(true); m.snapTo(m.getX(), m.getY(), m.getZ(), 25, 0); m.yBodyRot = m.yHeadRot = 25; if (a.length > 2) { var k = m.def.atks.get(Math.min(Integer.parseInt(a[2]), m.def.atks.size() - 1)); kr.guryong.net.Net.at(m, "atk", k.wind, k.len, 0, 0, 0, k.anim); } i++; } }); }
            case "full" -> w.getServer().runOnServer(s -> { var f = kr.guryong.game.Game.f(s.getPlayerList().getPlayers().getFirst()); f.hp = f.st.hp; f.qi = 100; f.gise = 100; java.util.Arrays.fill(f.cd, 0); }); case "quest" -> w.getServer().runOnServer(s -> kr.guryong.game.Quests.accept(kr.guryong.game.Game.f(s.getPlayerList().getPlayers().getFirst()), a[1]));
            default -> throw new IllegalArgumentException(a[0]);
        }
    }
}
