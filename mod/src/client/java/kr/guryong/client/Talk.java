package kr.guryong.client;

import com.google.gson.*;
import java.util.*;
import kr.guryong.core.*;
import net.minecraft.client.Minecraft;
import static kr.guryong.client.Ink.*;

/** 말을 주고받는 창. 글자가 써지고, 눌러서 넘긴다. */
public final class Talk extends Sheet {
    final JsonObject o; final JsonArray lines, acts; int at; float from = Motion.now(); Talk(JsonObject o) { this.o = o; lines = o.getAsJsonArray("lines"); acts = o.has("acts") ? o.getAsJsonArray("acts") : new JsonArray(); }
    @Override public void extractBackground(net.minecraft.client.gui.GuiGraphicsExtractor q) { begin(q); part("fx/beam", 0, H - 170, W, 340, 0, 0, 1, 1, 1, 1, 0xB0120f0c); end(); }
    String line() { return lines.isEmpty() ? "" : lines.get(at).getAsJsonObject().get("text").getAsString(); } int shown() { return (int) ((Motion.now() - from) * 2.1f); } boolean last() { return at >= lines.size() - 1; }
    void next() { if (shown() < line().length()) { from = -9999; return; } if (!last()) { at++; from = Motion.now(); Sfx.ui("page", .25f); } else if (acts.isEmpty()) close(); }
    @Override void empty() { next(); } @Override boolean key(int k) { if (k == 44 || k == 40 || k == Keys.K.USE.key) { if (last() && shown() >= line().length() && !acts.isEmpty()) { if (k != 44) run(acts.get(0).getAsJsonObject()); } else next(); return true; } int n = k - 30; if (last() && n >= 0 && n < acts.size()) { run(acts.get(n).getAsJsonObject()); return true; } return false; }
    void run(JsonObject a) { Sfx.ui("click", .5f); String op = Client.s(a, "op"), id = Client.s(a, "id"); switch (op) { case "" -> close(); case "open" -> { switch (id) { case "skill" -> Book.show(1); case "craft" -> Book.show(4); default -> Minecraft.getInstance().gui.setScreen(new Trade.Forge()); } } default -> { close(); if (op.endsWith(".enter")) Keys.ask(op, "id", a.get("id").getAsInt()); else Keys.ask(op, "id", id); } } }
    @Override void paint() {
        float w = Math.min(470, W - 60), x = W / 2 - w / 2, h = 96, y = H - h - 18; paper(x, y, w, h); if (lines.isEmpty()) return; JsonObject l = lines.get(at).getAsJsonObject(); String who = Client.s(l, "who"); boolean me = who.equals("나"); if (me) who = Client.me == null ? "나" : Client.me.name; String role = me ? "" : Client.s(o, "role");
        if (!who.isEmpty()) { float n = w("brush", who); img("ui/brush", x + 12, y - 15, n + 30, 25, me ? 0xF03a5a50 : 0xF0302822); text("brush", who, x + 26, y - 13, PAPER); lit("small", role, x + n + 48, y - 9, 0xFFe0d4b8, 1); }
        if (o.has("quest")) { String q = Client.s(o, "quest"); boolean main = Client.s(o, "kind").equals("main"); right("bold", q, x + w - 18, y + 9, main ? RED : JADE); }
        String s = line(); int k = Math.min(s.length(), Math.max(0, shown())); float ty = y + 26; int left = k; for (String r : wrap("head", s, w - 48)) { if (left <= 0) break; text("head", r.substring(0, Math.min(r.length(), left)), x + 24, ty, INK); left -= r.length() + 1; ty += 20; }
        boolean fin = k >= s.length(); if (fin && !last()) img("ui/arrow", x + w - 30, y + h - 20 + (float) Math.sin(Motion.now() * .2), 10, 10, SOFT); if (fin && last()) { if (o.has("reward")) reward(x + 24, y + h - 26, o.getAsJsonObject("reward")); float ax = x + w - 176, ay = y - 18 - acts.size() * 25; for (int i = 0; i < acts.size(); i++) { JsonObject a = acts.get(i).getAsJsonObject(); btn((i + 1) + ".  " + Client.s(a, "label"), ax, ay + i * 25, 176, 22, true, i == 0 && Client.s(a, "op").equals("quest.accept"), () -> run(a)); } if (acts.isEmpty()) right("small", "눌러서 닫기", x + w - 20, y + h - 16, FAINT); }
    }
    static void reward(float x, float y, JsonObject r) { x += text("bold", "받은 것", x, y + 1, GOLD) + 10; if (Client.i(r, "xp") > 0) x += text("body", "경험 " + num(Client.i(r, "xp")), x, y + 1, INK) + 10; if (Client.i(r, "won") > 0) x += text("body", num(Client.i(r, "won")) + "냥", x, y + 1, INK) + 10; if (r.has("items") && r.get("items").isJsonObject()) for (var e : r.getAsJsonObject("items").entrySet()) { img("item/" + e.getKey(), x, y - 1, 14, 14, -1); x += 16; x += text("body", Items.ko(e.getKey()) + (e.getValue().getAsInt() > 1 ? " ×" + e.getValue().getAsInt() : ""), x, y + 1, INK) + 8; } if (r.has("gear") && r.get("gear").isJsonObject()) { Gear a = kr.guryong.net.Net.G.fromJson(r.get("gear"), Gear.class); img(gear(a), x, y - 1, 14, 14, -1); text("body", a.name, x + 16, y + 1, INK); } }

    /** 예, 아니오만 묻는 작은 창. */
    static final class Ask extends Sheet { final JsonObject o; Ask(JsonObject o) { this.o = o; } @Override void paint() { float w = 260, h = 92, x = W / 2 - w / 2, y = H / 2 - h / 2; paper(x, y, w, h); float ty = y + 18; for (String l : wrap("body", Client.s(o, "text"), w - 40)) { mid("body", l, W / 2, ty, INK); ty += 13; } btn(Client.s(o, "yes"), x + 22, y + h - 32, 102, 20, true, true, () -> { close(); Keys.ask(Client.s(o, "op")); }); btn(Client.s(o, "no"), x + w - 124, y + h - 32, 102, 20, true, Sheet::close); } }
}
