package com.soc.items.util;

import com.google.common.collect.ImmutableList;
import com.soc.items.components.*;
import com.soc.items.components.ArmourSetBonus;
import com.soc.util.ServerArmPose;
import net.minecraft.block.Block;
import net.minecraft.block.Blocks;
import net.minecraft.component.ComponentType;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.*;
import net.minecraft.entity.*;
import net.minecraft.entity.damage.DamageType;
import net.minecraft.entity.effect.StatusEffect;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.ArrowEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ToolMaterial;
import net.minecraft.item.consume.ApplyEffectsConsumeEffect;
import net.minecraft.item.consume.UseAction;
import net.minecraft.item.equipment.ArmorMaterial;
import net.minecraft.item.equipment.EquipmentType;
import net.minecraft.registry.Registries;
import net.minecraft.registry.RegistryEntryLookup;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.entry.RegistryEntryList;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.registry.tag.TagKey;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Rarity;
import net.minecraft.util.Unit;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.event.GameEvent;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.*;
import java.util.stream.IntStream;

import static com.soc.items.components.MultiEquippableComponent.createMultiEquippableAttributeModifiers;
import static com.soc.lib.SocWarsLib.getHoldTimeSeconds;
import static net.minecraft.component.type.PotionContentsComponent.buildTooltip;

public class ExtendedItemSettings extends Item.Settings {
	public static final int RING_GRACE_TICKS = 9;

	public ExtendedItemSettings itemHit(ItemHitComponent component) {
		return this.component(ModItemComponents.ITEM_HIT, component);
	}

	public ExtendedItemSettings itemHitAll(ItemHitAllComponent component) {
		return this.component(ModItemComponents.ITEM_HIT_ALL, component);
	}

	public ExtendedItemSettings itemUse(ItemUseComponent component) {
		return this.component(ModItemComponents.ITEM_USE, component);
	}

	public ExtendedItemSettings itemUseOnBlock(ItemUseOnBlockComponent component) {
		return this.component(ModItemComponents.ITEM_USE_ON_BLOCK, component);
	}

	public ExtendedItemSettings itemPostMine(ItemPostMineComponent component) {
		return this.component(ModItemComponents.ITEM_POST_MINE, component);
	}

	public ExtendedItemSettings itemStopUsing(ItemStopUsingComponent component) {
		return this.component(ModItemComponents.ITEM_STOP_USING, component);
	}

	public ExtendedItemSettings itemFinishUse(ItemFinishUseComponent component) {
		return this.component(ModItemComponents.ITEM_FINISH_USE, component);
	}

	public ExtendedItemSettings itemTick(ItemTickComponent component) {
		return this.component(ModItemComponents.ITEM_TICK, component);
	}

	public ExtendedItemSettings potionRing(RegistryEntry<StatusEffect> effect, int amplifier) {
		return this.itemUse((world, user, hand) -> {
			user.addStatusEffect(new StatusEffectInstance(effect, RING_GRACE_TICKS, amplifier, false, false, false));
			return ActionResult.SUCCESS;
		});
	}

	public ExtendedItemSettings potionRing(RegistryEntry<StatusEffect> effect1, int amplifier1, RegistryEntry<StatusEffect> effect2, int amplifier2) { //Too lazy to do something fancy here I don't really think I need more than 2 effects anyway
		return this.itemUse((world, user, hand) -> {
			user.addStatusEffect(new StatusEffectInstance(effect1, RING_GRACE_TICKS, amplifier1, false, false, false));
			user.addStatusEffect(new StatusEffectInstance(effect2, RING_GRACE_TICKS, amplifier2, false, false, false));
			return ActionResult.SUCCESS;
		});
	}

	public ExtendedItemSettings simpleTooltip(Text... lines) {
		final List<Text> linesList = List.of(lines);
		return this.component(DataComponentTypes.LORE, new LoreComponent(linesList, linesList));
	}

