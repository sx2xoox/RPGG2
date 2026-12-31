package kr.guryong.world;

import java.util.*;
import kr.guryong.block.GBlocks;
import net.minecraft.core.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.*;

/** 건축 도구. 건물은 지역좌표(u=가로, v=앞쪽)로 짓고 rot만큼 돌려 놓는다. */
public final class Arch {
    public final Blueprint bp; final Random r;
    int ox, oy, oz, rot;
    public Arch(Blueprint bp, long seed) { this.bp = bp; r = new Random(seed); }
    static final Direction[] DIR = {Direction.SOUTH, Direction.WEST, Direction.NORTH, Direction.EAST};
    static BlockState b(String id) { return GBlocks.st(id); }
    static final BlockState AIR = Blocks.AIR.defaultBlockState();

    public Arch at(int x, int y, int z, int rot) { ox = x; oy = y; oz = z; this.rot = rot & 3; return this; }
    int wx(int u, int v) { return ox + switch (rot) { case 1 -> -v; case 2 -> -u; case 3 -> v; default -> u; }; }
    int wz(int u, int v) { return oz + switch (rot) { case 1 -> u; case 2 -> -v; case 3 -> -u; default -> v; }; }
    Direction dir(int d) { return DIR[(d + rot) & 3]; }   // 0=앞 1=왼(-u) 2=뒤 3=오른(+u)
    public void set(int u, int y, int v, BlockState s) { bp.set(wx(u, v), oy + y, wz(u, v), s); }
    void set(int u, int y, int v, String id) { set(u, y, v, b(id)); }
    boolean empty(int u, int y, int v) { BlockState s = bp.get(wx(u, v), oy + y, wz(u, v)); return s == null || s.isAir(); }
    void prop(int u, int y, int v, String id, int d) { set(u, y, v, b(id).setValue(GBlocks.Prop.FACING, dir(d))); }
    void panel(int u, int y, int v, String id, boolean alongU) { set(u, y, v, b(id).setValue(GBlocks.Panel.AXIS, alongU == ((rot & 1) == 0) ? Direction.Axis.X : Direction.Axis.Z)); }
    void stair(int u, int y, int v, String id, int up) { set(u, y, v, b(id).setValue(StairBlock.FACING, dir(up))); }
    void slab(int u, int y, int v, String id, boolean top) { set(u, y, v, b(id).setValue(SlabBlock.TYPE, top ? SlabType.TOP : SlabType.BOTTOM)); }
    int ground(int u, int v) { return Terrain.top(wx(u, v), wz(u, v)) - oy; }

