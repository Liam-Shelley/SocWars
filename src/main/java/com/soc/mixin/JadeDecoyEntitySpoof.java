package com.soc.mixin;

import com.soc.entities.DecoyEntity;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import snownee.jade.util.ModIdentification;

import java.util.Optional;

@Mixin(value = ModIdentification.class, remap = false)
abstract class JadeDecoyEntitySpoof {
	@Shadow
	public static Optional<String> getModName(String namespace) {
		throw new UnsupportedOperationException("Implemented via mixin");
	}

	@Inject(method = "getModName(Lnet/minecraft/entity/Entity;)Ljava/lang/String;", at = @At("HEAD"), cancellable = true)
	private static void socwars$jadeDecoyEntitySpoof(Entity entity, CallbackInfoReturnable<String> cir) {
		if (entity instanceof DecoyEntity) cir.setReturnValue(getModName("minecraft").orElse("minecraft"));
	}
}
