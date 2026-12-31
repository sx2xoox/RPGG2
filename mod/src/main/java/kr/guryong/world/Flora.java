package kr.guryong.world;

import static kr.guryong.world.Noise.*;
import kr.guryong.block.GBlocks;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.*;

/** 나무와 풀. 격자 칸마다 한 그루를 정하므로 청크 경계에서도 이어진다. */
final class Flora {
    interface Out { void put(int x, int y, int z, BlockState s, boolean soft); }
    static BlockState b(String s) { return GBlocks.st(s); }
    static BlockState log(Block k, Direction.Axis a) { return k.defaultBlockState().setValue(RotatedPillarBlock.AXIS, a); }
    static final int CELL = 6;

    static void trees(Blueprint bp, int x0, int z0, Out o) {
        for (int cx = Math.floorDiv(x0 - 12, CELL); cx <= Math.floorDiv(x0 + 27, CELL); cx++) for (int cz = Math.floorDiv(z0 - 12, CELL); cz <= Math.floorDiv(z0 + 27, CELL); cz++) {
            int x = cx * CELL + (int) (rnd(cx, cz, 101) * CELL), z = cz * CELL + (int) (rnd(cx, cz, 102) * CELL); double k = rnd(cx, cz, 103), den = fbm(x / 48.0, z / 48.0, 2, 104) * .5 + .5; Region g = Region.at(x + 14 * val(x / 20.0, z / 20.0, 105), z + 14 * val(x / 20.0, z / 20.0, 106));
            if (bp.isReserved(x, z) || Terrain.road(x, z)[0] < 5) continue; int y = Terrain.top(x, z); if (y < 63 || Terrain.shore(x, z) < 7 || Terrain.paddy(x, z) > .02 || Math.hypot(x - 425, z - 530) < 70) continue; double slope = Math.abs(Terrain.cell(x + 2, z) - Terrain.cell(x - 2, z)) + Math.abs(Terrain.cell(x, z + 2) - Terrain.cell(x, z - 2)); int s = hash(cx, cz, 107) & 0xffff;
            switch (g) {
                case JUKRIM -> { if (k < .32 + .66 * den && slope < 9) { grove(x, y, z, s, o); } }
                case HONGYEOP -> { if (k < .18 + .6 * den && slope < 7) maple(x, y, z, s, o); else if (k > .94 && slope < 11) pine(x, y, z, s, o); }
                case UNMONG -> { if (y > 74 ? k < .55 : k < .12 * den + .03 && slope < 4) { if (y > 74) pine(x, y, z, s, o); else willow(x, y, z, s, o); } }
                case MUYEONG -> { if (k < .1 + .36 * den && slope < 8) { if ((s & 3) == 0) dead(x, y, z, s, o); else pine(x, y, z, s, o); } }
                case BUKSEOL -> { if (k < .62 * den && slope < 9 && y < 150) fir(x, y, z, s, o); else if (k > .985 && slope < 5) plum(x, y, z, s, o); }
                case HEUKRYONG, GWIMUN, GWIHYEOL -> { if (k < (g == Region.HEUKRYONG ? .02 + .05 * den : .16 * den + .03) && slope < 7) dead(x, y, z, s, o); }
                case CHEONGHA, NAKAN -> { if (k < (Math.abs(x) < 148 && Math.abs(z + 130) < 138 ? .035 : .07) && slope < 4) { if ((s & 3) == 0) plum(x, y, z, s, o); else if (Terrain.riverDist(x, z) < 26) willow(x, y, z, s, o); else if ((s & 3) == 1) zelkova(x, y, z, s, o); else pine(x, y, z, s, o); } }
                default -> { if (y > 128) { if (k < .1) pine(x, y, z, s, o); } else if (k < .04 + .4 * smooth(.45, .75, den) && slope < 8) { int m = s & 7; if (m < 4) pine(x, y, z, s, o); else if (m < 7) zelkova(x, y, z, s, o); else if ((s & 24) == 0) maple(x, y, z, s, o); else plum(x, y, z, s, o); } }
            }
        }
    }
    static void grove(int x, int y, int z, int s, Out o) {
        int n = 2 + (s & 3);
        for (int i = 0; i < n; i++) { int px = x + (hash(s, i, 1) & 7) - 3, pz = z + (hash(s, i, 2) & 7) - 3; if (Terrain.road(px, pz)[0] < 3.4) continue; int py = Terrain.top(px, pz); if (Math.abs(py - y) > 4) continue; int h = 11 + (hash(s, i, 3) & 7); double lx = (rnd(s, i, 4) - .5) * .16, lz = (rnd(s, i, 5) - .5) * .16; int qx = px, qz = pz;
            for (int k = 0; k < h; k++) { qx = px + (int) Math.round(lx * k * k / h * 1.6); qz = pz + (int) Math.round(lz * k * k / h * 1.6); o.put(qx, py + k, qz, b("wangdae"), false); if (k > h * .45 && rnd(s + k, i, 6) < .75) { int d = hash(s + k, i, 7) & 3; int dx = d == 0 ? 1 : d == 1 ? -1 : 0, dz = d == 2 ? 1 : d == 3 ? -1 : 0; o.put(qx + dx, py + k, qz + dz, b("daeip"), true); if (k > h * .7) { o.put(qx + dx + dz, py + k, qz + dz - dx, b("daeip"), true); } } }
            o.put(qx, py + h, qz, b("daeip"), true); o.put(qx, py + h + 1, qz, b("daeip"), true); }
    }
    static void blob(int x, int y, int z, double rx, double ry, int s, BlockState leaf, BlockState alt, Out o) {
        int r = (int) Math.ceil(rx), v = (int) Math.ceil(ry); for (int i = -r; i <= r; i++) for (int k = -v; k <= v; k++) for (int j = -r; j <= r; j++) { double d = (i * i + j * j) / (rx * rx) + (k * k) / (ry * ry); if (d < .82 + .4 * rnd(x + i + s, z + j + k * 31, 8)) o.put(x + i, y + k, z + j, rnd(x + i, z + j + k * 7, 9) < .16 ? alt : leaf, true); }
    }
    static void zelkova(int x, int y, int z, int s, Out o) { broad(x, y, z, s, b("neutip"), b("neutip"), o); }
    static void maple(int x, int y, int z, int s, Out o) { String[] c = {"danpung_red", "danpung_red", "danpung_orange", "danpung_yellow"}; broad(x, y, z, s, b(c[s & 3]), b(c[(s >> 2 & 1) + (s & 2)]), o); }
    static void broad(int x, int y, int z, int s, BlockState l, BlockState a, Out o) {
        int h = 5 + (s >> 4 & 3); double px = x, pz = z, dx = (rnd(s, 1, 1) - .5) * .7, dz = (rnd(s, 2, 1) - .5) * .7;
        for (int k = -2; k < h; k++) { o.put((int) Math.round(px), y + k, (int) Math.round(pz), log(Blocks.DARK_OAK_LOG, Direction.Axis.Y), false); if (k > 0) { px += dx; pz += dz; dx *= .8; dz *= .8; } } int tx = (int) Math.round(px), tz = (int) Math.round(pz);
        for (int i = 0; i < 4; i++) { double t = i * 1.57 + rnd(s, i, 3) * 1.2; int len = 2 + (hash(s, i, 4) & 1), by = y + h - 2 + (i & 1); for (int k = 1; k <= len; k++) o.put(tx + (int) Math.round(Math.cos(t) * k), by + k / 2, tz + (int) Math.round(Math.sin(t) * k), log(Blocks.DARK_OAK_LOG, Math.abs(Math.cos(t)) > .7 ? Direction.Axis.X : Direction.Axis.Z), false); blob(tx + (int) Math.round(Math.cos(t) * (len + 1)), by + 1 + len / 2, tz + (int) Math.round(Math.sin(t) * (len + 1)), 2.5 + rnd(s, i, 5) * .8, 1.9, s + i, l, a, o); }
        blob(tx, y + h + 1, tz, 3, 2.3, s + 9, l, a, o);
    }
    static void pine(int x, int y, int z, int s, Out o) {   // 구불구불한 줄기에 층층이 얹힌 솔잎
        int h = 7 + (s >> 3 & 5); double px = x, pz = z, t = rnd(s, 1, 11) * 6.28, dx = Math.cos(t) * .42, dz = Math.sin(t) * .42; Block lg = Blocks.SPRUCE_LOG; BlockState leaf = b("solip");
        for (int k = -2; k < h; k++) { int ix = (int) Math.round(px), iz = (int) Math.round(pz); o.put(ix, y + k, iz, log(lg, Direction.Axis.Y), false); if (k > 0) { double f = Math.sin(k * .9 + t); px += dx * f; pz += dz * f; int nx = (int) Math.round(px), nz = (int) Math.round(pz); if (nx != ix && nz != iz) o.put(nx, y + k, iz, log(lg, Direction.Axis.X), false); }
            if (k >= h * .45 && (k - (int) (h * .45)) % 2 == 0 && k < h - 1) { double q = t + k * 2.1; int len = 2 + (hash(s, k, 12) & 1); int ex = 0, ez = 0; for (int m = 1; m <= len; m++) { ex = (int) Math.round(px + Math.cos(q) * m); ez = (int) Math.round(pz + Math.sin(q) * m); o.put(ex, y + k, ez, log(lg, Math.abs(Math.cos(q)) > .7 ? Direction.Axis.X : Direction.Axis.Z), false); } blob(ex, y + k + 1, ez, 2.5, .8, s + k, leaf, leaf, o); } }
        blob((int) Math.round(px), y + h, (int) Math.round(pz), 2.7, 1.1, s, leaf, leaf, o);
    }
    /** 눈 얹은 전나무. */
    static void fir(int x, int y, int z, int s, Out o) {
        int h = 9 + (s >> 3 & 5); BlockState leaf = b("solip"), snow = Blocks.SNOW.defaultBlockState(); for (int k = -2; k < h; k++) o.put(x, y + k, z, log(Blocks.SPRUCE_LOG, Direction.Axis.Y), false);
        for (int k = 2; k <= h + 1; k++) { double r = (h + 2 - k) * .34 * ((k & 1) == 0 ? 1 : .62) + .3; int q = (int) Math.ceil(r); for (int i = -q; i <= q; i++) for (int j = -q; j <= q; j++) { double d = Math.hypot(i, j); if (d > r + .3 * rnd(x + i, z + j + k, 18)) continue; o.put(x + i, y + k, z + j, leaf, true); if ((k & 1) == 0 && d > r - 1.3 && rnd(x + i, z + j - k, 19) < .75 || k == h + 1) o.put(x + i, y + k + 1, z + j, snow.setValue(SnowLayerBlock.LAYERS, 1 + (hash(i, j, s) & 1)), true); } }
    }
    static void willow(int x, int y, int z, int s, Out o) {
        int h = 5 + (s >> 3 & 1); for (int k = -2; k < h; k++) o.put(x, y + k, z, log(Blocks.OAK_LOG, Direction.Axis.Y), false); BlockState l = b("beodeul"); blob(x, y + h, z, 3.1, 1.7, s, l, l, o);
        for (int i = 0; i < 16; i++) { if (rnd(s, i, 17) < .42) continue; double t = i * .3927; int lx = x + (int) Math.round(Math.cos(t) * 3.1), lz = z + (int) Math.round(Math.sin(t) * 3.1), n = 2 + (hash(s, i, 13) & 3); for (int k = 0; k < n; k++) o.put(lx, y + h - 1 - k, lz, l, true); }
    }
    static void plum(int x, int y, int z, int s, Out o) { int h = 4; double px = x, pz = z; for (int k = -1; k < h; k++) { o.put((int) Math.round(px), y + k, (int) Math.round(pz), log(Blocks.DARK_OAK_LOG, Direction.Axis.Y), false); px += (rnd(s, k, 14) - .5) * 1.1; pz += (rnd(s, k, 15) - .5) * 1.1; } BlockState l = b("maehwa"); for (int i = 0; i < 3; i++) { double t = i * 2.1 + s; blob((int) Math.round(px + Math.cos(t) * 1.8), y + h + (i & 1), (int) Math.round(pz + Math.sin(t) * 1.8), 1.9, 1.1, s + i, l, l, o); } }
    static void dead(int x, int y, int z, int s, Out o) { int h = 5 + (s & 3); double px = x, pz = z, t = rnd(s, 1, 16) * 6.28; for (int k = -2; k < h; k++) { o.put((int) Math.round(px), y + k, (int) Math.round(pz), log(Blocks.PALE_OAK_LOG, Direction.Axis.Y), false); if (k > 1) { px += Math.cos(t) * .35; pz += Math.sin(t) * .35; } if (k > 2) { double q = t + k * 2.4; for (int m = 1; m < 3; m++) o.put((int) Math.round(px + Math.cos(q) * m), y + k + (m > 1 ? 1 : 0), (int) Math.round(pz + Math.sin(q) * m), log(Blocks.PALE_OAK_WOOD, Direction.Axis.Y), false); } } }

