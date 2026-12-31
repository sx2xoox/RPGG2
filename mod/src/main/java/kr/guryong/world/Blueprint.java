package kr.guryong.world;

import it.unimi.dsi.fastutil.longs.*;
import java.util.*;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

/** 월드 좌표로 적는 건축 결과물. 청크별로 나눠 담아 생성 때 그대로 옮긴다. */
public final class Blueprint {
    public final Long2ObjectOpenHashMap<Long2ObjectOpenHashMap<BlockState>> chunks = new Long2ObjectOpenHashMap<>();
    public record Built(String name, int x, int y, int z, int rx, int rz, long hash) {}
    public final List<Built> built = new ArrayList<>();
    public final Map<String, BlockPos> marks = new LinkedHashMap<>();
    /** 나무가 들어가면 안 되는 자리. */
    public final LongOpenHashSet reserved = new LongOpenHashSet();
    final LongOpenHashSet paths = new LongOpenHashSet();
    public boolean isPath(int x, int z) { return paths.contains(((long) x << 32) ^ (z & 0xffffffffL)); }
    public void path(int x, int z) { paths.add(((long) x << 32) ^ (z & 0xffffffffL)); }
    long hash; int count;
    static long ck(int x, int z) { return ((long) (x >> 4) << 32) ^ ((z >> 4) & 0xffffffffL); }
    public void set(int x, int y, int z, BlockState s) { chunks.computeIfAbsent(ck(x, z), k -> new Long2ObjectOpenHashMap<>()).put(BlockPos.asLong(x, y, z), s); hash = hash * 31 + s.hashCode() * 7L + (x * 13L ^ y * 7L ^ z); count++; }
    public BlockState get(int x, int y, int z) { var m = chunks.get(ck(x, z)); return m == null ? null : m.get(BlockPos.asLong(x, y, z)); }
    public boolean isReserved(int x, int z) { return reserved.contains(((long) x << 32) ^ (z & 0xffffffffL)); }
    public void reserve(int x0, int z0, int x1, int z1) { for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++) reserved.add(((long) x << 32) ^ (z & 0xffffffffL)); }
}
