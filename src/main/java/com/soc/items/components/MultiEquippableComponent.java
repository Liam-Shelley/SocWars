package com.soc.items.components;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.component.type.AttributeModifierSlot;
import net.minecraft.component.type.AttributeModifiersComponent;
import net.minecraft.component.type.EquippableComponent;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.item.ItemStack;
import net.minecraft.item.equipment.ArmorMaterial;
import net.minecraft.item.equipment.EquipmentType;
import net.minecraft.util.Identifier;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

public record MultiEquippableComponent(List<EquippableComponent> components) {
	public static final Codec<MultiEquippableComponent> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			Codec.list(EquippableComponent.CODEC).fieldOf("components").forGetter(MultiEquippableComponent::components)
	).apply(instance, MultiEquippableComponent::new));

	public MultiEquippableComponent(EquippableComponent... components) {
		this(List.of(components));
	}

	public MultiEquippableComponent(EquippableComponent base, EquipmentSlot... slots) {
		this(Arrays.stream(slots).map(slot -> new EquippableComponent(slot, base.equipSound(), base.assetId(), base.cameraOverlay(), base.allowedEntities(), base.dispensable(), base.swappable(), base.damageOnHurt(), base.equipOnInteract(), base.canBeSheared(), base.shearingSound())).toList());
	}

	public Optional<EquippableComponent> getForSlot(EquipmentSlot slot) {
		if (slot == null) return this.components.isEmpty() ? Optional.empty() : Optional.of(this.components.getFirst());

		return this.components.stream().filter(component -> component.slot() == slot).findFirst();
	}

	public static EquippableComponent get(Object original, ItemStack stack) {
		return get(original, null, stack);
	}

	public static EquippableComponent get(Object original, EquipmentSlot slot, ItemStack stack) {
		if (original != null) return (EquippableComponent)original;

		final MultiEquippableComponent multiEquippable = stack.get(ModItemComponents.MULTI_EQUIPPABLE);
		if (multiEquippable != null) {
			final Optional<EquippableComponent> component = multiEquippable.getForSlot(slot);
			if (component.isPresent()) return component.get();
		}

		return null;
	}

	public static AttributeModifiersComponent createMultiEquippableAttributeModifiers(ArmorMaterial material, EquipmentType... equipmentTypes) {
		final AttributeModifiersComponent.Builder builder = AttributeModifiersComponent.builder();

		for (EquipmentType equipmentType : equipmentTypes) {
			final AttributeModifierSlot attributeModifierSlot = AttributeModifierSlot.forEquipmentSlot(equipmentType.getEquipmentSlot());
			final Identifier identifier = Identifier.ofVanilla("armor." + equipmentType.getName());
			final int defense = material.defense().getOrDefault(equipmentType, 0);

			if (defense > 0f) {
				builder.add(
						EntityAttributes.ARMOR,
						new EntityAttributeModifier(identifier, defense, EntityAttributeModifier.Operation.ADD_VALUE),
						attributeModifierSlot
				);
			}
			if (material.toughness() > 0f) {
				builder.add(
						EntityAttributes.ARMOR_TOUGHNESS,
						new EntityAttributeModifier(identifier, material.toughness(), EntityAttributeModifier.Operation.ADD_VALUE),
						attributeModifierSlot
				);
			}
			if (material.knockbackResistance() > 0f) {
				builder.add(
						EntityAttributes.KNOCKBACK_RESISTANCE,
						new EntityAttributeModifier(identifier, material.knockbackResistance(), EntityAttributeModifier.Operation.ADD_VALUE),
						attributeModifierSlot
				);
			}
		}

		return builder.build();
	}
}