package kr.guryong.game;

import java.util.*;
import kr.guryong.block.GBlocks;
import kr.guryong.core.*;
import kr.guryong.entity.GMob;
import kr.guryong.net.Net;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.*;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;

/** 우물 밑 잠긴 마을. 큰물과 싸우는 자리다. 때때로 물이 차오르고, 뗏목 위 등 다섯에 불을 붙이면 큰물이 약해진다. */
public final class Deep extends Tower {
    /** 뗏목 다섯과 거기 선 등. 마을 가운데에서 잰 자리다. 건축 도면도 이 값을 쓴다. */
    public static final int[][] RAFT = {{0, -16}, {15, -5}, {10, 13}, {-10, 13}, {-15, -5}}; public static final int WALL = 27, DECK = 2, Z = 1032;
    static final int EVERY = 620, WARN = 80, LAST = 150; GMob main; int t, lamps; boolean flood, over; final boolean[] lit = new boolean[5];
    Deep(int r) { super(r); wait = 60; }
    @Override BlockPos mid() { return new BlockPos(room * 256 + 8, 64, Z); } @Override int rule() { return -1; } @Override String label() { return "우물 밑 잠긴 마을"; } @Override String lost() { return "물에 떠밀려 나왔다"; } @Override void put(Fighter f, ServerLevel l, int i) { f.p.teleportTo(l, mid().getX() - 1.5 + i, 64.1, mid().getZ() + 10, Set.of(), 180, 0, false); }
    /** 여기까지 이야기가 온 사람만 내려간다. 한 번 가라앉힌 물은 여덟 분 뒤에 다시 고인다. */
    static boolean can(PlayerData d) { return d.quest("m12_6") || d.done.contains("m12_6"); }
    static void enter(Fighter f) {
        if (!can(f.d)) return; if (!f.d.quest("m12_6") && Game.world.bossAt.getOrDefault("keunmul", 0L) > System.currentTimeMillis()) { Game.toast(f.p, "우물이 잔잔하다. 조금 뒤에 다시 와라"); return; }
        if (open(f, Deep::new)) for (Fighter x : of(f).who) { Net.msg(x.p, "tower", Net.o("name", "잠긴 마을", "rule", "물이 차오르면 뗏목으로 올라간다")); Net.msg(x.p, "title", Net.o("a", "우물 밑 잠긴 마을", "b", "뗏목마다 꺼진 등이 하나씩 서 있다")); }
    }
    BlockPos lamp(int i) { return mid().offset(RAFT[i][0], DECK + 2, RAFT[i][1]); }
    static BlockState off() { return GBlocks.st("deungrong_old"); } static BlockState on() { return GBlocks.st("deungrong_red"); }
    int lampNear(Fighter f) { if (over || main == null) return -1; for (int i = 0; i < 5; i++) if (!lit[i] && lamp(i).distToCenterSqr(f.p.getX(), f.p.getY() + 1, f.p.getZ()) < 11) return i; return -1; }
    void kindle(Fighter f, int i) {
        if (over || lit[i] || main == null || main.gone()) return; lit[i] = true; lamps++; ServerLevel l = f.p.level(); BlockPos b = lamp(i); l.setBlock(b, on().trySetValue(GBlocks.Prop.FACING, net.minecraft.core.Direction.SOUTH), 2); main.lamps = lamps; main.might *= .94; main.relook(); Net.near(l, b.getX(), b.getY(), b.getZ(), 48, new Net.Fx("kindle", 0, b.getX() + .5f, b.getY() + .5f, b.getZ() + .5f, 0, 0, 0, 0, 0, 0xf0b050, ""));
        String s = switch (lamps) { case 1 -> "큰물의 가슴께에서도 등 하나가 깜박인다."; case 2 -> "등 둘. 물살이 조금 느려졌다."; case 3 -> "등 셋. 문짝을 쥔 손이 떨린다."; case 4 -> "등 넷. 이제 하나 남았다."; default -> "등 다섯이 모두 켜졌다!"; }; for (Fighter x : who) Game.toast(x.p, s); if (lamps == 5) main.openUp(130, "문짝이 부서졌다");
    }
    @Override void next() {
        floor = 1; t = 0; main = add(Game.server.getLevel(Game.TOWER), "keunmul", 60, 1, 0, false); if (main == null) return; main.tag = "deep"; main.noLoot = false; main.lamps = 0; main.leash = 40; dry();
    }
    @Override void tick() {
        if (over) { if (--wait <= 0) for (Fighter f : new ArrayList<>(who)) leave(f, ""); return; }
        if (main != null && !main.gone()) {
            int k = ++t % EVERY; if (k == EVERY - LAST - WARN) for (Fighter f : who) Net.near(f.p.level(), f.p.getX(), f.p.getY(), f.p.getZ(), 2, new Net.Fx("phase", main.getId(), (float) main.getX(), (float) main.getY(), (float) main.getZ(), 0, 0, 0, 0, 0, 0x3f7a88, "물이 차오른다. 뗏목으로 올라가라!"));
            if (k == EVERY - LAST) water(true); if (flood) { main.hold(4); if (t % 10 == 0) for (Fighter f : who) if (Combat.targetable(f.p) && f.p.getY() < 65.4) { Combat.raw(f.p, f.st.hp * .045, "hurt"); f.slow(16); f.stopChan("물에 휩쓸렸다"); } } if (k == 0) water(false);
        }
        super.tick();
    }
    @Override void cleared() { over = true; wait = 260; water(false); for (Fighter f : who) { if (f.down()) f.revive(); Quests.check(f); f.dirty = true; Net.msg(f.p, "title", Net.o("a", "물이 가라앉았다", "b", "잠겨 있던 지붕들이 하나씩 드러난다")); Game.save(f.d); } }
    /** 마당 바닥에 물 두 칸을 채우거나 뺀다. */
    void water(boolean up) {
        if (flood == up) return; flood = up; ServerLevel l = Game.server.getLevel(Game.TOWER); BlockState w = Blocks.WATER.defaultBlockState(), a = Blocks.AIR.defaultBlockState(); BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos();
        for (int x = -WALL; x <= WALL; x++) for (int z = -WALL; z <= WALL; z++) if (Math.hypot(x, z) < WALL) for (int y = 0; y < 2; y++) { p.set(mid().getX() + x, 64 + y, mid().getZ() + z); BlockState s = l.getBlockState(p); if (up ? s.isAir() : s.is(Blocks.WATER)) l.setBlock(p, up ? w : a, 2 | 16); }
        for (Fighter f : who) Net.at(f.p, "tide", up ? 1 : 0, 0, 0, 0, 0x3f7a88, "");
    }
    void dry() { flood = true; water(false); ServerLevel l = Game.server.getLevel(Game.TOWER); for (int i = 0; i < 5; i++) { lit[i] = false; l.setBlock(lamp(i), off(), 2); } lamps = 0; }
    @Override void clean() { super.clean(); dry(); }
}
