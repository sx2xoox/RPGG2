package kr.guryong.client;

import static kr.guryong.client.Ink.*;
import java.nio.file.*;
import kr.guryong.Guryong;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.*;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.*;
import net.minecraft.world.level.levelgen.WorldOptions;

/** 게임을 켜면 처음 보는 화면. 런처가 적어 준 서버로 바로 들어간다. */
public final class Gate extends Sheet {
    static final String SOLO = "gangho"; final String server = server(); final float[] on = new float[4];
    static String server() { try { return Files.readString(FabricLoader.getInstance().getConfigDir().resolve("guryong_server.txt")).strip(); } catch (java.io.IOException e) { return ""; } }
    /** 자동 시험은 원래 첫 화면을 기다리므로 그때는 바꾸지 않는다. */
    public static Screen instead(Screen s) { return s != null && s.getClass() == TitleScreen.class && !Boolean.getBoolean("fabric.client.gametest") && !FabricLoader.getInstance().isModLoaded("guryong-test") ? new Gate() : s; }
    @Override public void extractBackground(net.minecraft.client.gui.GuiGraphicsExtractor q) { begin(q); float w = Math.max(W, H * 16 / 9), h = w * 9 / 16; img("ui/title", (W - w) / 2, (H - h) / 2, w, h, -1); end(); }
    @Override void paint() {
        float x = 48; text("huge", "구룡강호", x - 2, H * .2f, PAPER); text("body", "강물이 줄고 있다. 표두는 돌아오지 않았다.", x + 2, H * .2f + 46, DIM); float y = H * .5f; int i = 0;
        if (!server.isEmpty()) { row(i++, "강호로", x, y, this::join); y += 32; } row(i++, "혼자 하기", x, y, this::solo); y += 32; row(i++, "설정", x, y, () -> { Minecraft m = Minecraft.getInstance(); m.gui.setScreen(new OptionsScreen(this, m.options)); }); y += 32; row(i, "나가기", x, y, () -> Minecraft.getInstance().stop());
        right("small", FabricLoader.getInstance().getModContainer(Guryong.ID).map(c -> c.getMetadata().getVersion().getFriendlyString()).orElse(""), W - 14, H - 18, al(PAPER, .7f));
    }
    void row(int i, String s, float x, float y, Runnable r) { boolean h = in(x - 8, y - 4, 150, 28); on[i] += ((h ? 1 : 0) - on[i]) * .25f; img("ui/brush", x - 14, y - 1, 40 + w("brush", s) * on[i] + 20 * on[i], 23, al(RED, on[i])); text("brush", s, x + 5 * on[i], y, i == 0 || h ? PAPER : al(PAPER, .82f)); hot(x - 8, y - 4, 150, 28, () -> { Sfx.ui("page", .5f); r.run(); }, null); }
    void join() { if (!ServerAddress.isValidAddress(server)) return; ConnectScreen.startConnecting(this, Minecraft.getInstance(), ServerAddress.parseString(server), new ServerData("구룡강호", server, ServerData.Type.OTHER), false, null); }
    /** 혼자 하는 강호는 하나뿐이다. 있으면 이어서, 없으면 새로 연다. */
    void solo() { Minecraft m = Minecraft.getInstance(); if (m.getLevelSource().levelExists(SOLO)) { m.createWorldOpenFlows().openWorld(SOLO, () -> m.gui.setScreen(this)); return; } m.createWorldOpenFlows().createFreshLevel(SOLO, new LevelSettings("구룡강호", GameType.ADVENTURE, new LevelSettings.DifficultySettings(Difficulty.NORMAL, false, false), false, WorldDataConfiguration.DEFAULT), new WorldOptions(WorldOptions.randomSeed(), false, false), l -> l.lookupOrThrow(Registries.WORLD_PRESET).getOrThrow(ResourceKey.create(Registries.WORLD_PRESET, Guryong.id("gangho"))).value().createWorldDimensions(), this); }
    @Override public void onClose() {} @Override public boolean shouldCloseOnEsc() { return false; }
}
