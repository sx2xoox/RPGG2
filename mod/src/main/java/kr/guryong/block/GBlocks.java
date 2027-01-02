package kr.guryong.block;

import com.google.gson.*;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.*;
import kr.guryong.Guryong;
import net.minecraft.core.*;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.*;
import net.minecraft.resources.*;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.*;
import net.minecraft.world.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.*;
import net.minecraft.world.phys.shapes.*;
import net.minecraft.world.level.block.sounds.*;


/** 블록은 tools/gen_blocks.py가 내보낸 blocks.json 한 곳에서만 정의한다. */
public final class GBlocks {
    public static final Map<String, Block> ALL = new LinkedHashMap<>();
    public static final Map<Block, String> NODES = new HashMap<>();
    public static final Map<Block, Integer> FALLING = new HashMap<>();
    /** 바람에 흔들리는 것: 1 잎, 2 풀. */
    public static final Map<Block, Integer> SWAY = new HashMap<>();

    public static Block get(String id) { Block b = ALL.get(id); if (b == null) throw new IllegalArgumentException("없는 블록: " + id); return b; }
    public static BlockState st(String id) { return get(id).defaultBlockState(); }

    public static void init() {
        JsonArray arr = JsonParser.parseReader(new InputStreamReader(Objects.requireNonNull(GBlocks.class.getResourceAsStream("/guryong/blocks.json")), StandardCharsets.UTF_8)).getAsJsonArray();
        for (JsonElement e : arr) {
            JsonObject o = e.getAsJsonObject(); String id = o.get("id").getAsString();
            ResourceKey<Block> key = ResourceKey.create(Registries.BLOCK, Guryong.id(id));
            int light = o.get("light").getAsInt(); boolean collide = !o.has("collide") || o.get("collide").getAsBoolean();
            BlockBehaviour.Properties p = BlockBehaviour.Properties.of().setId(key).strength(2f, 1200f).noLootTable().lightLevel(s -> light).sound(sound(o.get("sound").getAsString()));
            String type = o.get("type").getAsString();
            if (!type.equals("cube")) p.noOcclusion();
            if (!collide) p.noCollision();
            JsonArray sh = o.getAsJsonArray("shape"); double[] v = new double[6]; for (int i = 0; i < 6; i++) v[i] = sh.get(i).getAsDouble();
            VoxelShape shape = Block.box(v[0], v[1], v[2], v[3], v[4], v[5]);
            Block b = switch (type) {
                case "cube" -> new Block(p); case "roof" -> new Roof(p); case "hip" -> new Hip(p); case "ridge" -> new Ridge(p);
                case "axis" -> new Panel(p, shape); case "prop" -> new Prop(p, shape, o.has("smoke")); case "leaves" -> new Leaf(p, shape); case "post", "plant" -> new Plain(p, shape);
                case "branch" -> new Branch(p, v[0]); case "column" -> new Column(p, shape); case "fence" -> new FenceBlock(p); case "slab" -> new SlabBlock(p); case "stairs" -> new Stairs(get(o.get("of").getAsString()).defaultBlockState(), p);
                default -> throw new IllegalStateException(type);
            };
            Registry.register(BuiltInRegistries.BLOCK, key, b); ALL.put(id, b);
            ResourceKey<Item> ik = ResourceKey.create(Registries.ITEM, Guryong.id(id));
            Registry.register(BuiltInRegistries.ITEM, ik, new BlockItem(b, new Item.Properties().setId(ik).useBlockDescriptionPrefix()));
            if (o.has("node")) NODES.put(b, id); if (type.equals("leaves")) SWAY.put(b, 1); else if (type.equals("plant")) SWAY.put(b, 2);
            if (o.has("fall")) FALLING.put(b, Integer.parseInt(o.get("fall").getAsString().substring(1), 16));
        }
    }
    private static ResourceKey<BlockSoundSet> sound(String s) { return switch (s) { case "wood" -> BlockSoundSets.WOOD; case "wool" -> BlockSoundSets.WOOL; case "grass" -> BlockSoundSets.GRASS; case "bamboo" -> BlockSoundSets.BAMBOO; default -> BlockSoundSets.STONE; }; }

