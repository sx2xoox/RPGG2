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

    /** 용맥 비석 둘레. 도착하자마자 잎에 파묻히지 않게 비워 둔다. */
    static boolean stone(Blueprint bp, int x, int z) { for (var e : bp.marks.entrySet()) if (e.getKey().startsWith("yong.") && Math.hypot(x - e.getValue().getX(), z - e.getValue().getZ()) < 9) return true; return false; }
    static void trees(Blueprint bp, int x0, int z0, Out o) {
        for (int cx = Math.floorDiv(x0 - 12, CELL); cx <= Math.floorDiv(x0 + 27, CELL); cx++) for (int cz = Math.floorDiv(z0 - 12, CELL); cz <= Math.floorDiv(z0 + 27, CELL); cz++) {
            int x = cx * CELL + (int) (rnd(cx, cz, 101) * CELL), z = cz * CELL + (int) (rnd(cx, cz, 102) * CELL); double k = rnd(cx, cz, 103), den = fbm(x / 48.0, z / 48.0, 2, 104) * .5 + .5; Region g = Region.at(x + 14 * val(x / 20.0, z / 20.0, 105), z + 14 * val(x / 20.0, z / 20.0, 106));
            if (bp.isReserved(x, z) || Terrain.road(x, z)[0] < 5 || stone(bp, x, z)) continue; int y = Terrain.top(x, z); if (y < 63 || Terrain.shore(x, z) < 7 || Terrain.paddy(x, z) > .02 || Math.hypot(x - 425, z - 530) < 70) continue; double slope = Math.abs(Terrain.cell(x + 2, z) - Terrain.cell(x - 2, z)) + Math.abs(Terrain.cell(x, z + 2) - Terrain.cell(x, z - 2)); int s = hash(cx, cz, 107) & 0xffff;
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
    /** 나무 한 그루의 줄기와 가지. 면으로 이어지는 길만 놓고, 이어진 쪽을 기억했다가 한꺼번에 내놓는다. */
    static final class Wood {
        final java.util.Map<Long, int[]> m = new java.util.LinkedHashMap<>(); final Block log, thick, thin; double x, y, z; Wood(Block log, String n, double x, double y, double z) { this.log = log; thick = GBlocks.get("julgi_" + n); thin = GBlocks.get("gaji_" + n); this.x = x; this.y = y; this.z = z; }
        static int r(double v) { return (int) Math.round(v); } static long key(int x, int y, int z) { return net.minecraft.core.BlockPos.asLong(x, y, z); }
        int[] cell(int x, int y, int z, int w) { int[] c = m.computeIfAbsent(key(x, y, z), k -> new int[]{w, 0}); c[0] = Math.max(c[0], w); return c; }
        Wood from(double a, double b, double c) { x = a; y = b; z = c; return this; }
        /** 지금 자리에서 한 점까지 뻗는다. w: 0 가지, 1 줄기, 2 통나무. */
        Wood to(double tx, double ty, double tz, int w) { double d = Math.max(Math.abs(tx - x), Math.max(Math.abs(ty - y), Math.abs(tz - z))); int n = Math.max(1, (int) Math.ceil(d * 2)), cx = r(x), cy = r(y), cz = r(z); cell(cx, cy, cz, w);
            for (int i = 1; i <= n; i++) { int nx = r(x + (tx - x) * i / n), ny = r(y + (ty - y) * i / n), nz = r(z + (tz - z) * i / n); while (cx != nx || cy != ny || cz != nz) { int s; int ox = cx, oy = cy, oz = cz; if (cx != nx) { s = nx > cx ? 5 : 4; cx += Integer.signum(nx - cx); } else if (cz != nz) { s = nz > cz ? 3 : 2; cz += Integer.signum(nz - cz); } else { s = ny > cy ? 1 : 0; cy += Integer.signum(ny - cy); } cell(ox, oy, oz, w)[1] |= 1 << s; cell(cx, cy, cz, w)[1] |= 1 << (s ^ 1); } }
            x = tx; y = ty; z = tz; return this; }
        /** 밑동: 땅속까지 통나무로 박고 뿌리를 몇 갈래 벌린다. */
        Wood root(int x, int y, int z, int s, int n) { for (int k = -3; k < 0; k++) cell(x, y + k, z, 2); for (int i = 0; i < 4; i++) if (i < n) { int d = i + s & 3, dx = d == 0 ? 1 : d == 1 ? -1 : 0, dz = d == 2 ? 1 : d == 3 ? -1 : 0, g = Terrain.top(x + dx, z + dz); if (g > y) continue; cell(x, y, z, 2)[1] |= 1 << (d == 0 ? 5 : d == 1 ? 4 : d == 2 ? 3 : 2); int[] c = cell(x + dx, y, z + dz, 1); c[1] |= 1 << (d == 0 ? 4 : d == 1 ? 5 : d == 2 ? 2 : 3) | 1; for (int k = y - 1; k >= Math.max(g - 1, y - 3); k--) cell(x + dx, k, z + dz, 1)[1] |= 3; } return this; }
        void done(Out o) { m.forEach((k, c) -> { int x = net.minecraft.core.BlockPos.getX(k), y = net.minecraft.core.BlockPos.getY(k), z = net.minecraft.core.BlockPos.getZ(k); o.put(x, y, z, c[0] == 2 ? log(log, Direction.Axis.Y) : ((GBlocks.Branch) (c[0] == 1 ? thick : thin)).of(c[1]), false); }); }
    }
    /** 구름처럼 납작하게 얹힌 잎. 가장자리는 한 겹, 가운데만 도톰하다. */
    static void pad(double x, int y, double z, double r, int s, BlockState leaf, Out o) { int q = (int) Math.ceil(r) + 1, cx = (int) Math.round(x), cz = (int) Math.round(z); for (int i = -q; i <= q; i++) for (int j = -q; j <= q; j++) { double d = Math.hypot(i * (1 + .12 * ((s & 1) * 2 - 1)), j * (1 - .12 * ((s & 1) * 2 - 1))) + .7 * (rnd(cx + i, cz + j + y, 21) - .5); if (d > r) continue; o.put(cx + i, y, cz + j, leaf, true); if (d < r * .62) o.put(cx + i, y + 1, cz + j, leaf, true); if (d > r * .45 && d < r * .8 && rnd(cx + i, cz + j - y, 22) < .28) o.put(cx + i, y - 1, cz + j, leaf, true); } }
    static void zelkova(int x, int y, int z, int s, Out o) { broad(x, y, z, s, b("neutip"), b("neutip"), o); }
    static void maple(int x, int y, int z, int s, Out o) { String[] c = {"danpung_red", "danpung_red", "danpung_orange", "danpung_yellow"}; broad(x, y, z, s, b(c[s & 3]), b(c[(s >> 2 & 1) + (s & 2)]), o); }
    /** 밑동에서 몇 갈래로 벌어져 우산처럼 퍼지는 나무. */
    static void broad(int x, int y, int z, int s, BlockState l, BlockState a, Out o) {
        Wood w = new Wood(Blocks.DARK_OAK_LOG, "neuti", x, y, z); boolean big = (s >> 7 & 7) == 0; int h = (big ? 4 : 2) + (s >> 4 & 1), n = (big ? 6 : 4) + (s >> 9 & 1); double t0 = rnd(s, 1, 1) * 6.28, lx = x + Math.cos(t0) * .8, lz = z + Math.sin(t0) * .8, ty = y + h; w.root(x, y, z, s, 2 + (s >> 5 & 1)).to(x, y + h * .5, z, 2).to(lx, ty, lz, big ? 2 : 1);
        for (int i = 0; i < n; i++) { double t = t0 + i * 6.283 / n + .7 * (rnd(s, i, 3) - .5), len = (big ? 3.6 : 2.3) + 1.3 * rnd(s, i, 4), up = 2 + 2.2 * rnd(s, i, 5) + (big ? 1.5 : 0), mx = lx + Math.cos(t) * len * .45, mz = lz + Math.sin(t) * len * .45, ex = lx + Math.cos(t) * len, ez = lz + Math.sin(t) * len, ey = ty + up; w.from(lx, ty, lz).to(mx, ty + up * .6, mz, 1).to(ex, ey, ez, 0); blob((int) Math.round(ex), (int) Math.round(ey) + 1, (int) Math.round(ez), 2.2 + .7 * rnd(s, i, 6), 1.5 + .3 * rnd(s, i, 7), s + i, l, a, o); }
        double top = ty + (big ? 6 : 4.2); w.from(lx, ty, lz).to(lx + .5, top, lz - .4, big ? 1 : 0); blob((int) Math.round(lx), (int) Math.round(top) + 1, (int) Math.round(lz), big ? 3.3 : 2.6, 1.8, s + 9, l, a, o); w.done(o);
    }
    /** 소나무. 휘어 오른 줄기에서 가지가 번갈아 나오고, 그 끝마다 솔잎이 구름처럼 얹힌다. */
    static void pine(int x, int y, int z, int s, Out o) {
        boolean old = (s >> 7 & 7) == 0; int h = (old ? 12 : 8) + (s >> 3 & 3); double t = rnd(s, 1, 11) * 6.28, lean = (old ? 2.4 : 1.5) * (.5 + rnd(s, 2, 11)); BlockState leaf = b("solip"); Wood w = new Wood(Blocks.SPRUCE_LOG, "sol", x, y, z).root(x, y, z, s, 1 + (s & 1)); w.to(x, y + 1, z, 2); double[][] c = new double[h + 1][];
        for (int k = 0; k <= h; k++) { double q = (double) k / h, b = lean * Math.sin(q * 4.4) + lean * .5 * q; c[k] = new double[]{x + Math.cos(t) * b + .5 * Math.sin(q * 7 + t) * q, z + Math.sin(t) * b + .5 * Math.cos(q * 6 + t) * q}; if (k > 1) w.to(c[k][0], y + k, c[k][1], k < h * .72 ? 1 : 0); }
        int i = 0; for (double k = h * .42; k < h - 1.2; k += old ? 2.4 : 2.1, i++) { int v = (int) k; double q = t + 1.2 + i * 2.5, len = (old ? 3.6 : 2.5) * (1.15 - .5 * k / h) + rnd(s, i, 12), ex = c[v][0] + Math.cos(q) * len, ez = c[v][1] + Math.sin(q) * len; w.from(c[v][0], y + v, c[v][1]).to(c[v][0] + Math.cos(q) * len * .55, y + v, c[v][1] + Math.sin(q) * len * .55, 0).to(ex, y + v + 1, ez, 0); pad(ex, y + v + 1, ez, (old ? 2.6 : 2.0) + .6 * rnd(s, i, 13), s + i, leaf, o); }
        pad(c[h][0], y + h, c[h][1], old ? 3.2 : 2.5, s, leaf, o); w.done(o);
    }
    /** 눈 얹은 전나무. */
    static void fir(int x, int y, int z, int s, Out o) {
        int h = 9 + (s >> 3 & 5); BlockState leaf = b("solip"), snow = Blocks.SNOW.defaultBlockState(); for (int k = -2; k < h; k++) o.put(x, y + k, z, log(Blocks.SPRUCE_LOG, Direction.Axis.Y), false);
        for (int k = 2; k <= h + 1; k++) { double r = (h + 2 - k) * .34 * ((k & 1) == 0 ? 1 : .62) + .3; int q = (int) Math.ceil(r); for (int i = -q; i <= q; i++) for (int j = -q; j <= q; j++) { double d = Math.hypot(i, j); if (d > r + .3 * rnd(x + i, z + j + k, 18)) continue; o.put(x + i, y + k, z + j, leaf, true); if ((k & 1) == 0 && d > r - 1.3 && rnd(x + i, z + j - k, 19) < .75 || k == h + 1) o.put(x + i, y + k + 1, z + j, snow.setValue(SnowLayerBlock.LAYERS, 1 + (hash(i, j, s) & 1)), true); } }
    }
    /** 버드나무. 벌어진 가지 끝에서 실가지가 길게 늘어진다. */
    static void willow(int x, int y, int z, int s, Out o) {
        int h = 4 + (s >> 3 & 1); double t0 = rnd(s, 1, 17) * 6.28, lx = x + Math.cos(t0) * 1.1, lz = z + Math.sin(t0) * 1.1; BlockState l = b("beodeul"); Wood w = new Wood(Blocks.OAK_LOG, "beodeul", x, y, z).root(x, y, z, s, 2); w.to(x, y + 1, z, 2).to(lx, y + h, lz, 1);
        for (int i = 0; i < 5; i++) { double t = t0 + i * 1.2566 + .4 * rnd(s, i, 18), len = 2.2 + 1.1 * rnd(s, i, 19), ex = lx + Math.cos(t) * len, ez = lz + Math.sin(t) * len; w.from(lx, y + h, lz).to(ex, y + h + 2, ez, 0); pad(ex, y + h + 2, ez, 2.1, s + i, l, o);
            for (int k = 0; k < 4; k++) { double q = t + (k - 1.5) * .42, d = len + 1.5 + .5 * rnd(s + i, k, 20); int ax = (int) Math.round(lx + Math.cos(q) * d), az = (int) Math.round(lz + Math.sin(q) * d), n = 2 + (hash(s + i, k, 13) & 3); for (int v = 0; v < n; v++) o.put(ax, y + h + 1 - v, az, l, true); } }
        pad(lx, y + h + 3, lz, 2.4, s, l, o); w.done(o);
    }
    /** 매화. 꺾이며 자란 짧은 줄기에 가는 가지, 가지 끝마다 작은 꽃송이. */
    static void plum(int x, int y, int z, int s, Out o) {
        double px = x, pz = z, t = rnd(s, 1, 14) * 6.28; BlockState l = b("maehwa"); Wood w = new Wood(Blocks.DARK_OAK_LOG, "neuti", x, y, z).root(x, y, z, s, 1); double nx = x + Math.cos(t) * 1.3, nz = z + Math.sin(t) * 1.3; w.to(x, y + 1, z, 1).to(nx, y + 2, nz, 1).to(nx - Math.cos(t) * .9, y + 4, nz - Math.sin(t) * .9, 1); px = w.x; pz = w.z;
        for (int i = 0; i < 5; i++) { double q = t + i * 1.2566 + .6 * rnd(s, i, 15), len = 1.8 + 1.3 * rnd(s, i, 16), by = y + (i & 1) + 3, ex = px + Math.cos(q) * len, ez = pz + Math.sin(q) * len, ey = by + 1.4 + rnd(s, i, 17); w.from(px, by, pz).to(ex, ey, ez, 0); blob((int) Math.round(ex), (int) Math.round(ey) + 1, (int) Math.round(ez), 1.55 + .4 * rnd(s, i, 18), 1.05, s + i, l, l, o); } blob((int) Math.round(px), y + 6, (int) Math.round(pz), 1.7, 1.1, s, l, l, o); w.from(px, y + 4, pz).to(px, y + 5, pz, 0); w.done(o);
    }
    /** 고사목. 잎 없이 갈라진 가지만 남았다. */
    static void dead(int x, int y, int z, int s, Out o) {
        int h = 4 + (s & 3); double t = rnd(s, 1, 16) * 6.28, lx = x + Math.cos(t) * 1.6, lz = z + Math.sin(t) * 1.6; Wood w = new Wood(Blocks.PALE_OAK_LOG, "gosa", x, y, z).root(x, y, z, s, 2); w.to(x, y + 1, z, 2).to(x + Math.cos(t) * .5, y + h * .6, z + Math.sin(t) * .5, 1).to(lx, y + h, lz, 1);
        for (int i = 0; i < 4; i++) { double q = t + .8 + i * 1.7, k = i < 2 ? .6 : 1, bx = x + (lx - x) * k * k, bz = z + (lz - z) * k * k, by = y + h * k, len = 1.8 + 1.2 * rnd(s, i, 23), ex = bx + Math.cos(q) * len, ez = bz + Math.sin(q) * len, ey = by + 1 + rnd(s, i, 24); w.from(bx, by, bz).to(ex, ey, ez, 0).to(ex + Math.cos(q + .9) * .8, ey + 1.6, ez + Math.sin(q + .9) * .8, 0); if ((i & 1) == 0) w.from(ex, ey, ez).to(ex + Math.cos(q - 1.1) * 1.4, ey + .6, ez + Math.sin(q - 1.1) * 1.4, 0); } w.done(o);
    }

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
