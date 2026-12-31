package kr.guryong.test;

import com.google.gson.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.util.*;
import java.util.concurrent.*;
import java.util.stream.IntStream;
import javax.imageio.ImageIO;
import kr.guryong.block.GBlocks;
import kr.guryong.world.*;
import net.fabricmc.api.ModInitializer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.state.BlockState;

/** 월드 조감도. GURYONG_BIRD="이름,x,y,z,yaw,pitch;..." 게임 화면 없이 생성 코드를 바로 그린다. */
public class Bird implements ModInitializer {
    static final int Y0 = 16, H = 224; static final short AIR = 0; static final Map<BlockState, Short> ID = new ConcurrentHashMap<>(); static final int[] COL = new int[8192]; static int next = 1; static final ConcurrentHashMap<Long, short[]> CH = new ConcurrentHashMap<>();
    @Override public void onInitialize() {
        String spec = System.getenv("GURYONG_BIRD"); if (spec == null) return; if (GBlocks.ALL.isEmpty()) GBlocks.init(); int W = Integer.parseInt(System.getenv().getOrDefault("GURYONG_BW", "960")), Hh = W * 9 / 16; String out = System.getenv("GURYONG_OUT");
        try { long t0 = System.nanoTime(); Architect.get(); System.out.println("BIRD 설계 " + (System.nanoTime() - t0) / 1_000_000 + "ms"); for (String s : spec.split(";")) { String[] a = s.split(","); t0 = System.nanoTime(); ImageIO.write(render(W, Hh, d(a[1]), d(a[2]), d(a[3]), d(a[4]), d(a[5])), "jpg", new File(out, a[0] + ".jpg")); System.out.println("BIRD " + a[0] + " " + (System.nanoTime() - t0) / 1_000_000 + "ms 청크 " + CH.size()); } } catch (Throwable e) { e.printStackTrace(); }
        System.exit(0);
    }
    static double d(String s) { return Double.parseDouble(s); }
    static short id(BlockState s) { if (s.isAir() || s.canBeReplaced() && s.getFluidState().isEmpty() && !s.is(Blocks.SNOW) || s.getBlock() instanceof GBlocks.Plain && s.getCollisionShape(net.minecraft.world.level.EmptyBlockGetter.INSTANCE, BlockPos.ZERO).isEmpty()) return AIR; return ID.computeIfAbsent(s, q -> { synchronized (COL) { COL[next] = color(q); return (short) next++; } }); }
    static final Map<Block, Integer> CC = new HashMap<>();
    static int color(BlockState s) { return CC.computeIfAbsent(s.getBlock(), b -> { String n = BuiltInRegistries.BLOCK.getKey(b).getPath(); if (b == Blocks.GRASS_BLOCK) return 0x7a8a45; if (b == Blocks.WATER) return 0x4d7f8f; if (b == Blocks.LAVA) return 0xf0772a; if (!GBlocks.ALL.containsKey(n)) return b.defaultBlockState().getMapColor(net.minecraft.world.level.EmptyBlockGetter.INSTANCE, BlockPos.ZERO).col; Integer c = tex(n); return c == null ? 0x888888 : c; }); }
    static Integer tex(String n) { for (String m : new String[]{n, n + "_b0r2", n + "_0", n.replace("_slab", "").replace("_stairs", "")}) try (var in = GBlocks.class.getResourceAsStream("/assets/guryong/models/block/" + m + ".json")) { if (in == null) continue; JsonObject t = JsonParser.parseReader(new InputStreamReader(in)).getAsJsonObject().getAsJsonObject("textures"); for (var e : t.entrySet()) { if (e.getKey().equals("particle") && t.size() > 1) continue; String r = e.getValue().getAsString(); if (!r.startsWith("guryong:")) continue; try (var im = GBlocks.class.getResourceAsStream("/assets/guryong/textures/" + r.substring(8) + ".png")) { BufferedImage b = ImageIO.read(im); long R = 0, G = 0, B = 0, k = 0; for (int i = 0; i < b.getWidth(); i++) for (int j = 0; j < b.getHeight(); j++) { int p = b.getRGB(i, j); if ((p >>> 24) < 128) continue; R += p >> 16 & 255; G += p >> 8 & 255; B += p & 255; k++; } return (int) (R / k << 16 | G / k << 8 | B / k); } } } catch (Exception e) { } if (n.contains("cheonggiwa")) return 0x3a6f66; if (n.contains("giwa_moss")) return 0x4a5448; if (n.contains("giwa")) return 0x3c4148; if (n.contains("choga")) return 0xb29758; return null; }
    static short[] chunk(int cx, int cz) { return CH.computeIfAbsent(((long) cx << 32) ^ (cz & 0xffffffffL), k -> { short[] c = new short[256 * H]; BlockState[] pal = new BlockState[1]; Map<Integer, BlockState> live = new HashMap<>(); GanghoGenerator.fill(new GanghoGenerator.Sink() {
        int ix(int x, int y, int z) { return ((y - Y0) * 16 + (z & 15)) * 16 + (x & 15); }
        public BlockState get(int x, int y, int z) { if (y < Y0 || y >= Y0 + H) return Blocks.AIR.defaultBlockState(); int i = ix(x, y, z); BlockState s = live.get(i); return s != null ? s : c[i] == 0 ? Blocks.AIR.defaultBlockState() : Blocks.STONE.defaultBlockState(); }
        public void set(int x, int y, int z, BlockState s) { if (y < Y0 || y >= Y0 + H) return; int i = ix(x, y, z); c[i] = id(s); live.put(i, s); } }, cx << 4, cz << 4, Architect.get(), false); return c; }); }
    static short at(int x, int y, int z) { if (y < Y0 || y >= Y0 + H) return 0; return chunk(x >> 4, z >> 4)[((y - Y0) * 16 + (z & 15)) * 16 + (x & 15)]; }
    static BufferedImage render(int W, int Hh, double ex, double ey, double ez, double yaw, double pitch) {
        BufferedImage im = new BufferedImage(W, Hh, 1); double y = Math.toRadians(yaw), p = Math.toRadians(pitch), fx = -Math.sin(y) * Math.cos(p), fy = -Math.sin(p), fz = Math.cos(y) * Math.cos(p), rx = -Math.cos(y), rz = -Math.sin(y), ux = -fy * rz * -1, k = Math.tan(Math.toRadians(35)); double upx = -Math.sin(y) * Math.sin(p), upy = Math.cos(p), upz = Math.cos(y) * Math.sin(p); double far = Double.parseDouble(System.getenv().getOrDefault("GURYONG_FAR", "900"));
        IntStream.range(0, Hh).parallel().forEach(j -> { for (int i = 0; i < W; i++) { double a = (2.0 * i / W - 1) * k * W / Hh, b = (1 - 2.0 * j / Hh) * k; double dx = fx + rx * a + upx * b, dy = fy + upy * b, dz = fz + rz * a + upz * b, l = Math.sqrt(dx * dx + dy * dy + dz * dz); im.setRGB(i, j, ray(ex, ey, ez, dx / l, dy / l, dz / l, far)); } }); return im;
    }
    static int ray(double ox, double oy, double oz, double dx, double dy, double dz, double far) {
        int x = (int) Math.floor(ox), y = (int) Math.floor(oy), z = (int) Math.floor(oz), sx = dx > 0 ? 1 : -1, sy = dy > 0 ? 1 : -1, sz = dz > 0 ? 1 : -1; double tx = (dx > 0 ? x + 1 - ox : ox - x) / Math.abs(dx), ty = (dy > 0 ? y + 1 - oy : oy - y) / Math.abs(dy), tz = (dz > 0 ? z + 1 - oz : oz - z) / Math.abs(dz), ax = 1 / Math.abs(dx), ay = 1 / Math.abs(dy), az = 1 / Math.abs(dz), t = 0; int face = 1; int sky = 0xcfd8d2;
        while (t < far) { if (y >= Y0 + H && dy >= 0 || y < Y0) break; short b = at(x, y, z); if (b != 0) { double q = face == 1 ? (dy < 0 ? 1.0 : .5) : face == 0 ? .8 : .66; int c = COL[b]; q *= .93 + .14 * Noise.rnd(x * 31 + y, z, 7); if (shadow(x, y, z, face, sx, sy, sz)) q *= .66; return mix(c, q, sky, Math.pow(t / far, 2) * .85); }
            if (tx < ty && tx < tz) { t = tx; tx += ax; x += sx; face = 0; } else if (ty < tz) { t = ty; ty += ay; y += sy; face = 1; } else { t = tz; tz += az; z += sz; face = 2; } }
        return sky;
    }
    static boolean shadow(int x, int y, int z, int f, int sx, int sy, int sz) { double px = x + .5 + (f == 0 ? -sx * .8 : 0), py = y + .5 + (f == 1 ? -sy * .8 : 0), pz = z + .5 + (f == 2 ? -sz * .8 : 0); for (int i = 0; i < 22; i++) { if (at((int) Math.floor(px), (int) Math.floor(py), (int) Math.floor(pz)) != 0) return true; px += .55; py += .75; pz += .36; } return false; }
    static int mix(int c, double q, int f, double w) { int o = 0; for (int s = 16; s >= 0; s -= 8) { double v = Math.min(255, (c >> s & 255) * q); o |= (int) (v + ((f >> s & 255) - v) * w) << s; } return o; }
}
