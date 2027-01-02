package com.soc.mixin;

import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.soc.util.ModDamageTypeTags;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageType;
import net.minecraft.registry.entry.RegistryEntry;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(DamageSource.class)
public class DeathShowPlayerAttacker {
	@Shadow
	@Final
	private RegistryEntry<DamageType> type;
	@Shadow
	@Final
	private @Nullable Entity attacker;
	@Unique
	private boolean socwars$shouldShowAttacker = false;

	@Definition(id = "attacker", field = "Lnet/minecraft/entity/damage/DamageSource;attacker:Lnet/minecraft/entity/Entity;")
	@Expression("this.attacker == null")
	@ModifyExpressionValue(method = "getDeathMessage", at = @At(value = "MIXINEXTRAS:EXPRESSION", ordinal = 0))
	private boolean socwars$allowAttackerNonNullAttacker(boolean original) {
		return original | (this.socwars$shouldShowAttacker = !original && this.type.isIn(ModDamageTypeTags.SHOW_PLAYER_ATTACKER));
	}

	@Definition(id = "source", field = "Lnet/minecraft/entity/damage/DamageSource;source:Lnet/minecraft/entity/Entity;")
	@Expression("this.source == null")
	@ModifyExpressionValue(method = "getDeathMessage", at = @At("MIXINEXTRAS:EXPRESSION"))
	private boolean socwars$allowAttackerNonNullSource(boolean original) {
		return original | this.socwars$shouldShowAttacker;
	}

	@WrapOperation(method = "getDeathMessage", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/LivingEntity;getPrimeAdversary()Lnet/minecraft/entity/LivingEntity;"))
	private LivingEntity socwars$getAttacker(LivingEntity instance, Operation<LivingEntity> original) {
		return this.socwars$shouldShowAttacker && this.attacker instanceof LivingEntity livingAttacker ? livingAttacker : instance;
	}
}
