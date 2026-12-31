package kr.guryong.world;

import com.mojang.serialization.*;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;
import java.util.stream.Stream;
import kr.guryong.block.GBlocks;
import net.minecraft.core.*;
import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.*;
import net.minecraft.world.level.biome.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.level.chunk.*;
import net.minecraft.world.level.levelgen.*;
import net.minecraft.world.level.levelgen.blending.Blender;
import net.minecraft.world.level.levelgen.densityfunction.SamplerContext;
import net.minecraft.world.level.levelgen.structure.*;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplateManager;

public final class GanghoGenerator extends ChunkGenerator {
    public static final MapCodec<GanghoGenerator> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(BiomeSource.CODEC.fieldOf("biome_source").forGetter(g -> g.biomeSource), Codec.BOOL.optionalFieldOf("tower", false).forGetter(g -> g.tower)).apply(i, GanghoGenerator::new));
    final boolean tower; Blueprint towerPlan;
    public GanghoGenerator(BiomeSource b, boolean tower) { super(b); this.tower = tower; }
    @Override protected MapCodec<? extends ChunkGenerator> codec() { return CODEC; }
    static final BlockState STONE = Blocks.STONE.defaultBlockState(), DIRT = Blocks.DIRT.defaultBlockState(), GRASS = Blocks.GRASS_BLOCK.defaultBlockState(), WATER = Blocks.WATER.defaultBlockState(), LAVA = Blocks.LAVA.defaultBlockState();

    synchronized Blueprint plan() { return !tower ? Architect.get() : towerPlan == null ? towerPlan = Architect.tower() : towerPlan; }
    @Override public CompletableFuture<ChunkAccess> buildTerrain(ChunkAccess c, Blender b, RandomState rs, StructureManager sm, WorldGenRegion rg, Set<Holder<Biome>> bs) {
        int x0 = c.getPos().getMinBlockX(), z0 = c.getPos().getMinBlockZ(); BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        fill(new Sink() { @Override public BlockState get(int x, int y, int z) { return c.getBlockState(p.set(x, y, z)); } @Override public void set(int x, int y, int z, BlockState s) { c.setBlockState(p.set(x, y, z), s); } }, x0, z0, plan(), tower);
        // 건물 바로 위에 걸친 풀 정리
        Heightmap.primeHeightmaps(c, EnumSet.of(Heightmap.Types.OCEAN_FLOOR_WG, Heightmap.Types.WORLD_SURFACE_WG)); return CompletableFuture.completedFuture(c);
    }
    /** 청크 한 칸을 채운다. 게임과 조감 렌더러가 같이 쓴다. */
    public interface Sink { BlockState get(int x, int y, int z); void set(int x, int y, int z, BlockState s); }
    public static void fill(Sink c, int x0, int z0, Blueprint bp, boolean tower) {
        if (!tower) {
            for (int i = 0; i < 16; i++) for (int j = 0; j < 16; j++) column(c, x0 + i, z0 + j, bp);
            Flora.trees(bp, x0, z0, (x, y, z, s, soft) -> { if (x < x0 || x > x0 + 15 || z < z0 || z > z0 + 15) return; BlockState old = c.get(x, y, z); if (soft ? old.isAir() || old.canBeReplaced() && old.getFluidState().isEmpty() : !old.is(Blocks.BEDROCK)) c.set(x, y, z, s); });
        }
        var m = bp.chunks.get(Blueprint.ck(x0, z0)); if (m != null) for (var e : m.long2ObjectEntrySet()) { long k = e.getLongKey(); c.set(BlockPos.getX(k), BlockPos.getY(k), BlockPos.getZ(k), e.getValue()); }
    }
    static void column(Sink c, int x, int z, Blueprint bp) {
        double h = Terrain.cell(x, z); int top = (int) Math.floor(h); double slope = Math.max(Math.abs(Terrain.cell(x + 1, z) - Terrain.cell(x - 1, z)), Math.abs(Terrain.cell(x, z + 1) - Terrain.cell(x, z - 1)));
        Region g = Region.at(x + 16 * Noise.fbm(x / 19.0, z / 19.0, 2, 90), z + 16 * Noise.fbm(x / 19.0, z / 19.0, 2, 91)); double n = Noise.fbm(x / 9.0, z / 9.0, 2, 92), rd = Terrain.riverDist(x, z); double[] road = Terrain.road(x + .5, z + .5);
        BlockState surf = GRASS, sub = DIRT, rock = STONE; boolean cliff = slope > 3.1 + n;
        switch (g) {
            case HONGYEOP -> { rock = strata(top, x, z); if (n > .28) surf = Blocks.PODZOL.defaultBlockState(); else if (n < -.35) surf = Blocks.COARSE_DIRT.defaultBlockState(); }
            case JUKRIM -> { rock = n > 0 ? STONE : Blocks.MOSSY_COBBLESTONE.defaultBlockState(); if (n > .3) surf = Blocks.PODZOL.defaultBlockState(); else if (n < -.4) surf = Blocks.MOSS_BLOCK.defaultBlockState(); }
            case UNMONG -> { rock = Noise.val(x / 3.0, z / 3.0, 93) > .3 ? Blocks.TUFF.defaultBlockState() : Blocks.ANDESITE.defaultBlockState(); sub = Blocks.MUD.defaultBlockState(); if (n < -.1 && top < 66) surf = Blocks.MUD.defaultBlockState(); else if (n > .35) surf = Blocks.MOSS_BLOCK.defaultBlockState(); }
            case MUYEONG -> { rock = n > .1 ? Blocks.ANDESITE.defaultBlockState() : STONE; if (n > .3) surf = Blocks.MOSS_BLOCK.defaultBlockState(); else if (n < -.38) surf = Blocks.COARSE_DIRT.defaultBlockState(); }
            case BUKSEOL -> { rock = n > .2 ? Blocks.DIORITE.defaultBlockState() : STONE; boolean snow = top > 96 + 6 * n; if (snow) { surf = Blocks.SNOW_BLOCK.defaultBlockState(); sub = n > 0 ? Blocks.SNOW_BLOCK.defaultBlockState() : DIRT; } }
            case HEUKRYONG -> { rock = n > 0 ? Blocks.BLACKSTONE.defaultBlockState() : Blocks.BASALT.defaultBlockState(); surf = n > .22 ? Blocks.BASALT.defaultBlockState() : n < -.3 ? Blocks.GRAVEL.defaultBlockState() : n < -.12 ? Blocks.TUFF.defaultBlockState() : Blocks.BLACKSTONE.defaultBlockState(); sub = rock; }
            case GWIMUN, GWIHYEOL -> { rock = n > .15 ? Blocks.DEEPSLATE.defaultBlockState() : Blocks.TUFF.defaultBlockState(); surf = n > .2 ? Blocks.COARSE_DIRT.defaultBlockState() : n < -.25 ? Blocks.GRAVEL.defaultBlockState() : Blocks.PALE_MOSS_BLOCK.defaultBlockState(); }
            default -> { if (n < -.5) surf = Blocks.COARSE_DIRT.defaultBlockState(); }
        }
        if (top > 140 && surf == GRASS) surf = top > 152 + 8 * n ? Blocks.SNOW_BLOCK.defaultBlockState() : STONE; if (cliff) { surf = rock; sub = rock; }
        if (top <= 63 && rd < 24) { surf = n > .15 ? Blocks.GRAVEL.defaultBlockState() : n < -.2 ? Blocks.CLAY.defaultBlockState() : Blocks.SAND.defaultBlockState(); sub = Blocks.SAND.defaultBlockState(); }
        if (bp.isPath(x, z) && road[0] > 3) { double q = Noise.patch(x, z, 97); surf = q < .86 ? Blocks.DIRT_PATH.defaultBlockState() : q < .95 ? Blocks.COARSE_DIRT.defaultBlockState() : GBlocks.st("bakseok"); sub = DIRT; }
        BlockState slab = null;
        if (road[0] < 3.5 + .8 * n && rd > 11) {
            double q = Noise.patch(x, z, 94), dc = Math.min(Math.hypot(x - 407, z - 1512), Math.max(Math.abs(x) - 22, Math.abs(z + 130) - 12)); boolean paved = dc < 130; int st = g == Region.GWIMUN || g == Region.GWIHYEOL || g == Region.HEUKRYONG || g == Region.MUYEONG ? 1 : 0;
            if (paved ? q < .93 : road[0] < 1.4 ? q < .42 : q < .1) surf = GBlocks.st(st == 1 ? "bakseok_moss" : "bakseok"); else surf = q < .7 ? Blocks.DIRT_PATH.defaultBlockState() : q < .85 ? Blocks.GRAVEL.defaultBlockState() : Blocks.COARSE_DIRT.defaultBlockState();
            if (h - top > .5) slab = GBlocks.st(st == 1 ? "panseok_moss_slab" : "bakseok_slab"); sub = DIRT;
        }
        double plaza = Math.hypot(x - 415, z - 1504); if (plaza < 17 + 2 * n) { double ring = plaza % 6; surf = GBlocks.st(ring < 1 ? "panseok" : Noise.patch(x, z, 95) < .06 ? "bakseok_moss" : "bakseok"); sub = DIRT; }
        double sq = Math.hypot(x, z + 130); if (sq < 20) surf = GBlocks.st(sq % 7 < 1 ? "panseok" : "bakseok");
        double shore = Terrain.shore(x, z), hole = Math.hypot(x - 425, z - 530), pd = Terrain.paddy(x, z); boolean fire = g == Region.HEUKRYONG && Math.hypot(x - 1307, z - 420) < 74, paddy = false;
        if (shore < 9 + 3 * n && top <= 66) { surf = n > .35 ? Blocks.GRAVEL.defaultBlockState() : Blocks.SAND.defaultBlockState(); sub = Blocks.SAND.defaultBlockState(); if (shore < -24) surf = n > 0 ? Blocks.GRAVEL.defaultBlockState() : Blocks.SAND.defaultBlockState(); }
        if (hole < 66) { surf = hole < 17 ? GBlocks.st(Math.abs(hole - 12) < .8 || Math.abs(hole - 6) < .7 ? "panseok_moss" : "bakseok_moss") : slope > 6 ? rock : Noise.patch(x, z, 98) < .5 ? GBlocks.st("gidan_moss") : Blocks.GRAVEL.defaultBlockState(); sub = rock; }
        if (g == Region.HEUKRYONG && !fire) { double cr = Math.abs(Noise.fbm(x / 34.0, z / 34.0, 3, 99)); if (cr < .03 && road[0] > 5 && slope < 7) surf = GBlocks.st("yongam"); if (Terrain.cone(x, z, 1440, 235, 74, 96) > 56 || Terrain.cone(x, z, 1170, 300, 40, 60) > 30) surf = Noise.patch(x, z, 100) < .6 ? GBlocks.st("yongam") : Blocks.BLACKSTONE.defaultBlockState(); }
        if (pd > .14 && road[0] > 6 && rd > 20 && top > 64 && !bp.isReserved(x, z) && !bp.isPath(x, z)) { surf = DIRT; paddy = true; for (int i = -1; i <= 1; i++) for (int j = -1; j <= 1; j++) if (Terrain.top(x + i, z + j) < top || Terrain.paddy(x + i, z + j) <= .14 || Terrain.road(x + i, z + j)[0] <= 6) paddy = false; if (!paddy) surf = n > .1 ? GRASS : Blocks.COARSE_DIRT.defaultBlockState(); else { boolean dry = Noise.fbm(x / 40.0, z / 40.0, 2, 101) > .12; surf = dry ? Blocks.MUD.defaultBlockState() : WATER; sub = Blocks.MUD.defaultBlockState(); } }
        for (int y = -64; y < Math.max(top, hole < 66 ? 0 : Terrain.SEA + 1); y++) {
            BlockState s; if (y == -64) s = Blocks.BEDROCK.defaultBlockState(); else if (y < top - 4) s = y < 40 ? Blocks.DEEPSLATE.defaultBlockState() : g == Region.HONGYEOP ? strata(y, x, z) : rock; else if (y < top - 1) s = cliff && g == Region.HONGYEOP ? strata(y, x, z) : sub; else if (y == top - 1) s = surf; else s = fire ? LAVA : WATER;
            if (y == top - 1 && top <= Terrain.SEA && (surf == GRASS || surf.is(Blocks.PODZOL) || surf.is(Blocks.DIRT_PATH))) s = Blocks.MUD.defaultBlockState();
            c.set(x, y, z, s);
        }
        if (paddy) { if (Noise.rnd(x, z, 102) < (surf == WATER ? .62 : .2)) c.set(x, top, z, GBlocks.st("byeo")); }
        else if (hole < 66) { }
        else if (top <= Terrain.SEA && Terrain.lake(x, z) < 1) { double q = Noise.fbm(x / 13.0, z / 13.0, 2, 103); if (q > .1 && Noise.rnd(x, z, 104) < .34) c.set(x, Terrain.SEA + 1, z, GBlocks.st(Noise.rnd(x, z, 105) < .3 ? "yeonkkot_pad" : "yeonip_pad")); }
        else if (top > Terrain.SEA && slab != null) c.set(x, top, z, slab);
        else if (top > Terrain.SEA && !bp.isReserved(x, z) && !bp.isPath(x, z) && road[0] > 3.2 && plaza > 18 && surf != rock) {
            BlockState nd = Flora.node(g, x, z, slope), d = nd != null ? nd : Flora.ground(g, x, top, z); if (nd == null && !(surf.is(Blocks.GRASS_BLOCK) || surf.is(Blocks.PODZOL) || surf.is(Blocks.MOSS_BLOCK) || surf.is(Blocks.MUD) || surf.is(Blocks.COARSE_DIRT) || surf.is(Blocks.PALE_MOSS_BLOCK))) d = null;
            if (d != null) c.set(x, top, z, d); else if (g == Region.BUKSEOL && top > 88 && surf != rock) { int layers = 1 + (int) Math.floor((h - top) * 5); c.set(x, top, z, Blocks.SNOW.defaultBlockState().setValue(SnowLayerBlock.LAYERS, Math.min(6, layers))); }
        }
    }
    static BlockState strata(int y, int x, int z) { int k = Math.floorMod((int) Math.floor(y + 3 * Noise.val(x / 24.0, z / 24.0, 96)), 17); return (k < 5 ? Blocks.TERRACOTTA : k < 7 ? Blocks.GRANITE : k < 11 ? Blocks.STONE : k < 12 ? Blocks.RED_SANDSTONE : k < 15 ? Blocks.GRANITE : Blocks.DYED_TERRACOTTA.brown()).defaultBlockState(); }

    @Override public void applyBiomeDecoration(WorldGenLevel l, ChunkAccess c, StructureManager s) { }
    @Override public void createReferences(WorldGenLevel l, StructureManager s, ChunkAccess c) { }
    @Override public CompletableFuture<ChunkAccess> createStructures(HolderGetter.Provider a, ChunkGeneratorStructureState s, StructureManager m, ChunkAccess c, StructureTemplateManager t, net.minecraft.resources.ResourceKey<Level> k) { return CompletableFuture.completedFuture(c); }
    @Override public void spawnOriginalMobs(WorldGenRegion r) { }
    @Override public int getSpawnHeight(LevelHeightAccessor l) { return tower ? 64 : Terrain.top(415, 1508); }
    @Override public int getGenDepth() { return 384; } @Override public int getSeaLevel() { return tower ? -64 : Terrain.SEA; } @Override public int getMinY() { return -64; }
    @Override public NoiseColumn getBaseColumn(int x, int z, LevelHeightAccessor l, RandomState r) { int t = tower ? 64 : Terrain.top(x, z); NoiseColumn n = new NoiseColumn(l.getMinY(), t - l.getMinY()); for (int y = l.getMinY(); y < t; y++) n.setSolid(y); return n; }
    @Override public void addDebugScreenInfo(BiConsumer<String, String> f, RandomState r, BlockPos p, SamplerContext s) { }

    /** 지역 순서대로 나열한 바이옴 목록. */
    public static final class Biomes extends BiomeSource implements NoiseBiomeResolver {
        public static final MapCodec<Biomes> CODEC = Biome.LIST_CODEC.fieldOf("biomes").xmap(Biomes::new, b -> b.list);
        final HolderSet<Biome> list; Biomes(HolderSet<Biome> l) { list = l; }
        @Override protected MapCodec<? extends BiomeSource> codec() { return CODEC; } @Override protected Stream<Holder<Biome>> collectPossibleBiomes() { return list.stream(); } @Override public NoiseBiomeResolver createResolver(Climate.Sampler s) { return this; }
        @Override public Holder<Biome> getNoiseBiome(int x, int y, int z) { return list.size() == 1 ? list.get(0) : list.get(Region.at(x * 4 + 2, z * 4 + 2).ordinal()); }
    }
}
