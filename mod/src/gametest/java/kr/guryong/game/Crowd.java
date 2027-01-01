package kr.guryong.game;

import java.util.*;
import kr.guryong.core.*;
import kr.guryong.entity.GMob;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.*;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.Vec3;

/** 여럿이 온 땅에 흩어져 싸울 때 서버 한 틱이 얼마나 걸리는지 잰다. 시간은 빨리 돌리지 않는다. */
public final class Crowd {
    static final int N = Integer.parseInt(System.getenv().getOrDefault("N", "16")), LEN = 900; static int t, warm, still, seen; static long at; static final List<Fighter> ALL = new ArrayList<>(); static final List<Drive.Bot> BOT = new ArrayList<>(); static final List<Double> MS = new ArrayList<>();
    static void run(MinecraftServer s) {
        ServerLevel l = s.overworld(); if (t++ == 0) { ServerTickEvents.START_SERVER_TICK.register(x -> at = System.nanoTime()); List<String> go = new ArrayList<>(Drive.spots("yong.")); go.removeIf(k -> Game.marks().get(k).getX() > 5000); for (int i = 0; i < N; i++) { ServerPlayer p = Arena.join(s, "손님" + i); Fighter f = Game.f(p); f.d.started = true; Drive.grow(f, 30, Sect.values()[i % 5]); p.setGameMode(GameType.ADVENTURE); Drive.to(f, go.get(i % go.size())); ALL.add(f); BOT.add(new Drive.Bot(f, new ArrayList<>(), 6)); } return; }
        for (var c : Arena.WIRE) c.releaseOutbound(); for (Fighter f : ALL) l.getChunkSource().move(f.p);
        int n = l.getChunkSource().getLoadedChunksCount(); if (warm == 0) { still = n == seen ? still + 1 : 0; seen = n; if (still > 60 || t > 1500) { warm = t; System.out.println("ARENA 땅 " + n + "조각, 사람 " + N); for (Fighter f : ALL) { double a = ALL.indexOf(f) * 2.4; Vec3 v = null; for (int r = 50; r > 10 && v == null; r -= 4) v = Spawner.stand(l, f.p.getX() + Math.cos(a) * r, f.p.getZ() + Math.sin(a) * r, f.p.getY()); if (v != null) f.p.snapTo(v.x, v.y, v.z, 0, 0); } } return; }
        for (int i = 0; i < N; i++) { Fighter f = ALL.get(i); f.hp = f.st.hp; f.dead = false; Drive.Bot b = BOT.get(i); if (t % 5 == 0) { b.foes.clear(); b.foes.addAll(Combat.mobs(l, f.p.position(), 40)); } if (!b.foes.isEmpty()) b.tick(); }
        int k = t - warm; if (k > 200) MS.add((System.nanoTime() - at) / 1e6); if (k < 200 + LEN) return; Collections.sort(MS); double sum = 0; for (double d : MS) sum += d; int mobs = 0; for (var e : l.getAllEntities()) if (e instanceof GMob) mobs++; double avg = sum / MS.size(), p95 = MS.get(MS.size() * 95 / 100), p99 = MS.get(MS.size() * 99 / 100); Drive.ok(N + "명이 흩어져 싸워도 한 틱이 50ms 안", p95 < 50, String.format("평균 %.1f, 95%% %.1f, 99%% %.1f, 가장 길 때 %.1fms · 적 %d · 벌어진 일 %d", avg, p95, p99, MS.getLast(), mobs, Happen.ON.size())); System.out.printf("ARENA 끝 실패 %d%n", Drive.bad); Arena.end(Drive.bad == 0 ? 0 : 3);
    }
}
