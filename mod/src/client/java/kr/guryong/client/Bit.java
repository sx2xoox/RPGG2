package kr.guryong.client;

import com.mojang.blaze3d.buffers.Std140Builder;
import com.mojang.blaze3d.pipeline.*;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.pipeline.*;
import com.mojang.renderpearl.api.textures.*;
import java.nio.*;
import java.util.*;
import kr.guryong.block.GBlocks;
import kr.guryong.world.Region;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.pipeline.RenderPipelines;
import net.minecraft.client.renderer.state.level.*;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.tags.*;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.material.FogType;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;

/** 빛. 해와 달의 그림자, 안개 속 볕, 하늘, 물낯, 번짐을 화면이 그려진 뒤에 입힌다. 외부 셰이더 모드는 쓰지 않는다. */
public final class Bit {
    /** 0 끔, 1 보통, 2 높음. */
    public static int level = 2; static final int N = 512, C = N / 16, SIZE = 64 * 2 + 16 * 10 + 16 * 32 + 16 * 32;
    static final Matrix4f proj = new Matrix4f(), vp = new Matrix4f(), inv = new Matrix4f(); static boolean ready, broken; static MappableRingBuffer ubo; static GpuTexture map; static GpuTextureView mapView; static TextureTarget copy, solid, mist, soft, near, near2, wide, wide2;
    static final long[] owner = new long[C * C]; static final int[] top = new int[C * C]; static final short[] roof = new short[N * N]; static int turn; static ClientLevel of; static final ByteBuffer BUF = ByteBuffer.allocateDirect(256 * 8).order(ByteOrder.nativeOrder()); static long t0 = System.nanoTime();
    public static boolean on() { return level > 0 && !broken; }

    // ── 지역의 공기: 안개 짙기, 색 기운, 채도, 흐린 정도
    record Mood(float mist, float r, float g, float b, float sat, float gloom) {}
    static Mood mood(Region r) { return switch (r) { case CHEONGHA -> new Mood(.0035f, 1.03f, 1, .97f, 1.08f, 0); case JUKRIM -> new Mood(.010f, .97f, 1.03f, .97f, 1.06f, 0); case UNMONG -> new Mood(.020f, .97f, 1.01f, 1.01f, .95f, .25f); case HONGYEOP -> new Mood(.005f, 1.05f, 1, .95f, 1.12f, 0); case BUKSEOL -> new Mood(.008f, .98f, 1, 1.05f, 1.0f, 0); case HEUKRYONG -> new Mood(.010f, 1.05f, .97f, .96f, 1.0f, .75f); case MUYEONG -> new Mood(.014f, .99f, 1, 1, .88f, .4f); case GWIHYEOL -> new Mood(.018f, .96f, 1.01f, 1.03f, .86f, .8f); case GWIMUN -> new Mood(.022f, .97f, 1, 1.04f, .85f, .8f); case TAPGOL -> new Mood(.005f, 1.03f, 1, .97f, 1.05f, 0); default -> new Mood(.0045f, 1.02f, 1.01f, .97f, 1.08f, 0); }; }
    static final float[] now = {.005f, 1, 1, 1, 1, Float.NaN, 0}; static long last;
    static float[] mix(float[] a, float[] b, float t) { float[] o = new float[3]; for (int i = 0; i < 3; i++) o[i] = a[i] + (b[i] - a[i]) * t; return o; } static float st(float a, float b, float x) { float t = Math.clamp((x - a) / (b - a), 0f, 1f); return t * t * (3 - 2 * t); }

