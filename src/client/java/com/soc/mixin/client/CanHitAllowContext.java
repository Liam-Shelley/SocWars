package com.soc.mixin.client;

import com.llamalad7.mixinextras.sugar.Local;
import com.soc.entities.util.CanHitInContext;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

import java.util.function.Predicate;

@Mixin(GameRenderer.class)
abstract class CanHitAllowContext {
	@ModifyArg(method = "findCrosshairTarget", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/projectile/ProjectileUtil;raycast(Lnet/minecraft/entity/Entity;Lnet/minecraft/util/math/Vec3d;Lnet/minecraft/util/math/Vec3d;Lnet/minecraft/util/math/Box;Ljava/util/function/Predicate;D)Lnet/minecraft/util/hit/EntityHitResult;"))
	private Predicate<Entity> socwars$canHitInContext(Predicate<Entity> canHit, @Local(argsOnly = true) Entity camera, @Local(ordinal = 0) Vec3d vec3d, @Local(ordinal = 1) Vec3d vec3d2, @Local(ordinal = 2) Vec3d vec3d3) {
		return canHit.and(entity -> !(entity instanceof CanHitInContext canHitInContext) || canHitInContext.canHit(camera, vec3d, vec3d2, vec3d3));
	}
}