    // ───── 지붕
    public enum Shape { HIP, GABLE, PALJAK }
    static double profile(double d, double k) { return .40 * d + .036 * k * d * d; }
    /** 중심 (cu,cv), 처마까지 반폭 hu/hv(양쪽 포함 2h+1칸), y0=처마 높이. cut>0이면 그 깊이까지만 덮는 차양. */
    public void roof(String t, Shape shape, int cu, int cv, int hu, int hv, double y0, double steep, double lift, int cut, double broken) {
        int W = 2 * hu + 1, D = 2 * hv + 1; boolean alongU = W >= D; int kDepth = shape == Shape.PALJAK ? Math.max(2, Math.min(W, D) / 2 - 2) : 0;
        for (int i = 0; i < W; i++) for (int j = 0; j < D; j++) {
            double cx = Math.min(i + .5, W - i - .5), cz = Math.min(j + .5, D - j - .5), a = alongU ? cx : cz, c = alongU ? cz : cx; boolean gable = shape == Shape.GABLE || shape == Shape.PALJAK && a > kDepth;
            double d = gable ? c : Math.min(cx, cz); if (cut > 0 && d > cut) continue;
            if (broken > 0 && Noise.val((wx(cu, cv) + i) / 3.1, (wz(cu, cv) + j) / 3.1, 44) * .5 + .5 < broken && d > 1) continue;
            int u = cu - hu + i, v = cv - hv + j; int[] q = new int[4];   // (i,j)(i+1,j)(i,j+1)(i+1,j+1)
            for (int n = 0; n < 4; n++) { double li = i + (n & 1), lj = j + (n >> 1), dx = Math.min(li, W - li), dz = Math.min(lj, D - lj), la = alongU ? dx : dz, lc = alongU ? dz : dx, dd = gable ? lc : Math.min(dx, dz);
                double cr = Math.max(0, 1 - (gable ? la : Math.max(dx, dz)) / 6.5), up = lift * cr * cr * Math.max(0, 1 - dd / 7) * (gable && shape == Shape.PALJAK ? 0 : 1);
                q[n] = (int) Math.round(4 * (y0 + profile(dd, steep) + up)); }
            boolean ridge = shape == Shape.GABLE || shape == Shape.PALJAK ? c > (alongU ? D : W) / 2.0 - .6 && (gable) : Math.min(cx, cz) > Math.min(W, D) / 2.0 - .6 && W != D;
            boolean apex = W == D && shape == Shape.HIP && cx > W / 2.0 - .6 && cz > D / 2.0 - .6, eave = shape == Shape.GABLE ? c < 1 : Math.min(cx, cz) < 1;
            int lo = Math.min(Math.min(q[0], q[1]), Math.min(q[2], q[3])), hi = Math.max(Math.max(q[0], q[1]), Math.max(q[2], q[3]));
            if (ridge) { boolean negEnd, posEnd; double pos = alongU ? i : j, len = alongU ? W : D, s = shape == Shape.PALJAK ? kDepth : shape == Shape.GABLE ? 0 : Math.min(W, D) / 2; negEnd = pos <= s; posEnd = pos >= len - 1 - s;
                int e = negEnd ? 1 : posEnd ? 2 : 0; if ((alongU ? rot == 2 || rot == 3 : rot == 1 || rot == 2) && e > 0) e = 3 - e; Direction.Axis ax = alongU == ((rot & 1) == 0) ? Direction.Axis.X : Direction.Axis.Z;
                set(u, Math.floorDiv(lo, 4), v, b(t + "_maru").setValue(GBlocks.Panel.AXIS, ax).setValue(GBlocks.BASE, Math.floorMod(lo, 4)).setValue(GBlocks.END, t.equals("choga") ? 0 : e)); continue; }
            if (apex) { cell(t, u, v, 0, lo, 0, 0, false); if (!t.equals("choga")) prop(u, Math.floorDiv(lo, 4) + 1, v, "jeolbyeong", 0); continue; }
            if (!gable && Math.abs(cx - cz) < .5) {   // 추녀 칸
                boolean left = i < W / 2, back = j < D / 2; int c0 = q[(left ? 0 : 1) + (back ? 0 : 2)], c1 = q[(left ? 1 : 0) + (back ? 2 : 0)], f = left ? (back ? 2 : 1) : (back ? 3 : 0);
                set(u, Math.floorDiv(c0, 4), v, b(t + "_chunyeo").setValue(GBlocks.Prop.FACING, dir(f)).setValue(GBlocks.BASE, Math.floorMod(c0, 4)).setValue(GBlocks.RISE, Math.max(0, Math.min(6, c1 - c0))).setValue(GBlocks.EAVE, eave)); continue; }
            boolean vSlope = gable ? alongU : cz < cx; int f, l, rr, hl, hr;
            if (vSlope) { if (j >= D / 2) { f = 0; l = q[2]; rr = q[3]; hl = q[0]; hr = q[1]; } else { f = 2; l = q[1]; rr = q[0]; hl = q[3]; hr = q[2]; } }
            else { if (i < W / 2) { f = 1; l = q[0]; rr = q[2]; hl = q[1]; hr = q[3]; } else { f = 3; l = q[3]; rr = q[1]; hl = q[2]; hr = q[0]; } }
            cell(t, u, v, f, l, Math.max(0, Math.min(6, (hl + hr - l - rr + 1) / 2)), Math.max(-1, Math.min(1, rr - l)), eave);
        }
        // 합각·박공벽
        if (cut == 0 && shape != Shape.HIP) for (int s = -1; s <= 1; s += 2) {
            int inset = shape == Shape.PALJAK ? kDepth + 1 : 2, half = alongU ? hv : hu, end = (alongU ? hu : hv) - inset, from = shape == Shape.PALJAK ? kDepth : 2;
            for (int k = -(half - from); k <= half - from; k++) { double dd = half + .5 - Math.abs(k); int y1 = (int) Math.floor(y0 + profile(dd - .5, steep) - .35), yb = shape == Shape.PALJAK ? (int) Math.floor(y0 + profile(kDepth, steep) - .4) : (int) Math.ceil(y0) - 1;
                for (int y = yb; y < y1; y++) { int u = alongU ? cu + s * end : cu + k, v = alongU ? cv + k : cv + s * end; if (empty(u, y, v) && r.nextDouble() >= broken) set(u, y, v, t.equals("choga") ? "hwangto" : t.equals("giwa_moss") ? "hoe_old" : shape == Shape.PALJAK ? "panja_red" : "hoe"); } }
        }
    }
    void cell(String t, int u, int v, int f, int q, int rise, int skew, boolean eave) { set(u, Math.floorDiv(q, 4), v, b(t).setValue(GBlocks.Prop.FACING, dir(f)).setValue(GBlocks.BASE, Math.floorMod(q, 4)).setValue(GBlocks.RISE, rise).setValue(GBlocks.SKEW, skew + 1).setValue(GBlocks.EAVE, eave)); }

