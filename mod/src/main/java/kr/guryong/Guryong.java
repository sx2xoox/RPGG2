package kr.guryong;

import kr.guryong.block.GBlocks;
import kr.guryong.world.GanghoGenerator;
import net.fabricmc.api.ModInitializer;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import org.slf4j.*;

public final class Guryong implements ModInitializer {
    public static final String ID = "guryong"; public static final Logger LOG = LoggerFactory.getLogger("구룡강호");
    public static Identifier id(String p) { return Identifier.fromNamespaceAndPath(ID, p); }
    @Override public void onInitialize() {
        GBlocks.init(); kr.guryong.net.Net.init(); kr.guryong.entity.Ents.init(); kr.guryong.game.Game.init();
        Registry.register(BuiltInRegistries.CHUNK_GENERATOR, id("gangho"), GanghoGenerator.CODEC);
        Registry.register(BuiltInRegistries.BIOME_SOURCE, id("regions"), GanghoGenerator.Biomes.CODEC);
    }
}
