package kr.guryong.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import kr.guryong.entity.*;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.phys.AABB;
import org.joml.Matrix4f;

/** 몬스터, 우두머리, 마을 사람을 그리는 단 하나의 렌더러. */
public class RigRenderer<T extends Mob> extends EntityRenderer<T, RigRenderer.S> {
    public static class S extends EntityRenderState { RigModel m; Matrix4f[] mat; float yaw, size = 1; int color = -1, overlay; boolean hidden; }
    final String kind;
    public RigRenderer(EntityRendererProvider.Context c, String kind) { super(c); this.kind = kind; }
    @Override public S createRenderState() { return new S(); }
    @Override protected AABB getBoundingBoxForCulling(T e, float pt) { return e.getBoundingBox().inflate(e instanceof GMob g && g.def.boss ? 7 : 3); } @Override protected boolean shouldShowName(T e, double d) { return false; } @Override protected float getShadowRadius(S s) { return s.hidden ? 0 : s.boundingBoxWidth * .55f; }
    static String rig(Entity e) { return e instanceof Npc n ? RigModel.has("npc_" + n.who()) ? "npc_" + n.who() : n.who().startsWith("town") && RigModel.has(n.who()) ? n.who() : n.who().equals("baekn") ? "baek" : "npc_town0" : ((GMob) e).def.id; }
    @Override public void extractRenderState(T e, S s, float pt) {
        super.extractRenderState(e, s, pt); s.m = RigModel.of(rig(e)); Motion mo = Motion.of(e.getId()); String idle = e instanceof Npc n ? n.pose() : "idle"; if (e instanceof Npc && !s.m.anims.containsKey(idle)) idle = "idle"; float[] p = mo.pose(s.m, e, pt, false, idle); s.yaw = Mth.rotLerp(pt, e.yBodyRotO, e.yBodyRot); float hy = Math.clamp(Mth.wrapDegrees(Mth.rotLerp(pt, e.yHeadRotO, e.yHeadRot) - s.yaw), -55f, 55f); boolean free = !mo.busy() && !(e instanceof Npc n && n.pose().equals("sit"));
        s.mat = s.m.solve(p, free ? hy : 0, free ? e.getXRot(pt) * .7f : 0, e instanceof GMob bm ? bm.look() : 1); boolean fl = Motion.now() - mo.flash < 2.2f; s.overlay = OverlayTexture.pack(OverlayTexture.u(fl ? .55f : 0), OverlayTexture.v(false)); s.size = 1; s.color = -1; s.hidden = e instanceof Npc n && !Client.visible(n.who());
        if (e instanceof GMob g) { if (g.elite()) { s.size = 1.22f; s.color = 0xFFFFD9C4; } if (g.has(GMob.SHADE)) s.color = 0xFF86B4C4; if (g.has(GMob.SLOW)) s.color = 0xFFB9D4E0; if (g.has(GMob.BURN)) s.color = 0xFFFFC09A; }
        s.color = s.color & 0xFFFFFF | (int) (255 * View.veil(e, pt)) << 24;
    }
    @Override public void submit(S s, PoseStack ps, SubmitNodeCollector out, CameraRenderState cam) {
        if (s.hidden || s.mat == null) return; ps.pushPose(); ps.rotateDegrees(Axis.YP, 180 - s.yaw); ps.scale(s.size, s.size, s.size); draw(ps, out, s.m, s.mat, s.color, s.overlay, s.lightCoords); ps.popPose();
    }
    static void draw(PoseStack ps, SubmitNodeCollector out, RigModel m, Matrix4f[] mat, int color, int overlay, int light) {
        out.submitCustomGeometry(ps, (color >>> 24) == 255 ? RenderTypes.entityCutout(m.tex) : RenderTypes.entityTranslucent(m.tex), (p, c) -> m.draw(p, c, mat, color, overlay, light));
        if (m.glow) out.submitCustomGeometry(ps, RenderTypes.eyes(m.glowTex), (p, c) -> m.draw(p, c, mat, color, OverlayTexture.NO_OVERLAY, LightCoordsUtil.FULL_BRIGHT));
    }
}