    // ───── 기단: 앞뒤 지형 차를 석축으로 받친다
    public void platform(int hu, int hv, int h, String stone) {
        for (int u = -hu; u <= hu; u++) for (int v = -hv; v <= hv; v++) {
            boolean rim = Math.abs(u) == hu || Math.abs(v) == hv; int g = Math.min(-1, ground(u, v));
            for (int y = Math.min(g, -h); y < 0; y++) set(u, y, v, y == -1 ? b((rim ? "panseok" : "bakseok") + (stone.endsWith("moss") ? "_moss" : "")) : rim ? b(stone) : Blocks.DIRT.defaultBlockState());
        }
        bp.reserve(Math.min(wx(-hu - 3, -hv - 3), wx(hu + 3, hv + 3)), Math.min(wz(-hu - 3, -hv - 3), wz(hu + 3, hv + 3)), Math.max(wx(-hu - 3, -hv - 3), wx(hu + 3, hv + 3)), Math.max(wz(-hu - 3, -hv - 3), wz(hu + 3, hv + 3)));
    }
    public void steps(int cu, int v0, int half, int d, String stone) {   // d: 내려가는 방향(0 앞, 2 뒤)
        int s = d == 0 ? 1 : -1;
        for (int k = 0; k < 24; k++) { int v = v0 + s * (k + 1), y = -1 - k; boolean any = false;
            for (int u = cu - half; u <= cu + half; u++) { int g = ground(u, v); if (g > y) continue; any = true; stair(u, y, v, stone + "_stairs", d + 2); for (int yy = y - 1; yy >= g; yy--) set(u, yy, v, stone); }
            if (!any) return; }
    }
    public void clear(int hu, int hv, int h) { for (int u = -hu; u <= hu; u++) for (int v = -hv; v <= hv; v++) { int g = ground(u, v); for (int y = 0; y < Math.min(h, g + 1); y++) set(u, y, v, AIR); } }

