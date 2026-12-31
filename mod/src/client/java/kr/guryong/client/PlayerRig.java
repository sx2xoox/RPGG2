package kr.guryong.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;

public final class PlayerRig {
    static float hidden(Player p) { return p == Minecraft.getInstance().player && Client.i(Client.st, "hide") > 0 ? .35f : 1; }
    public static boolean submit(AvatarRenderState s, PoseStack ps, SubmitNodeCollector out, CameraRenderState cam) {
        Minecraft mc = Minecraft.getInstance(); if (mc.level == null || s.isSpectator || !(mc.level.getEntity(s.id) instanceof Player p) || s.isInvisible) return false;
        float pt = mc.getDeltaTracker().getGameTimeDeltaPartialTick(false); Motion mo = Motion.of(p.getId()); RigModel m = RigModel.of("p_" + (mo.sect.isEmpty() ? "none" : mo.sect.toLowerCase(Locale.ROOT))); float[] pose = mo.pose(m, p, pt, true, "idle");
        float yaw = Mth.rotLerp(pt, p.yBodyRotO, p.yBodyRot); if (mo.busy()) yaw = Mth.rotLerp(pt, p.yRotO, p.getYRot()); float hy = mo.busy() ? 0 : Math.clamp(Mth.wrapDegrees(Mth.rotLerp(pt, p.yHeadRotO, p.yHeadRot) - yaw), -60f, 60f); boolean fl = Motion.now() - mo.flash < 2; int a = Math.round(255 * hidden(p));
        ps.pushPose(); ps.rotateDegrees(Axis.YP, 180 - yaw); org.joml.Matrix4f[] mat = m.solve(pose, hy, mo.busy() ? 0 : p.getXRot(pt) * .6f); if (mo.hold.equals("talk")) for (String w : new String[]{"weapon", "weaponL", "geum"}) { int i = m.bone(w); if (i >= 0) mat[i].scale(0); }   // 말하거나 낚시할 때는 무기를 거둔다
        RigRenderer.draw(ps, out, m, mat, a << 24 | 0xFFFFFF, OverlayTexture.pack(OverlayTexture.u(0), OverlayTexture.v(fl)), s.lightCoords); ps.popPose();
        if (s.nameTag != null && s.nameTagAttachment != null) out.submitNameTag(ps, s.nameTagAttachment, 0, s.nameTag, true, s.lightCoords, cam); return true;
    }
}