	public ExtendedItemSettings dynamicTooltip(DynamicTooltipComponent dynamicTooltip) {
		return this.component(ModItemComponents.DYNAMIC_TOOLTIP, dynamicTooltip);
	}
	public ExtendedItemSettings simpleIterTooltip(int lines, IntFunction<Text> mapper) {
		final List<Text> linesList = IntStream.range(0, lines).mapToObj(mapper).toList();
		return this.component(DataComponentTypes.LORE, new LoreComponent(linesList, linesList));
	}

	public ExtendedItemSettings damageType(RegistryKey<DamageType> damageType) {
		return this.component(ModItemComponents.DAMAGE_TYPE, damageType);
	}

	public ExtendedItemSettings useAction(UseAction useAction) {
		return this.component(ModItemComponents.USE_ACTION, useAction);
	}

	public ExtendedItemSettings enchantmentGlint() {
		return this.component(DataComponentTypes.ENCHANTMENT_GLINT_OVERRIDE, true);
	}

	public ExtendedItemSettings noComponentUpdateBob() {
		return this.component(ModItemComponents.NO_COMPONENT_UPDATE_BOB);
	}

	public ExtendedItemSettings noHeldItemRendering() {
		return this.component(ModItemComponents.NO_HELD_ITEM_RENDERING);
	}

	public ExtendedItemSettings renderBothHands() {
		return this.component(ModItemComponents.RENDER_BOTH_HANDS);
	}

	public ExtendedItemSettings defaultArmPose(ServerArmPose armPose) {
		return this.component(ModItemComponents.DEFAULT_ARM_POSE, armPose);
	}

	public ExtendedItemSettings consumable(float consumeTime, ItemFinishUseComponent onConsumeEffect) {
		return this
				.component(DataComponentTypes.CONSUMABLE, new ConsumableComponent(consumeTime, UseAction.EAT, SoundEvents.ENTITY_GENERIC_EAT, true, List.of()))
				.component(ModItemComponents.ITEM_FINISH_USE, onConsumeEffect);
	}

	public ExtendedItemSettings conditionallyConsumable(float consumeTime, ItemFinishUseComponent onConsumeEffect, Predicate<LivingEntity> canConsume) {
		return this
				.consumable(consumeTime, onConsumeEffect)
				.component(ModItemComponents.CAN_CONDITIONALLY_CONSUME, canConsume);
	}

	public ExtendedItemSettings armourWithSetBonus(ArmorMaterial armourMaterial, EquipmentType piece, ArmourSetBonus setBonus) {
		return this
				.armor(armourMaterial, piece)
				.component(ModItemComponents.ARMOUR_SET_BONUS, setBonus);
	}

	public ExtendedItemSettings armourWithoutAttributes(ArmorMaterial material, EquipmentType type) {
		return this
				.maxDamage(type.getMaxDamage(material.durability()))
				.enchantable(material.enchantmentValue())
				.component(
						DataComponentTypes.EQUIPPABLE, EquippableComponent.builder(type.getEquipmentSlot()).equipSound(material.equipSound()).model(material.assetId()).build()
				)
				.repairable(material.repairIngredient());
	}

	public ExtendedItemSettings component(ComponentType<Unit> componentType) {
		return this.component(componentType, Unit.INSTANCE);
	}

	public ExtendedItemSettings transparentArmour() {
		return this.component(ModItemComponents.TRANSPARENT_ARMOUR);
	}

	public ExtendedItemSettings fullDeathProtection(float health, DeathProtectionComponent deathProtection) {
		return this
				.component(ModItemComponents.FULL_DEATH_PROTECTION, new FullDeathProtectionComponent(health, false))
				.component(DataComponentTypes.DEATH_PROTECTION, deathProtection);
	}