    /** 전각 설계값. */
    public static final class Spec {
        String name = "", roof = "giwa", col = "red", wall = "byeok_hoe", win = "chang_ddi", floor = "maru", stone = "gidan", beam = "changbang"; Shape shape = Shape.PALJAK; int bu = 1, bv = 1, bay = 4, h = 4, ov = 3, plat = 1; double steep = 1, lift = 1.1, broken = 0; boolean porch = true, lit = true, open = false, backDoor = false; String sign = null, lantern = "deungrong_red"; int stories = 1;
        Spec name(String s) { name = s; return this; } Spec roof(String s) { roof = s; return this; } Spec col(String s) { col = s; return this; } Spec wall(String s) { wall = s; return this; } Spec win(String s) { win = s; return this; } Spec shape(Shape s) { shape = s; return this; } Spec size(int bu, int bv, int bay, int h) { this.bu = bu; this.bv = bv; this.bay = bay; this.h = h; return this; } Spec ov(int o) { ov = o; return this; } Spec steep(double s, double l) { steep = s; lift = l; return this; } Spec porch(boolean p) { porch = p; return this; } Spec open() { open = true; return this; } Spec sign(String s) { sign = s; return this; } Spec stories(int n) { stories = n; return this; } Spec floor(String f) { floor = f; return this; } Spec stone(String s) { stone = s; return this; } Spec plat(int p) { plat = p; return this; } Spec backDoor() { backDoor = true; return this; } Spec lantern(String l) { lantern = l; return this; }
        Spec ruin(double b) { broken = b; roof = "giwa_moss"; col = "old"; wall = "byeok_hoe_old"; floor = "maru_old"; stone = "gidan_moss"; beam = "changbang_old"; lit = false; lantern = "deungrong_old"; return this; }
        Spec hut() { roof = "choga"; col = "brown"; wall = "byeok_hwangto"; beam = "deulbo"; shape = Shape.HIP; lift = 0; return this; }
    }
    public static Spec spec(String n) { return new Spec().name(n); }
    static boolean colLine(int k, int half, int bay) { return Math.floorMod(k + half, bay) == 0; }

