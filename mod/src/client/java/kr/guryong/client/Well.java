package kr.guryong.client;

import com.google.gson.*;
import java.util.*;
import kr.guryong.core.*;
import kr.guryong.game.*;
import static kr.guryong.client.Ink.*;

/** 탑 밑 우물과 탑 벽. 물그림자를 고르고, 유물을 바꾸고, 이 주의 탑을 본다. */
public final class Well extends Sheet {
    static String at = "gwakchil"; static int stage, page; JsonObject o; Well(JsonObject o) { put(o); } void put(JsonObject o) { this.o = o; if (!o.get("open").getAsBoolean()) page = 1; }
    static int best(String b) { return Client.me.shade.getOrDefault(b, 0); }
    @Override void paint() {
        float w = Math.min(590, W - 30), h = H - 44, x = W / 2 - w / 2, y = 24; paper(x, y, w, h); head(page == 0 ? "탑 밑 우물" : "탑 벽", x + 22, y + 10); boolean op = o.get("open").getAsBoolean(); btn("물그림자", x + 122, y + 15, 66, 18, op, page == 0, () -> page = 0); btn("이 주의 탑", x + 192, y + 15, 66, 18, true, page == 1, () -> page = 1); if (page == 0) shade(x, y, w, h); else wall(x, y, w, h, op);
    }
    void shade(float x, float y, float w, float h) {
        PlayerData d = Client.me; right("body", "온전한 몫 " + d.share + " / " + Week.SHARE_MAX, x + w - 24, y + 19, d.share > 0 ? JADE : RED); if (over(x + w - 124, y + 14, 104, 18)) tip(List.<String[]>of(new String[]{"bold", "온전한 몫"}, new String[]{"small", "날마다 " + (Client.townStage >= 8 ? "다섯" : "넷") + "씩 쌓이고 열둘까지 모인다."}, new String[]{"small", "처음 넘는 단계는 몫을 쓰지 않는다."}));
        float ly = y + 46, rh = (h - 62) / Relic.ALL.size(); for (Relic.Set s : Relic.ALL.values()) { boolean on = s.boss().equals(at); if (on || over(x + 16, ly, 158, rh - 2)) nine("ui/tint", x + 16, ly, 158, rh - 2, 8, on ? 0x40703020 : 0x20504030); boolean see = Shade.seen(Client.me, s.boss()); text("bold", see ? Mobs.of(s.boss()).ko : "흐린 그림자", x + 26, ly + rh / 2 - 7, see ? INK : FAINT); int b = best(s.boss()); right("small", b == 0 ? "아직" : b + "단계", x + 166, ly + rh / 2 - 5, b >= Relic.STAGES ? RED : SOFT); box(x + 26, ly + rh - 4, 140, 1.2f, 0x409a8c76); if (b > 0) box(x + 26, ly + rh - 4, 14 * b, 1.2f, RED); if (see) hot(x + 16, ly, 158, rh - 2, () -> { at = s.boss(); stage = 0; }, null); ly += rh; }
        float px = x + 194, pw = w - 216; box(px - 10, y + 44, .8f, h - 62, 0x50504538); Relic.Set r = Relic.of(at); int b = best(at), top = Math.min(Relic.STAGES, b + 1); if (stage < 1 || stage > top) stage = top; float ty = y + 44; text("head", Mobs.of(at).ko, px, ty, INK); text("small", Mobs.of(at).title, px + w("head", Mobs.of(at).ko) + 8, ty + 7, SOFT); ty += 24;
        for (int i = 1; i <= Relic.STAGES; i++) { float bx = px + (i - 1) * 25; boolean ok = i <= top, on = i == stage; int k = i; btn("" + i, bx, ty, 22, 18, ok, on, () -> stage = k); if (over(bx, ty, 22, 18)) tip(List.<String[]>of(new String[]{"bold", i + "단계"}, new String[]{"small", Relic.HABIT[i]})); } ty += 25;
        for (int i = Math.max(1, stage - 3); i <= stage; i++) { img("ui/disc", px + 2, ty + 5, 4, 4, i == stage ? RED : FAINT); text(i == stage ? "bold" : "body", Relic.HABIT[i] + (i == stage - 3 && i > 1 ? " (아래 단계의 버릇도 모두 남는다)" : ""), px + 12, ty, i == stage ? INK : SOFT); ty += 13; } JsonObject rec = o.getAsJsonObject("rec"); text("small", rec.has(at) ? "우물에 남은 이름: " + Client.s(rec, at) : "아직 아무 이름도 비치지 않는다.", px, ty + 3, FAINT); btn("들어간다", px + pw - 92, ty - 6, 92, 21, true, true, () -> { close(); Keys.ask("shade.enter", "id", at, "stage", stage); });
        ty = Math.max(ty + 24, y + 158); rule(px - 4, ty - 5, pw, 0x60504538); int on = Relic.worn(d.on.values()).getOrDefault(at, 0); text("bold", r.pre() + " 유물", px, ty, INK); text("small", "걸친 것 " + on + "점", px + w("bold", r.pre() + " 유물") + 8, ty + 2, SOFT); ty += 15; text("bold", "두 점", px, ty, on >= 2 ? RED : FAINT); text("body", r.two(), px + 34, ty, on >= 2 ? INK : SOFT); ty += 13; text("bold", "네 점", px, ty, on >= 4 ? RED : FAINT); ty = para("body", r.four(), px + 34, ty, pw - 36, 12, on >= 4 ? INK : SOFT) + 5;
        int have = d.count("mulbineul"); itemBox("mulbineul", -1, px, ty, 22, false); if (over(px, ty, 22, 22)) tip(about("mulbineul")); text("body", have + " / " + Relic.PRICE, px + 27, ty + 5, have >= Relic.PRICE ? INK : RED); if (b < 5) { text("small", "다섯째 단계를 넘기면 물비늘로 골라 바꿀 수 있다.", px + 82, ty + 7, FAINT); return; } float bx = px + 78, bw = (pw - 78) / 5; for (Gear.Slot s : Gear.Slot.values()) { btn(s.ko, bx, ty + 1, bw - 3, 20, have >= Relic.PRICE, () -> Keys.ask("relic", "id", at, "slot", s.name())); bx += bw; }
    }
    void wall(float x, float y, float w, float h, boolean op) {
        float px = x + 24, pw = w / 2 - 40, ty = y + 48; text("head", "이 주의 버릇", px, ty, INK); right("small", Client.i(o, "left") + "일 뒤 바뀐다", px + pw, ty + 8, SOFT); ty += 26; for (JsonElement e : o.getAsJsonArray("band")) { JsonObject b = e.getAsJsonObject(); int f = Client.i(b, "from"); text("bold", f + "–" + (f + 9) + "층", px, ty, SOFT); text("body", Client.s(b, "rule"), px + 62, ty, INK); ty += 16; } ty = para("small", "예순한 층부터는 처음 버릇으로 돌아가 되풀이된다.", px, ty + 2, pw, 11, FAINT) + 8; rule(px, ty, pw, 0x60504538); ty += 9; text("bold", "이 주의 몫", px, ty, INK); ty += 15; ty = para("body", "다섯 층마다 한 주에 한 번 맥석을 준다. 열 층마다 벼림돌이, 쉰 층부터는 물비늘이 따라온다.", px, ty, pw, 13, SOFT) + 6; text("body", "이 주에 오른 층 " + Client.me.weekTop + " · 받은 몫 " + Client.me.weekGot.size() + "번", px, ty, INK); ty += 18; if (!op) para("small", "9장까지 마치고 " + Shade.NEED + "성이 되면 탑지기가 우물을 열어 준다.", px, ty, pw, 11, FAINT);
        float qx = x + w / 2 + 14; box(qx - 14, y + 44, .8f, h - 62, 0x50504538); ty = y + 48; text("head", "이 주에 오른 이들", qx, ty, INK); ty += 26; ty = names(o.getAsJsonArray("top"), qx, ty, pw, "이 주에는 아직 아무도 오르지 않았다.") + 12; text("bold", "지난주에 적힌 이름", qx, ty, SOFT); names(o.getAsJsonArray("last"), qx, ty + 18, pw, "비어 있다.");
    }
    float names(JsonArray a, float x, float y, float w, String none) { if (a.isEmpty()) { text("body", none, x, y, FAINT); return y + 16; } int i = 0; for (JsonElement e : a) { JsonObject p = e.getAsJsonObject(); String n = Client.s(p, "n"); text("bold", ++i + ".", x, y, i == 1 ? RED : SOFT); text("body", n, x + 20, y, n.equals(Client.me.name) ? JADE : INK); right("body", Client.i(p, "f") + "층", x + w, y, INK); y += 16; } return y; }

