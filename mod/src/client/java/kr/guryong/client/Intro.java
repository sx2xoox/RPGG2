package kr.guryong.client;

import static kr.guryong.client.Ink.*;

/** 처음 들어왔을 때 한 번. */
public final class Intro extends Sheet {
    static final String[][] P = {{"낙안표국이 비 오는 밤에 짐을 실었다.", "표사 다섯, 나무 상자 하나. 당신은 그중 막내였다."}, {"강을 반쯤 건넜을 때 물길이 거꾸로 돌았다.", "배가 뒤집혔고, 표두 서문강이 당신을 뱃전 밖으로 밀어냈다."}, {"그 뒤로 강물이 줄고 있다.", "표두는 돌아오지 않았다."}}; int at; float from = Motion.now();
    @Override public void extractBackground(net.minecraft.client.gui.GuiGraphicsExtractor q) { begin(q); box(0, 0, W, H, NIGHT); img("ui/wash", W * .1f, H * .28f, W * .8f, H * .5f, 0x30d8c8a8); end(); }
    void next() { if (at < P.length - 1) { at++; from = Motion.now(); Sfx.ui("page", .4f); } else onClose(); } @Override void empty() { next(); } @Override boolean key(int k) { if (k == 44 || k == 40 || k == Keys.K.USE.key) next(); return true; } @Override public void onClose() { close(); Keys.ask("intro.done"); }
    @Override void paint() { float t = Motion.now() - from; for (int i = 0; i < 2; i++) mid("brush", P[at][i], W / 2, H * .4f + i * 38, al(PAPER, Math.clamp((t - i * 26) / 16, 0, 1))); if (t > 50) mid("small", at == P.length - 1 ? "눌러서 눈을 뜬다" : "눌러서 넘긴다", W / 2, H - 40, al(DIM, Math.min(1, (t - 50) / 12))); if (at == P.length - 1) img("ui/seal", W / 2 - 14, H * .7f, 28, 28, al(-1, Math.clamp((t - 40) / 16, 0, 1))); }
}
