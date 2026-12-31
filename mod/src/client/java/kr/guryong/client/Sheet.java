package kr.guryong.client;

import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.*;
import net.minecraft.network.chat.Component;
import static kr.guryong.client.Ink.*;

/** 우리 화면의 바탕. 그리면서 누를 자리를 함께 적어 둔다. 상자 화면이나 바닐라 단추는 쓰지 않는다. */
public abstract class Sheet extends Screen {
    record Zone(float x, float y, float w, float h, Runnable left, Runnable right) {} record Roll(float x, float y, float w, float h, String k, float max) {}
    final List<Zone> zones = new ArrayList<>(); final List<Roll> rolls = new ArrayList<>(); static final Map<String, Float> AT = new HashMap<>(); Runnable tip; float open = Motion.now(); String field = "", typed = ""; float[] clip;
    protected Sheet() { super(Component.literal("구룡강호")); Sfx.ui("page", .4f); }
    abstract void paint();
    @Override public boolean isPauseScreen() { return false; }
    @Override public void extractBackground(GuiGraphicsExtractor q) { begin(q); box(0, 0, W, H, al(0xA8120f0c, Math.min(1, (Motion.now() - open) / 4))); end(); }
    @Override public void extractRenderState(GuiGraphicsExtractor q) { begin(q); zones.clear(); rolls.clear(); tip = null; clip = null; try { paint(); if (tip != null) { q.nextStratum(); tip.run(); } } finally { end(); } }
    void hot(float x, float y, float w, float h, Runnable l, Runnable r) { if (clip != null) { float y1 = Math.max(y, clip[1]), y2 = Math.min(y + h, clip[1] + clip[3]); if (y2 <= y1) return; y = y1; h = y2 - y1; } zones.add(new Zone(x, y, w, h, l, r)); }
    boolean over(float x, float y, float w, float h) { return in(x, y, w, h) && (clip == null || in(clip[0], clip[1], clip[2], clip[3])); }
    boolean btn(String s, float x, float y, float w, float h, boolean ok, Runnable r) { return btn(s, x, y, w, h, ok, false, r); }
    boolean btn(String s, float x, float y, float w, float h, boolean ok, boolean strong, Runnable r) { boolean o = ok && over(x, y, w, h); nine("ui/btn_light", x, y, w, h, 7, strong ? ok ? o ? 0xFFb8463a : 0xFFa03a2e : 0x70c8b89c : ok ? o ? 0xFFfff8e4 : 0xFFe6d8ba : 0x70d0c4ac); mid("body", s, x + w / 2, y + h / 2 - 6, strong ? ok ? PAPER : 0xFF7a6a58 : ok ? INK : FAINT); if (ok) hot(x, y, w, h, () -> { Sfx.ui("click", .5f); r.run(); }, null); return o; }
    /** 길면 굴려 보는 칸. 내용은 돌려받은 만큼 위로 밀어 그린다. */
    float roll(String k, float x, float y, float w, float h, float full) { float max = Math.max(0, full - h), v = Math.clamp(AT.getOrDefault(k, 0f), 0, max); AT.put(k, v); rolls.add(new Roll(x, y, w, h, k, max)); if (max > 0) { box(x + w - 2, y, 1, h, 0x406d6152); float b = h * h / full; box(x + w - 2.5f, y + (h - b) * v / max, 2, b, 0xB06d6152); } g.enableScissor((int) Math.floor(x), (int) Math.floor(y), (int) Math.ceil(x + w), (int) Math.ceil(y + h)); clip = new float[]{x, y, w, h}; return v; } void rolled() { g.disableScissor(); clip = null; }
    void tip(List<String[]> l) { float px = mx, py = my; tip = () -> { float w = 0, h = 10; for (String[] s : l) { w = Math.max(w, w(s[0], s[1])); h += s[0].equals("small") ? 10.5f : s[0].equals("head") ? 17 : 12.5f; } float x = Math.min(px + 12, W - w - 20), y = Math.clamp(py - 6, 6, Math.max(6, H - h - 8)); nine("ui/soft", x - 5, y - 3, w + 26, h + 12, 14, 0x90000000); nine("ui/paper", x, y, w + 16, h, 9, -1); float q = y + 5.5f; for (String[] s : l) { text(s[0], s[1], x + 8, q, s.length > 2 ? (int) Long.parseLong(s[2], 16) : INK); q += s[0].equals("small") ? 10.5f : s[0].equals("head") ? 17 : 12.5f; } }; }
    static String hex(int c) { return Integer.toHexString(c); } void type(String f, String v) { field = f; typed = v; }
    @Override public boolean mouseClicked(MouseButtonEvent e, boolean dbl) { if (Keys.wait != null) { if (e.button() != 1 || Motion.now() - open > 2) { Keys.bind(Keys.wait, Keys.M + e.button()); Keys.wait = null; } return true; } float x = (float) (e.x() / U), y = (float) (e.y() / U); for (int i = zones.size() - 1; i >= 0; i--) { Zone z = zones.get(i); if (x >= z.x && y >= z.y && x < z.x + z.w && y < z.y + z.h) { Runnable r = e.button() == 1 ? z.left : e.button() == 3 ? z.right : null; if (r != null) { r.run(); return true; } } } empty(); return true; }
    void empty() {}
    @Override public boolean mouseScrolled(double x, double y, double sx, double sy) { for (Roll r : rolls) if (x / U >= r.x && y / U >= r.y && x / U < r.x + r.w && y / U < r.y + r.h) { AT.put(r.k, (float) Math.clamp(AT.getOrDefault(r.k, 0f) - sy * 26, 0, r.max)); return true; } return false; }
    @Override public boolean keyPressed(KeyEvent e) { if (Keys.wait != null) { if (e.key() != 41) Keys.bind(Keys.wait, e.key()); Keys.wait = null; return true; } if (!field.isEmpty() && e.key() == 42) { if (!typed.isEmpty()) typed = typed.substring(0, typed.length() - 1); return true; } if (e.key() == 41) { onClose(); return true; } return key(e.key()); }
    boolean key(int k) { return false; }
    @Override public boolean charTyped(CharacterEvent e) { int c = e.codepoint(); if (!field.isEmpty() && c >= '0' && c <= '9' && typed.length() < 7) { typed = typed.equals("0") ? "" + (char) c : typed + (char) c; return true; } return false; }
    static void close() { Minecraft.getInstance().gui.setScreen(null); }

