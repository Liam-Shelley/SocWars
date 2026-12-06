package com.soc.mixin;

import com.soc.items.components.ModItemComponents;
import com.soc.items.components.MultiEquippableComponent;
import net.minecraft.component.type.EquippableComponent;
import net.minecraft.entity.EquipmentHolder;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.List;

@Mixin(EquipmentHolder.class)
interface EquipmentHolderMixin {
	@Inject(method = "getSlotForStack", at = @At(value = "INVOKE", target = "Lnet/minecraft/item/ItemStack;get(Lnet/minecraft/component/ComponentType;)Ljava/lang/Object;"), cancellable = true)
	private void socwars$getSlotForMultiEquippable(ItemStack stack, List<EquipmentSlot> slotBlacklist, CallbackInfoReturnable<EquipmentSlot> cir) {
		final MultiEquippableComponent multiEquippable = stack.get(ModItemComponents.MULTI_EQUIPPABLE);
		if (multiEquippable == null) return;

		for (EquippableComponent component : multiEquippable.components()) {
			if (!slotBlacklist.contains(component.slot())) cir.setReturnValue(component.slot());
		}
	}
}
