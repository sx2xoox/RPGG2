package kr.guryong.client.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import kr.guryong.client.Sway;
import net.minecraft.client.renderer.chunk.*;
import net.minecraft.core.BlockPos;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.*;

/** 블록을 구울 때 바람에 흔들리는 것인지 적어 둔다. */
@Mixin(SectionCompiler.class)
public abstract class SectionMixin {
    @Inject(method = "compile", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getRenderShape()Lnet/minecraft/world/level/block/RenderShape;"))
    void guryong$kind(CallbackInfoReturnable<?> ci, @Local BlockState s, @Local(argsOnly = true) RenderSectionRegion r, @Local(ordinal = 2) BlockPos p) { int[] n = Sway.NOW.get(); n[0] = Sway.kind(s); if (n[0] == 5) n[1] = LightCoordsUtil.getLightCoords(r, p.above()); }
    @Inject(method = "compile", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;getFluidState()Lnet/minecraft/world/level/material/FluidState;"))
    void guryong$fluid(CallbackInfoReturnable<?> ci) { Sway.NOW.get()[0] = 0; }
}
