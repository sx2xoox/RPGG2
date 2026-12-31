package kr.guryong.client;

/** 시점 거리와 어깨 위치. 싸울 때는 조금 물러난다. */
public final class View {
    static float d = 4.2f, s = .75f; static float last;
    public static float[] now(float pt) { float n = Motion.now(), dt = Math.clamp(n - last, 0f, 3f); last = n; boolean fight = Client.i(Client.st, "bt") > 0, boss = Hud.bossId > 0; float k = 1 - (float) Math.pow(.86, dt); d += ((boss ? 6.6f : fight ? 5.2f : 4.2f) - d) * k; s += (Keys.side * (boss ? .5f : .75f) - s) * k; float h = Vfx.shakeLeft(); return new float[]{d, s, h == 0 ? 0 : h * 1.7f * (float) Math.sin(n * 5.1), h == 0 ? 0 : h * 1.9f * (float) Math.cos(n * 6.3)}; }
}
