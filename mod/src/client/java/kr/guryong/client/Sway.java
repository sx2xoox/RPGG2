package kr.guryong.client;

import kr.guryong.block.GBlocks;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.*;

/** 바람에 흔들리는 것의 갈래: 1 잎, 2 풀, 3 두 칸짜리 풀의 윗칸, 4 창, 5 풀 블록. */
public final class Sway {
    public static final ThreadLocal<int[]> NOW = ThreadLocal.withInitial(() -> new int[2]);
    /** 풀잎이 받을 바로 위 칸의 밝기. 네 꼭짓점 몫을 한데 묶는다. */
    public static long light() { int l = NOW.get()[1]; long o = (l & 0xFF | l >>> 8 & 0xFF00) & 0xFFFFL; return o << 48 | o << 32 | o << 16 | o; }
    static final Block G1 = GBlocks.get("chang_grid"), G2 = GBlocks.get("chang_ddi"), G3 = GBlocks.get("chang_low");
    public static int kind(BlockState s) { Block b = s.getBlock(); Integer k = GBlocks.SWAY.get(b); if (k != null) return k; if (b == G1 || b == G2 || b == G3) return 4; if (b instanceof LeavesBlock) return 1; if (b instanceof DoublePlantBlock) return s.getValue(DoublePlantBlock.HALF) == DoubleBlockHalf.UPPER ? 3 : 2; return b == Blocks.GRASS_BLOCK ? 5 : b instanceof VegetationBlock ? 2 : 0; }
}
