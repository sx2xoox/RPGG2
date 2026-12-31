package kr.guryong.client.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import kr.guryong.client.PlayerRig;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.*;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 플레이어를 문파 복색의 우리 모형으로 바꿔 그린다. */
@Mixin(LivingEntityRenderer.class)
public class AvatarMixin {
    @Inject(method = "submit(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V", at = @At("HEAD"), cancellable = true)
    void guryong$rig(LivingEntityRenderState s, PoseStack ps, SubmitNodeCollector out, CameraRenderState cam, CallbackInfo ci) { if (s instanceof AvatarRenderState a && (a.isSpectator || PlayerRig.submit(a, ps, out, cam))) ci.cancel(); }
}
