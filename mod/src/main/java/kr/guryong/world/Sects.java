package kr.guryong.world;

import static kr.guryong.world.Arch.*;
import kr.guryong.block.GBlocks;
import net.minecraft.world.level.block.*;

/** 다섯 문파의 본산. 자리도 쓰임도 달라서 도면을 따로 그린다. */
final class Sects {
    final Architect t; final Arch a; Sects(Architect t) { this.t = t; a = t.a; }
    void go(int k) { t.sx = Terrain.SECTS[k][0]; t.sz = Terrain.SECTS[k][1]; }
    void yard(int x0, int z0, int x1, int z1, String s, double keep) { for (int x = x0; x <= x1; x++) for (int z = z0; z <= z1; z++) if (Noise.patch(x + t.sx, z + t.sz, 151) < keep) t.set(x, t.top(x, z) - 1, z, b(s)); }
    void g(int x, int z, String id, int d) { t.at(x, t.top(x, z), z, 0); a.onGround(0, 0, id, d); }
    void build() { cheongsong(); heukcheol(); baekryeon(); biyeon(); hyeoneum(); t.frame(null); }

    /** 청송검문: 넓은 연무장을 사이에 두고 본당과 검각이 마주 본다. */
    void cheongsong() {
        go(0); yard(-15, -24, 15, 2, "bakseok", .93); t.gate(0, -36, 2, 5, "cheongsong", false);
        t.hall(0, 18, 2, spec("청송 본당").size(5, 3, 4, 5).plat(2).sign("cheongsong").steep(1.1, 1.5)); t.npc("jang_cheongsong", 0, 0, -1); t.furnish(10, 4, 6, 2); a.prop(3, 0, -5, "geomga", 0); a.prop(-3, 0, -5, "geomga", 0);
        t.hall(-26, -8, 3, spec("청송 검각").size(3, 2, 4, 4).stories(2).col("brown").steep(1.15, 1.2)); a.prop(0, 0, -3, "geomga", 0); a.prop(-3, 0, -3, "geomga", 0); t.hall(27, -10, 1, spec("청송 숙사").size(5, 1, 3, 3).col("brown").shape(Shape.GABLE).ov(2).porch(false)); a.prop(-5, 0, 0, "gwejjak", 0); a.prop(5, 0, 0, "pyeongsang", 0);
        for (int[] q : new int[][]{{-12, -20}, {12, -20}, {-12, -2}, {12, -2}}) g(q[0], q[1], "seokdeung", 2); g(-9, -24, "geomga", 2); g(9, -24, "geomga", 2); g(-17, -16, "gitbal_yong", 3); g(17, -20, "buk", 1); t.yongseok("cheongsong", 20, -30, 2);
    }
    /** 흑철도방: 담 대신 돌벽, 마당 한가운데가 대장간. */
    void heukcheol() {
        go(1); yard(-13, -8, 13, 28, "gidan", .5); t.gate(-2, 34, 0, 5, "heukcheol", true);
        t.hall(0, -20, 0, spec("흑철 대청").size(5, 3, 4, 4).col("old").wall("byeok_panja").shape(Shape.HIP).stone("gidan_moss").sign("heukcheol").steep(.85, .8).lantern("deungrong_old")); t.npc("jang_heukcheol", 0, 0, -1); a.prop(-6, 0, -4, "geomga", 0); a.prop(6, 0, -4, "geomga", 0); a.prop(0, 0, 0, "hwaro", 0);
        t.hall(-24, 6, 3, spec("흑철 대장간").size(4, 2, 4, 4).col("old").open().porch(false).shape(Shape.GABLE).floor("gidan").steep(.9, .3)); for (int u = -6; u <= 6; u += 3) { a.prop(u, 0, -3, u % 2 == 0 ? "hwaro" : "moru", 0); } a.prop(0, 0, 1, "moru", 0); a.prop(5, 0, 1, "gwejjak", 0);
        t.hall(25, 8, 1, spec("흑철 병기고").size(3, 2, 4, 3).col("old").wall("byeok_panja").shape(Shape.GABLE).porch(false)); a.prop(-3, 0, -2, "geomga", 0); a.prop(3, 0, -2, "geomga", 0); a.prop(0, 0, -2, "gwejjak", 0);
        g(-8, 14, "hwaro", 0); g(8, 14, "hwaro", 0); g(0, 8, "buk", 0); g(-11, 26, "gitbal_mu", 0); g(11, 26, "gitbal_mu", 0); g(14, -8, "suremae", 1); t.yongseok("heukcheol", 15, 27, 0);
    }
    /** 백련암: 작은 암자들이 연못을 둘러싼다. */
    void baekryeon() {
        go(2); int py = t.top(0, 0); for (int x = -15; x <= 15; x++) for (int z = -11; z <= 11; z++) { double d = Math.hypot(x / 13.0, z / 9.0) + .12 * Noise.val(x / 4.0, z / 4.0, 152); if (d > 1.12) continue; if (d > 1) { t.set(x, py - 1, z, b(Noise.rnd(x, z, 153) < .6 ? "gidan_moss" : "panseok_moss")); continue; } t.set(x, py - 1, z, Blocks.WATER.defaultBlockState()); t.set(x, py - 2, z, Blocks.WATER.defaultBlockState()); t.set(x, py - 3, z, Blocks.CLAY.defaultBlockState()); if (Noise.rnd(x, z, 154) < .13 && Math.abs(x) > 2) t.set(x, py, z, b(Noise.rnd(x, z, 155) < .45 ? "yeonkkot_pad" : "yeonip_pad")); }
        for (int z = -11; z <= 11; z++) if (Math.floorMod(z, 2) == 0) for (int x = -1; x <= 0; x++) t.set(x, py - 1, z, b("panseok_moss")); t.reserve(-16, -12, 16, 12);
        t.gate(-8, -34, 2, 4, "baekryeon", false); t.hall(0, 24, 2, spec("백련 법당").size(3, 3, 4, 4).sign("baekryeon").steep(1.15, 1.5).win("chang_grid")); t.npc("jang_baekryeon", 0, 0, 0); a.prop(0, 0, -4, "hyangro", 0); a.prop(-4, 0, -4, "chaekjang", 0);
        t.hall(-28, 4, 3, spec("백련 요사").hut().size(3, 2, 3, 3).ov(2)); t.furnish(4, 3, 3, 1); t.hall(28, 8, 1, spec("백련 약실").hut().size(2, 2, 4, 3).ov(2)); a.prop(-2, 0, -3, "yakjang", 0); a.prop(1, 0, -3, "yakjang", 0); t.pagoda(20, -20, 5); t.pagoda(-24, -20, 3);
        g(-5, -15, "seokdeung", 2); g(5, -15, "seokdeung", 2); g(18, 18, "jangdok_set", 0); t.yongseok("baekryeon", 2, -28, 2);
    }
    /** 비연각: 벼랑 위 삼층 누각과 처마 높이의 정자. */
    void biyeon() {
        go(3); yard(-8, -2, 8, 28, "panseok", .85); t.gate(0, 33, 0, 4, "biyeon", false);
        t.hall(0, -14, 0, spec("비연각").size(3, 3, 4, 4).stories(3).roof("cheonggiwa").sign("biyeon").steep(1.35, 1.9)); t.npc("jang_biyeon", 0, 0, 0); t.furnish(6, 4, 6, 3);
        t.pavilion("비연 동정", 24, 6, 1, 2, "cheonggiwa", false); t.pavilion("비연 서정", -24, 2, 3, 3, "cheonggiwa", false); t.hall(-20, -26, 0, spec("비연 별당").size(2, 2, 4, 3).col("brown").shape(Shape.HIP).steep(1.3, 1.4)); t.hall(22, -22, 1, spec("비연 서재").size(3, 1, 4, 3).col("brown").shape(Shape.GABLE).porch(false)); a.prop(-4, 0, 0, "chaekjang", 0); a.prop(4, 0, 0, "chaekjang", 0);
        for (int k = 0; k < 4; k++) { g(k % 2 == 0 ? -10 : 10, 8 + k / 2 * 12, "gitbal_juk", 0); } g(-12, 26, "geomga", 0); t.yongseok("biyeon", 13, 27, 0);
    }
    /** 현음곡: 물 위의 무대를 내려다보는 반달꼴 배치. */
    void hyeoneum() {
        go(4); int y = t.top(0, 2); for (int x = -13; x <= 13; x++) for (int z = -10; z <= 14; z++) { double d = Math.hypot(x / 12.5, (z - 2) / 11.0); if (d > 1) continue; t.set(x, y - 1, z, d > .86 ? b("panseok") : Blocks.WATER.defaultBlockState()); t.set(x, y - 2, z, b("gidan")); if (Math.max(Math.abs(x), Math.abs(z - 2)) <= 4) t.set(x, y - 1, z, b("maru")); if (Math.abs(x) < 2 && z < -2) t.set(x, y - 1, z, b("maru")); } t.reserve(-14, -12, 14, 15);
        t.at(0, y, 2, 2); a.prop(0, 0, 0, "bangseok", 0); a.prop(0, 0, 1, "soban", 0); a.prop(-3, 0, -3, "buk", 0); a.prop(3, 0, -3, "buk", 0); for (int[] q : new int[][]{{-4, -4}, {4, -4}, {-4, 4}, {4, 4}}) a.prop(q[0], 0, q[1], "seokdeung", 0);
        t.gate(-4, -33, 2, 4, "hyeoneum", false); t.hall(0, 27, 2, spec("현음 본당").size(5, 2, 4, 4).sign("hyeoneum").roof("giwa").steep(1.2, 1.7).lantern("deungrong_blue").win("chang_grid")); t.npc("jang_hyeoneum", 0, 0, 0); t.furnish(10, 2, 4, 5);
        t.pavilion("현음 좌정", -25, 12, 3, 2, "giwa", false); t.pavilion("현음 우정", 25, 10, 1, 3, "choga", false); t.hall(-26, -12, 3, spec("현음 악기방").size(2, 2, 5, 3).col("brown").lantern("deungrong_blue").shape(Shape.HIP)); a.prop(-4, 0, -4, "buk", 0); t.hall(26, -14, 1, spec("현음 객방").win("chang_grid").size(3, 1, 4, 3).steep(.8, .5).wall("byeok_hwangto").col("brown").lantern("deungrong_blue").porch(false).shape(Shape.GABLE));
        g(-10, -20, "deungrong_blue", 0); t.at(-10, t.top(-10, -20), -20, 0); a.prop(0, 0, 0, "seokdeung", 0); g(10, -22, "seokdeung", 2); t.yongseok("hyeoneum", 8, -28, 2);
    }
}
