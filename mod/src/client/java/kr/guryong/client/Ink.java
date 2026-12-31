package kr.guryong.client;

import java.util.*;
import kr.guryong.Guryong;
import kr.guryong.core.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.*;
import net.minecraft.resources.Identifier;
import net.minecraft.util.FormattedCharSequence;

/** 한지·먹·낙관으로 화면을 그리는 도구. 창 크기와 상관없이 높이 360칸을 기준으로 잡는다. */
public final class Ink {
    static GuiGraphicsExtractor g; static float U = 1, W = 640, H = 360, mx, my; static final Map<String, Identifier> T = new HashMap<>(); static final Map<String, Style> F = new HashMap<>();
    static final int INK = 0xFF2b2520, SOFT = 0xFF6d6152, FAINT = 0xFF9a8c76, RED = 0xFFa8372b, JADE = 0xFF3f7a68, GOLD = 0xFF9a6c22, PAPER = 0xFFf2e8d2, DIM = 0xFFb9ad97, NIGHT = 0xFF1c1916;
    static void begin(GuiGraphicsExtractor q) { g = q; U = Math.min(q.guiHeight() / 360f, q.guiWidth() / 560f); W = q.guiWidth() / U; H = q.guiHeight() / U; mx = q.mouseX() / U; my = q.mouseY() / U; g.pose().pushMatrix(); g.pose().scale(U, U); } static void end() { g.pose().popMatrix(); }
    static Identifier t(String s) { return T.computeIfAbsent(s, k -> Guryong.id("textures/" + k + ".png")); } static int al(int c, float a) { return Math.clamp(Math.round((c >>> 24) * a), 0, 255) << 24 | c & 0xFFFFFF; } static int rgb(int c) { return 0xFF000000 | c; }
    static void part(String tex, float x, float y, float w, float h, int u, int v, int sw, int sh, int tw, int th, int c) { if ((c >>> 24) < 3 || w <= 0 || h <= 0 || sw <= 0 || sh <= 0) return; g.pose().pushMatrix(); g.pose().translate(x, y); g.pose().scale(w / 256, h / 256); g.blit(net.minecraft.client.gui.GuiPipeline.TEXTURED, t(tex), 0, 0, u, v, 256, 256, sw, sh, tw, th, c); g.pose().popMatrix(); }
    static void img(String tex, float x, float y, float w, float h, int c) { part(tex, x, y, w, h, 0, 0, 1, 1, 1, 1, c); }
    static void spin(String tex, float cx, float cy, float w, float h, float rot, int c) { g.pose().pushMatrix(); g.pose().translate(cx, cy); g.pose().rotate(rot); img(tex, -w / 2, -h / 2, w, h, c); g.pose().popMatrix(); }
    static void box(float x, float y, float w, float h, int c) { if ((c >>> 24) < 3) return; g.pose().pushMatrix(); g.pose().translate(x, y); g.pose().scale(w / 64, h / 64); g.fill(0, 0, 64, 64, c); g.pose().popMatrix(); }
    static void nine(String tex, float x, float y, float w, float h, float c, int col) { c = Math.min(c, Math.min(w, h) / 2); int s = 56, m = 192 - 2 * s; float[] X = {x, x + c, x + w - c}, Y = {y, y + c, y + h - c}, w3 = {c, w - 2 * c, c}, h3 = {c, h - 2 * c, c}; int[] u = {0, s, 192 - s}, uw = {s, m, s}; for (int i = 0; i < 3; i++) for (int j = 0; j < 3; j++) part(tex, X[i], Y[j], w3[i], h3[j], u[i], u[j], uw[i], uw[j], 192, 192, col); }
    static void paper(float x, float y, float w, float h) { nine("ui/soft", x - 9, y - 6, w + 18, h + 20, 22, 0x90000000); nine("ui/paper", x, y, w, h, 16, -1); int n = 512; part("ui/fiber", x + 6, y + 6, w - 12, h - 12, 0, 0, (int) Math.min(n, (w - 12) * 1.2f), (int) Math.min(n, (h - 12) * 1.2f), n, n, 0x66FFFFFF); }
    static void ink(float x, float y, float w, float h, float a) { nine("ui/ink_soft", x, y, w, h, 12, al(-1, a)); }