    /** 기둥 간격(bay)에 맞춘 전각 한 채. 반환: 용마루 근처 높이. */
    public int hall(Spec s) {
        long h0 = bp.hash; bp.hash = 17; int hu = s.bu * s.bay / 2 + (s.bu * s.bay % 2), hv = s.bv * s.bay / 2; hu = s.bu * s.bay / 2; int y = 0, top = 0;
        clear(hu + 2, hv + 2, 10 + s.h * s.stories); platform(hu + 2, hv + 2, s.plat, s.stone); steps(0, hv + 2, Math.max(1, s.bay / 2), 0, s.stone); if (s.backDoor) steps(0, -hv - 2, 1, 2, s.stone);
        for (int st = 0; st < s.stories; st++) {
            boolean last = st == s.stories - 1; int cu = hu - st * 2, cv = hv - st * 2; if (cu < 2 || cv < 2) { cu = Math.max(2, cu); cv = Math.max(2, cv); }
            story(s, y, cu, cv, st, last); int eave = y + s.h + 1;
            if (last) { roof(s.roof, s.shape, 0, 0, cu + s.ov, cv + s.ov, eave - .1, s.steep, s.lift, 0, s.broken); top = eave + (int) profile(Math.min(cu, cv) + s.ov, s.steep) + 2; }
            else { roof(s.roof, Shape.HIP, 0, 0, cu + s.ov, cv + s.ov, eave - .1, .7, s.lift, s.ov + 2, s.broken * .6); y = eave + 2; }
        }
        bp.built.add(new Blueprint.Built(s.name, ox, oy, oz, hu, hv, bp.hash)); bp.hash = h0 * 31 + bp.hash; return top;
    }
    void story(Spec s, int y0, int hu, int hv, int st, boolean last) {
        String wood = "gidung_" + s.col; int H = s.h; int bay = s.bay; boolean porch = s.porch && st == 0 && hv >= 4 && !s.open; int front = porch ? hv - 2 : hv;
        for (int u = -hu; u <= hu; u++) for (int v = -hv; v <= hv; v++) set(u, y0 - 1, v, porch && v > front ? b("panseok" + (s.stone.endsWith("moss") ? "_moss" : "")) : b(s.floor));
        if (st > 0) for (int u = -hu - 1; u <= hu + 1; u++) for (int v = -hv - 1; v <= hv + 1; v++) if (Math.abs(u) > hu || Math.abs(v) > hv) { set(u, y0 - 1, v, s.floor); }
        for (int u = -hu; u <= hu; u++) for (int v = -hv; v <= hv; v++) {
            boolean eu = Math.abs(u) == hu, ev = v == -hv || v == front, outer = v == hv; if (v > front && !outer) continue; if (!eu && !ev && !outer) continue; if (eu && v > front && !outer) continue;
            boolean cu = colLine(u, hu, bay) || eu, cv = colLine(v, hv, bay) || Math.abs(v) == hv || v == front; boolean column = (ev || outer) && cu || eu && cv && v <= front;
            if (column) { for (int y = 0; y <= H; y++) set(u, y0 + y, v, wood + (y == 0 && st == 0 ? "_cho" : y == H ? "_gong" : "")); continue; }
            boolean alongU = ev || outer; panel(u, y0 + H, v, s.beam, alongU);
            if (s.open || outer && porch) continue; if (s.broken > 0 && Noise.rnd(wx(u, v), wz(u, v), 45) < s.broken * .8) continue;
            boolean isFront = v == front && !eu; int bayPos = alongU ? Math.floorMod(u + hu, bay) : Math.floorMod(v + hv, bay); boolean mid = bay < 4 || bayPos == bay / 2 || bayPos == bay / 2 - (bay % 2 == 0 ? 0 : 1);
            boolean door = st == 0 && !eu && (isFront || s.backDoor && v == -hv) && Math.abs(u) <= (bay > 4 ? 1 : (bay % 2 == 0 && s.bu % 2 == 1 ? 1 : 0)) ;
            for (int y = 0; y < H; y++) { String p;
                if (door && y < 3) { if (y == 2) prop(u, y0 + y, v, "noren", 0); continue; }
                if (isFront) p = y == 0 && H > 3 ? "chang_low" : y < 3 ? s.win + (s.lit && (Noise.hash(wx(u, v), y / 3, 9) & 3) != 0 ? "_lit" : "") : "byeok_insang";
                else if (st > 0) p = y < 1 ? "byeok_panja" : y < 3 ? s.win + (s.lit ? "_lit" : "") : "byeok_insang";
                else if (mid && y >= 1 && y < 3 && bay >= 3 && (eu || (Noise.hash(wx(u, 0), wz(0, v), 3) & 1) == 0)) p = "chang_grid" + (s.lit && (Noise.hash(wx(u, v), 1, 8) & 1) == 0 ? "_lit" : "");
                else p = y == H - 1 ? "byeok_insang" : y == 0 ? "byeok_panja" : s.wall;
                panel(u, y0 + y, v, p, alongU); }
        }
        if (!s.open || last) for (int u = -hu + 1; u < hu; u++) for (int v = -hv + 1; v < hv; v++) if (s.broken == 0 || Noise.rnd(wx(u, v), wz(u, v), 46) > s.broken * 1.3) set(u, y0 + H + 1, v, s.open ? "panja" : "panja"); else if (colLine(u, hu, bay)) panel(u, y0 + H, v, "deulbo", false);
        if (porch) { for (int u = -hu + 1; u < hu; u++) for (int v = front + 1; v < hv; v++) if (colLine(u, hu, bay)) panel(u, y0 + H, v, "deulbo", false); }
        if (st > 0) for (int u = -hu - 1; u <= hu + 1; u++) for (int v = -hv - 1; v <= hv + 1; v++) if ((Math.abs(u) == hu + 1 || Math.abs(v) == hv + 1)) set(u, y0, v, rail(s.col.equals("old") ? "nangan_old" : "nangan_red", Math.abs(u) == hu + 1, Math.abs(v) == hv + 1, u > 0, v > 0));
        if (st == 0) { int lf = hv; for (int u = -hu; u <= hu; u++) if (colLine(u, hu, bay) && Math.abs(u) < hu && s.lantern != null) { if (porch || s.open) continue; }
            for (int u : new int[]{-hu + bay / 2, hu - bay / 2}) if (s.lantern != null && bay > 2 && (porch || s.open) && Math.abs(u) > 1) prop(u, y0 + H - 1, lf, s.lantern, 0);
            if (s.sign != null) prop(0, y0 + H - (porch ? 1 : 0), front + 1, "hyeonpan_" + s.sign, 0); }
    }
    static boolean joins(BlockState s, Direction.Axis a) { return s != null && s.getBlock() instanceof GBlocks.Panel && s.getValue(GBlocks.Panel.AXIS) == a; }
    /** 기둥에 닿은 벽을 찾아 문설주를 단다. */
    static void joinColumns(Blueprint bp) {
        for (var ch : bp.chunks.values()) for (var e : ch.long2ObjectEntrySet()) { BlockState s = e.getValue(); if (!(s.getBlock() instanceof GBlocks.Column)) continue; int x = BlockPos.getX(e.getLongKey()), y = BlockPos.getY(e.getLongKey()), z = BlockPos.getZ(e.getLongKey());
            e.setValue(s.setValue(FenceBlock.NORTH, joins(bp.get(x, y, z - 1), Direction.Axis.Z)).setValue(FenceBlock.SOUTH, joins(bp.get(x, y, z + 1), Direction.Axis.Z)).setValue(FenceBlock.EAST, joins(bp.get(x + 1, y, z), Direction.Axis.X)).setValue(FenceBlock.WEST, joins(bp.get(x - 1, y, z), Direction.Axis.X))); }
    }
    BlockState rail(String id, boolean eu, boolean ev, boolean pu, boolean pv) {
        boolean[] c = new boolean[4]; if (ev && !eu) { c[1] = c[3] = true; } else if (eu && !ev) { c[0] = c[2] = true; } else { c[pu ? 1 : 3] = true; c[pv ? 2 : 0] = true; }
        return fence(id, c[0], c[1], c[2], c[3]);
    }
    /** 순서: 앞, 왼, 뒤, 오른. */
    BlockState fence(String id, boolean f, boolean l, boolean bk, boolean rr) { BlockState s = b(id); boolean[] c = {f, l, bk, rr}; for (int i = 0; i < 4; i++) s = s.setValue(switch (dir(i)) { case NORTH -> FenceBlock.NORTH; case SOUTH -> FenceBlock.SOUTH; case EAST -> FenceBlock.EAST; default -> FenceBlock.WEST; }, c[i]); return s; }
    /** 지면을 따라가는 담장. */
    void wall(int u0, int v0, int u1, int v1, int h, String body, String cap) {
        int n = Math.max(Math.abs(u1 - u0), Math.abs(v1 - v0)); boolean alongU = u0 != u1; 
        for (int i = 0; i <= n; i++) { int u = u0 + Integer.signum(u1 - u0) * i, v = v0 + Integer.signum(v1 - v0) * i, i0 = i / 5 * 5, um = u0 + Integer.signum(u1 - u0) * i0, vm = v0 + Integer.signum(v1 - v0) * i0, g = ground(u, v), y1 = Math.max(g, ground(um, vm)) + h;
            for (int y = Math.min(g, y1 - h) - 1; y < y1; y++) set(u, y, v, y < y1 - h + 1 ? "gidan" + (body.endsWith("old") ? "_moss" : "") : body);
            set(u, y1, v, b(cap + "_maru").setValue(GBlocks.Panel.AXIS, alongU == ((rot & 1) == 0) ? Direction.Axis.X : Direction.Axis.Z).setValue(GBlocks.BASE, 1)); bp.reserve(wx(u, v) - 1, wz(u, v) - 1, wx(u, v) + 1, wz(u, v) + 1); }
    }
    void mark(String k, int u, int y, int v) { bp.marks.put(k, new BlockPos(wx(u, v), oy + y, wz(u, v))); }
    /** 지면 위에 소품 하나. */
    void onGround(int u, int v, String id, int d) { prop(u, ground(u, v), v, id, d); bp.reserve(wx(u, v) - 1, wz(u, v) - 1, wx(u, v) + 1, wz(u, v) + 1); }
}