    // ── 여러 화면이 같이 쓰는 조각 ─────────────────────────────────
    static List<String[]> about(kr.guryong.core.Gear a, kr.guryong.core.Gear cmp) {
        List<String[]> l = new ArrayList<>(); l.add(new String[]{"head", a.name + (a.plus > 0 ? " +" + a.plus : ""), hex(rgb(a.grade.color == 0xb8ad98 ? 0x2b2520 : Vfx.mix(a.grade.color, 0x1c1916, .25f)))}); l.add(new String[]{"small", a.grade.ko + " · " + a.slot.ko + " · " + a.ilvl + "성급" + (a.sect != null && !a.uid.equals("start") ? " · " + a.sect.ko : ""), hex(SOFT)}); int d = cmp == null || cmp == a ? 0 : a.score() - cmp.score();
        l.add(new String[]{"bold", "기량 " + a.score() + (d == 0 ? "" : d > 0 ? "  (지금보다 " + d + " 높다)" : "  (지금보다 " + -d + " 낮다)"), hex(d > 0 ? JADE : d < 0 ? RED : INK)}); double p = a.power(); l.add(new String[]{"body", switch (a.slot) { case MUGI -> "공격력 +" + Math.round(1.35 * p); case OT -> "생명력 +" + Math.round(9 * p) + "  방어력 +" + Math.round(p); case JANGGAP -> "공격력 +" + Math.round(.45 * p); case SIN -> "방어력 +" + Math.round(.8 * p); case PAE -> "생명력 +" + Math.round(7 * p); }});
        a.opts.forEach((o, q) -> l.add(new String[]{"body", o.ko + " +" + pct(q * o.max) + "   " + (q >= .95 ? "빼어남" : q >= .8 ? "좋음" : q >= .65 ? "무난함" : "아쉬움"), hex(q >= .95 ? RED : q >= .8 ? GOLD : SOFT)})); kr.guryong.core.Relic.Set rs = kr.guryong.core.Relic.of(a.set); if (rs != null) { int n = kr.guryong.core.Relic.worn(Client.me.on.values()).getOrDefault(a.set, 0); l.add(new String[]{"bold", rs.pre() + " 유물 · 걸친 것 " + n + "점", hex(RED)}); l.add(new String[]{"small", "두 점: " + rs.two(), hex(n >= 2 ? INK : FAINT)}); int i = 0; for (String s : wrap("small", "네 점: " + rs.four(), 190)) l.add(new String[]{"small", s, hex(n >= 4 ? INK : FAINT)}); } if (a.maker != null && !a.maker.isEmpty()) l.add(new String[]{"small", a.maker + " 만듦", hex(FAINT)}); if (a.locked) l.add(new String[]{"small", "잠가 둠", hex(RED)}); return l;
    }
    static String pct(double v) { return String.format(v * 100 % 1 < .05 || v >= .1 ? "%.0f%%" : "%.1f%%", v * 100); }
    void gearBox(kr.guryong.core.Gear a, float x, float y, float s, boolean on) { nine("ui/slot", x, y, s, s, 6, on ? 0xFFffe9b8 : -1); if (a == null) return; if (a.grade.ordinal() > 0) nine("ui/tint", x + 1.5f, y + 1.5f, s - 3, s - 3, 5, al(rgb(a.grade.color), .42f)); var rs = kr.guryong.core.Relic.of(a.set); img(gear(a), x + s * .12f, y + s * .12f, s * .76f, s * .76f, rs == null ? -1 : rgb(rs.color())); if (rs != null) img("ui/seal", x + s - s * .34f, y + 1, s * .3f, s * .3f, -1); if (a.plus > 0) litRight("small", "+" + a.plus, x + s - 2, y + s - 10, 0xFFf4dca0, 1); if (a.locked) img("ui/disc", x + 2, y + 2, 4, 4, RED); }
    void itemBox(String id, int n, float x, float y, float s, boolean on) { nine("ui/slot", x, y, s, s, 6, on ? 0xFFffe9b8 : -1); if (id == null || kr.guryong.core.Items.of(id) == null) return; img("item/" + id, x + s * .14f, y + s * .14f, s * .72f, s * .72f, -1); if (n >= 0) litRight("small", "" + n, x + s - 2, y + s - 10, PAPER, 1); }
    static List<String[]> about(String id) { var i = kr.guryong.core.Items.of(id); List<String[]> l = new ArrayList<>(); l.add(new String[]{"head", i.ko()}); l.add(new String[]{"small", i.kind().ko, hex(SOFT)}); for (String s : wrap("body", i.desc(), 170)) l.add(new String[]{"body", s}); return l; }
    void head(String s, float x, float y) { text("brush", s, x, y, INK); }
}
