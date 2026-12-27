package com.soc.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.soc.items.util.ExtendedRarity;
import net.minecraft.client.gui.hud.InGameHud;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Formatting;
import net.minecraft.util.Rarity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(InGameHud.class)
abstract class InGameHudMixin {
	@Shadow
	private ItemStack currentStack;

	@WrapOperation(method = "renderHeldItemTooltip", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/Rarity;getFormatting()Lnet/minecraft/util/Formatting;"))
	private Formatting socwars$extendedRarityInFormattedName(Rarity instance, Operation<Formatting> original) {
		return ExtendedRarity.getStackFormattingMixin(this.currentStack, instance, original);
	}
}
