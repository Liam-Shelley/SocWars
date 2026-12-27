package com.soc.mixin;

import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.soc.items.components.ModItemComponents;
import com.soc.items.components.MultiEquippableComponent;
import com.soc.items.util.ExtendedRarity;
import net.minecraft.component.ComponentHolder;
import net.minecraft.component.type.TooltipDisplayComponent;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.Rarity;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Consumer;

@Mixin(ItemStack.class)
public abstract class ItemStackMixin {
    @Shadow public abstract Item getItem();

    @Redirect(method = "appendTooltip", at = @At(value = "INVOKE", target = "Lnet/minecraft/item/Item;appendTooltip(Lnet/minecraft/item/ItemStack;Lnet/minecraft/item/Item$TooltipContext;Lnet/minecraft/component/type/TooltipDisplayComponent;Ljava/util/function/Consumer;Lnet/minecraft/item/tooltip/TooltipType;)V"))
    private void socwars$cancelFirstAppendTooltip(Item instance, ItemStack stack, Item.TooltipContext context, TooltipDisplayComponent displayComponent, Consumer<Text> textConsumer, TooltipType type) {}

    @Inject(method = "appendTooltip", at = @At(value = "INVOKE", target = "Lnet/minecraft/item/tooltip/TooltipType;isAdvanced()Z"))
    @SuppressWarnings("deprecation")
    private void socwars$reappendTooltipLast(Item.TooltipContext context, TooltipDisplayComponent displayComponent, @Nullable PlayerEntity player, TooltipType type, Consumer<Text> textConsumer, CallbackInfo ci) {
        this.getItem().appendTooltip((ItemStack)(Object)this, context, displayComponent, textConsumer, type);
    }

    @WrapOperation(method = "getFormattedName", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/Rarity;getFormatting()Lnet/minecraft/util/Formatting;"))
    private Formatting socwars$extendedRarityInFormattedName(Rarity instance, Operation<Formatting> original) {
        return ExtendedRarity.getStackFormattingMixin((ItemStack)(Object)this, instance, original);
    }

    @WrapOperation(method = "toHoverableText", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/Rarity;getFormatting()Lnet/minecraft/util/Formatting;"))
    private Formatting socwars$extendedRarityInHoverableText(Rarity instance, Operation<Formatting> original) {
        return ExtendedRarity.getStackFormattingMixin((ItemStack)(Object)this, instance, original);
    }

    @Definition(id = "get", method = "Lnet/minecraft/item/ItemStack;get(Lnet/minecraft/component/ComponentType;)Ljava/lang/Object;")
    @Definition(id = "EQUIPPABLE", field = "Lnet/minecraft/component/DataComponentTypes;EQUIPPABLE:Lnet/minecraft/component/ComponentType;")
    @Expression("?.get(EQUIPPABLE)")
    @ModifyExpressionValue(method = "useOnEntity", at = @At("MIXINEXTRAS:EXPRESSION"))
    private Object socwars$useOnEntityMultiEquippable(Object original) {
        return MultiEquippableComponent.get(original, (ItemStack)(Object)this);
    }
}
