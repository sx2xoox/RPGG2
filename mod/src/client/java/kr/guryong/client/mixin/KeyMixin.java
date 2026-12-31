package kr.guryong.client.mixin;

import kr.guryong.client.Keys;
import net.minecraft.client.KeyboardHandler;
import net.minecraft.client.input.KeyEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(KeyboardHandler.class)
public class KeyMixin {
    @Inject(method = "keyPress", at = @At("HEAD"), cancellable = true)
    void guryong$key(long w, int action, KeyEvent e, CallbackInfo ci) { if (Keys.input(e.key(), action)) ci.cancel(); }
}
