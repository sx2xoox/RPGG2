package kr.guryong.client;

import com.google.gson.*;
import java.util.*;
import kr.guryong.core.*;
import kr.guryong.game.PlayerData;
import kr.guryong.net.Net;
import net.minecraft.client.Minecraft;

/** 서버가 알려 준 내 상태. 화면들은 모두 여기서 읽는다. */
public final class Client {
    public static JsonObject pd = new JsonObject(), st = new JsonObject(); public static PlayerData me; public static boolean on; static int stAt; static int[] cd = new int[5]; public static int townStage;
    public static void data(JsonObject o) { pd = o; me = Net.G.fromJson(o, PlayerData.class); on = true; } public static void state(JsonObject o) { st = o; stAt = Motion.ticks; JsonArray a = o.getAsJsonArray("cd"); for (int i = 1; i < 5; i++) cd[i] = a.get(i - 1).getAsInt(); }
    public static void reset() { pd = new JsonObject(); st = new JsonObject(); me = null; on = false; }
    static int cd(int i) { return Math.max(0, cd[i] - (Motion.ticks - stAt)); }
    static Skill skill(int slot) { return me == null ? null : me.sect == null ? slot == 0 || slot == 6 ? Skills.at(Sect.CHEONGSONG, slot, 0) : null : Skills.at(me.sect, slot, 0); }
    static int cdMax(int i) { Skill s = skill(i); return s == null ? 1 : Math.max(1, (int) (s.cd * (1 - Client.d(pd.getAsJsonObject("stats"), "haste")))); }
    public static boolean has(String arr, String v) { if (!pd.has(arr) || !pd.get(arr).isJsonArray()) return false; for (JsonElement e : pd.getAsJsonArray(arr)) if (e.getAsString().equals(v)) return true; return false; }
    public static boolean quest(String id) { return pd.has("active") && pd.getAsJsonObject("active").has(id); }
    public static boolean visible(String npc) { return switch (npc) { case "baekn" -> !has("done", "m6_2"); case "seomun" -> quest("m7_1") || has("done", "m7_1"); default -> true; }; }
    public static int i(JsonObject o, String k) { return o.has(k) && !o.get(k).isJsonNull() ? (int) o.get(k).getAsDouble() : 0; } public static double d(JsonObject o, String k) { return o.has(k) ? o.get(k).getAsDouble() : 0; } public static String s(JsonObject o, String k) { return o.has(k) && !o.get(k).isJsonNull() ? o.get(k).getAsString() : ""; }
    static int[] pos(JsonObject o, String k) { if (!o.has(k)) return null; JsonArray a = o.getAsJsonArray(k); return new int[]{a.get(0).getAsInt(), a.get(1).getAsInt(), a.get(2).getAsInt()}; }
    static boolean over() { var l = Minecraft.getInstance().level; return l != null && l.dimension() == net.minecraft.world.level.Level.OVERWORLD; }
}
