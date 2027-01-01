package kr.guryong.client.mixin;

import kr.guryong.client.*;
import net.minecraft.client.*;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 어깨 너머로 보는 시점과 타격 순간의 흔들림. */
@Mixin(Camera.class)
public abstract class CameraMixin {
    @Shadow private Entity entity; @Shadow private float eyeHeight, eyeHeightOld; @Shadow private float xRot, yRot;
    @Shadow protected abstract void move(float f, float u, float r); @Shadow protected abstract void setPosition(double x, double y, double z); @Shadow protected abstract void setRotation(float y, float x); @Shadow private float getMaxZoom(float d) { return d; }
    @Inject(method = "alignWithEntity", at = @At("TAIL"))
    void guryong$shoulder(float pt, CallbackInfo ci) {
        if (!Keys.active() || entity != Minecraft.getInstance().player) return; float[] c = View.now(pt); if (Minecraft.getInstance().options.getCameraType() == CameraType.THIRD_PERSON_BACK) { setPosition(Mth.lerp(pt, entity.xo, entity.getX()), Mth.lerp(pt, entity.yo, entity.getY()) + Mth.lerp(pt, eyeHeightOld, eyeHeight) + .18, Mth.lerp(pt, entity.zo, entity.getZ())); float z = getMaxZoom(c[0]); move(-z, .12f * z / c[0], c[1] * z / c[0]); }
        Camera me = (Camera) (Object) this; double[] s = Stage.shot(me.position(), yRot, xRot, pt); if (s != null) { setPosition(s[0], s[1], s[2]); setRotation((float) s[3], (float) s[4]); }
        if (c[2] != 0 || c[3] != 0) setRotation(yRot + c[2], xRot + c[3]);
    }
}