	@SuppressWarnings("unchecked")
	public ExtendedItemSettings foodWithPotionTooltip(FoodComponent foodComponent, ConsumableComponent consumableComponent) {
		final List<ApplyEffectsConsumeEffect> effectsComponents = (List<ApplyEffectsConsumeEffect>)(Object)consumableComponent.onConsumeEffects().stream().filter(effect -> effect instanceof ApplyEffectsConsumeEffect).toList();
		if (effectsComponents.isEmpty()) return this.food(foodComponent, consumableComponent);

		final Text[] lines = effectsComponents.stream().flatMap(effectComponent -> {
			final List<Text> componentLines = new ArrayList<>(effectComponent.effects().size());

			buildTooltip(effectComponent.effects(), componentLines::add, 1, 1);

			return componentLines.stream();
		}).toArray(Text[]::new);

		return this
				.food(foodComponent, consumableComponent)
				.simpleTooltip(lines);
	}

	public ExtendedItemSettings staff(StaffUseCallback callback, float cooldown, int durability) {
		return this
				.useAction(UseAction.SPEAR)
				.itemUse((world, user, hand) -> {
					user.setCurrentHand(hand);
					return ActionResult.CONSUME;
				})
				.itemStopUsing((stack, world, user, remainingUseTicks) -> {
					callback.useStaff(stack, world, user, getHoldTimeSeconds(remainingUseTicks));
					stack.damage(1, user, user.getActiveHand());
					return true;
				})
				.useCooldown(cooldown)
				.maxDamage(durability);
	}

	public <T extends Entity> ExtendedItemSettings throwable(Function<? super LivingEntity, T> entityCreator, float speed) {
		return this.itemUse((world, user, hand) -> {
			if (world instanceof ServerWorld serverWorld) {
				spawnEntityWithVelocity(entityCreator.apply(user), serverWorld, user, speed);
			}
			user.getStackInHand(hand).decrementUnlessCreative(1, user);
			return ActionResult.SUCCESS;
		}); //Change this to a throwable component?
	}

	public ExtendedItemSettings shears(ToolMaterial toolMaterial) {
		final RegistryEntryLookup<Block> registryEntryLookup = Registries.createEntryLookup(Registries.BLOCK);
		final float speed = toolMaterial.speed();

		final ToolComponent toolComponent = new ToolComponent(
				List.of(
						ToolComponent.Rule.ofAlwaysDropping(RegistryEntryList.of(Registries.BLOCK.getEntry(Blocks.COBWEB)), speed),
						ToolComponent.Rule.of(registryEntryLookup.getOrThrow(BlockTags.LEAVES), speed * 0.75f),
						ToolComponent.Rule.of(registryEntryLookup.getOrThrow(BlockTags.WOOL), speed * 0.65f),
						ToolComponent.Rule.of(RegistryEntryList.of(Registries.BLOCK.getEntry(Blocks.VINE), Registries.BLOCK.getEntry(Blocks.GLOW_LICHEN)), speed * 0.25f)
				),1, 1, true
		);

		return this
				.component(DataComponentTypes.TOOL, toolComponent)
				.maxDamage(toolMaterial.durability())
				.enchantable(toolMaterial.enchantmentValue());
	}

	public <T extends ArrowEntity> ExtendedItemSettings bow(float drawTime, float arrowSpeed, EntityType<T> arrowType, int durability) {
		return this.bow(drawTime, arrowSpeed, arrowType, durability, 72000);
	}

	public <T extends ArrowEntity> ExtendedItemSettings bow(float drawTime, float arrowSpeed, EntityType<T> arrowType, int durability, boolean requiresSneaking) {
		return this.bow(drawTime, arrowSpeed, arrowType, durability, 72000, requiresSneaking);
	}

	public <T extends ArrowEntity> ExtendedItemSettings bow(float drawTime, float arrowSpeed, EntityType<T> arrowType, int durability, int maxUseTime) {
		return this.bow(drawTime, arrowSpeed, arrowType, durability, maxUseTime, false);
	}

	public <T extends ArrowEntity> ExtendedItemSettings bow(float drawTime, float arrowSpeed, EntityType<T> arrowType, int durability, int maxUseTime, boolean requiresSneaking) {
		return this
				.component(ModItemComponents.BOW, new BowComponent<>(drawTime, arrowSpeed, arrowType, requiresSneaking))
				.useAction(UseAction.BOW)
				.useTime(maxUseTime)
				.maxDamage(durability);
	}

