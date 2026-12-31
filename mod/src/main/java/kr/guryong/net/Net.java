package kr.guryong.net;

import com.google.gson.*;
import java.util.function.*;
import kr.guryong.Guryong;
import net.fabricmc.fabric.api.networking.v1.*;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.*;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;

/** 주고받는 꾸러미 세 가지: 조작(Act), 화면·자료(Msg), 연출(Fx). */
public final class Net {
    public static final Gson G = new GsonBuilder().disableHtmlEscaping().create();
    public static final int BASIC = 0, SKILL = 1, DASH = 2, JUMP = 3, USE = 4, EAT = 5, REVIVE = 6;
    public record Act(int op, int a, float yaw, float pitch) implements CustomPacketPayload {
        public static final Type<Act> T = new Type<>(Guryong.id("act")); public Type<Act> type() { return T; }
        static final StreamCodec<RegistryFriendlyByteBuf, Act> C = CustomPacketPayload.codec((p, b) -> { b.writeByte(p.op); b.writeVarInt(p.a); b.writeFloat(p.yaw); b.writeFloat(p.pitch); }, b -> new Act(b.readByte(), b.readVarInt(), b.readFloat(), b.readFloat())); }
    public record Msg(String op, String body) implements CustomPacketPayload {
        public static final Type<Msg> T = new Type<>(Guryong.id("msg")); public Type<Msg> type() { return T; } public JsonObject json() { return JsonParser.parseString(body).getAsJsonObject(); }
        static final StreamCodec<RegistryFriendlyByteBuf, Msg> C = CustomPacketPayload.codec((p, b) -> { b.writeUtf(p.op, 32); b.writeUtf(p.body, 400000); }, b -> new Msg(b.readUtf(32), b.readUtf(400000))); }
    public record Fx(String k, int id, float x, float y, float z, float yaw, float a, float b, float c, int t, int color, String s) implements CustomPacketPayload {
        public static final Type<Fx> T = new Type<>(Guryong.id("fx")); public Type<Fx> type() { return T; }
        static final StreamCodec<RegistryFriendlyByteBuf, Fx> C = CustomPacketPayload.codec((p, o) -> { o.writeUtf(p.k, 24); o.writeVarInt(p.id); for (float f : new float[]{p.x, p.y, p.z, p.yaw, p.a, p.b, p.c}) o.writeFloat(f); o.writeVarInt(p.t); o.writeInt(p.color); o.writeUtf(p.s, 256); }, o -> new Fx(o.readUtf(24), o.readVarInt(), o.readFloat(), o.readFloat(), o.readFloat(), o.readFloat(), o.readFloat(), o.readFloat(), o.readFloat(), o.readVarInt(), o.readInt(), o.readUtf(256))); }
    public static void init() {
        PayloadTypeRegistry.serverboundPlay().register(Act.T, Act.C); PayloadTypeRegistry.serverboundPlay().register(Msg.T, Msg.C);
        PayloadTypeRegistry.clientboundPlay().register(Msg.T, Msg.C); PayloadTypeRegistry.clientboundPlay().register(Fx.T, Fx.C);
    }
    static final java.util.regex.Pattern JOSA = java.util.regex.Pattern.compile("(.)(을\\(를\\)|이\\(가\\)|은\\(는\\)|과\\(와\\)|으로\\(로\\))");
    /** "산적을(를)"처럼 적힌 토씨를 앞말 받침에 맞춰 하나로 고른다. */
    public static String josa(String s) { return s.indexOf('(') < 0 ? s : JOSA.matcher(s).replaceAll(m -> { char c = m.group(1).charAt(0); int j = c >= 0xAC00 && c <= 0xD7A3 ? (c - 0xAC00) % 28 : "013678LMNRlmnr".indexOf(c) >= 0 ? 1 : 0; String t = m.group(2); int i = t.indexOf('('); return java.util.regex.Matcher.quoteReplacement(m.group(1) + (j != 0 && !(t.startsWith("으로") && j == 8) ? t.substring(0, i) : t.substring(i + 1, t.length() - 1))); }); }
    public static boolean can(ServerPlayer p) { return p.connection != null && ServerPlayNetworking.canSend(p, Msg.T); }
    public static void msg(ServerPlayer p, String op, Object body) { if (can(p)) ServerPlayNetworking.send(p, new Msg(op, josa(body instanceof String s ? s : G.toJson(body)))); }
    public static void fx(ServerPlayer p, Fx f) { if (can(p)) ServerPlayNetworking.send(p, f); }
    /** 근처 모두에게. */
    public static void near(ServerLevel l, double x, double y, double z, double r, Fx f) { for (ServerPlayer p : l.players()) if (p.distanceToSqr(x, y, z) < r * r) fx(p, f); }
    public static void at(Entity e, String k, float a, float b, float c, int t, int color, String s) { near((ServerLevel) e.level(), e.getX(), e.getY(), e.getZ(), 72, new Fx(k, e.getId(), (float) e.getX(), (float) e.getY(), (float) e.getZ(), e.getYRot(), a, b, c, t, color, s)); }
    public static JsonObject o(Object... kv) { JsonObject o = new JsonObject(); for (int i = 0; i < kv.length; i += 2) o.add((String) kv[i], kv[i + 1] instanceof JsonElement e ? e : G.toJsonTree(kv[i + 1])); return o; }
}
