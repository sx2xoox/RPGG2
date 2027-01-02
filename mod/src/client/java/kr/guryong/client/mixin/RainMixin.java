package kr.guryong.client.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.*;
import kr.guryong.client.Bit;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.WeatherEffectRenderer;

import net.minecraft.world.level.levelgen.Heightmap;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** 기와지붕 아래로는 비가 들이치지 않는다. */
@Mixin(WeatherEffectRenderer.class)
public abstract class RainMixin { @WrapOperation(method = "extractRenderState", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/multiplayer/ClientLevel;getHeight(Lnet/minecraft/world/level/levelgen/Heightmap$Types;II)I")) int guryong$roof(ClientLevel l, Heightmap.Types t, int x, int z, Operation<Integer> o) { return Bit.roof(x, z, o.call(l, t, x, z)); } }
