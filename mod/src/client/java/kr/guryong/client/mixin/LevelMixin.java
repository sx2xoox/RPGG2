package kr.guryong.client.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.*;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.commands.RenderPass;
import com.mojang.renderpearl.api.textures.FilterMode;
import kr.guryong.client.Bit;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.chunk.ChunkSectionsToRender;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

/** 불투명한 것을 다 그린 뒤 빛을 입히고, 투명한 것은 그 위에 그리도록 순서를 나눈다. */
@Mixin(LevelRenderer.class)
public abstract class LevelMixin {
    @Shadow @Final private LevelTargetBundle targets; @Unique private Runnable guryong$rest;
    @WrapOperation(method = "lambda$addMainPass$0", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/LevelRenderer;executeClassicTransparency(Lnet/minecraft/client/renderer/chunk/ChunkSectionsToRender;Lnet/minecraft/client/renderer/chunk/ChunkSectionsToRender$ImprovedFogTextures;Lnet/minecraft/client/renderer/feature/FeatureRenderDispatcher$PreparedFrame;Lcom/mojang/renderpearl/api/commands/RenderPass;Z)V"))
    void guryong$hold(LevelRenderer me, ChunkSectionsToRender c, ChunkSectionsToRender.ImprovedFogTextures f, FeatureRenderDispatcher.PreparedFrame p, RenderPass r, boolean w, Operation<Void> go) {
        if (!Bit.ready()) { go.call(me, c, f, p, r, w); return; }
        guryong$rest = () -> { var m = Minecraft.getInstance().gameRenderer.mainRenderTarget(); try (RenderPass n = RenderSystem.getDevice().createCommandEncoder().createRenderPass(() -> "Translucent", RenderPassLayouts.COLOR_DEPTH, m.getColorTextureView(), m.getDepthTextureView())) { RenderSystem.bindDefaultUniforms(n); n.setUniform("WaterMaskSampler", targets.waterMask.get().getColorTextureView(), RenderSystem.getSamplerCache().getClampToEdge(FilterMode.NEAREST)); go.call(me, c, f, p, n, w); } };
    }
    @Inject(method = "lambda$addMainPass$0", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/LevelRenderer;executeOutline(Lnet/minecraft/client/renderer/feature/FeatureRenderDispatcher$PreparedFrame;)V"))
    void guryong$light(CallbackInfo ci) { Runnable r = guryong$rest; guryong$rest = null; if (r != null) { Bit.light(); r.run(); } }
    @Inject(method = "lambda$addMainPass$0", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/LevelRenderer;executeOit(Lnet/minecraft/client/renderer/chunk/ChunkSectionsToRender;Lnet/minecraft/client/renderer/feature/FeatureRenderDispatcher$PreparedFrame;Z)V"))
    void guryong$oit(CallbackInfo ci) { Bit.light(); }
    @Inject(method = "shouldRenderClouds", at = @At("HEAD"), cancellable = true)
    void guryong$clouds(CallbackInfoReturnable<Boolean> ci) { if (Bit.on()) ci.setReturnValue(false); }
}