    /** 한 장면을 그리기 직전. 이번 장면의 시점과 값을 적어 둔다. */
    public static void begin(Matrix4f p, CameraRenderState cam, SkyRenderState sky) {
        ready = false; Minecraft m = Minecraft.getInstance(); if (!on() || m.level == null || m.player == null) return; try {
            proj.set(p); vp.set(p).mul(cam.viewRotationMatrix); vp.invert(inv); ClientLevel l = m.level; feed(l, cam.pos); float pt = cam.cameraEntityPartialTicks; boolean over = l.dimension() == Level.OVERWORLD, open = sky.skybox == DimensionType.Skybox.OVERWORLD && l.dimensionType().hasSkyLight();
            float day = (float) ((l.getOverworldClockTime() % 24000 + 24000) % 24000) + pt; if (!over) day = 9000; double a = day / 24000 * Math.PI * 2; Vector3f orb = new Vector3f((float) Math.cos(a), (float) Math.sin(a), .52f).normalize(), sun = new Vector3f(orb); float h = orb.y; boolean moon = h < -.02f; if (moon) sun.set(-orb.x, -orb.y, .52f).normalize();
            float light = st(.0f, .22f, h), night = st(.06f, -.20f, h), dusk = st(-.24f, .03f, h) * st(.42f, .08f, h), rain = l.getRainLevel(pt), str = (moon ? st(.02f, .2f, -h) * .8f : st(.0f, .10f, h)) * (1 - rain * .8f); if (sun.y < .10f) { sun.y = .10f; sun.normalize(); }
            long t = System.nanoTime(); float dt = Math.min(1, (t - last) / 1e9f), k = last == 0 ? 1 : 1 - (float) Math.exp(-dt * .7); last = t; Mood w = mood(Air.at); float[] to = {w.mist, w.r, w.g, w.b, w.sat, (float) (m.player.getY() - 3), w.gloom}; for (int i = 0; i < 7; i++) now[i] = Float.isNaN(now[i]) || i == 5 && Math.abs(now[i] - to[i]) > 30 ? to[i] : now[i] + (to[i] - now[i]) * k;
            Vector4f f = new Vector4f(cam.fogData.color); float[] fog = {f.x, f.y, f.z}, hor = fog, zen = sky.skyColor == null ? fog : new float[]{sky.skyColor.x(), sky.skyColor.y(), sky.skyColor.z()};
            if (open && over && cam.fogType == FogType.NONE) { hor = mix(fog, new float[]{.95f, .72f, .58f}, dusk * .42f); hor = mix(hor, new float[]{.115f, .150f, .235f}, night); zen = mix(mix(zen, new float[]{.27f, .45f, .64f}, .48f * light), new float[]{.38f, .40f, .58f}, dusk * .5f); zen = mix(zen, new float[]{.030f, .050f, .110f}, night); hor = mix(hor, new float[]{.58f * (1 - night * .8f), .62f * (1 - night * .8f), .66f * (1 - night * .75f)}, rain * .6f); zen = mix(zen, hor, rain * .7f); cam.fogData.color.set(hor[0], hor[1], hor[2], f.w); }
            float[] lit = moon ? new float[]{1.72f, 1.70f, 1.36f} : mix(new float[]{1.17f, 1.12f, 1.02f}, new float[]{1.42f, 1.02f, .70f}, dusk), dim = moon ? new float[]{1.0f, 1.04f, .88f} : mix(new float[]{.55f, .64f, .80f}, new float[]{.62f, .60f, .80f}, dusk);
            if (!over) { lit = new float[]{1.10f, 1.10f, 1.08f}; dim = new float[]{.70f, .74f, .82f}; str = open ? .6f : 0; } int bodies = 0; float[] body = new float[32 * 4]; List<LivingEntity> ls = new ArrayList<>(); for (Entity e : l.entitiesForRendering()) if (e instanceof LivingEntity v && !v.isInvisible() && !v.isSpectator() && v.distanceToSqr(cam.pos) < 1800) ls.add(v); ls.sort(Comparator.comparingDouble(e -> e.distanceToSqr(cam.pos)));
            for (LivingEntity e : ls) { if (bodies == 16) break; Vec3 o = e.getPosition(pt).subtract(cam.pos); float r = Math.max(.24f, e.getBbWidth() * .46f), hh = e.getBbHeight() * .52f; int i = bodies++ * 8; body[i] = (float) o.x; body[i + 1] = (float) o.y + hh; body[i + 2] = (float) o.z; body[i + 3] = r; body[i + 4] = hh; }
            focus(m, l, cam.pos, dt, pt); body[15] = blur; body[23] = focal; body[7] = now[6]; str *= 1 - .5f * now[6]; int high = -64; for (int i = 0; i < owner.length; i++) if (owner[i] != Long.MIN_VALUE) high = Math.max(high, top[i]);
            if (ubo == null) ubo = new MappableRingBuffer(() -> "guryong bit", 128 | 2, SIZE); ubo.rotate(); try (var v = ubo.currentBuffer().map(false, true)) {
                Std140Builder b = Std140Builder.intoBuffer(v.data()); b.putMat4f(inv); b.putMat4f(vp); b.putVec4((float) (cam.pos.x - Math.floor(cam.pos.x / N) * N), (float) cam.pos.y, (float) (cam.pos.z - Math.floor(cam.pos.z / N) * N), (float) ((t - t0) / 1e9 % 3600)); b.putVec4(sun.x, sun.y, sun.z, str); b.putVec4(lit[0], lit[1], lit[2], light); b.putVec4(dim[0], dim[1], dim[2], over ? night : 0);
                b.putVec4(hor[0], hor[1], hor[2], over ? dusk * (1 - rain * .7f) : 0); b.putVec4(zen[0], zen[1], zen[2], rain); b.putVec4(now[0] * (1 + rain * 1.4f + night * .25f + dusk * .5f), now[5] - (float) cam.pos.y, .11f, open ? 1 : 0); b.putVec4(now[1], now[2], now[3], now[4]); b.putVec4(level, bodies, high, cam.fogType == FogType.NONE ? 0 : 1); b.putVec4(orb.x, orb.y, orb.z, night); for (int i = 0; i < 32; i++) b.putVec4(body[i * 4], body[i * 4 + 1], body[i * 4 + 2], body[i * 4 + 3]); float[] g = Vfx.lamps(cam.pos); for (int i = 0; i < 32; i++) b.putVec4(g[i * 4], g[i * 4 + 1], g[i * 4 + 2], g[i * 4 + 3]); }
            ready = true;
        } catch (RuntimeException e) { fail(e); }
    }
    /** 이야기를 나누는 동안은 상대에게 초점을 맞추고 뒤를 흐린다. */
    static float blur, focal = 4; static void focus(Minecraft m, ClientLevel l, Vec3 at, float dt, float pt) { boolean talk = m.gui.screen() instanceof Talk; blur += ((talk ? 1 : 0) - blur) * (1 - (float) Math.exp(-dt * 6)); if (!talk) return; double best = 64; for (Entity e : l.entitiesForRendering()) if (e instanceof LivingEntity && e != m.player && e.distanceToSqr(m.player) < best) { best = e.distanceToSqr(m.player); focal = (float) e.getPosition(pt).add(0, 1.2, 0).distanceTo(at); } }
    static void fail(RuntimeException e) { broken = true; ready = false; kr.guryong.Guryong.LOG.error("빛을 입히지 못해 끈다", e); }

