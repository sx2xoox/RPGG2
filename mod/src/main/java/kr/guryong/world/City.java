package kr.guryong.world;

import static kr.guryong.world.Arch.*;
import java.util.*;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.*;
import kr.guryong.block.GBlocks;

/** 낙안성: 성벽, 네 문루, 관아, 골목집. */
final class City {
    final Architect t; final Arch a; static final int W = 150, D = 140, Y = 73;
    City(Architect t) { this.t = t; a = t.a; }

    void build() {
        t.frame(Region.NAKAN); walls(); gwana();
        for (int s = -1; s <= 1; s += 2) { t.at(s * 9, Y, 40, 0); a.onGround(0, 0, s < 0 ? "jwapan_red" : "jwapan_jade", s < 0 ? 3 : 1); a.onGround(0, 12, s < 0 ? "jwapan_indigo" : "jwapan_red", s < 0 ? 3 : 1); a.onGround(0, 26, "gitbal_yong", 0); a.onGround(0, 52, "haetae", 0); }
        t.yongseok("nakan", 16, 14, 1); t.at(-16, Y, 14, 0); a.onGround(0, 0, "umul", 0); a.onGround(-5, 3, "jangdok_big", 0); t.npcAt("daesang", -8, 30); t.npcAt("yeomin", 12, 22);
        streets();
    }
    void walls() {
        for (int x = -W; x <= W; x++) for (int z = -D; z <= D; z++) {
            int e = Math.min(W - Math.abs(x), D - Math.abs(z)); boolean ns = D - Math.abs(z) <= W - Math.abs(x); int along = ns ? x : z; boolean bastion = Math.floorMod(along + 24, 48) < 8 && Math.abs(along) > 22 && Math.abs(along) < (ns ? W : D) - 14;
            if (e > 4 || Math.abs(along) <= 9) continue; int h = 9; for (int y = Math.min(t.top(x, z), Y) - 2; y < Y + h; y++) t.set(x, y, z, b(y == Y + h - 1 ? "panseok" : (Noise.hash(x, z * 3 + y, 6) & 15) == 0 ? "gidan_moss" : "gidan"));
            if (e == 0 || e == 4) { boolean gap = e == 0 && Math.floorMod(along, 7) == 0; if (!gap) t.set(x, Y + h, z, b(e == 0 ? "hoe" : "panseok_slab")); if (e == 0 && !gap) t.set(x, Y + h + 1, z, b("giwa_maru").setValue(GBlocks.Panel.AXIS, ns ? Direction.Axis.X : Direction.Axis.Z).setValue(GBlocks.BASE, 0)); }
            if (e == 0 && bastion) { int dx = ns ? 0 : Integer.signum(x), dz = ns ? Integer.signum(z) : 0; for (int k = 1; k <= 4; k++) { int g = t.top(x + dx * k, z + dz * k); for (int y = Math.min(g, Y) - 2; y < Y + h; y++) t.set(x + dx * k, y, z + dz * k, b(y == Y + h - 1 ? "panseok" : "gidan")); int m = Math.floorMod(along + 24, 48); if (k == 4 || m == 0 || m == 7) t.set(x + dx * k, Y + h, z + dz * k, b("hoe")); if (k == 1) { t.set(x, Y + h, z, AIR); t.set(x, Y + h + 1, z, AIR); } } }
        }
        t.reserve(-W - 7, -D - 7, W + 7, -D + 7); t.reserve(-W - 7, D - 7, W + 7, D + 7); t.reserve(-W - 7, -D, -W + 7, D); t.reserve(W - 7, -D, W + 7, D);
        gatehouse(0, D - 2, 0, "nakan", 5); gatehouse(0, -D + 2, 2, "nakan", 3); gatehouse(-W + 2, 0, 1, "nakan", 4); gatehouse(W - 2, 0, 3, "nakan", 4);
        for (int s = 0; s < 4; s++) { int x = (s & 1) == 0 ? -W + 4 : W - 4, z = (s & 2) == 0 ? -D + 4 : D - 4; t.at(x, Y + 9, z, 0); for (int u = -4; u <= 4; u++) for (int v = -4; v <= 4; v++) for (int y = -11; y < 0; y++) a.set(u, y, v, y == -1 ? "panseok" : "gidan"); for (int u = -4; u <= 4; u++) for (int v = -4; v <= 4; v++) for (int y = 0; y < 3; y++) a.set(u, y, v, AIR); Spec q = spec("각루" + s).size(1, 1, 6, 4).open().porch(false).shape(Shape.HIP); a.story(q, 0, 3, 3, 0, true); a.roof("giwa", Shape.HIP, 0, 0, 5 + s % 2, 5 + s % 2, 4.9, 1.2 + .1 * s, 1.3, 0, 0); a.prop(0, 3, 0, "deungrong_red", 0); }
        for (int s = -1; s <= 1; s += 2) { stair(s * 24, D - 5, 0, s); stair(s * 24, -D + 5, 2, s); }   // 성벽 오르는 돌계단
    }
    void stair(int x, int z, int rot, int s) { for (int k = 0; k < 9; k++) for (int w = 0; w < 2; w++) { int px = x + s * k, pz = z + (rot == 0 ? -w : w); for (int y = Y; y < Y + k; y++) t.set(px, y, pz, b("gidan")); t.set(px, Y + k, pz, b("gidan_stairs").setValue(StairBlock.FACING, s > 0 ? Direction.EAST : Direction.WEST)); } }
    void gatehouse(int x, int z, int rot, String sign, int bays) {
        t.at(x, Y, z, rot); int hw = 11; long h0 = t.bp.hash; t.bp.hash = 17;
        for (int u = -hw; u <= hw; u++) for (int v = -5; v <= 5; v++) for (int y = -2; y < 10; y++) { boolean hole = Math.abs(u) <= 3 && y >= 0 && y <= (Math.abs(u) == 3 ? 4 : Math.abs(u) == 2 ? 5 : 6); boolean arch = !hole && Math.abs(u) <= 4 && y >= 0 && y <= 7 && Math.abs(v) == 5; a.set(u, y, v, hole ? AIR : b(y == -1 && Math.abs(u) <= 3 ? "bakseok" : y == 9 ? "panseok" : arch ? "panseok" : "gidan")); }
        for (int u = -hw; u <= hw; u++) for (int v = -5; v <= 5; v += 10) if (Math.floorMod(u, 4) != 0) a.set(u, 10, v, "hoe");
        a.prop(0, 8, 5, "hyeonpan_" + sign, 0); a.prop(-4, 5, 6, "deungrong_red", 0); a.set(-4, 6, 6, "deulbo"); a.prop(4, 5, 6, "deungrong_red", 0); a.set(4, 6, 6, "deulbo");
        t.at(x, Y + 10, z, rot); int bay = bays == 5 ? 3 : 4, n = bays == 3 ? 3 : bays == 4 ? 4 : 5, hu = n * bay / 2; Spec s = spec("낙안 문루" + rot).size(n, 1, bay, 4).open().porch(false); a.story(s, 0, hu, 3, 0, true); a.roof(rot == 0 ? "cheonggiwa" : "giwa", Shape.PALJAK, 0, 0, hu + 3, 6, 4.9, 1.05, 1.4, 0, 0); a.prop(0, 0, 0, "buk", 0);
        t.bp.built.add(new Blueprint.Built("낙안 문루" + rot, x + t.sx, Y, z + t.sz, hw, 5, t.bp.hash)); t.bp.hash = h0; t.reserve(x - 14, z - 14, x + 14, z + 14);
    }
    void gwana() {
        t.reserve(-52, -116, 52, -20); for (int x = -30; x <= 30; x++) for (int z = -66; z <= -22; z++) if (Math.abs(x) < 6 || Noise.patch(x, z, 150) < 1.12 - Math.abs(x) / 34.0) t.set(x, Y - 1, z, b(Math.abs(x) < 3 ? "panseok" : "bakseok"));
        t.hall(0, -82, 0, spec("낙안 관아 정청").size(7, 4, 4, 5).stories(2).plat(2).roof("cheonggiwa").sign("gwana").steep(1.05, 1.6)); t.npc("gwanri", 0, 0, -2); t.furnish(14, 6, 8, 4); a.prop(-5, 0, -6, "hojeop", 0); a.prop(5, 0, -6, "geomga", 0);
        t.hall(-36, -56, 3, spec("낙안 관아 서행각").size(5, 1, 4, 3).shape(Shape.GABLE).ov(2).steep(.9, .3).porch(false)); a.prop(-6, 0, 0, "chaekjang", 0); a.prop(4, 0, 0, "gwejjak", 0); t.hall(36, -56, 1, spec("낙안 관아 동행각").size(4, 1, 5, 3).shape(Shape.GABLE).ov(2).steep(1, .3).porch(false).win("chang_grid")); a.prop(-6, 0, 0, "jimjak", 0); a.prop(6, 0, 0, "chaekjang", 0);
        t.hall(-30, -104, 0, spec("낙안 관아 내당").size(3, 2, 4, 3).col("brown").steep(1, .9)); t.hall(32, -104, 0, spec("낙안 관아 서고").size(4, 1, 3, 3).col("brown").shape(Shape.HIP).win("chang_grid").porch(false));
        t.at(0, Y, 0, 0); a.wall(-52, -116, 52, -116, 4, "hoe", "giwa"); a.wall(-52, -116, -52, -22, 4, "hoe", "giwa"); a.wall(52, -116, 52, -22, 4, "hoe", "giwa"); a.wall(-52, -22, -9, -22, 4, "hoe", "giwa"); a.wall(9, -22, 52, -22, 4, "hoe", "giwa"); t.gate(0, -22, 0, 7, "gwana", false);
        t.at(0, Y, 0, 0); for (int s = -1; s <= 1; s += 2) { a.onGround(s * 9, -30, "haetae", 0); a.onGround(s * 9, -44, "seokdeung", 0); a.onGround(s * 9, -58, "seokdeung", 0); a.onGround(s * 14, -18, "gitbal_yong", 0); }
    }
    void streets() {
        Random r = new Random(4242); int k = 20, shops = 0;
        for (int n = 0; n < 14000 && k < 96; n++) {
            int x = r.nextInt(2 * W - 30) - W + 15, z = r.nextInt(2 * D - 30) - D + 15; double d = t.road(x, z)[0]; if (d < 11 || d > 52) continue; boolean shop = d < 14 && Math.abs(x) < 110; int f = shop ? 8 : n > 7000 ? 10 : 12; boolean ok = true;
            for (int i = -f; i <= f && ok; i += 3) for (int j = -f; j <= f; j += 3) if (t.isReserved(x + i, z + j) || t.road(x + i, z + j)[0] < 3.4) { ok = false; break; } if (!ok) continue;
            int rot = t.face(x, z); if (shop) t.shop("낙안 점포" + shops, x, z, rot, 8 + shops++); else if (f == 10) { Spec q = spec("낙안 별채" + k).size(2 + k % 2, 1 + k / 2 % 2, 3 + k / 3 % 2, 3).ov(2).col("brown").shape(k % 3 == 0 ? Shape.GABLE : Shape.PALJAK).roof(k % 5 == 0 ? "choga" : "giwa").steep(.8 + .07 * (k % 5), .5).porch(false).win(k % 2 == 0 ? "chang_grid" : "chang_ddi"); if (k % 5 == 0) q.lift = 0; t.hall(x, z, rot, q); a.prop(0, 0, 0, "jimjak", 0); a.onGround(-3, 6, "jangdok_big", 0); } else t.home(x, z, rot, k); k++; t.reserve(x - f, z - f, x + f, z + f);
        }
    }
}
