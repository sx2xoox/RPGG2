package kr.guryong.client;

/** 시점 거리와 어깨 위치. 싸울 때는 조금 물러난다. */
public final class View {
    /** 화면과 나 사이에 끼어든 것은 비쳐 보이게 한다. */
    static float veil(net.minecraft.world.entity.Entity e, float pt) {
        var m = net.minecraft.client.Minecraft.getInstance(); if (m.player == null || !Keys.active() || m.options.getCameraType() == net.minecraft.client.CameraType.FIRST_PERSON) return 1; var c = m.gameRenderer.mainCamera().position(); var p = m.player.getEyePosition(pt); var d = p.subtract(c); double l = d.length(); if (l < .5) return 1; var o = e.getPosition(pt).add(0, Math.min(e.getBbHeight() * .5, 1.4), 0).subtract(c); double t = o.dot(d) / l; if (t < -.5 || t > l - .1) return 1; double off = o.subtract(d.scale(t / l)).length() - e.getBbWidth() * .6; return (float) Math.clamp(.28 + (off - .3) * 1.1, .28, 1);
    }
    static float d = 4.2f, s = .75f; static float last;
    public static float[] now(float pt) { float n = Motion.now(), dt = Math.clamp(n - last, 0f, 3f); last = n; boolean fight = Client.i(Client.st, "bt") > 0, boss = Hud.bossId > 0; float k = 1 - (float) Math.pow(.86, dt); d += ((Motion.now() - Stage.fellAt < 22 ? 3.1f : boss ? 6.6f : fight ? 5.2f : 4.2f) - d) * k; s += (Keys.side * (boss ? .5f : .75f) - s) * k; float h = Vfx.shakeLeft(); return new float[]{d, s, h == 0 ? 0 : h * 1.7f * (float) Math.sin(n * 5.1), h == 0 ? 0 : h * 1.9f * (float) Math.cos(n * 6.3)}; }
}
