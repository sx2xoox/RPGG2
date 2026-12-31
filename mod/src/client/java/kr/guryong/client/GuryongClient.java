package kr.guryong.client;

import kr.guryong.entity.Ents;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.renderer.entity.EntityRenderers;

public final class GuryongClient implements ClientModInitializer {
    @Override public void onInitializeClient() {
        Ents.MOBS.forEach((id, t) -> EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, t, c -> new RigRenderer<>(c, id))); EntityRenderers.register(BuiltInClientRegistries.ENTITY_RENDERER, Ents.NPC, c -> new RigRenderer<>(c, "saram"));
        ClientTickEvents.END_CLIENT_TICK.register(m -> { if (!m.isPaused()) Motion.tick(); });
    }
}
