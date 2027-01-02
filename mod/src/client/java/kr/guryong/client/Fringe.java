package kr.guryong.client;

import java.util.*;
import java.util.function.Predicate;
import kr.guryong.Guryong;
import kr.guryong.block.GBlocks;
import net.fabricmc.fabric.api.client.model.loading.v1.ModelLoadingPlugin;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.QuadEmitter;
import net.fabricmc.fabric.api.client.rendering.v1.BlockColorRegistry;
import net.minecraft.client.color.block.BlockTintSources;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.*;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.*;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;

/** 땅의 이음매. 풀과 흙, 눈, 모래가 곁의 낮은 켜 위로 조금 넘어와 네모난 경계를 가린다. */
public final class Fringe {
    record Lay(int rank, String art, boolean tint) {}
    static final Map<Block, Lay> LAY = new HashMap<>();
    static { String[] stone = {"gidan", "gidan_moss", "bakseok", "bakseok_moss", "panseok", "panseok_moss"}; for (String s : stone) LAY.put(GBlocks.get(s), new Lay(0, null, false));
        for (Block b : new Block[]{Blocks.STONE, Blocks.ANDESITE, Blocks.TUFF, Blocks.GRANITE, Blocks.DIORITE, Blocks.COBBLESTONE, Blocks.MOSSY_COBBLESTONE, Blocks.BLACKSTONE, Blocks.DEEPSLATE, Blocks.BASALT, Blocks.GRAVEL, Blocks.PACKED_MUD, Blocks.MUD, Blocks.CLAY}) LAY.put(b, new Lay(0, null, false));
        put(1, Blocks.DIRT_PATH, "gil"); put(2, Blocks.DIRT, "heuk"); put(3, Blocks.COARSE_DIRT, "jagal"); put(4, Blocks.SAND, "morae"); put(5, Blocks.PODZOL, "sol"); put(6, Blocks.PALE_MOSS_BLOCK, "huin"); put(7, Blocks.MOSS_BLOCK, "ikki"); LAY.put(Blocks.GRASS_BLOCK, new Lay(8, "pul", true)); put(9, Blocks.SNOW_BLOCK, "nun"); }
    static void put(int r, Block b, String a) { LAY.put(b, new Lay(r, a, false)); }
    static final Direction[] SIDE = {Direction.NORTH, Direction.EAST, Direction.SOUTH, Direction.WEST};

    static void init() {
        // 0번은 부서질 때 튀는 조각의 색이라 비워 두고, 넘어온 풀은 1번에서 그 자리 풀색을 얻는다
        BlockColorRegistry.register(List.of(BlockTintSources.constant(-1), BlockTintSources.grass()), LAY.entrySet().stream().filter(x -> x.getValue().rank < 8).map(Map.Entry::getKey).toArray(Block[]::new));
        ModelLoadingPlugin.register(p -> p.modifyBlockModelAfterBake().register((m, c) -> {
            Lay own = LAY.get(c.state().getBlock()); if (own == null || own.rank == 9) return m;
            Map<String, Material.Baked[]> art = new HashMap<>();
            for (Lay l : LAY.values()) if (l.art != null && l.rank > own.rank) art.computeIfAbsent(l.art, a -> { Material.Baked[] q = new Material.Baked[3]; for (int i = 0; i < 3; i++) q[i] = c.baker().materials().get(new Material(Guryong.id("block/ieum_" + a + "_" + i)), () -> "ieum_" + a); return q; });
            return new Model(m, own.rank, c.state().is(Blocks.DIRT_PATH) ? .9375f : 1, art);
        }));
    }

    record Model(BlockStateModel base, int rank, float top, Map<String, Material.Baked[]> art) implements BlockStateModel {
        @Override public void collectParts(RandomSource r, List<BlockStateModelPart> out) { base.collectParts(r, out); }
        @Override public Material.Baked particleMaterial() { return base.particleMaterial(); }
        @Override public int materialFlags() { return base.materialFlags(); }
        @Override public Material.Baked particleMaterial(BlockAndTintGetter l, BlockPos p, BlockState s) { return base.particleMaterial(l, p, s); }
        @Override public int materialFlags(BlockAndTintGetter l, BlockPos p, BlockState s, RandomSource r) { return base.materialFlags(l, p, s, r); }

        @Override public void emitQuads(QuadEmitter e, BlockAndTintGetter l, BlockPos p, BlockState s, RandomSource r, Predicate<Direction> cull) {
            base.emitQuads(e, l, p, s, r, cull); if (cull.test(Direction.UP)) return;
            BlockPos.MutableBlockPos q = new BlockPos.MutableBlockPos(); Lay[] n = new Lay[4]; for (int i = 0; i < 4; i++) n[i] = over(l, q.setWithOffset(p, SIDE[i])); int h = (int) (p.asLong() * 0x9E3779B97F4A7C15L >>> 40);
            for (int i = 0; i < 4; i++) { Lay a = n[i], b = n[(i + 3) & 3];
                if (a == null && b == null) { Lay c = over(l, q.setWithOffset(p, SIDE[i]).move(SIDE[(i + 3) & 3])); if (c != null) lay(e, c, i, 2); }
            }
            for (int k = 1; k <= 9; k++) for (int i = 0; i < 4; i++) if (n[i] != null && n[i].rank == k) lay(e, n[i], i, h >> i & 1);
        }
        /** 이 자리로 넘어올 만한 이웃인가. 위가 막혔으면 넘어오지 않는다. */
        Lay over(BlockAndTintGetter l, BlockPos.MutableBlockPos q) { Lay a = LAY.get(l.getBlockState(q).getBlock()); return a == null || a.art == null || a.rank <= rank || l.getBlockState(q.move(Direction.UP)).isSolidRender() ? null : a; }
        void lay(QuadEmitter e, Lay a, int turn, int kind) {
            Material.Baked m = art.get(a.art)[kind]; var sp = m.sprite(); float y = top + .0015f + a.rank * .0002f;
            for (int i = 0; i < 4; i++) { float x = i > 1 ? 1 : 0, z = i == 1 || i == 2 ? 1 : 0, u = switch (turn) { case 0 -> x; case 1 -> z; case 2 -> 1 - x; default -> 1 - z; }, v = switch (turn) { case 0 -> z; case 1 -> 1 - x; case 2 -> 1 - z; default -> x; }; e.pos(i, x, y, z).uv(i, sp.getU(u), sp.getV(v)).color(i, -1); }
            e.nominalFace(Direction.UP).cullFace(Direction.UP).tintIndex(a.tint ? 1 : -1).postMaterialBake(m).emit();
        }
    }
}
