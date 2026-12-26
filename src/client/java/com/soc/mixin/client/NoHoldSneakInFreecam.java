package com.soc.mixin.client;

import com.soc.player.KeyBindings;
import net.xolt.freecam.Freecam;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = KeyBindings.class, remap = false)
abstract class NoHoldSneakInFreecam {
	@Inject(method = "allowHoldSneak", at = @At("HEAD"), cancellable = true)
	private static void socwars$renderPlayersThroughMorphInFreecam(CallbackInfoReturnable<Boolean> cir) {
		if (Freecam.isEnabled()) cir.setReturnValue(false);
	}
}
