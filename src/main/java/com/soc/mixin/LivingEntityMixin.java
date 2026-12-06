package com.soc.mixin;

import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.soc.effects.util.OnEffectRemoved;
import com.soc.items.components.ArmourSetBonus;
import com.soc.items.components.ModItemComponents;
import com.soc.items.components.MultiEquippableComponent;
import com.soc.lib.ModEntityAttributes;
import com.soc.util.MutableBoolean;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.EquippableComponent;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.attribute.AttributeContainer;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttribute;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.entry.RegistryEntry;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Collection;
import java.util.Map;
import java.util.Objects;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.soc.lib.SocWarsLib.ifNotNull;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin extends EntityMixin {
    @Shadow
    public abstract ItemStack getEquippedStack(EquipmentSlot slot);

    @Shadow
    @Final
    private AttributeContainer attributes;

    @Shadow
    public abstract void setHealth(float health);

    @Shadow
    public abstract boolean canUseSlot(EquipmentSlot slot);

    @Shadow
    protected abstract boolean canDispenserEquipSlot(EquipmentSlot slot);

    @Redirect(method = "createLivingAttributes", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/attribute/DefaultAttributeContainer$Builder;add(Lnet/minecraft/registry/entry/RegistryEntry;)Lnet/minecraft/entity/attribute/DefaultAttributeContainer$Builder;", ordinal = 0))
    private static DefaultAttributeContainer.Builder socwars$livingEntityExplosionResistance(DefaultAttributeContainer.Builder instance, RegistryEntry<EntityAttribute> attribute) {
        instance.add(attribute);
        instance.add(ModEntityAttributes.EXPLOSION_RESISTANCE);
        return instance;
    }

    @Inject(method = "onStatusEffectsRemoved", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/effect/StatusEffectInstance;getEffectType()Lnet/minecraft/registry/entry/RegistryEntry;"))
    private void socwars$onRemoveEffect(Collection<StatusEffectInstance> effects, CallbackInfo ci, @Local StatusEffectInstance statusEffectInstance) {
        if (statusEffectInstance.getEffectType().value() instanceof OnEffectRemoved onEffectRemoved) {
            onEffectRemoved.onRemoved((LivingEntity)(Object)this, statusEffectInstance.getAmplifier());
        }
    }

    @Inject(method = "getEquipmentChanges", at = @At(value = "JUMP", opcode = Opcodes.IFNULL, shift = At.Shift.AFTER))
    private void socwars$checkEquipmentChangesSetBonus(CallbackInfoReturnable<Map<EquipmentSlot, ItemStack>> cir, @Local Map<EquipmentSlot, ItemStack> map) {
        final MutableBoolean hasSetBonus = new MutableBoolean(false);

        map.forEach((slot, stack) -> { //Kinda gross multi purpous loop to avoid iterating twice

            hasSetBonus.orEquals(stack.get(ModItemComponents.ARMOUR_SET_BONUS) != null);
        });

        if (hasSetBonus.getValue()) {
            this.socwars$applyArmourSetBonuses();
        } //Probably make this more robust; maybe another layer of abstraction over the appliesattributemodifiers thing
    }

    @Inject(method = "onEquipmentRemoved", at = @At("HEAD"))
    private void socwars$checkEquipmentRemovedSetBonus(ItemStack removedEquipment, EquipmentSlot slot, AttributeContainer container, CallbackInfo ci) {
        final EquippableComponent equippableComponent = removedEquipment.get(DataComponentTypes.EQUIPPABLE);
        if (equippableComponent == null || equippableComponent.slot() != slot) return;

        final ArmourSetBonus setBonus = removedEquipment.get(ModItemComponents.ARMOUR_SET_BONUS);
        if (setBonus == null) return; //Same thing here

        this.socwars$removeSetBonus(setBonus);
        this.socwars$applyArmourSetBonuses();
    }

    @Unique
    private void socwars$removeSetBonus(ArmourSetBonus setBonus) {
        setBonus.applyAttributeModifiers((attribute, modifier) -> ifNotNull(this.attributes.getCustomInstance(attribute), instance -> instance.removeModifier(modifier)), 0);
    }

    @Unique
    private void socwars$applyArmourSetBonuses() {
        final Map<ArmourSetBonus, Integer> setBonusMap = EquipmentSlot.VALUES.stream().map(slot -> {
            final ItemStack equippedStack = this.getEquippedStack(slot);
            final EquippableComponent equippableComponent = equippedStack.get(DataComponentTypes.EQUIPPABLE);

            return equippableComponent != null && equippableComponent.slot() == slot ? equippedStack.get(ModItemComponents.ARMOUR_SET_BONUS) : null;
        }).filter(Objects::nonNull).collect(Collectors.toMap(Function.identity(), a -> 1, Integer::sum));

        setBonusMap.forEach((setBonus, pieces) -> setBonus.applyAttributeModifiers((attribute, modifier) -> {
            ifNotNull(this.attributes.getCustomInstance(attribute), instance -> {
                instance.removeModifier(modifier.id());
                instance.addTemporaryModifier(modifier);
            });
        }, pieces));
    }

    @SuppressWarnings("CancellableInjectionUsage")
    @Inject(method = "pushAwayFrom", at = @At("HEAD"), cancellable = true)
    protected void socwars$pushAwayFrom(Entity entity, CallbackInfo ci) {}

    @SuppressWarnings("CancellableInjectionUsage")
    @Inject(method = "tryUseDeathProtector", at = @At(value = "JUMP", opcode = Opcodes.IFNULL, ordinal = 1), cancellable = true)
    protected void socwars$customDeathProtectors(DamageSource source, CallbackInfoReturnable<Boolean> cir) {}


    //MultiEquippable component god this is going to suck

    @Definition(id = "get", method = "Lnet/minecraft/item/ItemStack;get(Lnet/minecraft/component/ComponentType;)Ljava/lang/Object;")
    @Definition(id = "EQUIPPABLE", field = "Lnet/minecraft/component/DataComponentTypes;EQUIPPABLE:Lnet/minecraft/component/ComponentType;")
    @Expression("?.get(EQUIPPABLE)")
    @ModifyExpressionValue(method = "onEquipStack", at = @At("MIXINEXTRAS:EXPRESSION"))
    private Object socwars$onEquipMultiEquippable(Object original, @Local(argsOnly = true) EquipmentSlot slot, @Local(argsOnly = true, ordinal = 1) ItemStack newStack) {
        return MultiEquippableComponent.get(original, slot, newStack);
    }

    @Definition(id = "get", method = "Lnet/minecraft/item/ItemStack;get(Lnet/minecraft/component/ComponentType;)Ljava/lang/Object;")
    @Definition(id = "EQUIPPABLE", field = "Lnet/minecraft/component/DataComponentTypes;EQUIPPABLE:Lnet/minecraft/component/ComponentType;")
    @Expression("?.get(EQUIPPABLE)")
    @ModifyExpressionValue(method = "damageEquipment", at = @At("MIXINEXTRAS:EXPRESSION"))
    private Object socwars$damageEquipmentMultiEquippable(Object original, @Local EquipmentSlot slot, @Local ItemStack stack) {
        return MultiEquippableComponent.get(original, slot, stack);
    }

    @Inject(method = "canEquipFromDispenser", at = @At(value = "INVOKE", target = "Lnet/minecraft/item/ItemStack;get(Lnet/minecraft/component/ComponentType;)Ljava/lang/Object;"), cancellable = true)
    private void socwars$canEquipFromDispenserMultiEquippable(ItemStack stack, CallbackInfoReturnable<Boolean> cir) {
        final MultiEquippableComponent multiEquippable = stack.get(ModItemComponents.MULTI_EQUIPPABLE);
        if (multiEquippable == null) return;

        for (EquippableComponent component : multiEquippable.components()) {
            if (
                    this.canUseSlot(component.slot()) &&
                    component.allows(this.getType()) &&
                    this.getEquippedStack(component.slot()).isEmpty() &&
                    this.canDispenserEquipSlot(component.slot())
            ) cir.setReturnValue(true);
        }
    }

    @Inject(method = "getPreferredEquipmentSlot", at = @At(value = "INVOKE", target = "Lnet/minecraft/item/ItemStack;get(Lnet/minecraft/component/ComponentType;)Ljava/lang/Object;"), cancellable = true)
    private void socwars$getPrefferedMultiEquippableSlot(ItemStack stack, CallbackInfoReturnable<EquipmentSlot> cir) {
        final MultiEquippableComponent multiEquippable = stack.get(ModItemComponents.MULTI_EQUIPPABLE);
        if (multiEquippable == null || multiEquippable.components().isEmpty()) return;

        for (EquippableComponent component : multiEquippable.components()) {
            if (this.canUseSlot(component.slot()) && this.getEquippedStack(component.slot()).isEmpty()) cir.setReturnValue(component.slot());
        }

        for (EquippableComponent component : multiEquippable.components()) {
            if (this.canUseSlot(component.slot())) cir.setReturnValue(component.slot());
        }
    }

    @Definition(id = "get", method = "Lnet/minecraft/item/ItemStack;get(Lnet/minecraft/component/ComponentType;)Ljava/lang/Object;")
    @Definition(id = "EQUIPPABLE", field = "Lnet/minecraft/component/DataComponentTypes;EQUIPPABLE:Lnet/minecraft/component/ComponentType;")
    @Expression("?.get(EQUIPPABLE)")
    @ModifyExpressionValue(method = "canEquip", at = @At("MIXINEXTRAS:EXPRESSION"))
    private Object socwars$canEquipMultiEquippable(Object original, @Local(argsOnly = true) EquipmentSlot slot, @Local(argsOnly = true) ItemStack stack) {
        return MultiEquippableComponent.get(original, slot, stack);
    }

    @Definition(id = "get", method = "Lnet/minecraft/item/ItemStack;get(Lnet/minecraft/component/ComponentType;)Ljava/lang/Object;")
    @Definition(id = "EQUIPPABLE", field = "Lnet/minecraft/component/DataComponentTypes;EQUIPPABLE:Lnet/minecraft/component/ComponentType;")
    @Expression("?.get(EQUIPPABLE)")
    @ModifyExpressionValue(method = "canGlideWith", at = @At("MIXINEXTRAS:EXPRESSION"))
    private static Object socwars$canGlideWithMultiEquippable(Object original, @Local(argsOnly = true) EquipmentSlot slot, @Local(argsOnly = true) ItemStack stack) {
        return MultiEquippableComponent.get(original, slot, stack);
    }
}
