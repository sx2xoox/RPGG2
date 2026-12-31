package kr.guryong.client;

import com.google.gson.*;
import java.util.*;

/** 서버가 알려 준 내 상태. 화면들은 모두 여기서 읽는다. */
public final class Client {
    public static JsonObject pd = new JsonObject(), st = new JsonObject(); public static boolean on;
    public static boolean has(String arr, String v) { if (!pd.has(arr) || !pd.get(arr).isJsonArray()) return false; for (JsonElement e : pd.getAsJsonArray(arr)) if (e.getAsString().equals(v)) return true; return false; }
    public static boolean quest(String id) { return pd.has("active") && pd.getAsJsonObject("active").has(id); }
    public static boolean visible(String npc) { return switch (npc) { case "baekn" -> !has("done", "m6_2"); case "seomun" -> quest("m7_1") || has("done", "m7_1"); default -> true; }; }
    public static int i(JsonObject o, String k) { return o.has(k) && !o.get(k).isJsonNull() ? (int) o.get(k).getAsDouble() : 0; } public static double d(JsonObject o, String k) { return o.has(k) ? o.get(k).getAsDouble() : 0; } public static String s(JsonObject o, String k) { return o.has(k) && !o.get(k).isJsonNull() ? o.get(k).getAsString() : ""; }
}