	public ExtendedItemSettings useTime(int useTime) {
		return this.component(ModItemComponents.USE_TIME, useTime);
	}

	public ExtendedItemSettings rarity(ExtendedRarity rarity) {
		return this.component(ModItemComponents.EXTENDED_RARITY, rarity);
	}

	public ExtendedItemSettings multiEquippable(EquippableComponent... components) {
		return this.component(ModItemComponents.MULTI_EQUIPPABLE, new MultiEquippableComponent(components));
	}

	public ExtendedItemSettings creativeMining(boolean bypassUnbreakable) {
		return this.component(ModItemComponents.CREATIVE_MINING, bypassUnbreakable);
	}

	public ExtendedItemSettings multiEquippable(EquippableComponent base, EquipmentSlot... slots) {
		return this.component(ModItemComponents.MULTI_EQUIPPABLE, new MultiEquippableComponent(base, slots));
	}

	public ExtendedItemSettings multiTool(ToolMaterial toolMaterial, float attackDamage, float attackSpeed, float disableBlockingTime) {
		return this
				.component(DataComponentTypes.TOOL, new ToolComponent(List.of(
						ToolComponent.Rule.ofNeverDropping(Registries.createEntryLookup(Registries.BLOCK).getOrThrow(toolMaterial.incorrectBlocksForDrops())),
						ToolComponent.Rule.ofAlwaysDropping(Registries.createEntryLookup(Registries.BLOCK).getOrThrow(BlockTags.PICKAXE_MINEABLE), toolMaterial.speed()),
						ToolComponent.Rule.ofAlwaysDropping(Registries.createEntryLookup(Registries.BLOCK).getOrThrow(BlockTags.AXE_MINEABLE), toolMaterial.speed()),
						ToolComponent.Rule.ofAlwaysDropping(Registries.createEntryLookup(Registries.BLOCK).getOrThrow(BlockTags.SHOVEL_MINEABLE), toolMaterial.speed()),
						ToolComponent.Rule.ofAlwaysDropping(Registries.createEntryLookup(Registries.BLOCK).getOrThrow(BlockTags.HOE_MINEABLE), toolMaterial.speed()) //TODO: Shears Mineable tag?
				), toolMaterial.speed(), 1, true))
				.component(DataComponentTypes.WEAPON, new WeaponComponent(1, disableBlockingTime))
				.attributeModifiers(toolMaterial.createToolAttributeModifiers(attackDamage, attackSpeed))
				.maxDamage(toolMaterial.durability() * 3/2)
				.enchantable(toolMaterial.enchantmentValue());
	}

	public ExtendedItemSettings multiArmour(ArmorMaterial material, EquipmentType... types) {
		return this
				.attributeModifiers(createMultiEquippableAttributeModifiers(material, types))
				.enchantable(material.enchantmentValue())
				.repairable(material.repairIngredient())
				.multiEquippable(
					EquippableComponent.builder(null).equipSound(material.equipSound()).model(material.assetId()).build(), Arrays.stream(types).map(EquipmentType::getEquipmentSlot).toArray(EquipmentSlot[]::new)
				);
	}

	public <T extends Entity> ExtendedItemSettings spawnEgg(EntityType<T> entityType) {
		return this.spawnEgg(entityType, null);
	}

	public <T extends Entity> ExtendedItemSettings spawnEgg(EntityType<T> entityType, @Nullable BiConsumer<PlayerEntity, T> consumer) {
		return this.itemUseOnBlock((world, user, hand, state, pos, face) -> {
			final ItemStack stack = user.getStackInHand(hand);

			if (world instanceof ServerWorld serverWorld) {
				final boolean blockIsEmpty = state.getCollisionShape(world, pos).isEmpty();
				final BlockPos spawnPos = blockIsEmpty ? pos : pos.offset(face);
				world.emitGameEvent(user, GameEvent.ENTITY_PLACE, spawnPos);

				final T entity = entityType.spawnFromItemStack(serverWorld, stack, user, spawnPos, SpawnReason.SPAWN_ITEM_USE, true, !blockIsEmpty && face == Direction.UP);
				if (consumer != null) consumer.accept(user, entity);
			}
			stack.decrementUnlessCreative(1, user);

			return ActionResult.SUCCESS;
		});
	}

