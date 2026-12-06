package com.soc.mixin;

import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.registry.entry.RegistryEntry;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EnchantmentHelper.class)
public class AllowAddingSameEnchantmentInCommand {
	@Definition(id = "canBeCombined", method = "Lnet/minecraft/enchantment/Enchantment;canBeCombined(Lnet/minecraft/registry/entry/RegistryEntry;Lnet/minecraft/registry/entry/RegistryEntry;)Z")
	@Expression("canBeCombined(?, ?)")
	@ModifyExpressionValue(method = "isCompatible", at = @At("MIXINEXTRAS:EXPRESSION"))
	private static boolean socwars$allowAddingSameEnchantmentInCommand(boolean original, @Local(ordinal = 1) RegistryEntry<Enchantment> registryEntry, @Local(argsOnly = true) RegistryEntry<Enchantment> candidate) {
		return original || registryEntry.equals(candidate);
	}
}
