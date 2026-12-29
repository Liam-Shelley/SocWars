package com.soc.mixin;

import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.soc.entities.util.CanHitInContext;
import com.soc.items.components.FullDeathProtectionComponent;
import com.soc.items.components.ModItemComponents;
import com.soc.items.components.MultiEquippableComponent;
import com.soc.networking.s2c.CustomDeathProtectionPayload;
import com.soc.player.Morph;
import com.soc.player.PlayerData;
import com.soc.player.PlayerDataManager;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import static com.soc.lib.SocWarsLib.ifNotNull;
import static java.lang.Math.floor;

@Mixin(PlayerEntity.class)
abstract class PlayerEntityMixin extends LivingEntityMixin {
	@Shadow
	public abstract boolean isSpectator();

	@Shadow
	@Final
	PlayerInventory inventory;

	@Shadow
	public abstract double getEntityInteractionRange();

	@Override
	protected void socwars$getBoundingBox(CallbackInfoReturnable<Box> cir) {
		final PlayerData playerData = PlayerDataManager.getSideLocalPlayerData((PlayerEntity)(Object)this);
		if (playerData == null) return;

		final Morph morph = playerData.getMorph();
		if (morph == null) return;

		final Vec3d thisPos = this.getPos();
		final Box boundingBox = morph.boundingBox();

		cir.setReturnValue(morph.shouldSnap(this.isInSneakingPose(), this.getWorld(), this.getBlockPos()) ?
				boundingBox.offset(floor(thisPos.x), thisPos.y, floor(thisPos.z)) :
				boundingBox.offset(thisPos.x - 0.5d, thisPos.y, thisPos.z - 0.5d)
		);
	}

	@Unique
	private boolean socwars$isMorphed() {
		final PlayerData playerData = PlayerDataManager.getSideLocalPlayerData((PlayerEntity)(Object)this);
		return playerData != null && playerData.getMorph() != null;
	}

	@Override
	protected void socwars$isCollidable(CallbackInfoReturnable<Boolean> cir) {
		if (this.socwars$isMorphed()) cir.setReturnValue(true);
	}

	@Override
	protected void socwars$isPushable(CallbackInfoReturnable<Boolean> cir) {
		if (this.socwars$isMorphed()) cir.setReturnValue(false);
	}

	@Override
	protected void socwars$pushAwayFrom(Entity entity, CallbackInfo ci) {
		if (this.socwars$isMorphed()) ci.cancel();
	}

	@Override
	protected void socwars$customDeathProtectors(DamageSource source, CallbackInfoReturnable<Boolean> cir) {
		for (ItemStack itemStack : this.inventory) {
			final FullDeathProtectionComponent deathProtection = itemStack.get(ModItemComponents.FULL_DEATH_PROTECTION);
			if (deathProtection != null) {
				this.socwars$savePlayer(deathProtection, itemStack);
				cir.setReturnValue(true);
				break;
			}
		}
	}

	@Unique
	private void socwars$savePlayer(FullDeathProtectionComponent deathProtection, ItemStack stack) {
		this.setHealth(deathProtection.health());
		stack.set(ModItemComponents.FULL_DEATH_PROTECTION, deathProtection.use());
		ifNotNull(stack.get(DataComponentTypes.DEATH_PROTECTION), component -> component.applyDeathEffects(stack, (PlayerEntity)(Object)this));


		if ((Object)this instanceof ServerPlayerEntity serverPlayer) {
			final CustomDeathProtectionPayload payload = new CustomDeathProtectionPayload(serverPlayer.getId(), stack.copy());

			for (ServerPlayerEntity nearbyPlayer : PlayerLookup.around(serverPlayer.getWorld(), serverPlayer.getPos(), 50d)) {
				ServerPlayNetworking.send(nearbyPlayer, payload);
			}
		}

		stack.decrementUnlessCreative(1, (PlayerEntity)(Object)this);
	}

	@Definition(id = "get", method = "Lnet/minecraft/item/ItemStack;get(Lnet/minecraft/component/ComponentType;)Ljava/lang/Object;")
	@Definition(id = "EQUIPPABLE", field = "Lnet/minecraft/component/DataComponentTypes;EQUIPPABLE:Lnet/minecraft/component/ComponentType;")
	@Expression("?.get(EQUIPPABLE)")
	@ModifyExpressionValue(method = "isEquipped", at = @At("MIXINEXTRAS:EXPRESSION"))
	private Object socwars$isEquippedMultiEquippable(Object original, @Local EquipmentSlot slot, @Local ItemStack stack) {
		return MultiEquippableComponent.get(original, slot, stack);
	}

	@SuppressWarnings("ConstantValue")
	@WrapOperation(method = "attack", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;sidedDamage(Lnet/minecraft/entity/damage/DamageSource;F)Z"))
	private boolean socwars$canAttackInContext(Entity instance, DamageSource source, float amount, Operation<Boolean> original) {
		return (!(instance instanceof CanHitInContext canHitInContext) || canHitInContext.canHit((PlayerEntity)(Object)this)) && original.call(instance, source, amount);
	}
}
