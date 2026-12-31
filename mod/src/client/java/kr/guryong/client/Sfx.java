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
    static int gap = 200;
    /** 싸움·마을·들판에 맞춰 곡을 갈아 끼운다. 곡과 곡 사이는 비워 둔다. */
    public static void music(String n) { var m = Minecraft.getInstance().getSoundManager(); if (song != null && !m.isActive(song)) { song = null; gap = 1200 + Vfx.ri(900); } boolean hot = n.equals("boss"); if (song != null && !song.n.equals(n)) { boolean from = song.n.equals("boss"); if (hot || from || n.isEmpty()) { song.out = true; if (song.vol() <= 0) song = null; else if (hot && song.vol() > .1f) return; gap = hot ? 0 : 160; } } if (song == null && !n.isEmpty() && (hot || --gap <= 0)) { song = new Song(n); m.play(song); } }
    public static void stopAll() { if (song != null) { Minecraft.getInstance().getSoundManager().stop(song); song = null; } gap = 200; }
}
