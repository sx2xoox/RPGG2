package kr.guryong.client.mixin;

import com.mojang.blaze3d.vertex.SectionBufferBuilder;
import kr.guryong.client.Sway;
import net.fabricmc.fabric.api.client.renderer.v1.mesh.QuadView;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;

/** QuadMixin과 같은 일을 패브릭이 덧붙인 길에도 한다. 블록은 대부분 이 길로 구워진다. */
@Mixin(value = SectionBufferBuilder.class, priority = 1500)
public abstract class MeshMixin {
    @Unique private static final String VIEW = "addQuad(Lnet/fabricmc/fabric/api/client/renderer/v1/mesh/QuadView;FFFIIJ)V";
    @Shadow @Final private ChunkSectionLayer layer;
    @Unique private static boolean guryong$sprout(QuadView q) { return Sway.NOW.get()[0] == 5 && q.y(0) > 1.0005f; }
    @ModifyVariable(method = VIEW, at = @At("HEAD"), argsOnly = true, ordinal = 0, require = 0) long guryong$lightV(long v, QuadView q) { return guryong$sprout(q) ? Sway.light() : v; }
    @ModifyVariable(method = VIEW, at = @At("HEAD"), argsOnly = true, ordinal = 1, require = 0) int guryong$shadeV(int v, QuadView q) { return guryong$sprout(q) ? -1 : v; }
    @ModifyArg(method = VIEW, at = @At(value = "INVOKE", target = "Lorg/lwjgl/system/MemoryUtil;memPutInt(JI)V", ordinal = 0), index = 1, require = 0) int guryong$markV(int v) { return v | (Sway.NOW.get()[0] | (layer == ChunkSectionLayer.TRANSLUCENT ? 8 : 0)) << 24; }
}