    /** 지면 한 칸 위 장식. */
    static BlockState ground(Region g, int x, int y, int z) {
        double k = rnd(x, z, 120), p = fbm(x / 11.0, z / 11.0, 2, 121) * .5 + .5; if (y <= 62) return null;
        BlockState grass = Blocks.SHORT_GRASS.defaultBlockState(), fern = Blocks.FERN.defaultBlockState();
        return switch (g) {
            case HONGYEOP -> k < .3 * p + .06 ? b("nakyeop") : k > .95 ? grass : null; case JUKRIM -> k < .12 ? fern : k < .2 ? grass : k > .985 ? b("nakyeop") : null;
            case UNMONG -> k < .55 * p * p + .05 ? b("galdae") : k > .93 ? grass : null; case BUKSEOL -> k > .985 && y < 130 ? fern : null; case GWIMUN, GWIHYEOL -> k < .06 ? Blocks.DEAD_BUSH.defaultBlockState() : null; case HEUKRYONG -> k < .05 ? Blocks.PALE_HANGING_MOSS.defaultBlockState().is(Blocks.AIR) ? null : grass : null;
            case MUYEONG -> k < .16 ? grass : k < .19 ? fern : null; default -> k < .5 * smooth(.5, .8, p) ? b("eoksae") : k < .17 + .2 * p ? grass : k > .994 ? Blocks.DANDELION.defaultBlockState() : null; };
    }
    /** 채집물. 지역마다 나는 것이 다르다. */
    static BlockState node(Region g, int x, int z, double slope) {
        double k = rnd(x, z, 130); if (k > .0032) return null; int s = hash(x, z, 131) & 7; boolean rock = slope > 3 || s < 2;
        String id = switch (g) { case CHEONGHA -> null; case DEULPAN, TAPGOL, NAKAN -> rock ? "gwang_cheol" : "yakcho_dangui"; case JUKRIM -> rock ? "gwang_cheol" : s > 5 ? "yakcho_yeongji" : "yakcho_dangui"; case HONGYEOP -> rock ? "gwang_cheongdong" : s > 5 ? "yakcho_hongsam" : "yakcho_dangui"; case UNMONG -> rock ? "gwang_cheongdong" : "yakcho_yeongji"; case MUYEONG -> rock ? "gwang_cheongdong" : s > 4 ? "yakcho_hongsam" : "yakcho_yeongji"; case BUKSEOL -> rock ? "gwang_hanok" : "yakcho_seolcho"; case HEUKRYONG -> rock ? "gwang_heuk" : "yakcho_seolcho"; case GWIMUN, GWIHYEOL -> rock ? "gwang_heuk" : "yakcho_gwihwa"; };
        if (id == null) return null; BlockState b = b(id); return b.hasProperty(GBlocks.Prop.FACING) ? b.setValue(GBlocks.Prop.FACING, Direction.from2DDataValue(s & 3)) : b;
    }
}