    // ── 높이 지도: 덩이(16칸) 하나씩, 카메라에서 가까운 데부터 채운다
    static final int[] NEAR = java.util.stream.IntStream.range(0, C * C).boxed().sorted(Comparator.comparingInt(i -> (i % C - C / 2) * (i % C - C / 2) + (i / C - C / 2) * (i / C - C / 2))).mapToInt(i -> i % C << 8 | i / C).toArray();
    static void feed(ClientLevel l, Vec3 at) {
        if (map == null) { map = RenderSystem.getDevice().createTexture("guryong map", 1 | 4, GpuFormat.RGBA16_FLOAT, N, N, 1, 1); mapView = RenderSystem.getDevice().createTextureView(map); Arrays.fill(owner, Long.MIN_VALUE); } if (of != l) { of = l; Arrays.fill(owner, Long.MIN_VALUE); }
        int cx = Mth.floor(at.x) >> 4, cz = Mth.floor(at.z) >> 4, left = 16; for (int q = 0; q < C * C && left > 0; q++) { int x = cx + (NEAR[q] >> 8) - C / 2, z = cz + (NEAR[q] & 255) - C / 2, i = Math.floorMod(z, C) * C + Math.floorMod(x, C); long id = (long) x << 32 | z & 0xffffffffL; LevelChunk c = l.getChunkSource().getChunk(x, z, false); long want = c == null ? Long.MIN_VALUE + 1 + (id & 0xffff) : id; if (owner[i] == want) continue; write(l, c, x, z, i); owner[i] = want; left--; }
        // 지붕을 새로 올리거나 부순 것도 몇 초 안에 따라잡는다
        turn = (turn + 1) % (C * C); int x = wrap(turn % C, cx), z = wrap(turn / C, cz); LevelChunk c = l.getChunkSource().getChunk(x, z, false); if (c != null) write(l, c, x, z, turn);
    }
    /** 지붕이 비를 막는 높이. 바닐라 높이 지도는 우리 블록을 모른다. */
    public static int roof(int x, int z, int y) { ClientLevel l = Minecraft.getInstance().level; if (of == null || of != l || owner[Math.floorMod(z >> 4, C) * C + Math.floorMod(x >> 4, C)] != ((long) (x >> 4) << 32 | (z >> 4) & 0xffffffffL)) return y; return Math.max(y, roof[Math.floorMod(z, N) * N + Math.floorMod(x, N)]); }
    static boolean leafy(BlockState s) { return s.getBlock() instanceof LeavesBlock || GBlocks.SWAY.getOrDefault(s.getBlock(), 0) == 1; }
    static boolean shades(BlockState s, ClientLevel l, BlockPos p) { return !s.isAir() && s.getFluidState().isEmpty() && (leafy(s) || s.isSolidRender() || !s.getCollisionShape(l, p).isEmpty()); }
    static int wrap(int i, int c) { return c - C / 2 + Math.floorMod(i - (c - C / 2), C); }
    static void write(ClientLevel l, LevelChunk c, int cx, int cz, int i) {
        BUF.clear(); int hi = -64; BlockPos.MutableBlockPos p = new BlockPos.MutableBlockPos(); for (int z = 0; z < 16; z++) for (int x = 0; x < 16; x++) {
            float t = -64, b = -64, w = -999, leaf = 0; if (c != null) { int y = c.getHeight(Heightmap.Types.WORLD_SURFACE, x, z), floor = l.getMinY(); BlockState s = c.getBlockState(p.set(x, y, z)); while (y > floor && !shades(s, l, p)) { if (w < -900 && s.getFluidState().is(FluidTags.WATER)) w = y + .89f; s = c.getBlockState(p.set(x, --y, z)); }
                t = y + 1; var sh = s.getCollisionShape(l, p); if (!sh.isEmpty()) t = y + (float) Math.min(1, sh.max(net.minecraft.core.Direction.Axis.Y)); leaf = leafy(s) ? 1 : 0; int n = 0; while (n++ < 40 && y > floor) { s = c.getBlockState(p.set(x, --y, z)); if (!shades(s, l, p)) { y++; break; } } b = n > 40 || y <= floor ? -64 : y; }
            hi = Math.max(hi, (int) Math.ceil(t)); roof[(i / C * 16 + z) * N + i % C * 16 + x] = (short) Math.ceil(t); BUF.putShort(Float.floatToFloat16(t)).putShort(Float.floatToFloat16(b)).putShort(Float.floatToFloat16(w)).putShort(Float.floatToFloat16(leaf)); }
        top[i] = hi; BUF.flip(); RenderSystem.getDevice().createCommandEncoder().writeToTexture(map, BUF, 0, 0, (i % C) * 16, (i / C) * 16, 16, 16);
    }

