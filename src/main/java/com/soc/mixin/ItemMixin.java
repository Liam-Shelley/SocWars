package com.soc.mixin;

import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.soc.items.components.MultiEquippableComponent;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(Item.class)
abstract class ItemMixin {
	@Definition(id = "get", method = "Lnet/minecraft/item/ItemStack;get(Lnet/minecraft/component/ComponentType;)Ljava/lang/Object;")
	@Definition(id = "EQUIPPABLE", field = "Lnet/minecraft/component/DataComponentTypes;EQUIPPABLE:Lnet/minecraft/component/ComponentType;")
	@Expression("?.get(EQUIPPABLE)")
	@ModifyExpressionValue(method = "use", at = @At("MIXINEXTRAS:EXPRESSION"))
	private Object socwars$useMultiEquippable(Object original, @Local ItemStack stack) {
		return MultiEquippableComponent.get(original, stack);
	}
}
