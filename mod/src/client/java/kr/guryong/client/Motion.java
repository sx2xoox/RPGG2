package kr.guryong.client;

import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.*;

/** 엔티티마다 지금 어떤 동작을 하는지. 서버가 보낸 연출 신호로 바뀐다. */
public final class Motion {
    static final Map<Integer, Motion> ALL = new HashMap<>(); static int ticks;
    public static float now() { return ticks + Minecraft.getInstance().getDeltaTracker().getGameTimeDeltaPartialTick(false); }
    public static Motion of(int id) { return ALL.computeIfAbsent(id, i -> new Motion()); }
    public static void tick() { ticks++; if (ticks % 200 == 0 && Minecraft.getInstance().level != null) ALL.keySet().removeIf(i -> Minecraft.getInstance().level.getEntity(i) == null); }
    String once = "", hold = "", base = ""; float start, wind = 10, total = 20, flash = -99, flinch = -99, freeze = -99, blendAt = -99, holdUntil; float[] from, last; public String sect = ""; public int lv = 1;
    /** 한 번 하는 동작. 준비 wind틱, 전체 total틱. */
    public void play(String a, float wind, float total) { once = a; start = now(); this.wind = Math.max(1, wind); this.total = Math.max(this.wind + 1, total); blend(); }
    public void stop() { once = ""; blend(); } public void hold(String a, float until) { hold = a; holdUntil = until; once = ""; blend(); } void blend() { from = last == null ? null : last.clone(); blendAt = now(); }
    public void flash() { flash = now(); } public void flinch() { flinch = now(); }
    /** 맞는 순간 잠깐 멈춘다. 동작의 시작 시각을 밀어 멈춘 만큼 이어 간다. */
    public void freeze(float t) { float n = now(); if (n >= freeze) { freeze = n + t; start += t; } }
    public boolean busy() { return !once.isEmpty(); }
    float[] pose(RigModel m, LivingEntity e, float pt, boolean player, String idle) {
        float n = now(); float[] p = new float[m.size() * 6]; float sp = Math.min(1, e.walkAnimation.speed(pt) * (player ? 1.5f : 2.2f)), pos = e.walkAnimation.position(pt); String b = idle; if (n > holdUntil && !hold.isEmpty()) { hold = ""; blend(); } if (!hold.isEmpty()) b = hold;
        if (player && hold.isEmpty() && !e.onGround() && !e.isInWater()) b = "jump"; if (!b.equals(base)) { base = b; blend(); }
        m.sample(b, n, 1, p); if (hold.isEmpty() && !b.equals("jump") && sp > .02f) { boolean run = player && e.isSprinting(); m.sample(run ? "run" : "walk", pos / 9.43f * (run ? 14 : 22), sp, p); }
        if (!once.isEmpty()) { float t = Math.min(n, n < freeze ? freeze : n) - start; if (n < freeze) t = Math.max(0, freeze - start - (freeze - n) - (freeze - n)); boolean abs = once.equals("death") || once.equals("stagger") || once.equals("down"); if (t > total && !once.equals("death")) { once = ""; blend(); } else { RigModel.Anim a = m.anims.get(once); if (a != null) { float q = abs ? once.equals("death") ? t : a.loop() ? t : t / total * a.len() : t < wind ? t / wind : 1 + (t - wind) / Math.max(1, total - wind); m.sample(once, q, 1, p); } } }
        if (from != null && from.length == p.length) { float q = (n - blendAt) / (player ? 1.8f : 3); if (q < 1) for (int i = 0; i < p.length; i++) p[i] = from[i] + (p[i] - from[i]) * Math.max(0, q); else from = null; } last = p;
        float f = n - flinch; if (f < 5) { p = p.clone(); int c = m.bone("chest"), h = m.bone("head"); float k = (float) Math.sin(Math.min(1, f / 5) * Math.PI); if (c >= 0) p[c * 6] -= 15 * k; if (h >= 0) p[h * 6] -= 12 * k; }
        return p;
    }
}
