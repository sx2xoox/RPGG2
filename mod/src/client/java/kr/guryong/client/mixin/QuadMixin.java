package kr.guryong.client.mixin;

import com.mojang.blaze3d.vertex.SectionBufferBuilder;
import kr.guryong.client.Sway;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;

/** 꼭짓점 자리 값에서 비어 있는 맨 위 바이트에 표시를 싣는다. */
@Mixin(SectionBufferBuilder.class)
public abstract class QuadMixin {
    @Shadow @Final private ChunkSectionLayer layer;
    @Unique private static final String ADD = "addQuad(Lnet/minecraft/client/resources/model/geometry/BakedQuad;FFFIIJ)V";
    @Unique private static boolean guryong$blade(BakedQuad q) { return Sway.NOW.get()[0] == 5 && q.position(0).y() > 1.0005f; }
    /** 풀 블록 위로 돋은 풀잎은 블록 속이 아니라 바로 위 칸의 밝기를 받는다. */
    @ModifyVariable(method = ADD, at = @At("HEAD"), argsOnly = true, ordinal = 0) long guryong$light(long v, BakedQuad q) { return guryong$blade(q) ? Sway.light() : v; }
    @ModifyVariable(method = ADD, at = @At("HEAD"), argsOnly = true, ordinal = 1) int guryong$shade(int v, BakedQuad q) { return guryong$blade(q) ? -1 : v; }
    @ModifyArg(method = ADD, at = @At(value = "INVOKE", target = "Lorg/lwjgl/system/MemoryUtil;memPutInt(JI)V", ordinal = 0), index = 1)
    int guryong$mark(int v) { return v | (Sway.NOW.get()[0] | (layer == ChunkSectionLayer.TRANSLUCENT ? 8 : 0)) << 24; }
}
