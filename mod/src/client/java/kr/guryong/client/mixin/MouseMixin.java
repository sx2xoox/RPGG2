package kr.guryong.client.mixin;

import kr.guryong.client.Keys;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.input.MouseButtonInfo;
import org.spongepowered.asm.mixin.*;
import org.spongepowered.asm.mixin.injection.*;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MouseHandler.class)
public class MouseMixin {
    @Shadow private boolean mouseGrabbed;
    @Inject(method = "onButton", at = @At("HEAD"), cancellable = true)
    void guryong$button(long w, MouseButtonInfo b, int action, CallbackInfo ci) { if (action == 0 || mouseGrabbed) if (Keys.input(1000 + b.button(), action)) ci.cancel(); }
}
