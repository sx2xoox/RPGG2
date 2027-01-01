package kr.guryong.client;

import static kr.guryong.client.Ink.*;

import com.google.gson.JsonObject;
import java.util.*;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.Vec3;

/** 우두머리가 나서는 순간과 쓰러지는 순간. 나서는 장면은 한 번 켠 동안 우두머리마다 한 번만 길게 보여 준다. */
public final class Stage {
    static final Set<String> MET = new HashSet<>(); static int id, inAt = -999, inLen, fellAt = -999, fellSec; static boolean look, first; static String name = "", sub = "", fell = "", fellSub = "";
    static void reset() { inAt = fellAt = -999; id = 0; }
    static void enter(JsonObject o) { name = Client.s(o, "n"); sub = Client.s(o, "t"); id = Client.i(o, "id"); inAt = Motion.ticks; look = Keys.stage && MET.add(name); inLen = look ? 62 : 44; Sfx.ui("enter", .8f); }
    static void fell(JsonObject o) { fell = Client.s(o, "n"); fellSub = Client.s(o, "t"); fellSec = Client.i(o, "sec"); first = Client.i(o, "first") > 0; fellAt = Motion.ticks; inAt = -999; Sfx.ui("fell", .9f); Vfx.kick(.9f); int i = Client.i(o, "id"); Motion.of(i).freeze(7); Entity e = Vfx.ent(i); if (e != null) { Vec3 p = e.position(); float h = e.getBbHeight(); Vfx.wave(p, 13, 26, 0xf0dcae, .9f); Vfx.wave(p, 7, 18, 0xb8322a, .6f); Vfx.petals(p.add(0, h * .5, 0), 26, "ink" + Vfx.ri(4), .34f, .7f, 0x1d1a18); Vfx.dust(p, 16, .4f, 2.4f); } }
    static float ease(float q) { q = Math.clamp(q, 0, 1); return q * q * (3 - 2 * q); }
    /** 시점을 우두머리 쪽으로 얼마나 옮길지. 0이면 평소 시점이다. */
    static float pull() { float t = Motion.now() - inAt; return !look || t < 0 || t > inLen ? 0 : ease(t / 11) * ease((inLen - t) / 13); }
    /** 막이 오른 동안의 시점: 우두머리 앞에서 올려다본다. x, y, z, 좌우, 위아래. */
    public static double[] shot(Vec3 from, float yaw, float pitch, float pt) {
        float k = pull(); Minecraft m = Minecraft.getInstance(); Entity e = k <= 0 || m.level == null ? null : m.level.getEntity(id); if (e == null) return null; Vec3 o = e.getPosition(pt), me = m.player.getPosition(pt), d = me.subtract(o).multiply(1, 0, 1); double n = d.length(); d = n < .1 ? new Vec3(0, 0, 1) : d.scale(1 / n); float h = e.getBbHeight(), t = Motion.now() - inAt; double a = .5 - t * .004; Vec3 dir = new Vec3(d.x * Math.cos(a) - d.z * Math.sin(a), 0, d.x * Math.sin(a) + d.z * Math.cos(a)), mid = o.add(0, h * .62, 0), to = o.add(dir.scale(e.getBbWidth() * .9 + h * 1.15 + 1.6)).add(0, Math.max(.7, h * .34), 0);
        var hit = m.level.clip(new ClipContext(mid, to, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, m.player)); if (hit.getType() != net.minecraft.world.phys.HitResult.Type.MISS) to = mid.lerp(hit.getLocation(), .88); Vec3 c = from.lerp(to, k), v = mid.subtract(to); float y = (float) Math.toDegrees(Math.atan2(v.z, v.x)) - 90, x = (float) -Math.toDegrees(Math.atan2(v.y, Math.hypot(v.x, v.z))); return new double[]{c.x, c.y, c.z, yaw + Mth.wrapDegrees(y - yaw) * k, Mth.lerp(k, pitch, x)};
    }
    static boolean on() { return Motion.now() - inAt < inLen - 6 && look; }
    static void draw() {
        float t = Motion.now() - inAt; if (t >= 0 && t < inLen + 14) {
            float a = ease(t / 10) * ease((inLen + 14 - t) / 14); if (look) { float b = 30 * ease(t / 9) * ease((inLen - t) / 10); box(0, 0, W, b, 0xFF0e0c0a); box(0, H - b, W, b, 0xFF0e0c0a); }
            float y = H * (look ? .69f : .24f), w = w("huge", name), q = ease(t / 16); part("ui/brush", W / 2 - w / 2 - 46, y - 19, (w + 92) * q, 62, 0, 0, (int) (768 * q), 72, 768, 72, al(0xD8141110, a)); litMid("huge", name, W / 2, y + 1, PAPER, a * ease((t - 5) / 9)); if (!sub.isEmpty()) litMid("body", sub, W / 2, y - 13, 0xFFe0b49c, a * ease((t - 10) / 9)); float z = 20 + 16 * (1 - ease((t - 14) / 5)); if (t > 14) img("ui/seal", W / 2 + w / 2 + 16 - z / 2, y + 20 - z / 2, z, z, al(-1, a * ease((t - 14) / 4)));
        }
        t = Motion.now() - fellAt; if (t >= 0 && t < 96) {
            if (t < 9) box(0, 0, W, H, al(0xFFf2e8d2, .55f * (1 - t / 9))); float a = ease((t - 6) / 8) * ease((96 - t) / 18), y = H * .3f, w = w("huge", fell); img("ui/wash", W / 2 - 170, y - 26, 340, 104, al(0xC8141110, a)); litMid("body", fellSub, W / 2, y - 12, 0xFFcbb9a0, a); litMid("huge", fell, W / 2, y, PAPER, a);
            float q = ease((t - 16) / 7); if (q > 0) part("ui/brush", W / 2 - w / 2 - 14, y + 32, (w + 28) * q, 7, 0, 0, (int) (768 * q), 72, 768, 72, al(0xE8b8322a, a)); litMid("bold", (first ? "처음으로 꺾었다" : "꺾었다") + "  ·  " + (fellSec >= 60 ? fellSec / 60 + "분 " : "") + fellSec % 60 + "초", W / 2, y + 44, first ? 0xFFf0cf86 : 0xFFe0d4b8, a * ease((t - 20) / 8));
        }
    }
}
