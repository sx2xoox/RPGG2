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
            for (String s : spec.split(";")) { if (s.startsWith("!")) { w.getServer().runCommand(s.substring(1)); continue; } if (s.startsWith("@")) { c.waitTicks(Integer.parseInt(s.substring(1))); c.takeScreenshot("t" + s.substring(1)); continue; } c.getInput().resizeWindow(320, 180); String[] a = s.split(","); w.getServer().runCommand("tp @a " + a[1] + " " + a[2] + " " + a[3] + " " + a[4] + " " + a[5]); long t0 = System.currentTimeMillis(); c.waitTicks(3); int still = 0, seen = -1; for (int k = 0; k < Integer.parseInt(System.getenv().getOrDefault("GURYONG_WAIT", "400")) && (still < 25 || k < 230); k++) { c.waitTick(); int n = c.computeOnClient(m -> m.levelRenderer.hasRenderedAllSections() ? m.level.getChunkSource().getLoadedChunksCount() : -2); if (n == seen && n > 0) still++; else still = 0; seen = n; } System.out.println("SHOT chunks " + seen); System.out.println("SHOT " + a[0] + " " + (System.currentTimeMillis() - t0) + "ms"); c.getInput().resizeWindow(1280, 720); c.waitTicks(2); c.takeScreenshot(a[0]); }
        }
    }
}
