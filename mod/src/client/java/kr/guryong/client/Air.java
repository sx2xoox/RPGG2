package kr.guryong.client;

import kr.guryong.world.Region;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** 지역마다 다른 공기. 떠다니는 것 몇십 개와 둘레 소리뿐이고, 엔티티는 쓰지 않는다. */
public final class Air {
    public static Region at = Region.DEULPAN; static boolean dark, open = true; static int live; static final int CAP = 64; static float lull = 1;
    /** 지금 땅에 어울리는 곡. */
    static String song() {
        Level l = Minecraft.getInstance().level; if (l == null) return ""; if (l.dimension() != Level.OVERWORLD) return at == Region.GWIMUN ? "gwihyeol" : "danger"; if (at == Region.CHEONGHA) return dark ? "night" : "town"; if (at == Region.NAKAN) return dark ? "night" : "nakan";
        return dark && (at == Region.DEULPAN || at == Region.JUKRIM || at == Region.TAPGOL) ? "night" : at == Region.DEULPAN ? "field" : at == Region.GWIMUN ? "gwihyeol" : at.name().toLowerCase();
    }
    static String bed() { return switch (at) { case JUKRIM -> dark ? "nightwood" : "bamboo"; case UNMONG -> "swamp"; case BUKSEOL -> "snow"; case HEUKRYONG -> "ember"; case GWIHYEOL, GWIMUN -> "cave"; case MUYEONG -> "temple"; case CHEONGHA, NAKAN -> dark ? "insects" : "market"; case HONGYEOP -> dark ? "nightwood" : "wind"; case TAPGOL -> dark ? "insects" : "birds"; default -> dark ? "insects" : "birds"; }; }
    static void tick(Minecraft m) {
        if (m.player == null || m.level == null || !Client.on) { Sfx.bed("", 0); return; } Vec3 p = m.player.position();
        if (Motion.ticks % 20 == 0) { boolean over = m.level.dimension() == Level.OVERWORLD; at = over ? Region.at(p.x, p.z) : Hud.tower != null || Hud.ra.equals("구룡탑") ? Region.TAPGOL : Region.GWIMUN; dark = over && m.level.isDarkOutside(); open = m.level.canSeeSky(BlockPos.containing(p).above(2)); }
        boolean over = m.level.dimension() == Level.OVERWORLD, fight = Hud.bossId > 0 || Client.i(Client.st, "bt") > 0; lull += ((fight ? .35f : open ? 1 : .5f) - lull) * .04f; Sfx.bed(over ? bed() : "cave", .34f * lull);
        if (Vfx.count() > 420 || live >= CAP || !over && at != Region.GWIMUN) return; Vec3 c = Vfx.cam; float lit = dark ? .38f : 1;
        switch (at) {
            case JUKRIM -> { if (Motion.ticks % 4 == 0) fall(c, "petal", pick(0x8fae5a, 0x6f9448, 0xb9bf6e), .2f, -.045f, .05f, 130, lit); }
            case HONGYEOP -> { if (Motion.ticks % 3 == 0) fall(c, "petal", pick(0xc8502c, 0xd98a34, 0xa83a26), .26f, -.055f, .09f, 120, lit); }
            case CHEONGHA, NAKAN -> { if (Motion.ticks % 9 == 0) fall(c, "petal", pick(0xf0c8cc, 0xe8b0ba, 0xf6e6dc), .17f, -.035f, .05f, 140, lit); }
            case BUKSEOL -> { for (int i = 0; i < 2; i++) fall(c, "disc", 0xeef4f8, Vfx.r(.05f, .1f), -.09f, .13f, 90, Math.max(.6f, lit)); }
            case MUYEONG -> { if (Motion.ticks % 6 == 0) fall(c, "petal", pick(0x8d8678, 0xa49a86, 0x6c6558), .11f, -.02f, .03f, 170, lit); }
            case UNMONG -> { if (Motion.ticks % 16 == 0) mist(c, 0xc9d6d0, .17f * Math.max(.5f, lit)); if (dark && Motion.ticks % 5 == 0) fly(c, 0xb8e070); }
            case HEUKRYONG -> { if (Motion.ticks % 2 == 0) rise(c, Vfx.ri(3) == 0 ? 0x4a4440 : pick(0xf08a3c, 0xe0602c, 0xf6b860)); }
            case GWIHYEOL, GWIMUN -> { if (Motion.ticks % 20 == 0) mist(c, 0x7f9a98, .13f); if (Motion.ticks % 7 == 0) rise(c, 0x8fc8bc); }
            case TAPGOL -> { if (Motion.ticks % 7 == 0) fall(c, "petal", pick(0xd8b04c, 0xc89a3c, 0xe6cc80), .2f, -.04f, .05f, 130, lit); if (dark && Motion.ticks % 9 == 0) fly(c, 0xe8d878); }
            default -> { if (dark) { if (Motion.ticks % 5 == 0) fly(c, 0xe0e070); } else if (Motion.ticks % 8 == 0) fall(c, "glow", 0xfaf4e0, .12f, -.008f, .05f, 170, 1); }
        }
    }
    static int pick(int... c) { return c[Vfx.ri(c.length)]; }
    static Vec3 near(Vec3 c, float r, float lo, float hi) { double a = Vfx.r(0, 6.283f), d = 3 + Math.sqrt(Vfx.r()) * r; return new Vec3(c.x + Math.cos(a) * d, c.y + Vfx.r(lo, hi), c.z + Math.sin(a) * d); }
    static boolean sky(Vec3 p) { var l = Minecraft.getInstance().level; return l != null && l.canSeeSky(BlockPos.containing(p)); }
    static void add(int life, Vfx.Draw d) { live++; boolean[] done = {false}; Vfx.E e = Vfx.add(life, (b, q, t) -> { if (q > .97f && !done[0]) { done[0] = true; live = Math.max(0, live - 1); } d.go(b, q, t); }); e.look = "air"; }
    static void reset() { live = 0; }
    static float in(float q) { return Math.min(1, Math.min(q * 7, (1 - q) * 6)); }
    /** 바람을 타고 내려앉는 것. 바람은 온 땅이 같은 쪽으로 천천히 바뀐다. */
    static void fall(Vec3 c, String tex, int col, float size, float drop, float wind, int life, float lit) {
        Vec3 p = near(c, 15, 1, 7); if (!sky(p)) return; float w = Motion.ticks * .0021f, ph = Vfx.r(0, 6.28f), sp = Vfx.r(.7f, 1.3f); Vec3 v = new Vec3(Math.cos(w) * wind * sp, drop * sp, Math.sin(w) * wind * sp); int k = Vfx.mix(0x0c1018, col, lit); double floor = Vfx.ground(p.x + v.x * life, p.z + v.z * life, c.y) + .04;
        add(life, (b, q, t) -> { double y = p.y + v.y * t; boolean down = y < floor; float s = down ? 0 : 1; Vec3 o = new Vec3(p.x + v.x * t + .35 * s * Math.sin(t * .06 + ph), Math.max(floor, y), p.z + v.z * t + .35 * s * Math.cos(t * .047 + ph)); b.sprite(tex, o, size * (.55f + .45f * Math.abs(Mth.sin(t * .09f * s + ph))), size, ph + t * .05f * s, Vfx.a(k, .9f * in(q))); });
    }
    static void rise(Vec3 c, int col) { Vec3 p = near(c, 13, -2, 2); float ph = Vfx.r(0, 6.28f), u = Vfx.r(.02f, .05f), s = Vfx.r(.05f, .11f); add(Vfx.ri(50) + 60, (b, q, t) -> b.sprite("glow", new Vec3(p.x + .4 * Math.sin(t * .05 + ph), p.y + u * t, p.z + .4 * Math.cos(t * .04 + ph)), s * 2.2f, s * 2.2f, 0, Vfx.a(col, in(q) * (.65f + .35f * Mth.sin(t * .4f + ph))))); }
    static void fly(Vec3 c, int col) { Vec3 p = near(c, 14, -1.5f, 2); float ph = Vfx.r(0, 6.28f); add(150, (b, q, t) -> { float g = Math.max(0, Mth.sin(t * .09f + ph)); b.sprite("glow", p.add(1.1 * Math.sin(t * .021 + ph), .5 * Math.sin(t * .034 + ph * 2), 1.1 * Math.cos(t * .018 + ph)), .26f, .26f, 0, Vfx.a(col, in(q) * g)); }); }
    static void mist(Vec3 c, int col, float al) { Vec3 p0 = near(c, 18, 0, 0); if (p0.distanceTo(c) < 6) return; Vec3 p = new Vec3(p0.x, Vfx.ground(p0.x, p0.z, c.y) + .9, p0.z); int k = Vfx.ri(4); float s = Vfx.r(4, 7), ph = Vfx.r(0, 6.28f); add(200, (b, q, t) -> b.sprite("smoke" + k, p.add(t * .008, 0, t * .005), s, s * .45f, 0, Vfx.a(col, al * in(q)))); }
}
