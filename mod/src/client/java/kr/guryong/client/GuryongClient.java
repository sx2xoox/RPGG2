package kr.guryong.client;

import kr.guryong.Guryong;
import kr.guryong.entity.Ents;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.*;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.entity.EntityRenderers;
import net.minecraft.resources.Identifier;

public final class GuryongClient implements ClientModInitializer {
    @Override public void onInitializeClient() {
        Ents.MOBS.forEach((id, t) -> EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, t, c -> new RigRenderer<>(c, id))); EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, Ents.NPC, c -> new RigRenderer<>(c, "saram"));
        Keys.load(); Wire.init(); Fringe.init(); LevelRenderEvents.COLLECT_SUBMITS.register(c -> Vfx.render(c.submitNodeCollector(), c.poseStack()));
        for (Identifier i : new Identifier[]{VanillaHudElements.HOTBAR, VanillaHudElements.HEALTH_BAR, VanillaHudElements.FOOD_BAR, VanillaHudElements.ARMOR_BAR, VanillaHudElements.AIR_BAR, VanillaHudElements.INFO_BAR, VanillaHudElements.INFO_BAR_FOREGROUND, VanillaHudElements.EXPERIENCE_LEVEL, VanillaHudElements.HELD_ITEM_TOOLTIP, VanillaHudElements.MOB_EFFECTS, VanillaHudElements.CROSSHAIR}) HudElementRegistry.replaceElement(i, old -> new HudElement() { @Override public void extractRenderState(GuiGraphicsExtractor g) { if (!Keys.active()) old.extractRenderState(g); } });
        HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT, Guryong.id("hud"), Hud::draw);
        ClientTickEvents.END_CLIENT_TICK.register(m -> { if (m.isPaused()) return; Motion.tick(); Vfx.tick(); Keys.tick(m); Hud.tick(); Air.tick(m); Bit.tick(m); });
    }
}
