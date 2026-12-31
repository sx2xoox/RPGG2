package kr.guryong.game;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import kr.guryong.net.Net;

/** story.json을 읽어 둔 것. */
public final class Story {
    public static final class NpcDef { public String name, role, pose, serv; public List<List<String>> idle; public boolean walk; }
    public static final class Step { public String t, id, item, hint = ""; public int n = 1, r = 8; public List<String> say = List.of(); }
    public static final class Quest { public String id, kind, title, giver, gear, sect, later; public int ch, lv, won; public double xp; public List<String> need, accept; public List<Step> steps; public Map<String, Integer> items; }
    /** 관아에 밀린 민원. */ public static final class Pet { public String id, who, text, done, t, a, hint; public int n, lv; }
    static final class File { List<String> chapters, town; List<Pet> pets; LinkedHashMap<String, NpcDef> npcs; List<Quest> quests; }
    static final File F = load(); public static final Map<String, Quest> Q = new LinkedHashMap<>(); public static final Map<String, Pet> PET = new LinkedHashMap<>(); static { for (Quest q : F.quests) Q.put(q.id, q); for (Pet p : F.pets) PET.put(p.id, p); }
    static File load() { try (Reader r = new InputStreamReader(Objects.requireNonNull(Story.class.getResourceAsStream("/guryong/story.json")), StandardCharsets.UTF_8)) { return Net.G.fromJson(r, File.class); } catch (IOException e) { throw new UncheckedIOException(e); } }
    public static Map<String, NpcDef> npcs() { return F.npcs; } public static List<String> chapters() { return F.chapters; } public static List<String> town() { return F.town; } public static NpcDef npc(String id) { return F.npcs.get(id); }
}