	public static <T extends Entity> T spawnEntityWithVelocity(T entity, ServerWorld world, LivingEntity user, float speed) {
		entity.setPosition(user.getEyePos().add(user.getRotationVector().multiply(0.75d)));
		entity.setVelocity(user.getRotationVector().multiply(speed));

		world.spawnEntity(entity);

		return entity;
	}

	public static void unBow(ItemStack stack) {

	}

	public static void unFood(ItemStack stack) {

	}

	//region Overrides so that I can call my extended functions after the superclass functions
	//I'll just add overrides for whatever I use for now because I'm lazy

	@Override
	public ExtendedItemSettings maxCount(int maxCount) {
		return (ExtendedItemSettings)super.maxCount(maxCount);
	}

	@Override
	public ExtendedItemSettings maxDamage(int maxDamage) {
		return (ExtendedItemSettings)super.maxDamage(maxDamage);
	}

	@Override
	public ExtendedItemSettings rarity(Rarity rarity) {
		return (ExtendedItemSettings)super.rarity(rarity);
	}

	@Override
	public <T> ExtendedItemSettings component(ComponentType<T> type, T value) {
		return (ExtendedItemSettings)super.component(type, value);
	}

	@Override
	public ExtendedItemSettings sword(ToolMaterial material, float attackDamage, float attackSpeed) {
		return (ExtendedItemSettings)super.sword(material, attackDamage, attackSpeed);
	}

	@Override
	public ExtendedItemSettings equippable(EquipmentSlot slot) {
		return (ExtendedItemSettings)super.equippable(slot);
	}

	@Override
	public ExtendedItemSettings attributeModifiers(AttributeModifiersComponent attributeModifiersComponent) {
		if (this.components.contains(DataComponentTypes.ATTRIBUTE_MODIFIERS)) {
			final AttributeModifiersComponent base = (AttributeModifiersComponent)this.components.components.get(DataComponentTypes.ATTRIBUTE_MODIFIERS);
			final ImmutableList.Builder<AttributeModifiersComponent.Entry> combinedModifiersBuilder = ImmutableList.builder();

			combinedModifiersBuilder.addAll(base.modifiers());
			combinedModifiersBuilder.addAll(attributeModifiersComponent.modifiers());

			return (ExtendedItemSettings)super.attributeModifiers(new AttributeModifiersComponent(combinedModifiersBuilder.build()));
		}
		return (ExtendedItemSettings)super.attributeModifiers(attributeModifiersComponent);
	}

	@Override
	public ExtendedItemSettings useCooldown(float seconds) {
		return (ExtendedItemSettings)super.useCooldown(seconds);
	}

	@Override
	public ExtendedItemSettings enchantable(int enchantability) {
		return (ExtendedItemSettings)super.enchantable(enchantability);
	}

	@Override
	public ExtendedItemSettings food(FoodComponent foodComponent, ConsumableComponent consumableComponent) {
		return (ExtendedItemSettings)super.food(foodComponent, consumableComponent);
	}

	@Override
	public ExtendedItemSettings armor(ArmorMaterial material, EquipmentType type) {
		return (ExtendedItemSettings)super.armor(material, type);
	}

	//I am a pedant
	public ExtendedItemSettings armour(ArmorMaterial material, EquipmentType type) {
		return this.armor(material, type);
	}

	@Override
	public ExtendedItemSettings repairable(TagKey<Item> repairIngredientsTag) {
		return (ExtendedItemSettings)super.repairable(repairIngredientsTag);
	}

	@Override
	public ExtendedItemSettings food(FoodComponent foodComponent) {
		return (ExtendedItemSettings)super.food(foodComponent);
	}

	//endregion
}
