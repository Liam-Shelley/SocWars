package com.soc.mixin;

import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.enchantment.Enchantment;
import net.minecraft.server.command.EnchantCommand;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(EnchantCommand.class)
abstract class UncapEnchantCommand {
	@Definition(id = "getMaxLevel", method = "Lnet/minecraft/enchantment/Enchantment;getMaxLevel()I")
	@Expression("? > ?.getMaxLevel()")
	@ModifyExpressionValue(method = "execute", at = @At("MIXINEXTRAS:EXPRESSION"))
	private static boolean socwars$uncapEnchantCommand(boolean original, @Local(argsOnly = true) ServerCommandSource source, @Local(argsOnly = true) int level, @Local Enchantment enchantment) {
		if (original) {
			source.sendMessage(Text.translatable("commands.enchant.over_level", enchantment.getMaxLevel(), level));
		}

		return false;
	}
}
