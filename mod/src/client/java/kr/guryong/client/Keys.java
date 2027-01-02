package kr.guryong.client;

import com.google.gson.*;
import com.mojang.blaze3d.platform.InputConstants;
import java.nio.file.*;
import java.util.*;
import kr.guryong.core.*;
import kr.guryong.net.Net;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.*;
import net.minecraft.world.phys.Vec3;

/** 우리만의 단축키. 바닐라 설정과 따로 저장하고, 어느 키·마우스 단추로든 바꿀 수 있다. */
public final class Keys {
    static final int M = 1000;   // 마우스 단추는 1000을 더해 키와 구분한다
    public enum K { ATTACK("기본 공격", M + 1), DASH("경공", M + 3), S1("무공 하나", 20), S2("무공 둘", 8), S3("무공 셋", 21), S4("무공 넷", 6), ULT("오의", 27), USE("말 걸기·줍기", 9), Q1("약 주머니 하나", 30), Q2("약 주머니 둘", 31), Q3("약 주머니 셋", 32), BAG("행낭", 12), SKILL("무공첩", 14), QUEST("의뢰첩", 13), MAP("지도", 16), LIFE("생업", 15), PARTY("일행", 19), CAM("시점 바꾸기", 25), SIDE("어깨 넘겨 보기", 5); public final String ko; public final int def; public int key; K(String k, int d) { ko = k; def = key = d; } }
    static final Set<Integer> down = new HashSet<>(); public static boolean shake = true, music = true, ambient = true, stage = true, third = true; static int side = 1; static K wait; static int sent; static boolean wasJump; static int air;
    static Path file() { return FabricLoader.getInstance().getConfigDir().resolve("guryong.json"); }
    public static void load() { try { JsonObject o = JsonParser.parseString(Files.readString(file())).getAsJsonObject(); for (K k : K.values()) if (o.has(k.name())) k.key = o.get(k.name()).getAsInt(); if (o.has("shake")) shake = o.get("shake").getAsBoolean(); if (o.has("music")) music = o.get("music").getAsBoolean(); if (o.has("ambient")) ambient = o.get("ambient").getAsBoolean(); if (o.has("stage")) stage = o.get("stage").getAsBoolean(); if (o.has("bit")) Bit.level = Math.clamp(o.get("bit").getAsInt(), 0, 2); if (o.has("bitAuto")) Bit.auto = o.get("bitAuto").getAsBoolean(); if (o.has("side")) side = o.get("side").getAsInt(); } catch (Exception e) { save(); } }
    public static void save() { try { JsonObject o = new JsonObject(); for (K k : K.values()) o.addProperty(k.name(), k.key); o.addProperty("shake", shake); o.addProperty("music", music); o.addProperty("ambient", ambient); o.addProperty("stage", stage); o.addProperty("bit", Bit.level); o.addProperty("bitAuto", Bit.auto); o.addProperty("side", side); Files.createDirectories(file().getParent()); Files.writeString(file(), Net.G.toJson(o)); } catch (Exception e) { kr.guryong.Guryong.LOG.warn("단축키를 저장하지 못했다", e); } }
    public static String label(K k) { return name(k.key); } static String name(int c) { if (c == 0) return "없음"; if (c >= M) return switch (c - M) { case 1 -> "왼쪽 단추"; case 2 -> "휠 단추"; case 3 -> "오른쪽 단추"; default -> "마우스 " + (c - M); }; return switch (c) { case 44 -> "스페이스"; case 43 -> "탭"; case 225 -> "왼 시프트"; case 229 -> "오른 시프트"; case 224 -> "왼 컨트롤"; case 226 -> "왼 알트"; case 40 -> "엔터"; default -> { String s = InputConstants.Type.KEYBOARD.getOrCreate(c).getDisplayName().getString(); yield s.length() > 8 ? s.substring(0, 8) : s; } }; } static String brief(K k) { int c = k.key; return c >= M ? c == M + 1 ? "좌" : c == M + 3 ? "우" : c == M + 2 ? "휠" : "M" + (c - M) : c == 225 ? "Sh" : c == 224 ? "Ct" : c == 44 ? "Sp" : name(c); }
    /** 이미 쓰던 자리와 겹치면 서로 맞바꾼다. */
    static void bind(K k, int code) { for (K o : K.values()) if (o != k && o.key == code) o.key = k.key; k.key = code; save(); }
    public static boolean active() { Minecraft m = Minecraft.getInstance(); return Client.on && m.player != null && !m.player.isSpectator() && !m.player.isCreative(); }
    /** 화면이 열려 있지 않을 때 들어온 입력. 우리가 쓰면 true. */
    public static boolean input(int code, int action) {
        if (action == 0) { down.remove(code); return false; } if (!active() || Minecraft.getInstance().gui.screen() != null) return false; boolean mine = false; for (K k : K.values()) if (k.key == code) { mine = true; if (action == 1 && down.add(code)) press(k); } return mine;
    }
    static boolean held(K k) { return down.contains(k.key); }
    public static void act(int op, int a) { var p = Minecraft.getInstance().player; if (p != null && Client.on) ClientPlayNetworking.send(new Net.Act(op, a, p.getYRot(), p.getXRot())); }
    public static void ask(String op, Object... kv) { if (Client.on || op.equals("ready")) ClientPlayNetworking.send(new Net.Msg(op, Net.o(kv).toString())); }
    static void press(K k) {
        Minecraft m = Minecraft.getInstance(); if (Client.i(Client.st, "down") > 0 && k != K.USE) return;
        switch (k) { case ATTACK -> { act(Net.BASIC, 0); sent = 4; } case S1, S2, S3, S4, ULT -> skill(k.ordinal() - K.S1.ordinal() + 1); case DASH -> act2(m); case USE -> act(Net.USE, 0); case Q1, Q2, Q3 -> act(Net.EAT, k.ordinal() - K.Q1.ordinal()); case BAG -> Book.open(0); case SKILL -> Book.open(1); case QUEST -> Book.open(2); case MAP -> Book.open(3); case LIFE -> Book.open(4); case PARTY -> Book.open(6); case CAM -> { third = !third; camera(); } case SIDE -> { side = -side; save(); } }
    }
    static void skill(int i) { Skill s = Client.skill(i); if (s == null) return; if (i < 5 && Client.cd(i) > 6) { Hud.nope(i); return; } if (i == 5 && Client.i(Client.st, "gi") < 100) { Hud.nope(5); return; } act(Net.SKILL, i); }
    /** 가려는 쪽으로 몸을 날린다. 멈춰 있으면 보는 쪽이다. */
    static void act2(Minecraft m) { var p = m.player; float y = p.getYRot(); var o = m.options; int f = (o.keyUp.isDown() ? 1 : 0) - (o.keyDown.isDown() ? 1 : 0), s = (o.keyLeft.isDown() ? 1 : 0) - (o.keyRight.isDown() ? 1 : 0); if (f != 0 || s != 0) y -= (float) Math.toDegrees(Math.atan2(s, f)); ClientPlayNetworking.send(new Net.Act(Net.DASH, 0, y, 0)); }
    public static void camera() { Minecraft m = Minecraft.getInstance(); if (Client.on) m.options.setCameraType(third ? CameraType.THIRD_PERSON_BACK : CameraType.FIRST_PERSON); }
    static final KeyMapping[] none() { var o = Minecraft.getInstance().options; return new KeyMapping[]{o.keyAttack, o.keyUse, o.keyPickItem, o.keyDrop, o.keySwapOffhand, o.keyInventory, o.keyTogglePerspective, o.keyAdvancements, o.keyQuickActions}; }
    /** 바닐라의 캐기·놓기·소지품 창이 끼어들지 못하게 한다. */
    public static void swallow() { if (!active()) return; for (KeyMapping k : none()) { while (k.consumeClick()) { } if (k.isDown()) k.setDown(false); } for (KeyMapping k : Minecraft.getInstance().options.keyHotbarSlots) while (k.consumeClick()) { } }
    public static void tick(Minecraft m) {
        if (m.player == null) { down.clear(); return; } if (!active()) return; if (m.gui.screen() != null) { down.clear(); return; } if (held(K.ATTACK) && --sent <= 0) { act(Net.BASIC, 0); sent = 3; }
        boolean j = m.options.keyJump.isDown(); if (m.player.onGround() || m.player.isInWater()) air = 0; else if (j && !wasJump && air < (Client.me != null && Client.me.sect == Sect.BIYEON ? 2 : 1) && Client.i(Client.st, "qi") >= 6 && Client.i(Client.st, "down") == 0) { air++; Vec3 v = m.player.getDeltaMovement(); double f = Math.toRadians(m.player.getYRot()); m.player.setDeltaMovement(v.x * 1.15 - Math.sin(f) * .12, .52, v.z * 1.15 + Math.cos(f) * .12); m.player.fallDistance = 0; act(Net.JUMP, 0); } wasJump = j;
        if (m.options.keyUp.isDown() && Client.i(Client.st, "bt") == 0 && !Motion.of(m.player.getId()).busy()) m.player.setSprinting(true);
    }
}
