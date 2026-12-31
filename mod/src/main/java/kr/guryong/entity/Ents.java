package kr.guryong.entity;

import java.util.*;
import kr.guryong.Guryong;
import kr.guryong.core.Mobs;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.*;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.Attributes;

/** 엔티티 등록. 장식물은 하나도 없다. 살아 움직이는 것만 엔티티다. */
public final class Ents {
    public static final Map<String, EntityType<GMob>> MOBS = new LinkedHashMap<>(); public static EntityType<Npc> NPC;
    static ResourceKey<EntityType<?>> key(String id) { return ResourceKey.create(Registries.ENTITY_TYPE, Guryong.id(id)); }
    public static void init() {
        for (Mobs.Def d : Mobs.ALL.values()) {
            EntityType<GMob> t = Registry.register(BuiltInRegistries.ENTITY_TYPE, key(d.id), EntityType.Builder.<GMob>of((ty, l) -> new GMob(ty, l, d), MobCategory.MISC).sized((float) d.w, (float) d.h).clientTrackingRange(d.boss ? 8 : 5).updateInterval(2).noSave().build(key(d.id)));
            FabricDefaultAttributeRegistry.register(t, Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 20).add(Attributes.MOVEMENT_SPEED, d.speed).add(Attributes.FOLLOW_RANGE, 40).add(Attributes.STEP_HEIGHT, d.boss ? 2.1 : 1.05).add(Attributes.KNOCKBACK_RESISTANCE, 1).add(Attributes.SAFE_FALL_DISTANCE, 64)); MOBS.put(d.id, t);
        }
        NPC = Registry.register(BuiltInRegistries.ENTITY_TYPE, key("saram"), EntityType.Builder.<Npc>of(Npc::new, MobCategory.MISC).sized(.6f, 1.9f).clientTrackingRange(5).updateInterval(4).noSave().build(key("saram")));
        FabricDefaultAttributeRegistry.register(NPC, Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 20).add(Attributes.MOVEMENT_SPEED, .22).add(Attributes.STEP_HEIGHT, 1.05));
    }
}