    public static final class Stairs extends StairBlock { public Stairs(BlockState s, Properties p) { super(s, p); } }
    public static class Plain extends Block {
        final VoxelShape shape; public Plain(Properties p, VoxelShape s) { super(p); shape = s; }
        @Override protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return shape; }
        @Override public void animateTick(BlockState s, Level l, BlockPos p, RandomSource r) {
            Integer c = FALLING.get(this);
            if (c != null && r.nextInt(26) == 0 && l.isEmptyBlock(p.below())) l.addParticle(new net.minecraft.core.particles.DustParticleOptions(c, 0.9f), p.getX() + r.nextDouble(), p.getY() - .1, p.getZ() + r.nextDouble(), .02, -.04, .01);
        }
    }
    /** 줄기와 가지. 이어진 쪽으로 팔을 뻗는다. */
    public static final class Branch extends Block {
        public static final BooleanProperty[] SIDE = {BlockStateProperties.DOWN, BlockStateProperties.UP, BlockStateProperties.NORTH, BlockStateProperties.SOUTH, BlockStateProperties.WEST, BlockStateProperties.EAST}; final VoxelShape[] shapes = new VoxelShape[64];
        public Branch(Properties p, double a) { super(p); double b = 16 - a; BlockState s = stateDefinition.any(); for (BooleanProperty q : SIDE) s = s.setValue(q, false); registerDefaultState(s); VoxelShape[] arm = {Block.box(a, 0, a, b, 8, b), Block.box(a, 8, a, b, 16, b), Block.box(a, a, 0, b, b, 8), Block.box(a, a, 8, b, b, 16), Block.box(0, a, a, 8, b, b), Block.box(8, a, a, 16, b, b)}; for (int m = 0; m < 64; m++) { shapes[m] = Block.box(a, a, a, b, b, b); for (int i = 0; i < 6; i++) if ((m >> i & 1) == 1) shapes[m] = Shapes.or(shapes[m], arm[i]); } }
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(SIDE); }
        public BlockState of(int mask) { BlockState s = defaultBlockState(); for (int i = 0; i < 6; i++) s = s.setValue(SIDE[i], (mask >> i & 1) == 1); return s; }
        @Override protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { int m = 0; for (int i = 0; i < 6; i++) if (s.getValue(SIDE[i])) m |= 1 << i; return shapes[m]; }
    }
    /** 잎끼리 맞닿은 면은 그리지 않는다. */
    public static final class Leaf extends Plain { public Leaf(Properties p, VoxelShape s) { super(p, s); } @Override protected boolean skipRendering(BlockState s, BlockState o, Direction d) { return o.getBlock() instanceof Leaf; } }
    /** 기둥. 벽이 닿는 쪽에 문설주를 붙여 틈을 메운다. */
    public static final class Column extends Plain {
        public Column(Properties p, VoxelShape s) { super(p, s); registerDefaultState(stateDefinition.any().setValue(FenceBlock.NORTH, false).setValue(FenceBlock.EAST, false).setValue(FenceBlock.SOUTH, false).setValue(FenceBlock.WEST, false)); }
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(FenceBlock.NORTH, FenceBlock.EAST, FenceBlock.SOUTH, FenceBlock.WEST); }
    }
    static VoxelShape turn(VoxelShape s, int n) {
        for (int i = 0; i < n; i++) { VoxelShape[] o = {Shapes.empty()}; s.forAllBoxes((a, b, c, d, e, f) -> o[0] = Shapes.or(o[0], Shapes.box(1 - f, b, a, 1 - c, e, d))); s = o[0]; }
        return s;
    }
    static int idx(Direction d) { return switch (d) { case WEST -> 1; case NORTH -> 2; case EAST -> 3; default -> 0; }; }
    public static class Prop extends Block {
        public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
        final VoxelShape[] shapes = new VoxelShape[4]; final boolean smoke;
        public Prop(Properties p, VoxelShape s, boolean smoke) { super(p); this.smoke = smoke; for (int i = 0; i < 4; i++) shapes[i] = turn(s, i); registerDefaultState(stateDefinition.any().setValue(FACING, Direction.SOUTH)); }
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(FACING); }
        @Override protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return shapes[idx(s.getValue(FACING))]; }
        @Override public BlockState getStateForPlacement(net.minecraft.world.item.context.BlockPlaceContext c) { return defaultBlockState().setValue(FACING, c.getHorizontalDirection().getOpposite()); }
        @Override public void animateTick(BlockState s, Level l, BlockPos p, RandomSource r) { if (smoke && r.nextInt(3) == 0) l.addParticle(ParticleTypes.CAMPFIRE_COSY_SMOKE, p.getX() + .4 + r.nextDouble() * .2, p.getY() + 1.1, p.getZ() + .4 + r.nextDouble() * .2, 0, .018, 0); }
    }
    public static class Panel extends Block {
        public static final EnumProperty<Direction.Axis> AXIS = BlockStateProperties.HORIZONTAL_AXIS; final VoxelShape z, x;
        public Panel(Properties p, VoxelShape s) { super(p); z = s; x = turn(s, 1); registerDefaultState(stateDefinition.any().setValue(AXIS, Direction.Axis.Z)); }
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(AXIS); }
        @Override protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return s.getValue(AXIS) == Direction.Axis.Z ? z : x; }
        @Override public BlockState getStateForPlacement(net.minecraft.world.item.context.BlockPlaceContext c) { return defaultBlockState().setValue(AXIS, c.getHorizontalDirection().getClockWise().getAxis()); }
    }
    public static final IntegerProperty BASE = IntegerProperty.create("base", 0, 3), RISE = IntegerProperty.create("rise", 0, 6), SKEW = IntegerProperty.create("skew", 0, 2), END = IntegerProperty.create("end", 0, 2);
    public static final BooleanProperty EAVE = BooleanProperty.create("eave");
    /** 기와 한 칸. facing=물매가 내려가는 쪽, 높이 단위는 1/4칸. */
    public static class Roof extends Block {
        static final VoxelShape[][] S = new VoxelShape[4][28];
        public Roof(Properties p) { super(p); registerDefaultState(stateDefinition.any().setValue(Prop.FACING, Direction.SOUTH).setValue(BASE, 0).setValue(RISE, 2).setValue(SKEW, 1).setValue(EAVE, false)); }
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(Prop.FACING, BASE, RISE, SKEW, EAVE); }
        static VoxelShape slope(Direction d, int base, int rise) {
            int f = idx(d), k = base * 7 + rise; if (S[f][k] != null) return S[f][k];
            VoxelShape s = Shapes.empty();
            for (int i = 0; i < 4; i++) { double h = Math.min(16, Math.max(2, base * 4 + rise * (i + .5))); s = Shapes.or(s, Block.box(0, Math.max(0, h - 5), 12 - i * 4, 16, h, 16 - i * 4)); }
            return S[f][k] = turn(s, f);
        }
        @Override protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return slope(s.getValue(Prop.FACING), s.getValue(BASE), s.getValue(RISE)); }
    }
    public static class Hip extends Block {
        public Hip(Properties p) { super(p); registerDefaultState(stateDefinition.any().setValue(Prop.FACING, Direction.SOUTH).setValue(BASE, 0).setValue(RISE, 2).setValue(EAVE, false)); }
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(Prop.FACING, BASE, RISE, EAVE); }
        @Override protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return Roof.slope(s.getValue(Prop.FACING), s.getValue(BASE), s.getValue(RISE)); }
    }
    public static class Ridge extends Block {
        public Ridge(Properties p) { super(p); registerDefaultState(stateDefinition.any().setValue(Panel.AXIS, Direction.Axis.Z).setValue(BASE, 0).setValue(END, 0)); }
        @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(Panel.AXIS, BASE, END); }
        @Override protected VoxelShape getShape(BlockState s, BlockGetter l, BlockPos p, CollisionContext c) { return Block.box(0, 0, 0, 16, Math.min(16, s.getValue(BASE) * 4 + 6), 16); }
    }
}
