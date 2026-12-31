package kr.guryong.client;

import com.google.gson.*;
import kr.guryong.core.*;
import kr.guryong.entity.GMob;
import kr.guryong.net.Net;
import net.fabricmc.fabric.api.client.networking.v1.*;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/** 서버에서 온 신호를 화면과 연출로 옮긴다. */
public final class Wire {
    /** 검사용: 서버 없이 화면만 열어 본다. */
    public static void debug(String op, String json) { switch (op) { case "book" -> Book.show(Integer.parseInt(json)); case "forge" -> Minecraft.getInstance().gui.setScreen(new Trade.Forge()); default -> msg(op, JsonParser.parseString(json).getAsJsonObject()); } }
    static final int PAPER = 0xf4ecd8;
    static void init() {
        ClientPlayNetworking.registerGlobalReceiver(Net.Msg.T, (m, c) -> msg(m.op(), m.json())); ClientPlayNetworking.registerGlobalReceiver(Net.Fx.T, (f, c) -> fx(f));
        ClientPlayConnectionEvents.JOIN.register((h, s, m) -> { Client.reset(); Hud.reset(); Vfx.clear(); if (ClientPlayNetworking.canSend(Net.Msg.T)) Keys.ask("ready"); }); ClientPlayConnectionEvents.DISCONNECT.register((h, m) -> { Client.reset(); Hud.reset(); Vfx.clear(); Sfx.stopAll(); });
    }
    static void msg(String op, JsonObject o) {
        Minecraft m = Minecraft.getInstance();
        switch (op) {
            case "pd" -> { boolean first = !Client.on; Client.data(o); Client.townStage = Client.i(o, "stage"); if (first) Keys.camera(); } case "st" -> Client.state(o); case "hint" -> Hud.hint = Client.s(o, "t"); case "toast" -> Hud.toast(Client.s(o, "t")); case "chan" -> Hud.chan(o); case "blind" -> Hud.blind(Client.i(o, "t")); case "loot" -> Hud.loot(o); case "title" -> Hud.title(o); case "region" -> Hud.region(o); case "boss" -> Hud.boss(o); case "tower" -> Hud.tower = o; case "down" -> { Hud.downAt = Client.i(o, "t") > 0 ? Motion.ticks + Client.i(o, "t") : 0; if (Hud.downAt > 0) { Sfx.ui("down", .8f); if (m.gui.screen() instanceof Sheet) m.gui.setScreen(null); } }
            case "dlg" -> m.gui.setScreen(new Talk(o)); case "intro" -> m.gui.setScreen(new Intro()); case "shop" -> m.gui.setScreen(new Trade.Shop(o)); case "market" -> { if (m.gui.screen() instanceof Trade.Market k) k.put(o); else m.gui.setScreen(new Trade.Market(o)); } case "town" -> { if (m.gui.screen() instanceof Trade.Town t) t.o = o; else m.gui.setScreen(new Trade.Town(o)); } case "people" -> Book.people = o.getAsJsonArray("l"); case "ask" -> m.gui.setScreen(new Talk.Ask(o));
            case "open" -> { switch (Client.s(o, "s")) { case "map" -> { Book.travel = o.has("travel"); Book.show(3); } case "sect" -> m.gui.setScreen(new Trade.Join(Client.s(o, "id"))); default -> {} } } default -> {}
        }
    }
    static Entity e(int id) { var l = Minecraft.getInstance().level; return l == null ? null : l.getEntity(id); }
    static void fx(Net.Fx f) {
        Minecraft mc = Minecraft.getInstance(); if (mc.level == null || mc.player == null) return; Vec3 p = new Vec3(f.x(), f.y(), f.z()); Motion mo = Motion.of(f.id()); boolean me = f.id() == mc.player.getId(); Entity e = e(f.id()); float h = e == null ? 2 : e.getBbHeight();
        switch (f.k()) {
            case "sect" -> { mo.sect = f.s(); mo.lv = f.t(); }
            case "cast" -> { Skill k = Skills.of(f.s()); if (k == null) return; float rate = Math.max(.2f, f.a()); mo.play(k.pose, k.hits.isEmpty() ? 3 : k.hits.getFirst().at() / rate, f.t()); Vfx.cast(f.id(), k, p, f.yaw(), rate, f.t(), f.color()); if (me) { double t = Math.toRadians(f.yaw()); if (k.push != 0 || k.up != 0) { Vec3 v = mc.player.getDeltaMovement(); double g = k.slot == 0 && !mc.options.keyUp.isDown() ? .35 : 1; mc.player.setDeltaMovement(-Math.sin(t) * k.push * g + (k.slot == 6 ? 0 : v.x * .2), k.up > 0 ? k.up : v.y, Math.cos(t) * k.push * g + (k.slot == 6 ? 0 : v.z * .2)); } if (k.slot == 5) { Hud.ultAt = Motion.ticks; Hud.ult = k.ko; } } }
            case "atk" -> { mo.play(f.s(), f.a(), f.b()); if (f.c() == 0 && f.t() == 0 && e instanceof GMob g) voice(g, p, .8f); else if (f.a() >= 10) Sfx.at("warn", p, .45f); } case "anim" -> { if (f.s().equals("idle")) mo.stop(); else mo.play(f.s(), 1, Math.max(4, f.b())); }
            case "pose" -> { if (f.s().isEmpty()) mo.hold("", 0); else if (f.s().equals("heavy2") || f.s().equals("stagger")) mo.play(f.s(), 3, Math.max(6, f.a())); else mo.hold(f.s(), Motion.now() + f.a()); }
            case "tele" -> Vfx.tele(f.id(), p, f.yaw(), f.a(), f.b(), f.c() > 0, f.t(), f.s()); case "boom" -> { Vfx.boom(p, f.yaw(), f.a(), f.b(), f.c() > 0, f.s(), f.color() == 0x6a2a20); Sfx.at(f.s().equals("ARC") ? "swing_heavy" : "boom", p, f.color() == 0x6a2a20 ? 1 : .55f); } case "bolt" -> Vfx.shot(f.id(), p, f.yaw(), f.a(), f.b(), f.c(), f.t(), f.color(), f.s()); case "bend" -> { Vfx.end(f.id(), f.s(), p); Sfx.at("hit", p, .4f); } case "pool" -> { Vfx.pool(p, f.a(), f.t(), f.color()); Sfx.at("wet", p, .5f); }
            case "hit" -> { boolean mine = f.t() == mc.player.getId(), crit = f.c() > 0, ult = f.s().equals("ult"), sk = f.s().equals("skill"); float k = (ult ? 3 : sk ? 2 : 1.2f) + (crit ? 1 : 0); mo.flash(); mo.flinch(); mo.freeze(k); Vfx.hit(p, f.yaw(), f.color(), crit, f.s(), mine); Sect s = mine && Client.me != null ? Client.me.sect : null; Sfx.at(crit ? "hit_crit" : ult || s == Sect.HEUKCHEOL ? "hit_heavy" : s == Sect.BAEKRYEON || s == Sect.HYEONEUM ? "hit" : "hit_blade", p, mine ? .85f : .4f); if (mine) { Motion.of(mc.player.getId()).freeze(k); Vfx.kick((ult ? .5f : sk ? .28f : s == Sect.HEUKCHEOL ? .24f : .12f) * (crit ? 1.5f : 1)); Hud.combo(); } Hud.number(p, num(f.a()), crit ? 0xf2c65c : mine ? PAPER : 0xb9b2a2, crit ? 1.45f : ult ? 1.25f : sk ? 1.1f : .95f, mine); }
            case "dot" -> Hud.number(p, num(f.a()), 0xe0904a, .75f, true); case "heal" -> { if (f.a() > 0) Hud.number(p.add(0, h, 0), "+" + num(f.a()), 0x9cc47c, .95f, true); Vfx.petals(p.add(0, 1, 0), 5, "petal", .1f, .2f, 0x9cc47c); }
            case "smoke" -> { Vfx.puffs(p, 12); Sfx.at("smoke", p, .7f); } case "bind" -> { Hud.number(p.add(0, h, 0), f.s(), f.color(), 1, true); int id = f.id(); Vfx.add(f.t(), (b, q, t) -> { Vec3 o = Vfx.at(id, p); for (int i = 0; i < 3; i++) b.plane("ring", o.add(0, .35 + i * .35, 0), new Vec3(.55, 0, 0), new Vec3(0, 0, .55), Vfx.a(f.color(), .9f * Math.min(1, (1 - q) * 6))); }); }
            case "evade" -> { Hud.number(p.add(0, h, 0), f.s(), 0xa8d4c8, 1, true); Sfx.at("evade", p, .7f); Vfx.wave(p, 2, 8, 0x9fc8bc, .2f); if (me) Hud.flashAt = Motion.ticks; } case "parry" -> { Hud.number(p.add(0, h, 0), f.s().isEmpty() ? "되받아쳤다" : f.s(), 0xf2b070, 1.2f, true); Vfx.hit(p.add(0, 1.2, 0), f.yaw(), f.color(), true, "ult", true); Sfx.at("parry", p, 1); Vfx.kick(.5f); } case "block" -> { Hud.number(p.add(0, h, 0), f.s(), 0xc8b490, .95f, true); Sfx.at("block", p, .8f); }
            case "hurt", "burn" -> { if (me) { Hud.hurt(f.b()); if (f.k().equals("hurt")) { Vfx.kick(Math.min(.9f, .25f + f.b() * 3)); Sfx.ui("hurt", .7f); } } if (f.a() >= 1) Hud.number(p.add(0, h * .8, 0), num(f.a()), 0xd8503e, me ? 1.05f : .8f, true); if (f.k().equals("hurt")) { mo.flash(); mo.flinch(); } else Vfx.flames(p, 3, .3f, .7f, 14); }
            case "shield" -> { int c = f.color(), id = f.id(); Vfx.add(f.t(), (b, q, t) -> { Vec3 o = Vfx.at(id, p).add(0, 1.05, 0); float a = .32f * Math.min(1, t / 4) * Math.min(1, (1 - q) * 8); b.sprite("ring", o, 2.3f, 2.5f, t * .02f, Vfx.a(c, a * 1.4f)); }); } case "buff" -> { Vfx.wave(p, 2.2f, 12, f.color(), .3f); Hud.number(p.add(0, h, 0), f.s(), 0xc8a4d8, 1, true); }
            case "float" -> { int id = f.id(); Vfx.E x = Vfx.add(9999, (b, q, t) -> { Entity w = e(id); if (w == null || !Motion.of(id).hold.equals("talk")) return; Vec3 r = Vfx.at(id, p).add(0, 1.5, 0).add(Vfx.f(w.getYRot()).scale(.9)), z = p.add(0, .06 * Math.sin(t * .15) - (Hud.biteAt > Motion.ticks && me ? .25 : 0), 0); b.streak("white", r, z, .025f, Vfx.a(0xe8e0cc, .8f)); b.sprite("disc", z, .22f, .22f, 0, Vfx.a(0xc8402e, 1)); b.sprite("disc", z.add(0, .1, 0), .14f, .14f, 0, Vfx.a(0xf0e6cc, 1)); }); x.tag = id; x.look = "float"; Vfx.L.removeIf(y -> y != x && y.tag == id && y.look.equals("float")); Sfx.at("cast_line", p, .7f); } case "bite" -> { Hud.biteAt = Motion.ticks + f.t(); Sfx.ui("bite", .9f); }
            case "airjump" -> { Vfx.wave(p, 1.6f, 8, f.color(), .25f); Vfx.dust(p, 5, .12f, .8f); Sfx.at("airjump", p, .7f); } case "alert" -> { Hud.say(f.id(), "!", 24); if (e instanceof GMob g) voice(g, p, .6f); } case "flinch" -> mo.flinch(); case "break" -> { if (e instanceof GMob bg && (bg.def.boss || bg.elite())) Hud.number(p.add(0, h, 0), f.s().isEmpty() ? "자세가 무너졌다" : f.s(), 0xf2c65c, 1.4f, true); Vfx.dropTele(f.id()); Vfx.wave(p, 4, 12, 0xf0c878, .5f); Vfx.shards(p.add(0, h * .6, 0), 12, .32f, .3f, 0xc8963a); Sfx.at("break", p, 1); Vfx.kick(.5f); } case "phase" -> { Vfx.wave(p, 9, 18, 0xb8322a, .9f); Vfx.dust(p, 14, .4f, 2.2f); Sfx.at("roar", p, 1.2f); Vfx.kick(.8f); if (!f.s().isEmpty()) Hud.warn(f.s()); }
            case "say" -> Hud.say(f.id(), f.s(), f.t()); case "levelup" -> { Vfx.wave(p, 4, 18, f.color(), .4f); Vfx.decal("lotus", p, 0, 2.6f, 26, f.color(), .8f); Vfx.petals(p.add(0, .6, 0), 18, "petal", .22f, .26f, f.color()); Sfx.at("levelup", p, .9f); } case "cache" -> { Vfx.petals(p.add(0, .6, 0), 12, "spark", .18f, .4f, 0xe8c878); Sfx.at("loot_rare", p, .8f); } case "gather" -> { Vec3 g = new Vec3(f.a(), f.b(), f.c()); Vfx.shards(g, 8, .16f, .2f, f.color()); Sfx.at("gather", g, .8f); } case "eat" -> { Sfx.at("eat", p, .7f); Vfx.petals(p.add(0, 1.4, 0), 4, "petal", .08f, .16f, f.color()); } case "forge" -> { Vfx.petals(p.add(0, 1.2, 0), 10, "spark", .2f, .35f, f.color()); Sfx.at("forge", p, .8f); } default -> {}
        }
    }
    static String num(float v) { return v >= 10000 ? String.format("%.1f만", v / 10000) : Integer.toString(Math.max(1, Math.round(v))); }
    static void voice(GMob g, Vec3 p, float v) { Sfx.at(g.def.voice, p, v * (g.def.boss ? 1.2f : .7f)); }
}