    /** 유 주부의 책상에 밀린 민원. */
    static final class Pets extends Sheet {
        final JsonObject o; Pets(JsonObject o) { this.o = o; }
        @Override void paint() {
            float w = Math.min(520, W - 40), h = H - 56, x = W / 2 - w / 2, y = 30; paper(x, y, w, h); head("밀린 민원", x + 22, y + 10); right("small", "푼 민원 " + Client.i(o, "done") + "건 · 날마다 셋씩 들어온다", x + w - 24, y + 22, SOFT); JsonArray l = o.getAsJsonArray("l"); float ty = y + 48, rh = Math.min(40, (h - 88) / 6); if (l.isEmpty()) mid("body", "오늘 들어온 것은 모두 풀었다. 유 주부가 오랜만에 붓을 씻는다.", x + w / 2, y + h * .42f, SOFT);
            for (JsonElement e : l) { JsonObject a = e.getAsJsonObject(); Story.Pet p = Story.PET.get(Client.s(a, "id")); if (p == null) continue; int v = Client.me.pets.getOrDefault(p.id, Client.i(a, "v")); text("bold", p.who, x + 26, ty, RED); text("body", cut("body", p.text, w - 130), x + 88, ty, INK); text("small", p.hint, x + 88, ty + 15, SOFT); right("small", v + " / " + p.n, x + w - 26, ty + 15, JADE); bar(x + w - 116, ty + 18, 56, 4, v / (float) p.n, 0, 0x4f8a76); rule(x + 24, ty + rh - 7, w - 48, 0x40504538); ty += rh; }
            String it = Client.s(o, "item"); float by = y + h - 30; float tx = x + 26 + text("bold", "하나 풀 때마다", x + 26, by, GOLD) + 8; tx += text("body", "경험 " + num(Client.i(o, "xp")) + "   " + num(Client.i(o, "won")) + "냥", tx, by, INK) + 10; img("item/" + it, tx, by - 2, 14, 14, -1); text("body", Items.ko(it) + "   다섯 건째에는 더 귀한 것", tx + 18, by, INK);
        }
    }
}
