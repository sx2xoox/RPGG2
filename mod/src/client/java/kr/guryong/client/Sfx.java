package kr.guryong.client;

import java.util.*;
import kr.guryong.Guryong;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.*;
import net.minecraft.sounds.*;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

/** 직접 만든 소리만 튼다. 같은 소리가 한 틱에 겹치지 않게 막는다. */
public final class Sfx {
    static final Map<String, SoundEvent> S = new HashMap<>(); static final Map<String, Integer> LAST = new HashMap<>(); static Song song; static String want = "", now = "";
    static SoundEvent ev(String n) { return S.computeIfAbsent(n, k -> SoundEvent.createVariableRangeEvent(Guryong.id(k))); } static boolean twice(String n) { Integer t = LAST.put(n, Motion.ticks); return t != null && t == Motion.ticks; }
    public static void at(String n, Vec3 p, float v) { if (!twice(n)) Minecraft.getInstance().getSoundManager().play(new SimpleSoundInstance(ev(n), SoundSource.PLAYERS, v, .94f + .12f * Vfx.r(), RandomSource.create(), p.x, p.y, p.z)); }
    public static void ui(String n) { ui(n, .5f); } public static void ui(String n, float v) { if (!twice(n)) Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(net.minecraft.core.Holder.direct(ev(n)), 1, v)); }
    static final class Song extends AbstractTickableSoundInstance { final String n; boolean out; Song(String n) { super(ev("music." + n), SoundSource.MUSIC, SoundInstance.createUnseededRandom()); this.n = n; relative = true; attenuation = Attenuation.NONE; volume = .02f; } @Override public void tick() { volume = Math.clamp(volume + (out ? -.02f : .012f), 0, .55f); if (out && volume <= 0) stop(); } float vol() { return volume; } @Override public boolean canStartSilent() { return true; } }
    static int gap = 200, since; static String last = "";
    /** 싸움과 땅에 맞춰 곡을 갈아 끼운다. 땅이 바뀌면 열 숨쯤 머문 뒤에 바꾸고, 곡과 곡 사이는 비워 둔다. */
    public static void music(String n) {
        var m = Minecraft.getInstance().getSoundManager(); if (song != null && !m.isActive(song)) { song = null; gap = 700 + Vfx.ri(700); } since = n.equals(last) ? since + 1 : 0; last = n; boolean hot = n.startsWith("boss");
        if (song != null && !song.n.equals(n)) { boolean from = song.n.startsWith("boss"); if (hot || from || n.isEmpty() || since > 200) { song.out = true; if (song.vol() <= 0) song = null; else if (hot && song.vol() > .1f) return; gap = hot ? 0 : from ? 160 : 60; } } else if (song != null) song.out = false;
        if (song == null && !n.isEmpty() && (hot || --gap <= 0)) { song = new Song(n); m.play(song); }
    }
    /** 둘레 소리. 새 소리가 차오르는 동안 먼저 것은 잦아든다. */
    static final class Bed extends AbstractTickableSoundInstance { final String n; float to; Bed(String n) { super(ev("amb." + n), SoundSource.AMBIENT, SoundInstance.createUnseededRandom()); this.n = n; relative = true; looping = true; delay = 0; attenuation = Attenuation.NONE; volume = .004f; } @Override public void tick() { volume += Math.clamp(to - volume, -.006f, .006f); if (to <= 0 && volume <= .006f) stop(); } @Override public boolean canStartSilent() { return true; } }
    static final List<Bed> BEDS = new ArrayList<>();
    static void bed(String n, float v) { if (!Keys.ambient) n = ""; var m = Minecraft.getInstance().getSoundManager(); BEDS.removeIf(b -> b.isStopped()); boolean has = false; for (Bed b : BEDS) { b.to = b.n.equals(n) ? v : 0; has |= b.n.equals(n); } if (!has && !n.isEmpty() && BEDS.size() < 3) { Bed b = new Bed(n); b.to = v; BEDS.add(b); m.play(b); } }
    public static void stopAll() { if (song != null) { Minecraft.getInstance().getSoundManager().stop(song); song = null; } gap = 200; for (Bed b : BEDS) Minecraft.getInstance().getSoundManager().stop(b); BEDS.clear(); }
}
