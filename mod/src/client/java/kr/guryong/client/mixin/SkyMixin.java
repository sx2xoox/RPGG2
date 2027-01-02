package kr.guryong.client.mixin;

import com.mojang.renderpearl.api.commands.RenderPass;
import kr.guryong.client.Bit;
import net.minecraft.client.renderer.SkyRenderer;
import net.minecraft.client.renderer.state.level.SkyRenderState;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SkyRenderer.class)
public abstract class SkyMixin { @Inject(method = "render", at = @At("HEAD"), cancellable = true) void guryong$sky(SkyRenderState s, RenderPass r, Vector4f f, CallbackInfo ci) { if (Bit.sky(s, r)) ci.cancel(); } }
