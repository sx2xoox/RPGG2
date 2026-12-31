package kr.guryong.client;

import com.google.gson.*;
import com.mojang.blaze3d.vertex.*;
import java.io.*;
import java.nio.charset.StandardCharsets;
import java.util.*;
import kr.guryong.Guryong;
import net.minecraft.resources.Identifier;
import org.joml.Matrix4f;

/** 우리 골격 파일을 읽어 그리는 모형. 기본 게임의 모형 계층은 쓰지 않는다. */
public final class RigModel {
    static final Map<String, RigModel> ALL = new HashMap<>();
    /** 한 뼈의 움직임: 시각 t, 회전 셋, 이동 셋이 줄지어 있다. */
    record Anim(boolean loop, float len, float[][] tracks) {}
    final String name; final float scale; final boolean glow; public final String[] bones; final int[] parent, from, to; final float[][] piv, rest; final float[][] quads; final Map<String, Anim> anims = new HashMap<>(); final Map<String, Integer> index = new HashMap<>(); public final Identifier tex, glowTex;
    static final float U = 1 / 32f;
    public static RigModel of(String n) { return ALL.computeIfAbsent(n, RigModel::new); }
    public static boolean has(String n) { return RigModel.class.getResource("/assets/guryong/rigs/" + n + ".json") != null; }
    RigModel(String n) {
        name = n; JsonObject o; try (Reader r = new InputStreamReader(Objects.requireNonNull(RigModel.class.getResourceAsStream("/assets/guryong/rigs/" + n + ".json"), n), StandardCharsets.UTF_8)) { o = JsonParser.parseReader(r).getAsJsonObject(); } catch (IOException e) { throw new UncheckedIOException(e); }
        tex = Guryong.id("textures/entity/" + n + ".png"); glowTex = Guryong.id("textures/entity/" + n + "_glow.png"); glow = o.get("glow").getAsBoolean(); scale = o.get("scale").getAsFloat(); float w = o.get("w").getAsFloat(), h = o.get("h").getAsFloat(); JsonArray bs = o.getAsJsonArray("bones"); int k = bs.size(); bones = new String[k]; parent = new int[k]; from = new int[k]; to = new int[k]; piv = new float[k][]; rest = new float[k][]; quads = new float[k][];
        for (int i = 0; i < k; i++) { JsonObject b = bs.get(i).getAsJsonObject(); bones[i] = b.get("n").getAsString(); index.put(bones[i], i); int at = bones[i].indexOf('@'); String[] ab = at < 0 ? new String[]{"0"} : bones[i].substring(at + 1).split("-"); from[i] = Integer.parseInt(ab[0]); to[i] = ab.length > 1 ? Integer.parseInt(ab[1]) : 99; parent[i] = b.get("p").isJsonNull() ? -1 : index.get(b.get("p").getAsString()); piv[i] = arr(b.getAsJsonArray("piv")); rest[i] = arr(b.getAsJsonArray("rot")); JsonArray c = b.getAsJsonArray("c"); List<Float> q = new ArrayList<>(); for (JsonElement e : c) cube(q, arr(e.getAsJsonArray()), w, h); float[] a = new float[q.size()]; for (int j = 0; j < a.length; j++) a[j] = q.get(j); quads[i] = a; if (b.has("q")) { for (JsonElement e : b.getAsJsonArray("q")) { float[] f = arr(e.getAsJsonArray()); float ax = f[3] - f[0], ay = f[4] - f[1], az = f[5] - f[2], bx = f[6] - f[0], by = f[7] - f[1], bz = f[8] - f[2], nx = ay * bz - az * by, ny = az * bx - ax * bz, nz = ax * by - ay * bx, l = Math.max(1e-6f, (float) Math.sqrt(nx * nx + ny * ny + nz * nz)); face(q, nx / l, ny / l, nz / l, f[0], f[1], f[2], f[3], f[4], f[5], f[6], f[7], f[8], f[9], f[10], f[11], f[12], w, h); } a = new float[q.size()]; for (int j = 0; j < a.length; j++) a[j] = q.get(j); quads[i] = a; } }
        for (var e : o.getAsJsonObject("anims").entrySet()) { JsonObject a = e.getValue().getAsJsonObject(); float[][] t = new float[k][]; for (var b : a.getAsJsonObject("b").entrySet()) { Integer i = index.get(b.getKey()); if (i == null) continue; JsonArray ks = b.getValue().getAsJsonArray(); float[] f = new float[ks.size() * 7]; for (int j = 0; j < ks.size(); j++) { float[] v = arr(ks.get(j).getAsJsonArray()); System.arraycopy(v, 0, f, j * 7, v.length); } t[i] = f; } anims.put(e.getKey(), new Anim(a.get("loop").getAsInt() == 1, a.get("len").getAsFloat(), t)); }
        for (String[] a : new String[][]{{"roar", "cast"}, {"cast", "roar"}, {"overhead", "pounce", "slam", "sweep"}}) for (int i = 1; i < a.length && !anims.containsKey(a[0]); i++) if (anims.containsKey(a[i])) anims.put(a[0], anims.get(a[i]));   // 제 몸에 없는 동작은 가장 가까운 것으로 갈음한다
    }
    static float[] arr(JsonArray a) { float[] f = new float[a.size()]; for (int i = 0; i < f.length; i++) f[i] = a.get(i).getAsFloat(); return f; }
    /** 상자 하나를 면 여섯으로. 면마다 법선 3 + 꼭짓점 4 × (x y z u v) = 23칸. */
    static void cube(List<Float> q, float[] c, float W, float H) {
        float f = c[8], x0 = c[0] - f, y0 = c[1] - f, z0 = c[2] - f, x1 = c[0] + c[3] + f, y1 = c[1] + c[4] + f, z1 = c[2] + c[5] + f, w = (int) c[3], h = (int) c[4], d = (int) c[5], u = c[6], v = c[7];
        face(q, 0, 0, -1, x0, y1, z0, x1, y1, z0, x0, y0, z0, u + d, v + d, w, h, W, H); face(q, 0, 0, 1, x1, y1, z1, x0, y1, z1, x1, y0, z1, u + 2 * d + w, v + d, w, h, W, H); face(q, -1, 0, 0, x0, y1, z1, x0, y1, z0, x0, y0, z1, u, v + d, d, h, W, H); face(q, 1, 0, 0, x1, y1, z0, x1, y1, z1, x1, y0, z0, u + d + w, v + d, d, h, W, H); face(q, 0, 1, 0, x0, y1, z1, x1, y1, z1, x0, y1, z0, u + d, v, w, d, W, H); face(q, 0, -1, 0, x0, y0, z0, x1, y0, z0, x0, y0, z1, u + d + w, v, w, d, W, H);
    }
    static void face(List<Float> q, float nx, float ny, float nz, float ax, float ay, float az, float bx, float by, float bz, float cx, float cy, float cz, float u, float v, float w, float h, float W, float H) {
        if (w < 1 || h < 1) return; float e = .02f, u0 = (u + e) / W, v0 = (v + e) / H, u1 = (u + w - e) / W, v1 = (v + h - e) / H;
        for (float f : new float[]{nx, ny, nz, ax, ay, az, u0, v0, cx, cy, cz, u0, v1, bx + cx - ax, by + cy - ay, bz + cz - az, u1, v1, bx, by, bz, u1, v0}) q.add(f);
    }
    public int size() { return bones.length; } public int bone(String n) { return index.getOrDefault(n, -1); }
    /** 시각 t의 자세를 out에 더해 섞는다. w가 1이면 그대로 덮는다. */
    public void sample(String anim, float t, float w, float[] out) {
        Anim a = anims.get(anim); if (a == null) return; if (a.loop) { t %= a.len; if (t < 0) t += a.len; } else t = Math.clamp(t, 0, a.len);
        for (int i = 0; i < bones.length; i++) { float[] k = a.tracks[i]; for (int j = 0; j < 6; j++) { float v = 0; if (k != null) { int n = k.length / 7, s = 0; while (s < n - 1 && k[(s + 1) * 7] <= t) s++; if (s >= n - 1) v = k[(n - 1) * 7 + 1 + j]; else { float t0 = k[s * 7], t1 = k[(s + 1) * 7], q = t1 > t0 ? (t - t0) / (t1 - t0) : 1; q = Math.max(0, q); q = q * q * (3 - 2 * q); v = k[s * 7 + 1 + j] + (k[(s + 1) * 7 + 1 + j] - k[s * 7 + 1 + j]) * q; } } int p = i * 6 + j; out[p] += (v - out[p]) * w; } }
    }
    /** 자세 배열로 뼈마다의 행렬을 만든다. 결과는 블록 단위. look은 지금 몇 막의 모습인지. 이름 끝에 @2나 @1-3이 붙은 뼈는 그 막에서만 보이고, 숨은 뼈는 행렬이 비어 있다. */
    public Matrix4f[] solve(float[] pose, float headYaw, float headPitch) { return solve(pose, headYaw, headPitch, 1); }
    public Matrix4f[] solve(float[] pose, float headYaw, float headPitch, int look) {
        Anim still = anims.get("s" + look);
        Matrix4f[] m = new Matrix4f[bones.length]; int hd = bone("head"); float D = (float) Math.PI / 180; float[] st = new float[6];
        for (int i = 0; i < m.length; i++) {
            if (look < from[i] || look > to[i] || parent[i] >= 0 && m[parent[i]] == null) continue; java.util.Arrays.fill(st, 0); if (still != null && still.tracks[i] != null) System.arraycopy(still.tracks[i], 1, st, 0, 6);
            Matrix4f b = parent[i] < 0 ? new Matrix4f().scale(-U * scale, U * scale, U * scale) : new Matrix4f(m[parent[i]]); int p = i * 6; float rx = rest[i][0] + pose[p] + st[0], ry = rest[i][1] + pose[p + 1] + st[1], rz = rest[i][2] + pose[p + 2] + st[2]; if (i == hd) { rx += headPitch; ry += headYaw; }
            b.translate(piv[i][0] + pose[p + 3] + st[3], piv[i][1] + pose[p + 4] + st[4], piv[i][2] + pose[p + 5] + st[5]); b.rotateZ(-rz * D).rotateY(ry * D).rotateX(-rx * D); b.translate(-piv[i][0], -piv[i][1], -piv[i][2]); m[i] = b; }
        return m;
    }
    public void draw(PoseStack.Pose pose, VertexConsumer c, Matrix4f[] m, int color, int overlay, int light) {
        Matrix4f all = new Matrix4f(); org.joml.Vector3f v = new org.joml.Vector3f(), n = new org.joml.Vector3f();
        for (int i = 0; i < m.length; i++) { float[] q = quads[i]; if (q.length == 0 || m[i] == null) continue; pose.pose().mul(m[i], all); for (int f = 0; f < q.length; f += 23) { all.transformDirection(q[f], q[f + 1], q[f + 2], n).normalize(); for (int k = 0; k < 4; k++) { int s = f + 3 + k * 5; all.transformPosition(q[s], q[s + 1], q[s + 2], v); c.addVertex(v.x, v.y, v.z, color, q[s + 3], q[s + 4], overlay, light, n.x, n.y, n.z); } } }
    }
}