    public static String pre = ""; public static void pre(String p) { pre = p; F.clear(); }
    static Font font() { return Minecraft.getInstance().font; } static Component c(String f, String s) { return Component.literal(s).withStyle(F.computeIfAbsent(f, k -> Style.EMPTY.withFont(new FontDescription.Resource(Guryong.id(pre + k))))); }
    static float w(String f, String s) { return font().width(c(f, s)); }
    static void raw(FormattedCharSequence s, float x, float y, int col) { if ((col >>> 24) < 4) return; g.pose().pushMatrix(); g.pose().translate(x, y); g.text(font(), s, 0, 0, col, false); g.pose().popMatrix(); }
    static float text(String f, String s, float x, float y, int col) { raw(c(f, s).getVisualOrderText(), x, y, col); return w(f, s); }
    static void mid(String f, String s, float x, float y, int col) { text(f, s, x - w(f, s) / 2, y, col); } static void right(String f, String s, float x, float y, int col) { text(f, s, x - w(f, s), y, col); }
    /** 어두운 바탕이나 풍경 위에 쓰는 글. 먹 테두리를 얇게 두른다. */
    static void lit(String f, String s, float x, float y, int col, float al) { FormattedCharSequence q = c(f, s).getVisualOrderText(); int k = al(0xE0120f0c, al * (col >>> 24) / 255f); if (f.equals("small")) { k = al(0xFF120f0c, al * (col >>> 24) / 255f); raw(q, x + .5f, y + .5f, k); raw(q, x - .3f, y + .3f, al(k, .6f)); } else { float d = .5f; raw(q, x - d, y, k); raw(q, x + d, y, k); raw(q, x, y - d, k); raw(q, x, y + d * 1.4f, k); } raw(q, x, y, al(col, al)); }
    static void litMid(String f, String s, float x, float y, int col, float al) { lit(f, s, x - w(f, s) / 2, y, col, al); } static void litRight(String f, String s, float x, float y, int col, float al) { lit(f, s, x - w(f, s), y, col, al); }
    /** 낱말을 끊지 않고 줄을 바꾼다. */
    static List<String> wrap(String f, String s, float w) { List<String> o = new ArrayList<>(); for (String para : s.split("\n")) { StringBuilder b = new StringBuilder(); for (String q : para.split(" ")) { String n = b.isEmpty() ? q : b + " " + q; if (w(f, n) > w && !b.isEmpty()) { o.add(b.toString()); b = new StringBuilder(q); } else b = new StringBuilder(n); } o.add(b.toString()); } return o; }
    static float para(String f, String s, float x, float y, float w, float lh, int col) { for (String l : wrap(f, s, w)) { text(f, l, x, y, col); y += lh; } return y; }
    static String cut(String f, String s, float w) { if (w(f, s) <= w) return s; while (s.length() > 1 && w(f, s + "…") > w) s = s.substring(0, s.length() - 1); return s + "…"; }

    /** 붓으로 그은 막대. */
    static void bar(float x, float y, float w, float h, float q, float lag, int col) { q = Math.clamp(q, 0f, 1f); img("ui/brush", x - 2, y - 1.5f, w + 5, h + 3, 0xC8181410); if (lag > q) part("ui/brush", x, y, w * lag, h, 0, 0, (int) (768 * lag), 72, 768, 72, 0xE0ead9b4); part("ui/brush", x, y, w * q, h, 0, 0, (int) (768 * q), 72, 768, 72, rgb(col)); part("ui/brush", x, y + h * .08f, w * q, h * .32f, 0, 10, (int) (768 * q), 24, 768, 72, 0x38FFFFFF); }
    static void rule(float x, float y, float w, int c) { img("ui/line", x, y, w, 3, c); }
    static String gear(Gear a) { int t = Math.min(4, a.ilvl / 12); return a.uid.equals("start") ? "gear/stick" : a.slot == Gear.Slot.MUGI ? "gear/mugi" + (a.sect == null ? 0 : a.sect.ordinal()) + "_" + t : "gear/" + a.slot.name().toLowerCase() + "_" + t; }
    static String skill(Skill s) { return "skill/" + s.sect.key() + "_" + (s.slot == 0 ? "b1" : s.slot == 6 ? "dash" : s.id.substring(s.id.lastIndexOf('_') + 1)); } static boolean in(float x, float y, float w, float h) { return mx >= x && my >= y && mx < x + w && my < y + h; }
    static String num(long v) { return String.format("%,d", v); } static String time(long s) { return String.format("%d:%02d", s / 60, s % 60); }
}