    // ── 그리기
    static RenderPipeline pipe(String name, String frag, String def, String... samplers) {
        var g = BindGroupLayout.builder(); g.withUniform("Bit", UniformType.UNIFORM_BUFFER); for (String s : samplers) g.withUniform(s, UniformType.COMBINED_IMAGE_SAMPLER); var b = RenderPipeline.builder(RenderPipelines.GLOBALS_SNIPPET).withPrimitiveTopology(PrimitiveTopology.TRIANGLES).withVertexShader("core/screentriangle").withFragmentShader(Identifier.parse("guryong:bit/" + frag)).withLocation(Identifier.parse("guryong:pipeline/" + name)).withColorTargetState(ColorTargetState.DEFAULT).withBindGroupLayout(g.build()); if (!def.isEmpty()) b.withShaderDefine(def); return b.build();
    }
    static final class Pipes { static final RenderPipeline SKY = pipe("sky", "sky", ""), MIST = pipe("mist", "mist", "", "DepthSampler", "MapSampler"), SMOOTH = pipe("smooth", "smooth", "", "InSampler"), LIGHT = pipe("light", "light", "", "InSampler", "DepthSampler", "MistSampler", "MapSampler"), GLOW = pipe("glow", "glow", "", "InSampler"), ACROSS = pipe("across", "blur", "ACROSS", "InSampler"), DOWN = pipe("down", "blur", "", "InSampler"), LAST = pipe("last", "last", "", "InSampler", "DepthSampler", "NearSampler", "WideSampler", "MapSampler"); }
    static TextureTarget fit(TextureTarget t, String n, int w, int h) { w = Math.max(1, w); h = Math.max(1, h); if (t == null) return new TextureTarget("guryong " + n, w, h, n.equals("solid") ? null : GpuFormat.RGBA8_UNORM, n.equals("solid") ? GpuFormat.D32_FLOAT : null); if (t.width != w || t.height != h) t.resize(w, h); return t; }
    static void draw(RenderPipeline p, GpuTextureView out, Object... tex) {
        try (RenderPass r = RenderSystem.getDevice().createCommandEncoder().createRenderPass(() -> "guryong", RenderPassLayouts.COLOR_ONLY, out)) { r.setPipeline(RenderSystem.getCompiledPipeline(p, r.activeSubpass())); RenderSystem.bindDefaultUniforms(r); r.setUniform("Bit", ubo.currentBuffer()); var sc = RenderSystem.getSamplerCache(); for (int i = 0; i < tex.length; i += 2) { String n = (String) tex[i]; r.setUniform(n, (GpuTextureView) tex[i + 1], sc.getClampToEdge(n.equals("DepthSampler") || n.equals("MapSampler") ? FilterMode.NEAREST : FilterMode.LINEAR)); } r.draw(3, 1, 0, 0); }
    }
    /** 하늘을 통째로 바꿔 그린다. 지형 안개도 이 그림으로 녹아든다. */
    public static boolean sky(SkyRenderState s, RenderPass r) { if (!ready || s.skybox != DimensionType.Skybox.OVERWORLD) return false; try { r.setPipeline(RenderSystem.getCompiledPipeline(Pipes.SKY, r.activeSubpass())); RenderSystem.bindDefaultUniforms(r); r.setUniform("Bit", ubo.currentBuffer()); r.draw(3, 1, 0, 0); return true; } catch (RuntimeException e) { fail(e); return false; } }
    /** 땅과 사람이 다 그려지고, 물과 이펙트가 얹히기 전. */
    public static boolean ready() { return ready; }
    public static void light() {
        if (!ready) return; try { RenderTarget main = Minecraft.getInstance().gameRenderer.mainRenderTarget(); int w = main.width, h = main.height; copy = fit(copy, "copy", w, h); mist = fit(mist, "mist", w / 2, h / 2); soft = fit(soft, "soft", w / 2, h / 2); var dep = main.getDepthTextureView(); solid = fit(solid, "solid", w, h); solid.copyDepthFrom(main);
            draw(Pipes.MIST, mist.getColorTextureView(), "DepthSampler", dep, "MapSampler", mapView); draw(Pipes.SMOOTH, soft.getColorTextureView(), "InSampler", mist.getColorTextureView()); copy.copyColorFrom(main); draw(Pipes.LIGHT, main.getColorTextureView(), "InSampler", copy.getColorTextureView(), "DepthSampler", dep, "MistSampler", soft.getColorTextureView(), "MapSampler", mapView);
        } catch (RuntimeException e) { fail(e); }
    }
    /** 세상이 다 그려진 뒤, 손과 화면 글씨가 얹히기 전. */
    public static void last() {
        if (!ready) return; ready = false; try { RenderTarget main = Minecraft.getInstance().gameRenderer.mainRenderTarget(); int w = main.width, h = main.height; copy = fit(copy, "copy", w, h); near = fit(near, "near", w / 4, h / 4); near2 = fit(near2, "near2", w / 4, h / 4); wide = fit(wide, "wide", w / 12, h / 12); wide2 = fit(wide2, "wide2", w / 12, h / 12); copy.copyColorFrom(main);
            draw(Pipes.GLOW, near.getColorTextureView(), "InSampler", copy.getColorTextureView()); draw(Pipes.ACROSS, near2.getColorTextureView(), "InSampler", near.getColorTextureView()); draw(Pipes.DOWN, near.getColorTextureView(), "InSampler", near2.getColorTextureView());
            draw(Pipes.ACROSS, wide.getColorTextureView(), "InSampler", near.getColorTextureView()); for (int i = 0; i < 2; i++) { draw(Pipes.DOWN, wide2.getColorTextureView(), "InSampler", wide.getColorTextureView()); draw(Pipes.ACROSS, wide.getColorTextureView(), "InSampler", wide2.getColorTextureView()); }
            draw(Pipes.LAST, main.getColorTextureView(), "InSampler", copy.getColorTextureView(), "DepthSampler", solid.getDepthTextureView(), "NearSampler", near.getColorTextureView(), "WideSampler", wide.getColorTextureView(), "MapSampler", mapView);
        } catch (RuntimeException e) { fail(e); }
    }

    // ── 느린 컴퓨터에서는 스스로 한 단계씩 낮춘다
    static int slow; public static boolean auto = true;
    static void tick(Minecraft m) { if (!on() || !auto || m.gui.screen() != null || m.level == null || !m.isWindowActive() || Motion.ticks < 600 || System.getenv("GURYONG_SHOTS") != null) { slow = 0; return; } slow = m.getFps() < 42 ? slow + 1 : Math.max(0, slow - 3); if (slow > 300) { slow = 0; level--; Keys.save(); Hud.toast(level == 0 ? "화면이 느려 빛을 껐다 (조작 쪽에서 다시 켤 수 있다)" : "화면이 느려 빛을 한 단계 낮췄다"); } }
}
