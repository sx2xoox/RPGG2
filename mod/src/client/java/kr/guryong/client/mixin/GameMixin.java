package kr.guryong.client.mixin;

import kr.guryong.client.Keys;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Minecraft.class)
public class GameMixin { @Inject(method = "handleKeybinds", at = @At("HEAD")) void guryong$keys(CallbackInfo ci) { Keys.swallow(); } }
