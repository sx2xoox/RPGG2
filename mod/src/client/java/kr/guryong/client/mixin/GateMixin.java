package kr.guryong.client.mixin;

import kr.guryong.client.Gate;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.*;

@Mixin(Gui.class)
public class GateMixin { @ModifyVariable(method = "setScreen", at = @At("HEAD"), argsOnly = true) Screen guryong$gate(Screen s) { return Gate.instead(s); } }
