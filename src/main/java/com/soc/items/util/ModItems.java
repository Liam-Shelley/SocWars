package com.soc.items.util;

import com.google.common.util.concurrent.AtomicDouble;
import com.soc.SocWars;
import com.soc.blocks.Omniblock;
import com.soc.blocks.util.ModBlocks;
import com.soc.effects.util.ModEffects;
import com.soc.entities.*;
import com.soc.entities.util.ModEntities;
import com.soc.game.manager.AbstractHidingGameManager;
import com.soc.game.manager.GamesManager;
import com.soc.game.map.DyeColourWithEmpty;
import com.soc.items.SocWarsItem;
import com.soc.items.SocWarsTickingItem;
import com.soc.items.old.*;
import com.soc.items.components.CommandFunctionComponent;
import com.soc.items.armour.ArmourSetBonuses;
import com.soc.items.armour.ModArmourMaterials;
import com.soc.items.components.*;
import com.soc.lib.*;
import com.soc.mixin.GetAbsorptionAmountDataTracker;
import com.soc.mixinducks.OwnableLightningAccess;
import com.soc.networking.s2c.AddVelocityPayload;
import com.soc.networking.s2c.BatchParticlePayload;
import com.soc.networking.s2c.OpenDeathNoteScreenPayload;
import com.soc.networking.s2c.SetVelocityAndAnglesPayload;
import com.soc.player.DeathNoteState;
import com.soc.player.Morph;
import com.soc.util.*;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.block.*;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.component.type.*;
import net.minecraft.enchantment.Enchantments;
import net.minecraft.entity.*;
import net.minecraft.entity.attribute.EntityAttributeModifier;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.damage.DamageTypes;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import net.minecraft.entity.mob.RavagerEntity;
import net.minecraft.entity.mob.SlimeEntity;
import net.minecraft.entity.mob.VexEntity;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.entity.passive.CodEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.projectile.*;
import net.minecraft.entity.projectile.thrown.EnderPearlEntity;
import net.minecraft.item.*;
import net.minecraft.item.consume.UseAction;
import net.minecraft.item.equipment.EquipmentType;
import net.minecraft.network.packet.s2c.play.ParticleS2CPacket;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.*;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.registry.entry.RegistryEntryList;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.state.property.Properties;
import net.minecraft.text.Text;
import net.minecraft.util.*;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.math.*;
import net.minecraft.world.GameRules;
import net.minecraft.world.RaycastContext;
import net.minecraft.world.World;
import net.minecraft.world.explosion.AdvancedExplosionBehavior;
import net.minecraft.world.explosion.Explosion;
import org.jetbrains.annotations.Nullable;

import java.awt.*;
import java.util.*;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.BiPredicate;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.soc.blocks.Omniblock.DAMAGE;
import static com.soc.blocks.util.ModBlocks.CHEST_PLACEHOLDER;
import static com.soc.blocks.util.ModBlocks.MANY_BEDS_BLOCK;
import static com.soc.game.manager.AbstractGameManager.getBlockDamagePredicate;
import static com.soc.items.components.BowComponent.playBowSound;
import static com.soc.items.util.ModItemFunctions.getPlayersInRangeOrGame;
import static com.soc.items.util.ModItemFunctions.placePortafort;
import static com.soc.items.util.ModItemGroups.registerAndGroup;
import static com.soc.items.util.ExtendedItemSettings.spawnEntityWithVelocity;
import static com.soc.items.util.GenerateItem.Model.GENERATED;
import static com.soc.items.util.GenerateItem.Model.HANDHELD;
import static com.soc.lib.SocWarsLib.*;
import static com.soc.util.SphereExplosion.fireExplosion;
import static net.minecraft.item.Items.ENCHANTED_GOLDEN_APPLE;
import static net.minecraft.item.Items.NETHERITE_SWORD;

@SuppressWarnings({"PointlessArithmeticExpression", "unused"})
public interface ModItems {
	//region some garbage that I need to move out
	SoundEvent[] TAUNTS = {
			SoundEvents.BLOCK_ANVIL_USE,
			SoundEvents.ENTITY_PARROT_IMITATE_ILLUSIONER,
			SoundEvents.BLOCK_BELL_USE,
			SoundEvents.ENTITY_FROG_DEATH,
			SoundEvents.BLOCK_NOTE_BLOCK_DIDGERIDOO.value(),
			SoundEvents.ENTITY_VILLAGER_YES,
			SoundEvents.ENTITY_VILLAGER_AMBIENT,
			SoundEvents.ENTITY_CHICKEN_HURT,
			SoundEvents.ENTITY_FOX_SCREECH,
			SoundEvents.ENTITY_COD_FLOP,
			SoundEvents.ENTITY_GENERIC_EXPLODE.value(),
			SoundEvents.ENTITY_GOAT_SCREAMING_AMBIENT,
			SoundEvents.ENTITY_GOAT_SCREAMING_DEATH,
			SoundEvents.ENTITY_GOAT_SCREAMING_PREPARE_RAM
	};
	EffectRecord[] ALCHEMISM_EFFECTS = {
			new EffectRecord(StatusEffects.INSTANT_DAMAGE, 0, 1),
			new EffectRecord(StatusEffects.INSTANT_HEALTH, 0, 1),
			new EffectRecord(StatusEffects.POISON, 1, 1 * 20),
			new EffectRecord(StatusEffects.WITHER, 1, 1 * 20),
			new EffectRecord(StatusEffects.SPEED, 0, 1 * 20),
			new EffectRecord(StatusEffects.REGENERATION, 1, 1 * 20),
			new EffectRecord(StatusEffects.BLINDNESS, 0, 1 * 20),
			new EffectRecord(StatusEffects.NAUSEA, 0, 1 * 20),
			new EffectRecord(StatusEffects.JUMP_BOOST, 1, 1 * 20),
			new EffectRecord(StatusEffects.DARKNESS, 0, 1 * 20),
			new EffectRecord(StatusEffects.SLOW_FALLING, 0, 1 * 20),
			new EffectRecord(StatusEffects.RESISTANCE, 1, 1 * 20),
	};
	EffectRecord[] GARBO_EFFECTS = {
			new EffectRecord(StatusEffects.SLOWNESS, 3),
			new EffectRecord(StatusEffects.MINING_FATIGUE, 1),
			new EffectRecord(StatusEffects.NAUSEA, 0),
			new EffectRecord(StatusEffects.BLINDNESS, 0),
			new EffectRecord(StatusEffects.HUNGER, 0),
			new EffectRecord(StatusEffects.WEAKNESS, 3),
			new EffectRecord(StatusEffects.POISON, 1),
			new EffectRecord(StatusEffects.GLOWING, 0),
	};
	Block[] BLOCKS = {
			Blocks.OAK_PLANKS,
			Blocks.BIRCH_PLANKS,
			Blocks.JUNGLE_PLANKS,
			Blocks.SPRUCE_PLANKS,
			Blocks.DARK_OAK_PLANKS,
			Blocks.ACACIA_PLANKS,
			Blocks.MANGROVE_PLANKS,
			Blocks.PALE_OAK_PLANKS,
			Blocks.WARPED_PLANKS,
			Blocks.CRIMSON_PLANKS,
			Blocks.BAMBOO_PLANKS,
			Blocks.CHERRY_PLANKS
	};
	//endregion







	@GenerateItem(HANDHELD)
	Item BAT = ModItemGroups.registerAndGroup("bat", SocWarsItem::new, new ExtendedItemSettings()
			.sword(ToolMaterials.BASE, 4f, -1.9f)
			.simpleTooltip(Text.translatable("tooltip.bat")),
			ItemGroups.COMBAT
	);
	@GenerateItem(HANDHELD)
	Item BARBED_WIRE_BAT = registerAndGroup("barbed_wire_bat", SocWarsItem::new, new ExtendedItemSettings()
			.sword(ToolMaterials.BASE, 5f, -1.95f),
			ItemGroups.COMBAT
	);
	@GenerateItem(HANDHELD)
	Item NAILED_BAT = registerAndGroup("nailed_bat", SocWarsItem::new, new ExtendedItemSettings()
			.sword(ToolMaterials.BASE, 6f, -2f)
			.rarity(Rarity.UNCOMMON),
			ItemGroups.COMBAT
	);
	@GenerateItem(HANDHELD)
	Item RAZOR_WIRE_BAT = registerAndGroup("razor_wire_bat", SocWarsItem::new, new ExtendedItemSettings()
			.sword(ToolMaterials.BASE, 7.5f, -2.1f)
			.rarity(Rarity.RARE),
			ItemGroups.COMBAT
	);
	@GenerateItem(HANDHELD)
	Item SAW_BLADE_BAT = registerAndGroup("saw_blade_bat", SocWarsItem::new, new ExtendedItemSettings()
			.sword(ToolMaterials.BASE, 9f, -2.4f)
			.rarity(Rarity.RARE)
			.simpleTooltip(Text.translatable("tooltip.saw_blade_bat")),
			ItemGroups.COMBAT
	);
	@GenerateItem(HANDHELD)
	Item DEVASTATOR = registerAndGroup("devastator", SocWarsItem::new, new ExtendedItemSettings()
			.sword(ToolMaterials.DEVASTATOR, 4f, -3.5f)
			.rarity(Rarity.RARE),
			ItemGroups.COMBAT
	);
	Item NETHERIGHT_SWORD = registerAndGroup("netheright_sword", SocWarsItem::new, new ExtendedItemSettings()
			.sword(ToolMaterial.NETHERITE, -4.5f, 12f),
			ItemGroups.COMBAT
	);
	@GenerateItem(HANDHELD)
	Item LIFETHIEF = registerAndGroup("lifethief", SocWarsItem::new, new ExtendedItemSettings()
			.rarity(Rarity.RARE)
			.sword(ToolMaterials.LIFETHIEF, 2.5f, -2.2f)
			.itemHit((stack, target, attacker) -> {
						final int bonusHealth = attacker.getWorld().random.nextBetween(-1, 2);

						if (bonusHealth >= 0) {
							attacker.heal(bonusHealth);
						} else {
							final World world = attacker.getWorld();
							if (attacker instanceof LivingEntity && world instanceof ServerWorld serverWorld) {
								final DamageSource damageSource = damageSource(world, ModDamageTypes.LIFETHIEF);
								attacker.damage(serverWorld, damageSource, 1.0f);
							}
						}
					}),
			ItemGroups.COMBAT
	);
	@GenerateItem(HANDHELD)
	Item DEVASTATOR_PRIME = registerAndGroup("devastator_prime", SocWarsItem::new, new ExtendedItemSettings()
			.rarity(Rarity.EPIC)
			.sword(ToolMaterials.DEVASTATOR, 13f, -3.2f)
			.enchantmentGlint()
			.itemHit((stack, target, attacker) -> {
						target.addStatusEffect(new StatusEffectInstance(StatusEffects.WITHER, 3 * 20, 1));
						target.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 3 * 20, 2));
			}),
			ItemGroups.COMBAT
	);
	Item NETHERWRONG_SWORD = registerAndGroup("netherwrong_sword", SocWarsItem::new, new ExtendedItemSettings()
			.sword(ToolMaterial.NETHERITE, -3f, -3f)
			.itemHit((stack, target, attacker) -> {
				final World world = attacker.getWorld();
				if (attacker instanceof LivingEntity && world instanceof ServerWorld serverWorld) {
					final DamageSource damageSource = damageSource(world, ModDamageTypes.NETHERWRONG_SWORD);
					attacker.damage(serverWorld, damageSource, 8f);
				}
			}),
			ItemGroups.COMBAT
	);
	@GenerateItem(HANDHELD)
	Item ORANGE_SWORD = registerAndGroup("orange_sword", SocWarsItem::new, new ExtendedItemSettings()
			.sword(ToolMaterials.BASE, 5f, -2.1f)
			.maxDamage(500)
			.itemHit((stack, target, attacker) -> attacker.getWorld().playSound(null, attacker.getBlockPos(), Sounds.VINE_BOOM, SoundCategory.PLAYERS, 1f, 1f)),
			ItemGroups.COMBAT
	);
	@GenerateItem(HANDHELD)
	Item BLUE_SWORD = registerAndGroup("blue_sword", SocWarsItem::new, new ExtendedItemSettings()
			.rarity(Rarity.UNCOMMON)
			.sword(ToolMaterials.BASE, 8f, -2.15f)
			.maxDamage(800)
			.itemHit((stack, target, attacker) -> {
				if (attacker.getWorld() instanceof ServerWorld serverWorld) {
					final SlimeEntity slime = new SlimeEntity(EntityType.SLIME, attacker.getWorld());
					slime.setSize(2, true);
					slime.setPosition(target.getPos());
					serverWorld.spawnEntity(slime);
				}
			}),
			ItemGroups.COMBAT
	);
	@GenerateItem(HANDHELD)
	Item PINK_SWORD = registerAndGroup("pink_sword", SocWarsItem::new, new ExtendedItemSettings()
			.rarity(Rarity.EPIC)
			.sword(ToolMaterials.BASE, 10f, -2.2f)
			.maxDamage(1000)
			.itemHit((stack, target, attacker) -> {
				float newAbsorption = attacker.getAbsorptionAmount() + 2;
				attacker.getDataTracker().set(GetAbsorptionAmountDataTracker.getAbsorption_Amount(), newAbsorption);
			}),
			ItemGroups.COMBAT
	);
	@GenerateItem(HANDHELD)
	Item KNOCKFORWARD_SWORD = registerAndGroup("knockforward_sword", SocWarsItem::new, new ExtendedItemSettings()
			.rarity(Rarity.UNCOMMON)
			.sword(ToolMaterials.BASE, 5.5f, -2.2f)
			.enchantmentGlint()
			.maxDamage(450)
			.itemHit((stack, target, attacker) -> {
				final Vec3d velocity = attacker.getRotationVector().multiply(-1.25f);
				applyKnockback(target, velocity);
			})
			.simpleTooltip(
					Text.translatable("tooltip.knockforward_sword").formatted(Formatting.GOLD),
					Text.translatable("tooltip.knockforward_sword.knockback").formatted(Formatting.GRAY)
			),
			ItemGroups.COMBAT
	);
	@GenerateItem(HANDHELD)
	Item TRANSPORTAS = registerAndGroup("transportas", SocWarsItem::new, new ExtendedItemSettings()
			.rarity(Rarity.RARE)
			.sword(ToolMaterials.BASE, 5.5f, -2f)
			.maxDamage(450)
			.itemHit((stack, target, attacker) -> {
				if (target.getWorld().random.nextBetween(1, 4) == 1) {
					target.setPosition(target.getPos().add(target.getRotationVector().multiply(3f)));
				}
			}),
			ItemGroups.COMBAT
	);
	@GenerateItem(HANDHELD)
	Item STORMAGEDDON = registerAndGroup("stormageddon", SocWarsItem::new, new ExtendedItemSettings()
			.rarity(Rarity.UNCOMMON)
			.sword(ToolMaterials.BASE, 5f, -2.1f)
			.maxDamage(500)
			.itemHit((stack, target, attacker) -> {
				final LightningEntity lightning = new LightningEntity(EntityType.LIGHTNING_BOLT, target.getWorld());
				lightning.setPosition(target.getPos());
				target.getWorld().spawnEntity(lightning);
			})
			.simpleTooltip(Text.translatable("tooltip.stormageddon")),
			ItemGroups.COMBAT
	);
	@GenerateItem(HANDHELD)
	Item DETONATOR = registerAndGroup("detonator", SocWarsItem::new, new ExtendedItemSettings()
			.rarity(Rarity.RARE)
			.sword(ToolMaterials.BASE, 4.5f, -2.2f)
			.maxDamage(400)
			.itemHit((stack, target, attacker) -> SphereExplosion.explode(target.getWorld(), target.getPos(), 2.5f, 0.5f, 1.4f, 0.75f, true, attacker, null)),
			ItemGroups.COMBAT
	);
	@GenerateItem(GENERATED)
	Item SHATTERSTAR = registerAndGroup("shatterstar", SocWarsItem::new, new ExtendedItemSettings()
			.maxCount(1)
			.rarity(Rarity.RARE)
			.itemHit((stack, target, attacker) -> modifyEquipment(target, attacker, ReplaceMode.PRESENT,
					(targetEntity, slot) -> target.equipStack(slot, ItemStack.EMPTY),
					(targetEntity, slot) -> target.setStackInHand(Hand.MAIN_HAND, ItemStack.EMPTY))
			),
			ItemGroups.COMBAT
	);
	@GenerateItem(GENERATED)
	Item LEATHERER = registerAndGroup("leatherer", SocWarsItem::new, new ExtendedItemSettings()
			.maxCount(1)
			.rarity(Rarity.RARE)
			.itemHit((stack, target, attacker) -> modifyEquipment(target, attacker, ReplaceMode.NOT_LEATHER, (targetEntity, slot) -> {
				final ItemStack item = leatherArmour(slot).getDefaultStack();
				item.addEnchantment(enchantmentEntry(target.getWorld(), Enchantments.BINDING_CURSE), 1);
				item.addEnchantment(enchantmentEntry(target.getWorld(), Enchantments.VANISHING_CURSE), 1);

				target.equipStack(slot, item);
			}, null)),
			ItemGroups.COMBAT
	);
	@GenerateItem(HANDHELD)
	Item SPRING_SWORD = registerAndGroup("spring_sword", SocWarsItem::new, new ExtendedItemSettings()
			.sword(ToolMaterials.BASE, 8f, -1.2f)
			.maxDamage(350)
			.rarity(Rarity.RARE)
			.itemHit((stack, target, attacker) -> {
				if (attacker.getWorld().random.nextBetween(1, attacker.isOnGround() ? 6 : 4) == 1) {
					final ItemEntity item = attacker.dropItem(stack, true, false);
					if (item == null) return;
					item.setVelocity(attacker.getRotationVector().multiply(0.3f));

					attacker.setStackInHand(Hand.MAIN_HAND, ItemStack.EMPTY);
				}
			})
			.simpleTooltip(Text.translatable("tooltip.spring_sword").formatted(Formatting.YELLOW)),
			ItemGroups.COMBAT
	);
	@GenerateItem(HANDHELD)
	Item FLESHY_BLADE = registerAndGroup("fleshy_blade", SocWarsItem::new, new ExtendedItemSettings()
			.sword(ToolMaterials.BASE, 6f, -2.2f)
			.itemHit((stack, target, attacker) -> attacker.getWorld().playSound(null, target.getBlockPos(), Sounds.FLESH, SoundCategory.MASTER, 1f, 1f))
			.dynamicTooltip((stack, time) -> List.of(Text.translatable(time % 25 > 2 ? "tooltip.fleshy_blade" : "tooltip.fleshy_blade.wet").formatted(Formatting.RED))),
			ItemGroups.COMBAT
	);
	@GenerateItem(HANDHELD)
	Item FIRESTORM = registerAndGroup("firestorm", SocWarsItem::new, new ExtendedItemSettings()
			.sword(ToolMaterials.BASE, 5.5f, -2.5f)
			.maxDamage(400)
			.rarity(Rarity.RARE)
			.itemHit((stack, target, attacker) -> fireExplosion(target.getWorld(), target.getBlockPos(), 4f, attacker)),
			ItemGroups.COMBAT
	);
	@GenerateItem(HANDHELD)
	Item CORRUPTED_SWORD = registerAndGroup("corrupted_sword", SocWarsItem::new, new ExtendedItemSettings()
			.sword(ToolMaterials.BASE, 5.5f, -2.3f)
			.maxDamage(550)
			.rarity(Rarity.UNCOMMON)
			.itemHit((stack, target, attacker) -> {
				final World world = target.getWorld();
				iterateInSphere(target.getBlockPos(), 4, 0, pos -> {
					if (world.random.nextFloat() < 0.2f && !isBlockHidden(world, pos) && !world.getBlockState(pos).isIn(ModBlockTags.IMMUNE)) {
						world.setBlockState(pos, Blocks.AIR.getDefaultState());
					}
				});
			}),
			ItemGroups.COMBAT
	);
	@GenerateItem(GENERATED)
	Item POSTURA = registerAndGroup("postura", SocWarsItem::new, new ExtendedItemSettings()
			.maxCount(1)
			.rarity(Rarity.UNCOMMON)
			.itemHit((stack, target, attacker) -> {
				target.addStatusEffect(new StatusEffectInstance(ModEffects.ARTHRODESIS, 40 * 20, 0, false, true));
				stack.decrementUnlessCreative(1, attacker);
			})
			.simpleTooltip(Text.translatable("tooltip.postura")),
			ItemGroups.COMBAT
	);
	@GenerateItem(HANDHELD)
	Item FULL_METAL_SWORD = registerAndGroup("full_metal_sword", SocWarsItem::new, new ExtendedItemSettings()
			.sword(ToolMaterials.BASE, 4.5f, -2.3f)
			.maxDamage(500)
			.itemHit((stack, target, attacker) -> attacker.getWorld().playSound(null, attacker.getBlockPos(), Sounds.GET_SOME, SoundCategory.PLAYERS, 1f, 1f))
			.damageType(ModDamageTypes.FULL_METAL_SWORD)
			.simpleTooltip(Text.translatable("tooltip.full_metal_sword")),
			ItemGroups.COMBAT
	);
	@GenerateItem(HANDHELD)
	Item SEEKING_STICK = registerAndGroup("seeking_stick", SocWarsItem::new, new ExtendedItemSettings()
			.rarity(Rarity.UNCOMMON)
			.attributeModifiers(new AttributeModifiersComponent(List.of(
					new AttributeModifiersComponent.Entry(EntityAttributes.ENTITY_INTERACTION_RANGE, new EntityAttributeModifier(Identifier.of(SocWars.MOD_ID, "seeking_stick_range"), 1d, EntityAttributeModifier.Operation.ADD_VALUE), AttributeModifierSlot.MAINHAND, AttributeModifiersComponent.Display.getDefault()),
					new AttributeModifiersComponent.Entry(EntityAttributes.MOVEMENT_SPEED, new EntityAttributeModifier(Identifier.of(SocWars.MOD_ID, "seeking_stick_speed"), 0.05d, EntityAttributeModifier.Operation.ADD_VALUE), AttributeModifierSlot.MAINHAND, AttributeModifiersComponent.Display.getHidden()),
					new AttributeModifiersComponent.Entry(EntityAttributes.ATTACK_DAMAGE, new EntityAttributeModifier(Identifier.of(SocWars.MOD_ID, "seeking_stick_damage"), 6.5d, EntityAttributeModifier.Operation.ADD_VALUE), AttributeModifierSlot.MAINHAND)
			)))
			.itemHit((stack, target, attacker) -> GamesManager.getInstance().getGame(target).ifPresent(game -> {
				if (game instanceof AbstractHidingGameManager<?, ?, ?> hidingGameManager) {
					hidingGameManager.tryFindPlayer(attacker, (ServerPlayerEntity)target);
				}
			}))
			.simpleTooltip(Text.translatable("tooltip.seeking_stick")),
			ItemGroups.COMBAT
	);
	@GenerateItem(HANDHELD)
	Item DASHREND = registerAndGroup("dashrend", SocWarsItem::new, new ExtendedItemSettings()
			.sword(ToolMaterials.DASH, 2.5f, -2f)
			.useCooldown(3.5f)
			.rarity(Rarity.RARE)
			.itemUse((world, user, hand) -> {
				dash(user, hand, 0.8f);

				return ActionResult.SUCCESS;
			}),
			ItemGroups.COMBAT
	);
	@GenerateItem(HANDHELD)
	Item VELOCITY_STAFF = registerAndGroup("velocity_staff", SocWarsItem::new, new ExtendedItemSettings()
			.maxDamage(300)
			.useCooldown(2f)
			.rarity(Rarity.RARE)
			.itemUse((world, user, hand) -> {
				dash(user, hand, 1.5f);

				return ActionResult.SUCCESS;
			}),
			ItemGroups.TOOLS
	);
	@GenerateItem(HANDHELD)
	Item VEXING_STAFF = registerAndGroup("vexing_staff", SocWarsItem::new, new ExtendedItemSettings()
			.maxDamage(5)
			.useCooldown(30f)
			.rarity(Rarity.RARE)
			.itemUse((world, user, hand) -> {
				for (int i = 0; i < 2; i++) {
					final VexEntity vex = new VexEntity(EntityType.VEX, world);
					vex.setPosition(user.getEyePos().add(user.getRotationVector()));

					copyTeam(world, vex, user);

					world.spawnEntity(vex);

					user.getStackInHand(hand).damage(1, user, hand);
				}

				return ActionResult.SUCCESS;
			}),
			ItemGroups.TOOLS
	);
	@GenerateItem(HANDHELD)
	Item YELLOW_SWORD = registerAndGroup("yellow_sword", SocWarsItem::new, new ExtendedItemSettings()
			.sword(ToolMaterials.BASE, 6f, -2.1f)
			.useCooldown(1.5f)
			.maxDamage(600)
			.itemUse((world, user, hand) -> {
				final ItemStack itemStack = user.getStackInHand(hand);

				if (world instanceof ServerWorld serverWorld) {
					final SpectralArrowEntity arrow = ProjectileEntity.spawn(new SpectralArrowEntity(world, user, new ItemStack(Items.SPECTRAL_ARROW), itemStack), serverWorld, itemStack);
					arrow.pickupType = PersistentProjectileEntity.PickupPermission.CREATIVE_ONLY;
					arrow.setPosition(user.getEyePos());
					arrow.setVelocity(user.getRotationVector().multiply(2f));
					arrow.setPitch(user.getPitch());
					arrow.setYaw(user.getYaw());
				}

				itemStack.damage(3, user, hand);

				return ActionResult.SUCCESS;
			}),
			ItemGroups.COMBAT
	);
	@GenerateItem(GENERATED)
	Item GOD_COMPLEX = registerAndGroup("god_complex", SocWarsItem::new, new ExtendedItemSettings()
			.useCooldown(5f)
			.enchantmentGlint()
			.rarity(Rarity.EPIC)
			.itemUse((world, user, hand) -> {
				user.addStatusEffect(new StatusEffectInstance(ModEffects.FLIGHT, 5 * 20, 0, false, false));
				user.getStackInHand(hand).decrementUnlessCreative(1, user);

				return ActionResult.SUCCESS;
			})
			.simpleTooltip(Text.translatable("tooltip.god_complex")),
			ItemGroups.TOOLS
	);
	@GenerateItem(GENERATED)
	Item SCROLL_OF_EAU = registerAndGroup("scroll_of_eau", SocWarsItem::new, new ExtendedItemSettings()
			.useCooldown(1f)
			.maxDamage(3)
			.rarity(Rarity.UNCOMMON)
			.itemUse((world, user, hand) -> {
				final @Nullable BlockPos hitPos = shootScroll(world, user, hand, pos -> {
					if (world.isAir(pos)) world.setBlockState(pos, Blocks.WATER.getDefaultState().with(Properties.LEVEL_15, 7));
				});
				ifNotNull(hitPos, pos -> world.setBlockState(pos.add(0,4,0), Blocks.WATER.getDefaultState()));

				return ActionResult.SUCCESS;
			})
			.simpleTooltip(Text.translatable("tooltip.scroll_of_eau")),
			ItemGroups.TOOLS
	);
	@GenerateItem(GENERATED)
	Item SCROLL_OF_HELLFIRE = registerAndGroup("scroll_of_hellfire", SocWarsItem::new, new ExtendedItemSettings()
			.useCooldown(1f)
			.maxDamage(3)
			.rarity(Rarity.UNCOMMON)
			.itemUse((world, user, hand) -> {
				shootScroll(world, user, hand, pos -> {
					if (world.isAir(pos)) world.setBlockState(pos, Blocks.LAVA.getDefaultState());
				});

				return ActionResult.SUCCESS;
			})
			.simpleTooltip(Text.translatable("tooltip.scroll_of_hellfire")),
			ItemGroups.TOOLS
	);
	@GenerateItem(GENERATED)
	Item C_U_E_B = registerAndGroup("c_u_e_b", SocWarsItem::new, new ExtendedItemSettings()
			.useCooldown(1f)
			.itemUse((world, user, hand) -> {
				final BlockPos centre = BlockPos.ofFloored(user.getEyePos().add(user.getRotationVector().multiply(20f)));

				iterateInCube(centre, 5, pos -> {
					if (world.isAir(pos)) world.setBlockState(pos, Blocks.IRON_BLOCK.getDefaultState());
				});

				world.playSound(null, centre, SoundEvents.BLOCK_ANVIL_LAND, SoundCategory.BLOCKS);

				user.getStackInHand(hand).decrementUnlessCreative(1, user);

				return ActionResult.SUCCESS;
			}),
			ItemGroups.TOOLS
	);
	Item SHRINK_RAY = registerAndGroup("shrink_ray", SocWarsItem::new, new ExtendedItemSettings()
			.maxDamage(16)
			.rarity(Rarity.RARE)
			.itemUse((world, user, hand) -> {
				shootEntity(user, hand, 1, 10, 5, 2 * 20, entity -> scaleEntity(entity, SQRT2 * 0.5f));

				return ActionResult.SUCCESS;
			})
			.simpleTooltip(Text.translatable("tooltip.shrink_ray")),
			ItemGroups.TOOLS
	);
	Item BIGGENING_RAY = registerAndGroup("biggening_ray", SocWarsItem::new, new ExtendedItemSettings()
			.maxDamage(16)
			.rarity(Rarity.RARE)
			.itemUse((world, user, hand) -> {
				shootEntity(user, hand, 1, 10, 5, 2 * 20, entity -> scaleEntity(entity, SQRT2));

				return ActionResult.SUCCESS;
			}),
			ItemGroups.TOOLS
	);
	@GenerateItem(GENERATED)
	Item THE_LINE = registerAndGroup("the_line", SocWarsItem::new, new ExtendedItemSettings()
			.maxCount(4)
			.useCooldown(2f)
			.rarity(Rarity.RARE)
			.itemUse((world, user, hand) -> {
				if (world.isClient) return ActionResult.SUCCESS;

				final boolean allowsMovementControl = user.isSneaking();
				final Vec3d cachedPosition = new Vec3d(user.getEyePos().toVector3f());

				final AtomicInteger beginContext = new AtomicInteger(7);
				final Vec3d cachedDirection = new Vec3d(user.getRotationVector().toVector3f());

				Coroutines.getInstance().startCoroutine(new Coroutine<>(beginContext, context -> {
					final int i = context.getAndIncrement();

					if (i >= 50) return true;
					final Vec3d pos = (allowsMovementControl ? user.getEyePos() : cachedPosition).add(cachedDirection.multiply(i));

					final TntEntity tnt = new TntEntity(world, pos.x, pos.y, pos.z, user);
					tnt.setFuse(20);
					world.spawnEntity(tnt);

					return !world.getBlockState(BlockPos.ofFloored(pos)).isAir();
				}));

				user.getStackInHand(hand).decrementUnlessCreative(1, user);

				return ActionResult.SUCCESS;
			}),
			ItemGroups.COMBAT
	);
	@GenerateItem(HANDHELD)
	Item WHEATENATOR = registerAndGroup("wheatenator", SocWarsItem::new, new ExtendedItemSettings()
			.sword(ToolMaterials.BASE, 4.5f, -2.4f)
			.maxDamage(350)
			.useCooldown(0.25f)
			.itemUse((world, user, hand) -> {
				final Vec3d rotationVec = user.getRotationVector();
				final double rotationAngle = Math.atan2(rotationVec.z, rotationVec.x);

				final BiPredicate<BlockPos, BlockState> blockDamagePredicate = getBlockDamagePredicate(world, true, user);

				final BlockPos[] positions = findAdjacentBlocksFromViewAngle(BlockPos.ofFloored(user.getPos().add(rotationVec.getHorizontal().normalize().multiply(0.5f))), rotationAngle);
				for (int y: new int[] {0, 1}) {
					for (BlockPos position : positions) {
						final BlockPos pos = position.up(y);
						if (blockDamagePredicate.test(pos, world.getBlockState(pos))) {
							world.setBlockState(pos, Blocks.HAY_BLOCK.getDefaultState());
						}
					}
				}

				user.getStackInHand(hand).damage(5, user, hand);

				return ActionResult.SUCCESS;
			})
			.simpleTooltip(Text.translatable("tooltip.wheatenator")),
			ItemGroups.COMBAT
	);
	@GenerateItem(HANDHELD)
	Item DEATH_RAIN = registerAndGroup("death_rain", SocWarsItem::new, new ExtendedItemSettings()
			.maxDamage(3)
			.rarity(Rarity.RARE)
			.itemUse((world, user, hand) -> {
				rainPositions(world, user.getPos(), 15, 15f, 20f, 35f, pos -> {
					final TntEntity tnt = new TntEntity(world, pos.x, pos.y, pos.z, user);

					tnt.setFuse(world.random.nextBetween(45, 75));
					world.spawnEntity(tnt);
				});

				user.getStackInHand(hand).damage(1, user, hand);

				return ActionResult.SUCCESS;
			}),
			ItemGroups.COMBAT
	);
	Item ALPHA_BOW = registerAndGroup("alpha_bow", SocWarsItem::new, new ExtendedItemSettings()
			.maxDamage(256)
			.enchantable(2)
			.rarity(Rarity.RARE)
			.itemUse((world, user, hand) -> {
				final ItemStack itemStack = user.getStackInHand(hand);

				if (world instanceof ServerWorld serverWorld) {
					final ArrowEntity arrow = new ArrowEntity(world, user, Items.AIR.getDefaultStack(), itemStack);
					arrow.setPosition(user.getEyePos());
					arrow.setVelocity(user.getRotationVector().multiply(1.75f));
					arrow.setPitch(-user.getPitch());
					arrow.setYaw(-user.getYaw());

					ProjectileEntity.spawn(arrow, serverWorld, itemStack);
				}

				playBowSound(world, user, 1f);

				itemStack.damage(1, user, hand);

				return ActionResult.FAIL;
			}),
			ItemGroups.COMBAT
	);
	Item SNIPER_RIFLE = registerAndGroup("sniper_rifle", SocWarsItem::new, new ExtendedItemSettings()
			.maxDamage(10)
			.useCooldown(2f)
			.rarity(Rarity.EPIC)
			.itemUse((world, user, hand) -> {
				final ItemStack itemStack = user.getStackInHand(hand);
				itemStack.damage(1, user, hand);
				world.playSound(null, user.getX(), user.getY(), user.getZ(), Sounds.SNIPER_RIFLE_SHOT, SoundCategory.PLAYERS);

				//block damage and particles
				final Set<Vec3d> particlePositions = new HashSet<>();
				final BiPredicate<BlockPos, BlockState> damage = getBlockDamagePredicate(world, true, user);

				//actually technical stuff setup
				final double maxDistance = 30d;
				final double width = 1.5f;
				final double boxStep = 8d;

				final Vec3d eyePos = user.getEyePos();
				final Vec3d direction = user.getRotationVector();

				for (double distance = 0; distance < maxDistance;) {
					final Box checkBox = new Box(eyePos.add(direction.multiply(distance)), eyePos.add(direction.multiply(distance += boxStep))).expand(Math.ceil(width));

					iterateInCube(new IntBox(checkBox), pos -> {
						if (isPointWithinDistanceOfUnitVector(eyePos, direction, pos.toCenterPos(), width) && !world.isAir(pos)) {
							if (damage.test(pos, world.getBlockState(pos))) world.setBlockState(pos, Blocks.AIR.getDefaultState());
							if (world.random.nextFloat() < 0.3f) particlePositions.add(pos.toCenterPos());
						}
					});
				}

				if (world instanceof ServerWorld serverWorld) {
					final Collection<ServerPlayerEntity> nearbyPlayers = PlayerLookup.around(serverWorld, eyePos, 250d);

					//particles 2: electric boogaloo
					final Vec3d velocity = direction.multiply(-0.05d).add(0d, 0.025d, 0d);
					final Vec3d mainParticePosition = eyePos.add(direction);
					nearbyPlayers.forEach(player -> {
						ServerPlayNetworking.send(player, new BatchParticlePayload(ParticleTypes.LARGE_SMOKE, particlePositions.stream().toList(), velocity));
						player.networkHandler.sendPacket(new ParticleS2CPacket(ParticleTypes.FLAME, true, true, mainParticePosition.x, mainParticePosition.y, mainParticePosition.z, 0.07f, 0.07f, 0.07f, 0.1f, 16));
					});

					//entity damage
					final List<Entity> entities = new ArrayList<>();
					EntityHitResult hitResult;
					do {
						hitResult = ProjectileUtil.raycast(user, eyePos, eyePos.add(direction.multiply(maxDistance)), new Box(eyePos, eyePos.add(direction.multiply(maxDistance))), entity -> !entities.contains(entity), maxDistance * maxDistance);
						if (hitResult != null) {
							entities.add(hitResult.getEntity());
						}
					} while (hitResult != null && hitResult.getEntity().squaredDistanceTo(user.getPos()) <= maxDistance * maxDistance);

					entities.forEach(entity -> entity.damage(serverWorld, damageSource(serverWorld, ModDamageTypes.SNIPER_RIFLE, user), 18f));
				}

				return ActionResult.SUCCESS;
			}),
			ItemGroups.COMBAT
	);
	@GenerateItem(GENERATED)
	Item RED_SHELL = registerAndGroup("red_shell", SocWarsItem::new, new ExtendedItemSettings()
			.useCooldown(5f)
			.rarity(Rarity.RARE)
			.itemUse((world, user, hand) -> {
				if (world.isClient) return ActionResult.FAIL;

				world.spawnEntity(new RedShellEntity(world, user.getPos(), user));
				user.getStackInHand(hand).decrementUnlessCreative(1, user);

				return ActionResult.SUCCESS;
			})
			.simpleTooltip(Text.translatable("tooltip.red_shell")),
			ItemGroups.COMBAT
	);
	@GenerateItem(GENERATED)
	Item BLUE_SHELL = registerAndGroup("blue_shell", SocWarsItem::new, new ExtendedItemSettings()
			.useCooldown(5f)
			.rarity(Rarity.RARE)
			.itemUse((world, user, hand) -> {
				if (world.isClient) return ActionResult.FAIL;

				world.spawnEntity(new BlueShellEntity(world, user.getPos(), user));
				user.getStackInHand(hand).decrementUnlessCreative(1, user);

				return ActionResult.SUCCESS;
			}),
			ItemGroups.COMBAT
	);
	@GenerateItem(HANDHELD)
	Item TAUNT_STICK = registerAndGroup("taunt_stick", SocWarsItem::new, new ExtendedItemSettings()
			.rarity(Rarity.UNCOMMON)
			.useCooldown(0.75f)
			.itemUse((world, user, hand) -> {
				final SoundEvent soundEvent = TAUNTS[world.random.nextBetween(0, TAUNTS.length - 1)];
				world.playSound(null, user.getBlockPos(), soundEvent, SoundCategory.MASTER);

				return ActionResult.SUCCESS;
			})
	);
	@GenerateItem(HANDHELD)
	Item BIOHACKER = registerAndGroup("biohacker", SocWarsItem::new, new ExtendedItemSettings()
			.sword(ToolMaterials.POTIONWEAPON, 2.5f, -2.2f)
			.rarity(Rarity.RARE)
			.maxDamage(300)
			.itemHit((stack, target, attacker) -> {
				if (target.getRandom().nextFloat() < 0.25f) target.addStatusEffect(new StatusEffectInstance(StatusEffects.POISON, 3 * 20, 1, false, true));
			}),
			ItemGroups.COMBAT
	);
	@GenerateItem(HANDHELD)
	Item GOO_SHOVEL = registerAndGroup("goo_shovel", SocWarsItem::new, new ExtendedItemSettings()
			.sword(ToolMaterials.POTIONWEAPON, -2f, -3f)
			.component(DataComponentTypes.TOOL, new ToolComponent(List.of(ToolComponent.Rule.ofNeverDropping(Registries.createEntryLookup(Registries.BLOCK).getOrThrow(BlockTags.INCORRECT_FOR_DIAMOND_TOOL)), ToolComponent.Rule.ofAlwaysDropping(Registries.createEntryLookup(Registries.BLOCK).getOrThrow(BlockTags.SHOVEL_MINEABLE), 6.5f)), 1.0f, 1, true))
			.rarity(Rarity.UNCOMMON)
			.maxDamage(20)
			.itemHit((stack, target, attacker) -> target.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 5 * 20, 1, false, true))),
			ItemGroups.COMBAT
	);
	@GenerateItem(HANDHELD)
	Item STATUE_BLADE = registerAndGroup("statue_blade", SocWarsItem::new, new ExtendedItemSettings()
			.sword(ToolMaterials.POTIONWEAPON, 3.5f, -2.3f)
			.rarity(Rarity.RARE)
			.maxDamage(300)
			.itemHit((stack, target, attacker) -> {
				final Consumer<LivingEntity> effectApplicator = entity -> { //TODO: Extract this because this is gross
					entity.addStatusEffect(new StatusEffectInstance(StatusEffects.SLOWNESS, 3 * 20, 6, false, true));
					entity.addStatusEffect(new StatusEffectInstance(ModEffects.ARTHRODESIS, 3 * 20, 1, false, true));
				};
				effectApplicator.accept(target);
				effectApplicator.accept(attacker);
			}),
			ItemGroups.COMBAT
	);
	@GenerateItem(HANDHELD)
	Item ALCHEMISM = registerAndGroup("alchemism", SocWarsItem::new, new ExtendedItemSettings()
			.sword(ToolMaterials.POTIONWEAPON, 4f, -2.5f)
			.rarity(Rarity.EPIC)
			.maxDamage(500)
			.itemHit((stack, target, attacker) -> {
				for (EffectRecord effect : ALCHEMISM_EFFECTS) {
					target.addStatusEffect(new StatusEffectInstance(effect.effect(), effect.duration(), effect.amplifier(), false, true));
					if (effect.effect().value().isBeneficial()) {
						attacker.addStatusEffect(new StatusEffectInstance(effect.effect(), effect.duration(), effect.amplifier(), false, true));
					}
				}
			}),
			ItemGroups.COMBAT
	);
	@GenerateItem(HANDHELD)
	Item RED_SWORD = registerAndGroup("red_sword", SocWarsItem::new, new ExtendedItemSettings()
			.itemHit((stack, target, attacker) -> target.addStatusEffect(new StatusEffectInstance(StatusEffects.WEAKNESS, 5 * 20, 0, false, true)))
			.sword(ToolMaterials.POTIONWEAPON, 1f, -2.1f)
			.maxDamage(400),
			ItemGroups.COMBAT
	);
	@GenerateItem(HANDHELD)
	Item PURPLE_SWORD = registerAndGroup("purple_sword", SocWarsItem::new, new ExtendedItemSettings()
			.itemHit((stack, target, attacker) -> attacker.addStatusEffect(new StatusEffectInstance(StatusEffects.INVISIBILITY, 1 * 20, 0, false, true)))
			.sword(ToolMaterials.POTIONWEAPON, 1f, -2.2f)
			.rarity(Rarity.RARE)
			.maxDamage(900),
			ItemGroups.COMBAT
	);
	@GenerateItem(HANDHELD)
	Item GREEN_SWORD = registerAndGroup("green_sword", SocWarsItem::new, new ExtendedItemSettings()
			.sword(ToolMaterials.BASE, 7f, -2.15f)
			.rarity(Rarity.UNCOMMON)
			.maxDamage(700)
			.attributeModifiers(new AttributeModifiersComponent(List.of(
					new AttributeModifiersComponent.Entry(EntityAttributes.JUMP_STRENGTH, new EntityAttributeModifier(Identifier.of(SocWars.MOD_ID, "green_sword_jump"), 0.2d, EntityAttributeModifier.Operation.ADD_VALUE), AttributeModifierSlot.MAINHAND),
					new AttributeModifiersComponent.Entry(EntityAttributes.SAFE_FALL_DISTANCE, new EntityAttributeModifier(Identifier.of(SocWars.MOD_ID, "green_sword_fall_distance"), 2d, EntityAttributeModifier.Operation.ADD_VALUE), AttributeModifierSlot.MAINHAND)
			))),
			ItemGroups.COMBAT
	);
	Item DICE_OF_FATE = registerAndGroup("dice_of_fate", SocWarsItem::new, new ExtendedItemSettings()
			.maxCount(1)
			.rarity(Rarity.RARE)
			.itemUse((world, user, hand) -> {
				if (world.isClient) return ActionResult.SUCCESS;

				final int effect = world.random.nextBetween(0, 5);

				user.getStackInHand(hand).decrementUnlessCreative(1, user);
				user.sendMessage(Text.translatable("dice_of_fate.roll_result", effect + 1), true);

				switch (effect) {
					case 0 -> giveItem(user, new ItemStack(NETHERITE_SWORD), hand);
					case 1 -> giveItem(user, new ItemStack(ENCHANTED_GOLDEN_APPLE), hand);
					case 2 -> {
						if (world instanceof ServerWorld serverWorld && serverWorld.getGameRules().getBoolean(GameRules.TNT_EXPLODES)) {
							user.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 1, 1, false, false, false));
							user.addStatusEffect(new StatusEffectInstance(StatusEffects.ABSORPTION, 1, 11, false, false, false));
							world.createExplosion(null, Explosion.createDamageSource(world, null), null, user.getX(), user.getY(), user.getZ(), 8.0f, false, World.ExplosionSourceType.TNT);
						}
					}
					case 3 -> world.getRegistryManager().getOrThrow(RegistryKeys.ITEM).getOptional(ModItemTags.RINGS).flatMap(entries -> entries.getRandom(world.random)).ifPresent(ring -> giveItem(user, new ItemStack(ring), hand));
					case 4 -> ServerPlayNetworking.send((ServerPlayerEntity)user, new AddVelocityPayload(new Vec3d(0d, 2.5d, 0d)));
					case 5 -> {
						for (EffectRecord effectRecord : GARBO_EFFECTS) {
							user.addStatusEffect(new StatusEffectInstance(effectRecord.effect(), 20 * 20, effectRecord.amplifier(), false, true, true));
						}
					}
				}

				return ActionResult.FAIL;
			})
	);
	@GenerateItem(GENERATED)
	Item SHRINKING_PILLS = registerAndGroup("shrinking_pills", SocWarsItem::new, new ExtendedItemSettings()
			.rarity(Rarity.UNCOMMON)
			.conditionallyConsumable(0.8f, (stack, world, user) -> scaleEntity(user, SQRT2 * 0.5f), user -> canMultiplyAttribute(user, EntityAttributes.SCALE, SCALE_MODIFIER_ID, SQRT2 * 0.5f, MAX_SCALE_FACTOR))
			.simpleTooltip(Text.translatable("tooltip.shrinking_pills")),
			ItemGroups.FOOD_AND_DRINK
	);
	@GenerateItem(GENERATED)
	Item BIGGENING_PILLS = registerAndGroup("biggening_pills", SocWarsItem::new, new ExtendedItemSettings()
			.rarity(Rarity.UNCOMMON)
			.conditionallyConsumable(0.8f, (stack, world, user) -> scaleEntity(user, SQRT2), user -> canMultiplyAttribute(user, EntityAttributes.SCALE, SCALE_MODIFIER_ID, SQRT2, MAX_SCALE_FACTOR))
			.simpleTooltip(Text.translatable("tooltip.biggening_pills")),
			ItemGroups.FOOD_AND_DRINK
	);
	@GenerateItem(GENERATED)
	Item CHORUS_FRUIT_SALAD = registerAndGroup("chorus_fruit_salad", SocWarsItem::new, new ExtendedItemSettings()
			.useCooldown(5f)
			.consumable(2.4f, (stack, world, user) -> {
				if (world.isClient) return;

				final boolean success = randomTeleport(world, user, 75, 50, 15f);
				if (!success && user instanceof PlayerEntity player) player.sendMessage(Text.translatable("chorus_fruit_salad.fail"), false);
			})
			.rarity(Rarity.RARE),
			ItemGroups.FOOD_AND_DRINK
	);
	Item FIREBALL = registerAndGroup("fireball", SocWarsItem::new, new ExtendedItemSettings()
			.useCooldown(0.75f)
			.throwable(BWFireballEntity::fireball, 1.75f),
			ItemGroups.COMBAT
	);
	@GenerateItem(GENERATED)
	Item KINETICALLY_CHARGED_FIREBALL = registerAndGroup("kinetic_fireball", SocWarsItem::new, new ExtendedItemSettings()
			.useCooldown(0.75f)
			.throwable(BWFireballEntity::kineticFireball, 3f),
			ItemGroups.COMBAT
	);
	@GenerateItem(GENERATED)
	Item WATERBALL = registerAndGroup("waterball", SocWarsItem::new, new ExtendedItemSettings()
			.useCooldown(0.75f)
			.throwable(BWFireballEntity::waterball, 3f),
			ItemGroups.COMBAT
	);
	@GenerateItem(GENERATED)
	Item SNAIL_FIREBALL = registerAndGroup("snail_fireball", SocWarsItem::new, new ExtendedItemSettings()
			.useCooldown(0.75f)
			.rarity(Rarity.EPIC)
			.throwable(BWFireballEntity::snail, 0.175f)
			.simpleTooltip(Text.translatable("tooltip.snail_fireball").withColor(0xe6e475)),
			ItemGroups.COMBAT
	);
	@GenerateItem(GENERATED)
	Item LIGHTNING_ORB = registerAndGroup("lightning_orb", SocWarsItem::new, new ExtendedItemSettings()
			.useCooldown(0.75f)
			.throwable(BWFireballEntity::lightningOrb, 2f)
			.rarity(Rarity.UNCOMMON),
			ItemGroups.COMBAT
	);
	Item DRAGON_FIREBALL = registerAndGroup("dragon_fireball", SocWarsItem::new, new ExtendedItemSettings()
			.useCooldown(0.75f)
			.throwable(BWFireballEntity::dragonFireball, 1.5f)
			.dynamicTooltip((stack, time) -> List.of(Text.translatable("tooltip.dragon_fireball").withColor(Color.HSBtoRGB(time / 50f, 1f, 1f))))
			.rarity(Rarity.UNCOMMON),
			ItemGroups.COMBAT
	);
	@GenerateItem(GENERATED)
	Item THROWABLE_TNT = registerAndGroup("throwable_tnt", SocWarsItem::new, new ExtendedItemSettings()
			.throwable(BWFireballEntity::throwableTnt, 0.6f)
			.useCooldown(0.75f)
	);
	@GenerateItem(GENERATED)
	Item ENDER_BEAM = registerAndGroup("ender_beam", SocWarsItem::new, new ExtendedItemSettings()
			.useCooldown(0.75f)
			.throwable(EnderBeamEntity::new, 2.5f),
			ItemGroups.TOOLS
	);
	@GenerateItem(GENERATED)
	Item HAND_GRENADE = registerAndGroup("hand_grenade", SocWarsItem::new, new ExtendedItemSettings()
			.useCooldown(1f)
			.rarity(Rarity.UNCOMMON)
			.throwable(HandGrenadeEntity::new, 0.8f)
			.simpleTooltip(Text.translatable("tooltip.hand_grenade")),
			ItemGroups.COMBAT
	);
	@GenerateItem(GENERATED)
	Item HOLY_HAND_GRENADE = registerAndGroup("holy_hand_grenade", SocWarsItem::new, new ExtendedItemSettings()
			.useCooldown(3f)
			.rarity(Rarity.RARE)
			.throwable(HolyHandGrenadeEntity::new, 0.65f)
			.simpleIterTooltip(10, i -> Text.translatable("tooltip.holy_hand_grenade." + i)),
			ItemGroups.COMBAT
	);
	@GenerateItem(GENERATED)
	Item MOLOTOV_COCKTAIL = registerAndGroup("molotov_cocktail", SocWarsItem::new, new ExtendedItemSettings()
			.useCooldown(0.5f)
			.throwable(MolotovCocktailEntity::new, 0.7f)
			.rarity(Rarity.UNCOMMON),
			ItemGroups.COMBAT
	);
	@GenerateItem(GENERATED)
	Item POCKET_SAND = registerAndGroup("pocket_sand", SocWarsItem::new, new ExtendedItemSettings()
			.useCooldown(0.5f)
			.throwable(PocketSandEntity::new, 0.9f)
			.simpleTooltip(Text.translatable("tooltip.pocket_sand")),
			ItemGroups.COMBAT
	);
	@GenerateItem(HANDHELD)
	Item EXPON = ModItemGroups.registerAndGroup("expon", SocWarsTickingItem::new, new ExtendedItemSettings()
			.sword(ToolMaterials.BASE, -0.5f, -1.6f)
			.maxDamage(300)
			.component(ModItemComponents.EXPON, ExponComponent.DEFAULT)
			.rarity(Rarity.UNCOMMON)
			.simpleTooltip(Text.translatable("tooltip.expon")),
			ItemGroups.COMBAT
	);
	@GenerateItem(GENERATED)
	Item EXTENDO_BRIDGE = registerAndGroup("extendo_bridge", SocWarsItem::new, new ExtendedItemSettings()
			.rarity(Rarity.UNCOMMON)
			.useCooldown(0.25f)
			.itemUse((world, user, hand) -> {
				final BlockState block = BLOCKS[world.random.nextBetween(0, BLOCKS.length - 1)].getDefaultState();

				float lengthMarched = 0f;

				final Vec3d direction = user.getRotationVector().multiply(1f, 0f, 1f).normalize();

				Vec3d currentPosition = new Vec3d(user.getX() - 0.5f, Math.floor(user.getY() - 0.75f), user.getZ() - 0.5f);

				final float stepSize = 0.1f;

				while (lengthMarched < 16f) {
					final BlockPos pos = new BlockPos((int)currentPosition.x, (int)currentPosition.y, (int)currentPosition.z);
					if (world.getBlockState(pos) == Blocks.AIR.getDefaultState()) {
						world.setBlockState(pos, block);
					}

					currentPosition = currentPosition.add(direction.multiply(stepSize));
					lengthMarched += stepSize;
				}

				user.getStackInHand(hand).decrementUnlessCreative(1, user);

				return ActionResult.SUCCESS;
			}),
			ItemGroups.TOOLS
	);
	@GenerateItem(HANDHELD)
	Item SHARPENED_POKING_STICK = registerAndGroup("sharpened_poking_stick", SocWarsItem::new, new ExtendedItemSettings()
			.maxDamage(150)
			.rarity(Rarity.UNCOMMON)
			.attributeModifiers(new AttributeModifiersComponent(List.of(
					new AttributeModifiersComponent.Entry(EntityAttributes.ENTITY_INTERACTION_RANGE, new EntityAttributeModifier(Identifier.of(SocWars.MOD_ID, "stick_reach"), 1.75, EntityAttributeModifier.Operation.ADD_VALUE), AttributeModifierSlot.HAND),
					new AttributeModifiersComponent.Entry(EntityAttributes.ATTACK_DAMAGE, new EntityAttributeModifier(Identifier.of(SocWars.MOD_ID, "stick_damage"), 5, EntityAttributeModifier.Operation.ADD_VALUE), AttributeModifierSlot.HAND),
					new AttributeModifiersComponent.Entry(EntityAttributes.ATTACK_SPEED, new EntityAttributeModifier(Identifier.of(SocWars.MOD_ID, "stick_attack_speed"), 0.2, EntityAttributeModifier.Operation.ADD_VALUE), AttributeModifierSlot.HAND)
			))),
			ItemGroups.COMBAT
	);
	@GenerateItem(GENERATED)
	Item BALUSTRADE = registerAndGroup("balustrade", SocWarsItem::new, new ExtendedItemSettings());
	@GenerateItem(GENERATED)
	Item PORTABLE_STEPPING_STOOL = registerAndGroup("portable_stepping_stool", SocWarsItem::new, new ExtendedItemSettings()
			.maxCount(1)
			.rarity(Rarity.RARE)
			.component(ModItemComponents.DOUBLE_JUMP, true)
			.simpleTooltip(Text.translatable("tooltip.portable_stepping_stool"))
	);
	@GenerateItem(GENERATED)
	Item JET_SHOPPING_TROLLEY = registerAndGroup("jet_shopping_trolley", SocWarsItem::new, new ExtendedItemSettings()
			.maxCount(1)
			.rarity(Rarity.RARE)
			.itemUse((world, user, hand) -> {
				user.getStackInHand(hand).decrementUnlessCreative(1, user);
				world.spawnEntity(new JetShoppingTrolleyEntity(user));

				return ActionResult.SUCCESS;
			})
	);
	@GenerateItem(HANDHELD)
	Item PARKOUR_RESET = registerAndGroup("parkour_reset", SocWarsItem::new, new ExtendedItemSettings()
			.component(ModItemComponents.COMMAND_FUNCTION, new CommandFunctionComponent("parkour:cancel", "parkour:checkpoint"))
	);
	@GenerateItem(GENERATED)
	Item GRAVITY_ORB = registerAndGroup("gravity_orb", SocWarsItem::new, new ExtendedItemSettings()
			.useCooldown(7.5f)
			.rarity(Rarity.UNCOMMON)
			.itemHit((stack, target, attacker) -> {
				target.addStatusEffect(new StatusEffectInstance(ModEffects.ANTI_GRAVITY, (int) 7.5 * 20, 2, false, false));
				attacker.getStackInHand(Hand.MAIN_HAND).decrementUnlessCreative(1, attacker);
			})
			.itemUse((world, user, hand) -> {
				user.addStatusEffect(new StatusEffectInstance(ModEffects.ANTI_GRAVITY, (int) 7.5 * 20, 2, false, false));
				user.getStackInHand(hand).decrementUnlessCreative(1, user);

				return ActionResult.SUCCESS;
			}),
			ItemGroups.TOOLS
	);
	@GenerateItem(HANDHELD)
	Item STONE_SHEARS = registerAndGroup("stone_shears", SocWarsItem::new, new ExtendedItemSettings()
			.shears(ToolMaterial.STONE),
			ItemGroups.TOOLS
	);
	@GenerateItem(HANDHELD)
	Item DIAMOND_SHEARS = registerAndGroup("diamond_shears", SocWarsItem::new, new ExtendedItemSettings()
			.shears(ToolMaterial.DIAMOND),
			ItemGroups.TOOLS
	);
	@GenerateItem(HANDHELD)
	Item EMERALD_PICKAXE = registerAndGroup("emerald_pickaxe", SocWarsItem::new, new ExtendedItemSettings()
			.pickaxe(ToolMaterials.EMERALD, 1f, -2.8f),
			ItemGroups.TOOLS
	);
	@GenerateItem(HANDHELD)
	Item EMERALD_AXE = registerAndGroup("emerald_axe", SocWarsItem::new, new ExtendedItemSettings()
			.axe(ToolMaterials.EMERALD, 5f, -3f),
			ItemGroups.TOOLS
	);
	@GenerateItem(HANDHELD)
	Item UNOBTANIUM_PICKAXE = registerAndGroup("unobtanium_pickaxe", SocWarsItem::new, new ExtendedItemSettings()
			.pickaxe(ToolMaterials.UNOBTANIUM, 1f, -2.8f),
			ItemGroups.TOOLS
	);
	@GenerateItem(HANDHELD)
	Item UNOBTANIUM_AXE = registerAndGroup("unobtanium_axe", SocWarsItem::new, new ExtendedItemSettings()
			.axe(ToolMaterials.UNOBTANIUM, 5f, -3f),
			ItemGroups.TOOLS
	);
	@GenerateItem(HANDHELD)
	Item UNOBTANIUM_SHEARS = registerAndGroup("unobtanium_shears", SocWarsItem::new, new ExtendedItemSettings()
			.shears(ToolMaterials.UNOBTANIUM),
			ItemGroups.TOOLS
	);
	@GenerateItem(HANDHELD)
	Item BEDROCK_PICKAXE = registerAndGroup("bedrock_pickaxe", SocWarsItem::new, new ExtendedItemSettings()
			.pickaxe(ToolMaterials.BEDROCK, 1f, -2.8f)
			.rarity(Rarity.UNCOMMON),
			ItemGroups.TOOLS
	);
	@GenerateItem(HANDHELD)
	Item BEDROCK_AXE = registerAndGroup("bedrock_axe", SocWarsItem::new, new ExtendedItemSettings()
			.axe(ToolMaterials.BEDROCK, 5f, -3f)
			.rarity(Rarity.UNCOMMON),
			ItemGroups.TOOLS
	);
	@GenerateItem(HANDHELD)
	Item THE_PICKAXE = registerAndGroup("the_pickaxe", SocWarsItem::new, new ExtendedItemSettings()
			.pickaxe(ToolMaterials.FISH, 1f, -2.8f)
			.rarity(Rarity.RARE),
			ItemGroups.TOOLS
	);
	@GenerateItem(HANDHELD)
	Item THE_AXE = registerAndGroup("the_axe", SocWarsItem::new, new ExtendedItemSettings()
			.axe(ToolMaterials.FISH, 5f, -3f)
			.rarity(Rarity.RARE),
			ItemGroups.TOOLS
	);
	@GenerateItem(HANDHELD)
	Item THE_SHEARS = registerAndGroup("the_shears", SocWarsItem::new, new ExtendedItemSettings()
			.shears(ToolMaterials.FISH)
			.rarity(Rarity.RARE),
			ItemGroups.TOOLS
	);
	@GenerateItem(HANDHELD)
	Item FISHAXE = registerAndGroup("fishaxe", SocWarsItem::new, new ExtendedItemSettings()
			.multiTool(ToolMaterials.FISH, 4f, -2.8f, 2f)
			.rarity(Rarity.EPIC),
			ItemGroups.TOOLS
	);
	@GenerateItem(HANDHELD)
	Item MORPH_WAND = registerAndGroup("morph_wand", SocWarsItem::new, new ExtendedItemSettings()
			.itemUse((world, user, hand) -> {
				if (user instanceof ServerPlayerEntity serverPlayer && user.isSneaking()) {
					Morph.clearMorph(serverPlayer);
					return ActionResult.SUCCESS_SERVER;
				}
				return ActionResult.PASS;
			})
			.itemUseOnBlock((world, user, hand, state, pos, face) -> {
				if (user instanceof ServerPlayerEntity serverPlayer) {
					if (user.isSneaking()) {
						Morph.clearMorph(serverPlayer);
					} else {
						final boolean acceptedMorph = Morph.attemptMorph(serverPlayer, state);
						if (!acceptedMorph) return ActionResult.FAIL;

						user.getItemCooldownManager().set(user.getStackInHand(hand), 15 * 20);
					}
					return ActionResult.SUCCESS_SERVER;
				}
				return ActionResult.PASS;
			})
			.itemHitAll((player, stack) -> {
				if (player instanceof ServerPlayerEntity serverPlayer) Morph.rotateMorph(serverPlayer, serverPlayer.isSneaking());
			})
	);
	@GenerateItem(GENERATED)
	Item IRON_APPLE = registerAndGroup("iron_apple", SocWarsItem::new, new ExtendedItemSettings()
			.foodWithPotionTooltip(new FoodComponent(6, 10, true), ModConsumeEffects.IRON_APPLE),
			ItemGroups.FOOD_AND_DRINK
	);
	@GenerateItem(GENERATED)
	Item COPPER_APPLE = registerAndGroup("copper_apple", SocWarsItem::new, new ExtendedItemSettings()
			.foodWithPotionTooltip(new FoodComponent(6, 10, true), ModConsumeEffects.COPPER_APPLE),
			ItemGroups.FOOD_AND_DRINK
	);
	@GenerateItem(GENERATED)
	Item DIAMOND_APPLE = registerAndGroup("diamond_apple", SocWarsItem::new, new ExtendedItemSettings()
			.foodWithPotionTooltip(new FoodComponent(6, 12, true), ModConsumeEffects.DIAMOND_APPLE)
			.rarity(Rarity.UNCOMMON),
			ItemGroups.FOOD_AND_DRINK
	);
	@GenerateItem(GENERATED)
	Item EMERALD_APPLE = registerAndGroup("emerald_apple", SocWarsItem::new, new ExtendedItemSettings()
			.foodWithPotionTooltip(new FoodComponent(6, 12, true), ModConsumeEffects.EMERALD_APPLE)
			.rarity(Rarity.RARE),
			ItemGroups.FOOD_AND_DRINK
	);
	@GenerateItem(GENERATED)
	Item NETHERITE_APPLE = registerAndGroup("netherite_apple", SocWarsItem::new, new ExtendedItemSettings()
			.foodWithPotionTooltip(new FoodComponent(6, 16, true), ModConsumeEffects.NETHERITE_APPLE)
			.rarity(Rarity.EPIC),
			ItemGroups.FOOD_AND_DRINK
	);
	@GenerateItem(GENERATED)
	Item JELLY_DONUT = registerAndGroup("jelly_donut", SocWarsItem::new, new ExtendedItemSettings()
			.foodWithPotionTooltip(new FoodComponent(20, 20, true), ModConsumeEffects.JELLY_DONUT)
			.rarity(Rarity.EPIC)
			.simpleTooltip(Text.translatable("tooltip.jelly_donut")),
			ItemGroups.FOOD_AND_DRINK
	);
	Item ENCHANTED_IRON_APPLE = registerAndGroup("enchanted_iron_apple", SocWarsItem::new, new ExtendedItemSettings()
			.foodWithPotionTooltip(new FoodComponent(6, 10, true), ModConsumeEffects.ENCHANTED_IRON_APPLE)
			.enchantmentGlint(),
			ItemGroups.FOOD_AND_DRINK
	);
	Item ENCHANTED_COPPER_APPLE = registerAndGroup("enchanted_copper_apple", SocWarsItem::new, new ExtendedItemSettings()
			.foodWithPotionTooltip(new FoodComponent(6, 10, true), ModConsumeEffects.ENCHANTED_COPPER_APPLE)
			.enchantmentGlint(),
			ItemGroups.FOOD_AND_DRINK
	);
	Item ENCHANTED_DIAMOND_APPLE = registerAndGroup("enchanted_diamond_apple", SocWarsItem::new, new ExtendedItemSettings()
			.foodWithPotionTooltip(new FoodComponent(6, 12, true), ModConsumeEffects.ENCHANTED_DIAMOND_APPLE)
			.enchantmentGlint()
			.rarity(Rarity.UNCOMMON),
			ItemGroups.FOOD_AND_DRINK
	);
	Item ENCHANTED_EMERALD_APPLE = registerAndGroup("enchanted_emerald_apple", SocWarsItem::new, new ExtendedItemSettings()
			.foodWithPotionTooltip(new FoodComponent(8, 12, true), ModConsumeEffects.ENCHANTED_EMERALD_APPLE)
			.enchantmentGlint()
			.rarity(Rarity.RARE),
			ItemGroups.FOOD_AND_DRINK
	);
	Item ENCHANTED_NETHERITE_APPLE = registerAndGroup("enchanted_netherite_apple", SocWarsItem::new, new ExtendedItemSettings()
			.foodWithPotionTooltip(new FoodComponent(12, 16, true), ModConsumeEffects.ENCHANTED_NETHERITE_APPLE)
			.enchantmentGlint()
			.rarity(Rarity.EPIC),
			ItemGroups.FOOD_AND_DRINK
	);
	@GenerateItem(GENERATED)
	Item LESSER_SPEED_RING = registerAndGroup("lesser_speed_ring", SocWarsItem::new, new ExtendedItemSettings()
			.maxDamage(30 * 20)
			.rarity(Rarity.UNCOMMON)
			.potionRing(StatusEffects.SPEED, 0)
			.enchantmentGlint(),
			ItemGroups.TOOLS
	);
	@GenerateItem(GENERATED)
	Item GREATER_SPEED_RING = registerAndGroup("greater_speed_ring", SocWarsItem::new, new ExtendedItemSettings()
			.maxDamage(20 * 20)
			.rarity(Rarity.UNCOMMON)
			.potionRing(StatusEffects.SPEED, 1)
			.enchantmentGlint(),
			ItemGroups.TOOLS
	);
	@GenerateItem(GENERATED)
	Item LESSER_JUMP_RING = registerAndGroup("lesser_jump_ring", SocWarsItem::new, new ExtendedItemSettings()
			.maxDamage(15 * 20)
			.rarity(Rarity.UNCOMMON)
			.potionRing(StatusEffects.JUMP_BOOST, 1)
			.enchantmentGlint(),
			ItemGroups.TOOLS
	);
	@GenerateItem(GENERATED)
	Item GREATER_JUMP_RING = registerAndGroup("greater_jump_ring", SocWarsItem::new, new ExtendedItemSettings()
			.maxDamage(5 * 20)
			.rarity(Rarity.UNCOMMON)
			.potionRing(StatusEffects.JUMP_BOOST, 3)
			.enchantmentGlint(),
			ItemGroups.TOOLS
	);
	@GenerateItem(GENERATED)
	Item INVISIBILITY_RING = registerAndGroup("invisibility_ring", SocWarsItem::new, new ExtendedItemSettings()
			.maxDamage(20 * 20)
			.rarity(Rarity.EPIC)
			.potionRing(StatusEffects.INVISIBILITY, 1)
			.enchantmentGlint(),
			ItemGroups.TOOLS
	);
	@GenerateItem(GENERATED)
	Item INFLATABLE_IRON_INGOT = registerAndGroup("inflatable_iron_ingot", SocWarsItem::new, new ExtendedItemSettings()
			.maxDamage(20 * 20)
			.rarity(Rarity.EPIC)
			.potionRing(StatusEffects.LEVITATION, 1, StatusEffects.SLOW_FALLING, 0)
			.enchantmentGlint(),
			ItemGroups.TOOLS
	);
	@GenerateItem(HANDHELD)
	Item ONE_HIT_WONDER = registerAndGroup("one_hit_wonder", SocWarsItem::new, new ExtendedItemSettings()
			.maxDamage(1)
			.rarity(ExtendedRarity.MYTHIC)
			.itemHit((stack, target, attacker) -> {
				if (attacker instanceof PlayerEntity playerEntity) stack.damage(1, playerEntity, Hand.MAIN_HAND);
				forceKillTarget(target, attacker, ModDamageTypes.ONE_HIT_WONDER);
			})
			.simpleTooltip( //TODO: Colour this tooltip nicely
					Text.translatable("tooltip.one_hit_wonder"),
					Text.empty(),
					Text.translatable("item.modifiers.mainhand").formatted(Formatting.GRAY),
					Text.literal(" ").append(Text.translatable("attribute.modifier.equals.0", "1,000,000", Text.translatable("attribute.name.attack_damage"))).formatted(Formatting.DARK_GREEN)
			),
			ItemGroups.COMBAT
	);
	Item STASIS_CHAMBER = registerAndGroup("stasis_chamber", SocWarsItem::new, new ExtendedItemSettings()
			.maxDamage(1)
			.rarity(Rarity.EPIC)
			.component(ModItemComponents.STASIS_CHAMBER, StasisChamberComponent.DEFAULT),
			ItemGroups.TOOLS
	);
	@GenerateItem(HANDHELD)
	Item ALPHA_SWORD = registerAndGroup("alpha_sword", SocWarsItem::new, new ExtendedItemSettings()
			.sword(ToolMaterials.BASE, 5f, 16f)
			.maxDamage(1000)
			.rarity(Rarity.RARE)
			.simpleTooltip(Text.translatable("tooltip.alpha_sword")),
			ItemGroups.COMBAT
	);
	@GenerateItem(HANDHELD)
	Item GAMBLER_SWORD = registerAndGroup("gambler_sword", SocWarsTickingItem::new, new ExtendedItemSettings()
			.maxDamage(500)
			.rarity(Rarity.RARE)
			.component(ModItemComponents.GAMBLER_SWORD, GamblerSwordComponent.DEFAULT)
			.noComponentUpdateBob(),
			ItemGroups.COMBAT
	);
	@GenerateItem(GENERATED)
	Item DEMOLITIONIST_HELMET = registerAndGroup("demolitionist_helmet", SocWarsItem::new, new ExtendedItemSettings()
			.rarity(Rarity.UNCOMMON)
			.armourWithSetBonus(ModArmourMaterials.DEMOLITIONIST, EquipmentType.HELMET, ArmourSetBonuses.DEMOLITIONIST),
			ItemGroups.COMBAT
	);
	@GenerateItem(GENERATED)
	Item DEMOLITIONIST_CHESTPLATE = registerAndGroup("demolitionist_chestplate", SocWarsItem::new, new ExtendedItemSettings()
			.rarity(Rarity.UNCOMMON)
			.armourWithSetBonus(ModArmourMaterials.DEMOLITIONIST, EquipmentType.CHESTPLATE, ArmourSetBonuses.DEMOLITIONIST),
			ItemGroups.COMBAT
	);
	@GenerateItem(GENERATED)
	Item DEMOLITIONIST_LEGGINGS = registerAndGroup("demolitionist_leggings", SocWarsItem::new, new ExtendedItemSettings()
			.rarity(Rarity.UNCOMMON)
			.armourWithSetBonus(ModArmourMaterials.DEMOLITIONIST, EquipmentType.LEGGINGS, ArmourSetBonuses.DEMOLITIONIST),
			ItemGroups.COMBAT
	);
	@GenerateItem(GENERATED)
	Item DEMOLITIONIST_BOOTS = registerAndGroup("demolitionist_boots", SocWarsItem::new, new ExtendedItemSettings()
			.rarity(Rarity.UNCOMMON)
			.armourWithSetBonus(ModArmourMaterials.DEMOLITIONIST, EquipmentType.BOOTS, ArmourSetBonuses.DEMOLITIONIST),
			ItemGroups.COMBAT
	);
	@GenerateItem(GENERATED)
	Item STEADFAST_HELMET = registerAndGroup("steadfast_helmet", SocWarsItem::new, new ExtendedItemSettings()
			.rarity(Rarity.UNCOMMON)
			.armourWithSetBonus(ModArmourMaterials.STEADFAST, EquipmentType.HELMET, ArmourSetBonuses.STEADFAST),
			ItemGroups.COMBAT
	);
	@GenerateItem(GENERATED)
	Item STEADFAST_CHESTPLATE = registerAndGroup("steadfast_chestplate", SocWarsItem::new, new ExtendedItemSettings()
			.rarity(Rarity.UNCOMMON)
			.armourWithSetBonus(ModArmourMaterials.STEADFAST, EquipmentType.CHESTPLATE, ArmourSetBonuses.STEADFAST),
			ItemGroups.COMBAT
	);
	@GenerateItem(GENERATED)
	Item STEADFAST_LEGGINGS = registerAndGroup("steadfast_leggings", SocWarsItem::new, new ExtendedItemSettings()
			.rarity(Rarity.UNCOMMON)
			.armourWithSetBonus(ModArmourMaterials.STEADFAST, EquipmentType.LEGGINGS, ArmourSetBonuses.STEADFAST),
			ItemGroups.COMBAT
	);
	@GenerateItem(GENERATED)
	Item STEADFAST_BOOTS = registerAndGroup("steadfast_boots", SocWarsItem::new, new ExtendedItemSettings()
			.rarity(Rarity.UNCOMMON)
			.armourWithSetBonus(ModArmourMaterials.STEADFAST, EquipmentType.BOOTS, ArmourSetBonuses.STEADFAST),
			ItemGroups.COMBAT
	);
	@GenerateItem(GENERATED)
	Item GAMBLER_HELMET = registerAndGroup("gambler_helmet", SocWarsTickingItem::new, new ExtendedItemSettings()
			.rarity(Rarity.RARE)
			.armourWithoutAttributes(ModArmourMaterials.GAMBLER, EquipmentType.HELMET)
			.component(ModItemComponents.GAMBLER_ARMOUR, GamblerArmourComponent.DEFAULT),
			ItemGroups.COMBAT
	);
	@GenerateItem(GENERATED)
	Item GAMBLER_CHESTPLATE = registerAndGroup("gambler_chestplate", SocWarsTickingItem::new, new ExtendedItemSettings()
			.rarity(Rarity.RARE)
			.armourWithoutAttributes(ModArmourMaterials.GAMBLER, EquipmentType.CHESTPLATE)
			.component(ModItemComponents.GAMBLER_ARMOUR, GamblerArmourComponent.DEFAULT),
			ItemGroups.COMBAT
	);
	@GenerateItem(GENERATED)
	Item GAMBLER_LEGGINGS = registerAndGroup("gambler_leggings", SocWarsTickingItem::new, new ExtendedItemSettings()
			.rarity(Rarity.RARE)
			.armourWithoutAttributes(ModArmourMaterials.GAMBLER, EquipmentType.LEGGINGS)
			.component(ModItemComponents.GAMBLER_ARMOUR, GamblerArmourComponent.DEFAULT),
			ItemGroups.COMBAT
	);
	@GenerateItem(GENERATED)
	Item GAMBLER_BOOTS = registerAndGroup("gambler_boots", SocWarsTickingItem::new, new ExtendedItemSettings()
			.rarity(Rarity.RARE)
			.armourWithoutAttributes(ModArmourMaterials.GAMBLER, EquipmentType.BOOTS)
			.component(ModItemComponents.GAMBLER_ARMOUR, GamblerArmourComponent.DEFAULT),
			ItemGroups.COMBAT
	);
	@GenerateItem(GENERATED)
	Item GLASS_HELMET = registerAndGroup("glass_helmet", SocWarsItem::new, new ExtendedItemSettings()
			.rarity(Rarity.RARE)
			.armour(ModArmourMaterials.GLASS, EquipmentType.HELMET)
			.component(ModItemComponents.GLASS_ARMOUR, GlassArmourComponent.INSTANCE)
			.transparentArmour(),
			ItemGroups.COMBAT
	);
	@GenerateItem(GENERATED)
	Item GLASS_CHESTPLATE = registerAndGroup("glass_chestplate", SocWarsItem::new, new ExtendedItemSettings()
			.rarity(Rarity.RARE)
			.armour(ModArmourMaterials.GLASS, EquipmentType.CHESTPLATE)
			.component(ModItemComponents.GLASS_ARMOUR, GlassArmourComponent.INSTANCE)
			.transparentArmour(),
			ItemGroups.COMBAT
	);
	@GenerateItem(GENERATED)
	Item GLASS_LEGGINGS = registerAndGroup("glass_leggings", SocWarsItem::new, new ExtendedItemSettings()
			.rarity(Rarity.RARE)
			.armour(ModArmourMaterials.GLASS, EquipmentType.LEGGINGS)
			.component(ModItemComponents.GLASS_ARMOUR, GlassArmourComponent.INSTANCE)
			.transparentArmour(),
			ItemGroups.COMBAT
	);
	@GenerateItem(GENERATED)
	Item GLASS_BOOTS = registerAndGroup("glass_boots", SocWarsItem::new, new ExtendedItemSettings()
			.rarity(Rarity.RARE)
			.armour(ModArmourMaterials.GLASS, EquipmentType.BOOTS)
			.component(ModItemComponents.GLASS_ARMOUR, GlassArmourComponent.INSTANCE)
			.transparentArmour(),
			ItemGroups.COMBAT
	);
	@GenerateItem(GENERATED)
	Item ILLUSIONER_HELMET = registerAndGroup("illusioner_helmet", SocWarsItem::new, new ExtendedItemSettings()
			.rarity(Rarity.RARE)
			.armour(ModArmourMaterials.ILLUSIONER, EquipmentType.HELMET)
			.component(ModItemComponents.ILLUSIONER_ARMOUR, IllusionerArmourComponent.INSTANCE),
			ItemGroups.COMBAT
	);
	@GenerateItem(GENERATED)
	Item ILLUSIONER_CHESTPLATE = registerAndGroup("illusioner_chestplate", SocWarsItem::new, new ExtendedItemSettings()
			.rarity(Rarity.RARE)
			.armour(ModArmourMaterials.ILLUSIONER, EquipmentType.CHESTPLATE)
			.component(ModItemComponents.ILLUSIONER_ARMOUR, IllusionerArmourComponent.INSTANCE),
			ItemGroups.COMBAT
	);
	@GenerateItem(GENERATED)
	Item ILLUSIONER_LEGGINGS = registerAndGroup("illusioner_leggings", SocWarsItem::new, new ExtendedItemSettings()
			.rarity(Rarity.RARE)
			.armour(ModArmourMaterials.ILLUSIONER, EquipmentType.LEGGINGS)
			.component(ModItemComponents.ILLUSIONER_ARMOUR, IllusionerArmourComponent.INSTANCE),
			ItemGroups.COMBAT
	);
	@GenerateItem(GENERATED)
	Item ILLUSIONER_BOOTS = registerAndGroup("illusioner_boots", SocWarsItem::new, new ExtendedItemSettings()
			.rarity(Rarity.RARE)
			.armour(ModArmourMaterials.ILLUSIONER, EquipmentType.BOOTS)
			.component(ModItemComponents.ILLUSIONER_ARMOUR, IllusionerArmourComponent.INSTANCE),
			ItemGroups.COMBAT
	);
	@GenerateItem(GENERATED)
	Item CARTOON_HELMET = registerAndGroup("cartoon_helmet", SocWarsItem::new, new ExtendedItemSettings()
			.armour(ModArmourMaterials.CARTOON, EquipmentType.HELMET)
			.component(ModItemComponents.ARMOUR_HIT, (stack, wearer, world, source) -> {
				if (world.isClient) return true;
				final int random = world.random.nextBetween(1, 8);
				switch (random) {
					case 1 -> wearer.requestTeleport(wearer.getX(), wearer.getY() + 3d, wearer.getZ());
					case 2 -> wearer.addStatusEffect(new StatusEffectInstance(StatusEffects.ABSORPTION, -1, 0, false, false));
					case 3 -> world.playSound(null, wearer.getX(), wearer.getY(), wearer.getZ(), SoundEvents.ENTITY_ITEM_BREAK.value(), SoundCategory.PLAYERS);
					case 4 -> {
						final PlayerEntity other = world.getClosestPlayer(wearer.getX(), wearer.getY(), wearer.getZ(), 100f, entity -> entity != wearer && entity instanceof ServerPlayerEntity serverPlayer && serverPlayer.getGameMode().isSurvivalLike());
						if (other != null) {
							swapPositions(wearer, other);
						} else {
							randomTeleport(world, wearer, 10, 20, 5f);
						}
					}
				}

				return true;
			})
			.rarity(Rarity.RARE),
			ItemGroups.COMBAT
	);
	@GenerateItem(GENERATED)
	Item CARTOON_CHESTPLATE = registerAndGroup("cartoon_chestplate", SocWarsItem::new, new ExtendedItemSettings()
			.armour(ModArmourMaterials.CARTOON, EquipmentType.CHESTPLATE)
			.component(ModItemComponents.ARMOUR_HIT, (stack, wearer, world, source) -> {
				if (world.isClient) return true;
				final int random = world.random.nextBetween(1, 8);
				switch (random) {
					case 1 -> { return false; }
					case 2 -> {
						wearer.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 1, 4, false, true));
						SphereExplosion.explode(world, wearer.getPos(), 4.5f, 1.5f, 0.8f, 0.75f, true, wearer, null);
					}
					case 3 -> {
						iterateInPlane(wearer.getBlockPos(), 1, pos -> {
							if (world.getBlockState(pos).isIn(ModBlockTags.IMMUNE)) return;
							world.setBlockState(pos, Blocks.AIR.getDefaultState());
						});
						iterateInPlane(wearer.getBlockPos().down(), 1, pos -> {
							if (world.getBlockState(pos).isIn(ModBlockTags.IMMUNE)) return;
							world.setBlockState(pos, Blocks.SLIME_BLOCK.getDefaultState());
						});
					}
					case 4 -> wearer.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 2 * 20, 2, false, true));
				}

				return true;
			})
			.rarity(Rarity.RARE),
			ItemGroups.COMBAT
	);
	@GenerateItem(GENERATED)
	Item CARTOON_LEGGINGS = registerAndGroup("cartoon_leggings", SocWarsItem::new, new ExtendedItemSettings()
			.armour(ModArmourMaterials.CARTOON, EquipmentType.LEGGINGS)
			.component(ModItemComponents.ARMOUR_HIT, (stack, wearer, world, source) -> {
				if (world.isClient) return true;
				final int random = world.random.nextBetween(1, 8);
				switch (random) {
					case 1 -> wearer.addStatusEffect(new StatusEffectInstance(StatusEffects.JUMP_BOOST, 3 * 20, 2, false, true));
					case 2 -> spawnEntityWithVelocity(new BWFireballEntity(ModEntities.FIREBALL, world, wearer, Vec3d.ZERO, 3f, BWFireballEntity::fireballExplosion), (ServerWorld)world, wearer, 0.8f);
					case 3 -> rainPositions(world, wearer.getPos(), 150, 22f, 10f, 250f, pos -> {
						final CodEntity cod = new CodEntity(EntityType.COD, world);

						cod.setPosition(pos);
						world.spawnEntity(cod);
					});
					case 4 -> {
						final PlayerEntity player = world.getClosestPlayer(wearer.getX(), wearer.getY(), wearer.getZ(), 100f, entity -> entity != wearer);
						if (player != null) player.addStatusEffect(new StatusEffectInstance(StatusEffects.SPEED, 2 * 20, 9, false, false));
					}
				}

				return true;
			})
			.rarity(Rarity.RARE),
			ItemGroups.COMBAT
	);
	@GenerateItem(GENERATED)
	Item CARTOON_BOOTS = registerAndGroup("cartoon_boots", SocWarsItem::new, new ExtendedItemSettings()
			.armour(ModArmourMaterials.CARTOON, EquipmentType.BOOTS)
			.component(ModItemComponents.ARMOUR_HIT, (stack, wearer, world, source) -> {
				if (world.isClient) return true;
				final int random = world.random.nextBetween(1, 8);
				switch (random) {
					case 1 -> {
						final RavagerEntity ravager = new RavagerEntity(EntityType.RAVAGER, world);
						findRandomOpenPos(world, wearer.getPos(), 50, 20, 5f).ifPresentOrElse(ravager::setPosition, () -> ravager.setPosition(wearer.getPos()));
						copyTeam(world, ravager, wearer);
						world.spawnEntity(ravager);
					}
					case 2 -> wearer.giveOrDropStack(Items.PIGLIN_HEAD.getDefaultStack());
					case 3 -> {
						final BlockPos centre = wearer.getBlockPos();
						iterateInSphere(centre, 6f, 0f, pos -> {
							if (centre.isWithinDistance(pos, 5f) || world.getBlockState(pos).isIn(ModBlockTags.IMMUNE)) return;
							world.setBlockState(pos, Blocks.RESIN_BLOCK.getDefaultState());
						});
					}
					case 4 -> {
						wearer.addStatusEffect(new StatusEffectInstance(StatusEffects.ABSORPTION, 10 * 20, 3, false, true));
						wearer.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 10 * 20, 1, false, true));
						wearer.addStatusEffect(new StatusEffectInstance(StatusEffects.FIRE_RESISTANCE, 10 * 20, 0, false, true));
						wearer.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 10 * 20, 0, false, true));
					}
				}

				return true;
			})
			.rarity(Rarity.RARE),
			ItemGroups.COMBAT
	);
	@GenerateItem(GENERATED)
	Item CACTUS_HELMET = registerAndGroup("cactus_helmet", SocWarsItem::new, new ExtendedItemSettings()
			.armour(ModArmourMaterials.CACTUS, EquipmentType.HELMET)
			.component(ModItemComponents.CACTUS_ARMOUR)
			.rarity(Rarity.UNCOMMON),
			ItemGroups.COMBAT
	);
	@GenerateItem(GENERATED)
	Item CACTUS_CHESTPLATE = registerAndGroup("cactus_chestplate", SocWarsItem::new, new ExtendedItemSettings()
			.armour(ModArmourMaterials.CACTUS, EquipmentType.CHESTPLATE)
			.component(ModItemComponents.CACTUS_ARMOUR)
			.rarity(Rarity.UNCOMMON),
			ItemGroups.COMBAT
	);
	@GenerateItem(GENERATED)
	Item CACTUS_LEGGINGS = registerAndGroup("cactus_leggings", SocWarsItem::new, new ExtendedItemSettings()
			.armour(ModArmourMaterials.CACTUS, EquipmentType.LEGGINGS)
			.component(ModItemComponents.CACTUS_ARMOUR)
			.rarity(Rarity.UNCOMMON),
			ItemGroups.COMBAT
	);
	@GenerateItem(GENERATED)
	Item CACTUS_BOOTS = registerAndGroup("cactus_boots", SocWarsItem::new, new ExtendedItemSettings()
			.armour(ModArmourMaterials.CACTUS, EquipmentType.BOOTS)
			.component(ModItemComponents.CACTUS_ARMOUR)
			.rarity(Rarity.UNCOMMON),
			ItemGroups.COMBAT
	);
	@GenerateItem(GENERATED)
	Item SUMMONERS_GARB = registerAndGroup("summoners_garb", SocWarsItem::new, new ExtendedItemSettings()
			.armour(ModArmourMaterials.SUMMONERS_GARB, EquipmentType.CHESTPLATE)
			.component(ModItemComponents.ARMOUR_HIT, (stack, wearer, world, source) -> {
				if (world.isClient) return true;
				final int random = world.random.nextBetween(1, 8);
				switch (random) {
					case 1 -> {
						final RavagerEntity ravager = new RavagerEntity(EntityType.RAVAGER, world);
						findRandomOpenPos(world, wearer.getPos(), 50, 20, 5f).ifPresentOrElse(ravager::setPosition, () -> ravager.setPosition(wearer.getPos()));
						copyTeam(world, ravager, wearer);
						world.spawnEntity(ravager);
					}
					case 2 -> wearer.giveOrDropStack(Items.PIGLIN_HEAD.getDefaultStack());
					case 3 -> {
						final BlockPos centre = wearer.getBlockPos();
						iterateInSphere(centre, 6f, 0f, pos -> {
							if (centre.isWithinDistance(pos, 5f) || world.getBlockState(pos).isIn(ModBlockTags.IMMUNE)) return;
							world.setBlockState(pos, Blocks.RESIN_BLOCK.getDefaultState());
						});
					}
					case 4 -> {
						wearer.addStatusEffect(new StatusEffectInstance(StatusEffects.ABSORPTION, 10 * 20, 3, false, true));
						wearer.addStatusEffect(new StatusEffectInstance(StatusEffects.REGENERATION, 10 * 20, 1, false, true));
						wearer.addStatusEffect(new StatusEffectInstance(StatusEffects.FIRE_RESISTANCE, 10 * 20, 0, false, true));
						wearer.addStatusEffect(new StatusEffectInstance(StatusEffects.RESISTANCE, 10 * 20, 0, false, true));
					}
				}

				return true;
			})
			.rarity(Rarity.RARE),
			ItemGroups.COMBAT
	);
	//@GenerateItem(GENERATED) //TODO: ??
	//Item TRAINING_WEIGHTS = registerAndGroup("training_weights", TickingSocWarsItem::new, new ExtendedItemSettings()
	//		.armour(ModArmourMaterials.TRAINING_WEIGHTS, EquipmentType.BOOTS)
	//		.component(ModItemComponentsReworked.TRAINING_WEIGHTS, TrainingWeightsComponent.INSTANCE)
	//		.rarity(Rarity.UNCOMMON)
	//		.noComponentUpdateBob(),
	//		ItemGroups.COMBAT
	//);
	Item ENDER_STAFF = registerAndGroup("ender_staff", SocWarsItem::new, new ExtendedItemSettings()
			.staff((stack, world, user, holdTime) -> {
				final EnderPearlEntity pearl = new EnderPearlEntity(world, user, Items.ENDER_PEARL.getDefaultStack());
                pearl.setPosition(user.getEyePos());
                pearl.setVelocity(user.getRotationVector().multiply(holdTime * 1.5f + 0.5f));

                world.spawnEntity(pearl);
			}, 0.5f, 6)
			.rarity(Rarity.UNCOMMON),
			ItemGroups.TOOLS
	);
	Item WIND_STAFF = registerAndGroup("wind_staff", SocWarsItem::new, new ExtendedItemSettings()
			.staff((stack, world, user, holdTime) -> {
				final WindChargeEntity charge = new WindChargeEntity(EntityType.WIND_CHARGE, world) {
                    @Override
                    protected void createExplosion(Vec3d pos) {
                        this.getWorld().createExplosion(
                                this,
                                null,
                                new AdvancedExplosionBehavior(true, false, Optional.of(1.2f + holdTime * 0.3f), Registries.BLOCK.getOptional(BlockTags.BLOCKS_WIND_CHARGE_EXPLOSIONS).map(Function.identity())),
                                pos.getX(),
                                pos.getY(),
                                pos.getZ(),
                                1.2F,
                                false,
                                World.ExplosionSourceType.TRIGGER,
                                ParticleTypes.GUST_EMITTER_SMALL,
                                ParticleTypes.GUST_EMITTER_LARGE,
                                SoundEvents.ENTITY_WIND_CHARGE_WIND_BURST
                        );
                    }
                };
                charge.setPosition(user.getEyePos());
                charge.setVelocity(user.getRotationVector().multiply(holdTime * 1.5f + 0.5f));
                charge.setOwner(user);

                world.spawnEntity(charge);
			}, 0.5f, 12)
			.rarity(Rarity.UNCOMMON),
			ItemGroups.TOOLS
	);
	Item MOBBING_STAFF = registerAndGroup("mobbing_staff", SocWarsItem::new, new ExtendedItemSettings()
			.staff((stack, world, user, holdTime) -> {
				if (world instanceof ServerWorld serverWorld) {
                    final LivingEntity mob = randomHostileMob(serverWorld, user.getEyePos());
                    if (mob == null) return;

                    mob.setVelocity(user.getRotationVector().multiply(holdTime * 1.2f + 0.3f));
                    copyTeam(world, mob, user);
                    world.spawnEntity(mob);
                }
			}, 5f, 40)
			.rarity(Rarity.RARE),
			ItemGroups.COMBAT
	);
	Item LIGHTNING_STAFF = registerAndGroup("lightning_staff", SocWarsItem::new, new ExtendedItemSettings()
			.staff((stack, world, user, holdTime) -> {
				if (world.isClient) return;

				final Vec3d cachedPosition = new Vec3d(user.getEyePos().toVector3f());

				final AtomicDouble beginContext = new AtomicDouble(6d);
				final Vec3d cachedDirection = new Vec3d(user.getRotationVector().toVector3f());

				final long startTimeMod = world.getTime() % 2;

				Coroutines.getInstance().startCoroutine(new Coroutine<>(beginContext, context -> {
					final double d = context.getAndAdd(1.5d);

					if (d >= holdTime * 100d + 6d) return true;
					final Vec3d pos = cachedPosition.add(cachedDirection.getX() * d, cachedDirection.getY() * d - 0.009 * d * d, cachedDirection.getZ() * d);

					if (world.getTime() % 2 != startTimeMod) {
						final Entity lightning = new LightningEntity(EntityType.LIGHTNING_BOLT, world);
						lightning.setPosition(pos);
						((OwnableLightningAccess)lightning).socwars$setOwner(user);
						world.spawnEntity(lightning);
					}

					return !world.getBlockState(BlockPos.ofFloored(pos)).isAir();
				}));
			}, 1f, 50)
			.rarity(Rarity.RARE)
			.simpleTooltip(Text.translatable("tooltip.lightning_staff")),
			ItemGroups.COMBAT
	);
	Item BOOM_BOW = registerAndGroup("boom_bow", SocWarsItem::new, new ExtendedItemSettings()
			.rarity(Rarity.UNCOMMON)
			.bow(1.5f, 2.75f, ModEntities.BOOM_BOW_ARROW, 30),
			ItemGroups.COMBAT
	);
	Item MEGABOOM_BOW = registerAndGroup("megaboom_bow", SocWarsItem::new, new ExtendedItemSettings()
			.rarity(Rarity.RARE)
			.bow(2f, 2.25f, ModEntities.MEGABOOM_BOW_ARROW, 15),
			ItemGroups.COMBAT
	);
	Item FALCON_BOW = registerAndGroup("falcon_bow", SocWarsItem::new, new ExtendedItemSettings()
			.rarity(Rarity.EPIC)
			.bow(0.75f, 4f, ModEntities.FALCON_BOW_ARROW, 15),
			ItemGroups.COMBAT
	);
	Item HEATER_BOW = registerAndGroup("heater_bow", SocWarsItem::new, new ExtendedItemSettings()
			.rarity(Rarity.UNCOMMON)
			.bow(1f, 3f, ModEntities.HEATER_BOW_ARROW, 50),
			ItemGroups.COMBAT
	);
	Item CHORUS_BOW = registerAndGroup("chorus_bow", SocWarsItem::new, new ExtendedItemSettings()
			.rarity(Rarity.RARE)
			.bow(0.9f, 3.5f, ModEntities.CHORUS_BOW_ARROW, 75),
			ItemGroups.COMBAT
	);
	Item CATASTROPHE_BOW = registerAndGroup("catastrophe_bow", SocWarsItem::new, new ExtendedItemSettings()
			.rarity(Rarity.EPIC)
			.bow(3f, 6f, ModEntities.CATASTROPHE_BOW_ARROW, 10, 150)
			.itemFinishUse((stack, world, user) -> SphereExplosion.explode(world, user.getPos(), 7f, 1.5f, 12f, 3f, true, null, ModDamageTypes.CATASTROPHE_BOW_BACKFIRE)),
			ItemGroups.COMBAT
	);
	Item ANTI_GRAVITY_BOW = registerAndGroup("anti_gravity_bow", SocWarsItem::new, new ExtendedItemSettings()
			.rarity(Rarity.EPIC)
			.bow(0.35f, 1f, ModEntities.ANTI_GRAVITY_BOW_ARROW, 100),
			ItemGroups.COMBAT
	);
	Item UNSTOPPABLE_BOW = registerAndGroup("unstoppable_bow", SocWarsItem::new, new ExtendedItemSettings()
			.rarity(Rarity.EPIC)
			.bow(1.2f, 4f, ModEntities.UNSTOPPABLE_BOW_ARROW, 60)
			.simpleTooltip(Text.translatable("tooltip.unstoppable_bow")),
			ItemGroups.COMBAT
	);
	Item SEEKING_BOW = registerAndGroup("seeking_bow", SocWarsItem::new, new ExtendedItemSettings()
			.rarity(Rarity.UNCOMMON)
			.bow(00.5f, 3.5f, ModEntities.SEEKING_BOW_ARROW, 500)
			.attributeModifiers(new AttributeModifiersComponent(List.of(
					new AttributeModifiersComponent.Entry(EntityAttributes.MOVEMENT_SPEED, new EntityAttributeModifier(Identifier.of(SocWars.MOD_ID, "seeking_stick_speed"), 0.05d, EntityAttributeModifier.Operation.ADD_VALUE), AttributeModifierSlot.MAINHAND, AttributeModifiersComponent.Display.getHidden())
			))),
			ItemGroups.COMBAT
	);
	@GenerateItem(GENERATED)
	Item PILOT_HELMET = registerAndGroup("pilot_helmet", SocWarsTickingItem::new, new ExtendedItemSettings()
			.rarity(Rarity.RARE)
			.armour(ModArmourMaterials.PILOT_HELMET, EquipmentType.HELMET)
			.itemTick((stack, world, entity, slot) -> {
				if (slot == EquipmentSlot.HEAD && entity instanceof LivingEntity livingEntity) {
					livingEntity.addStatusEffect(new StatusEffectInstance(ModEffects.FLIGHT, 10));
				}
			})
			.maxDamage(5),
			ItemGroups.COMBAT
	);
	@GenerateItem(GENERATED)
	Item DEATH_NOTE = registerAndGroup("death_note", SocWarsItem::new, new ExtendedItemSettings()
			.rarity(ExtendedRarity.MYTHIC)
			.itemUse((world, user, hand) -> {
				user.setCurrentHand(Hand.MAIN_HAND);
				if (user instanceof ServerPlayerEntity serverUser) {
					ServerPlayNetworking.send(serverUser, new OpenDeathNoteScreenPayload(DeathNoteState.getNames((ServerWorld)world)));
				}
				return ActionResult.SUCCESS;
			})
	);
	@GenerateItem(GENERATED)
	Item GOBLIN_SPAWN_EGG = registerAndGroup("goblin_spawn_egg", SocWarsItem::new, new ExtendedItemSettings()
			.rarity(Rarity.RARE)
			.itemUseOnBlock((world, user, hand, state, pos, face) -> {
				final ZombieEntity goblin = new ZombieEntity(world);
				goblin.setPosition(pos.offset(face).toBottomCenterPos());

				goblin.setBaby(true);
				copyTeam(world, goblin, user);
				goblin.setCustomName(Text.translatable("entity.goblin", user.getDisplayName()));

				goblin.equipStack(EquipmentSlot.HEAD, new ItemStack(Items.NETHERITE_HELMET));
				goblin.equipStack(EquipmentSlot.CHEST, new ItemStack(Items.NETHERITE_CHESTPLATE));
				goblin.equipStack(EquipmentSlot.LEGS, new ItemStack(Items.NETHERITE_LEGGINGS));
				goblin.equipStack(EquipmentSlot.FEET, new ItemStack(Items.NETHERITE_BOOTS));

				final List<Item> swords = world.getRegistryManager()
						.getOrThrow(RegistryKeys.ITEM)
						.getOptional(ModItemTags.SWORDS)
						.map(RegistryEntryList.ListBacked::stream)
						.orElseGet(Stream::empty)
						.map(RegistryEntry::value)
						.collect(Collectors.toList());
				swords.add(Items.NETHERITE_SWORD);
				goblin.equipStack(EquipmentSlot.MAINHAND, new ItemStack(getRandomElement(swords, world.random)));

				world.spawnEntity(goblin);

				user.getStackInHand(hand).decrementUnlessCreative(1, user);

				return ActionResult.SUCCESS;
			})
			.simpleTooltip(Text.translatable("tooltip.goblin_spawn_egg")),
			ItemGroups.SPAWN_EGGS
	);
	@GenerateItem(GENERATED)
	Item THESE_HANDS = registerAndGroup("these_hands", SocWarsItem::new, new ExtendedItemSettings()
			.rarity(Rarity.EPIC)
			.sword(ToolMaterials.BASE, 7f, -2f)
			.noHeldItemRendering()
			.renderBothHands()
			.defaultArmPose(ServerArmPose.EMPTY)
			.maxDamage(10000)
			.simpleTooltip(Text.translatable("tooltip.these_hands")),
			ItemGroups.COMBAT
	);
	Item KNOCKBACK_STICK = registerAndGroup("knockback_stick", SocWarsItem::new, new ExtendedItemSettings()
			.enchantmentGlint()
			.itemHit((stack, target, attacker) -> {
				final Vec3d velocity = attacker.getRotationVector().multiply(1.5f, 0.3f, 1.5f).add(0d, 0.2d, 0d);
				applyKnockback(target, velocity);
				stack.damage(1, attacker, attacker.getActiveHand());
			})
			.simpleTooltip(Text.translatable("tooltip.knockback_stick"))
			.maxDamage(50)
			.rarity(Rarity.RARE),
			ItemGroups.COMBAT
	);
	Item TRUE_KNOCKBACK_STICK = registerAndGroup("true_knockback_stick", SocWarsItem::new, new ExtendedItemSettings()
			.enchantmentGlint()
			.itemHit((stack, target, attacker) -> {
				final Vec3d velocity = attacker.getRotationVector().multiply(10f, 4f, 10f).add(0d, 0.8d, 0d);
				applyKnockback(target, velocity);
				stack.damage(1, attacker, attacker.getActiveHand());
			})
			.simpleTooltip(Text.translatable("tooltip.true_knockback_stick"))
			.maxDamage(1)
			.rarity(ExtendedRarity.LEGENDARY),
			ItemGroups.COMBAT
	);
	@GenerateItem(HANDHELD)
	Item POOL_CUE = registerAndGroup("pool_cue", SocWarsItem::new, new ExtendedItemSettings()
			.itemHit((stack, target, attacker) -> {
				final double speed = attacker.getVelocity().length() * 5d + 0.2d; //Hopefully this gets it into a range of roughly 0-1 for the sake of the next line's comprehensibility
				final Vec3d velocity = randomRoundCentredVec3d(attacker.getRandom(), 2d, 0.2d, 2d).add(0d, 0.3d, 0d).multiply(speed);
				applyKnockback(target, velocity);
				stack.damage(1, attacker, attacker.getActiveHand());
			})
			.simpleTooltip(Text.translatable("tooltip.pool_cue"))
			.maxDamage(20)
			.rarity(Rarity.RARE),
			ItemGroups.COMBAT
	);
	@GenerateItem(HANDHELD)
	Item PORTAFORT = registerAndGroup("portafort", SocWarsItem::new, new ExtendedItemSettings()
			.itemUseOnBlock((world, user, hand, state, pos, face) -> {
				if (world instanceof ServerWorld serverWorld) {
					placePortafort(serverWorld, user, pos, face);
				}
				user.getStackInHand(hand).decrementUnlessCreative(1, user);

				return ActionResult.SUCCESS;
			})
			.simpleTooltip(Text.translatable("tooltip.portafort")),
			ItemGroups.TOOLS
	);
	@GenerateItem(GENERATED)
	Item SHELLSTORM = registerAndGroup("shellstorm", SocWarsItem::new, new ExtendedItemSettings()
			.itemUse((world, user, hand) -> {
				final Vec3d origin = user.getPos().add(0d, 5d, 0d);
				for (int i = 0; i < 100; i++) {
					final Vec3d pos = origin.add(randomSquareCentredVec3d(world.random, 5d));
					world.spawnEntity(new RedShellEntity(world, pos, user));
				}

				user.getStackInHand(hand).decrementUnlessCreative(1, user);
				return ActionResult.SUCCESS;
			})
			.rarity(ExtendedRarity.LEGENDARY),
			ItemGroups.COMBAT
	);
	@GenerateItem(HANDHELD)
	Item BAN_HAMMER = registerAndGroup("ban_hammer", SocWarsItem::new, new ExtendedItemSettings()
			.itemHit((stack, target, attacker) -> {
				if (target instanceof ServerPlayerEntity serverPlayer) {
					serverPlayer.networkHandler.disconnect(Text.translatable("message.ban_hammer"));
					if (attacker instanceof PlayerEntity playerAttacker) stack.damage(1, playerAttacker);
				}
			})
			.sword(ToolMaterials.BASE, 9, -2f)
			.rarity(Rarity.EPIC)
			.maxDamage(1)
			.simpleTooltip(Text.translatable("tooltip.ban_hammer")),
			ItemGroups.COMBAT
	);
	@GenerateItem(GENERATED)
	Item WIND_SUPERCHARGE = registerAndGroup("wind_supercharge", SocWarsItem::new, new ExtendedItemSettings()
			.itemUse((world, user, hand) -> {
				final WindChargeEntity entity = new WindChargeEntity(user, world, user.getX(), user.getEyeY(), user.getZ()) {
					@Override
					protected void createExplosion(Vec3d pos) {
						this.getWorld().createExplosion(
								this,
								null,
								new AdvancedExplosionBehavior(true, false, Optional.of(20f), Registries.BLOCK.getOptional(BlockTags.BLOCKS_WIND_CHARGE_EXPLOSIONS).map(Function.identity())),
								pos.getX(),
								pos.getY(),
								pos.getZ(),
								10f,
								false,
								World.ExplosionSourceType.TRIGGER,
								ParticleTypes.GUST_EMITTER_SMALL,
								ParticleTypes.GUST_EMITTER_LARGE,
								SoundEvents.ENTITY_WIND_CHARGE_WIND_BURST
						);
					}
				};

				entity.setVelocity(user.getRotationVector().multiply(3f));

				world.spawnEntity(entity);

				user.getStackInHand(hand).decrementUnlessCreative(1, user);
				return ActionResult.SUCCESS;
			})
			.rarity(Rarity.EPIC),
			ItemGroups.COMBAT
	);
	Item LASER_DRILL = registerAndGroup("laser_drill", SocWarsItem::new, new ExtendedItemSettings()
			.creativeMining(false)
			.itemPostMine((stack, world, state, pos, miner) -> {
				int damage = (int) Math.ceil(state.getHardness(world, pos));
				if (damage < 0) damage = 500; //Did not expect it to heal itself when you break bedrock
				stack.damage(damage, miner, EquipmentSlot.MAINHAND);
				return true;
			})
			.simpleTooltip(Text.translatable("tooltip.laser_drill"))
			.maxDamage(5000)
			.rarity(Rarity.EPIC),
			ItemGroups.TOOLS
	);
	@GenerateItem(HANDHELD)
	Item UNSWORD = registerAndGroup("unsword", SocWarsItem::new, new ExtendedItemSettings()
			.itemHit((stack, target, attacker) -> {
				if (!(target.getWorld() instanceof ServerWorld serverWorld)) return;

				final int damage = (target.getArmor() >> 2) - 2;

				if (damage >= 0) {
					if (attacker instanceof PlayerEntity playerEntity) stack.damage(damage, playerEntity, Hand.MAIN_HAND);
					target.damage(serverWorld, damageSource(serverWorld, ModDamageTypes.UNSWORD, attacker), damage);
				} else {
					if (attacker instanceof PlayerEntity) stack.setDamage(stack.getDamage() + damage);
					target.heal(-damage);
				}
			})
			.maxDamage(850)
			.rarity(Rarity.EPIC)
			.simpleTooltip(Text.translatable("tooltip.unsword")),
			ItemGroups.TOOLS
	);
	@GenerateItem(HANDHELD)
	Item GUARDIAN_FAIRY = registerAndGroup("guardian_fairy", SocWarsItem::new, new ExtendedItemSettings()
			.fullDeathProtection(1f, DeathProtectionComponent.TOTEM_OF_UNDYING)
			.maxCount(1)
			.rarity(Rarity.RARE),
			ItemGroups.COMBAT
	);
	Item OMNIBLOCK = registerAndGroup("omniblock", SocWarsItem::new, new ExtendedItemSettings()
			.rarity(ExtendedRarity.LEGENDARY)
			.bow(1.2f, 3f, EntityType.ARROW, 1, true)
			.multiTool(ToolMaterials.OMNI, 4f, -1f, 3f)
			.itemUse(ItemUseComponent.withPriority((world, user, hand) -> {
				final ItemStack stack = user.getStackInHand(hand);
				if (user.isSneaking()) {
					stack.set(ModItemComponents.USE_ACTION, UseAction.BOW);
					stack.set(ModItemComponents.USE_TIME, 72000);
				} else {
					stack.set(ModItemComponents.USE_ACTION, UseAction.EAT);
					stack.set(ModItemComponents.USE_TIME, ConsumableComponents.FOOD.getConsumeTicks());
				}

				return ActionResult.PASS;
			}, -1))
			.itemUseOnBlock((world, user, hand, state, pos, face) -> {
				final ItemStack stack = user.getStackInHand(hand);
				final Consumer<BlockPos> placeFunction = user.isSneaking() ?
					blockPos -> {
							stack.damage(300, user);
							TntBlock.primeTnt(world, blockPos, user);
					}:
					blockPos -> {
							world.setBlockState(blockPos, ModBlocks.OMNIBLOCK.getDefaultState().with(DAMAGE, (int)(stack.getOrDefault(DataComponentTypes.DAMAGE, 0) / Omniblock.DAMAGE_CONVERSION_FACTOR)));
							stack.decrementUnlessCreative(1, user);
					};

				if (state.isReplaceable()) {
					placeFunction.accept(pos);
					return ActionResult.SUCCESS_SERVER;
				}

				final BlockPos offset = pos.offset(face);
				if (world.getBlockState(offset).isReplaceable()) {
					placeFunction.accept(offset);
					return ActionResult.SUCCESS_SERVER;
				}

				return ActionResult.FAIL;
			})
			.food(new FoodComponent(10, 10f, true), ModConsumeEffects.DIAMOND_APPLE)
			.itemFinishUse((stack, world, user) -> {
				if (!user.isSneaking()) {
					stack.damage(150, user, user.getActiveHand());
					stack.decrementUnlessCreative(-1, user);
					if (user instanceof PlayerEntity player) player.getItemCooldownManager().set(stack, 10 * 20);
				}
			})
			.multiArmour(ModArmourMaterials.OMNI, EquipmentType.HELMET, EquipmentType.BOOTS, EquipmentType.LEGGINGS, EquipmentType.CHESTPLATE)
			.component(ModItemComponents.CAN_CONDITIONALLY_CONSUME, entity -> !entity.isSneaking())
			.simpleTooltip(Text.translatable("tooltip.omniblock")),
			ModItemGroups.BLOCKS_KEY,
			ItemGroups.COMBAT,
			ItemGroups.TOOLS,
			ItemGroups.BUILDING_BLOCKS
	);
	@GenerateItem(HANDHELD)
	Item DECOY_GLOVE = registerAndGroup("decoy_glove", SocWarsItem::new, new ExtendedItemSettings()
			.maxCount(1)
			.itemUse((world, user, hand) -> {
				user.getStackInHand(hand).decrementUnlessCreative(1, user);

				if (user instanceof ServerPlayerEntity serverPlayer) {
					DecoyEntity.spawnFromPlayer(serverPlayer, false);
				}

				return ActionResult.SUCCESS;
			})
			.simpleTooltip(Text.translatable("tooltip.decoy_glove"))
			.rarity(Rarity.UNCOMMON),
			ItemGroups.COMBAT
	);
	@GenerateItem(HANDHELD)
	Item DECOY_GLOVE_MK2 = registerAndGroup("decoy_glove_mk2", SocWarsItem::new, new ExtendedItemSettings()
			.maxCount(1)
			.itemUse((world, user, hand) -> {
				user.getStackInHand(hand).decrementUnlessCreative(1, user);

				if (user instanceof ServerPlayerEntity serverPlayer) {
					DecoyEntity.spawnFromPlayer(serverPlayer, true);
				}

				return ActionResult.SUCCESS;
			})
			.rarity(Rarity.RARE),
			ItemGroups.COMBAT
	);
	@GenerateItem(GENERATED)
	Item CALTROPS = registerAndGroup("caltrops", SocWarsItem::new, new ExtendedItemSettings()
			.maxCount(64)
			.throwable(CaltropEntity::new, 0.35f)
			.rarity(Rarity.UNCOMMON),
			ItemGroups.COMBAT
	);
	Item SONIC_CHARGER = registerAndGroup("sonic_charger", SocWarsItem::new, new ExtendedItemSettings()
			.maxDamage(34)
			.rarity(Rarity.RARE)
			.itemUse((world, user, hand) -> {
				if (world instanceof ServerWorld serverWorld) {
					final boolean success = shootEntity(user, hand, 2, 6, 3 * 20, 15 * 20, entity -> {
						entity.damage(serverWorld, damageSource(world, DamageTypes.SONIC_BOOM, user), 10f); //Currently matches vanilla but we shall see about balance
					});

					world.playSound(null, user.getBlockPos(), SoundEvents.ENTITY_WARDEN_SONIC_BOOM, SoundCategory.PLAYERS, 3f, 1f);

					final Vec3d origin = user.getPos().add(user.getRotationVector(0.0F, user.getYaw() + (user.getMainArm() == Arm.RIGHT ^! (hand == Hand.MAIN_HAND) ? 80 : -80)).multiply(0.5)); //I love that xnor so much for no reason
					final Vec3d destination = user.getEyePos().add(user.getRotationVector().multiply(15f));

					final Vec3d direction = destination.subtract(origin).normalize();

					for (Vec3d pos = origin; pos.squaredDistanceTo(origin) < 20d * 20d; pos = pos.add(direction)) {
						serverWorld.spawnParticles(ParticleTypes.SONIC_BOOM, pos.x, pos.y, pos.z, 1, 0.0, 0.0, 0.0, 0.0);
					}
				}

				return ActionResult.SUCCESS;
			})
			.simpleTooltip(Text.translatable("tooltip.sonic_charger")),
			ItemGroups.COMBAT
	);
	Item INFINITY_POTATO = registerAndGroup("infinity_potato", SocWarsTickingItem::new, new ExtendedItemSettings()
			.rarity(ExtendedRarity.LEGENDARY)
			.itemTick((stack, world, entity, slot) -> {
				if (slot != null && slot.getType() == EquipmentSlot.Type.HAND && entity instanceof PlayerEntity player) player.giveOrDropStack(new ItemStack(Items.POTATO, stack.getCount()));
			})
			.simpleTooltip(Text.translatable("tooltip.infinity_potato"))
			.enchantmentGlint(),
			ItemGroups.FOOD_AND_DRINK
	);
	@GenerateItem(HANDHELD)
	Item REINVENTORUM_WAND = registerAndGroup("reinventorium_wand", SocWarsItem::new, new ExtendedItemSettings()
			.component(ModItemComponents.REINVENTORIUM_WAND, new ReinventoriumWandComponent(150f))
			.rarity(Rarity.EPIC)
			.maxDamage(2),
			ItemGroups.TOOLS
	);
	@GenerateItem(HANDHELD)
	Item DIMENSION_BREAKER = registerAndGroup("dimension_breaker", SocWarsItem::new, new ExtendedItemSettings()
			.itemUse((world, user, hand) -> { //TODO: Move this to the ModItemFunctions class
				final List<ServerPlayerEntity> players = getPlayersInRangeOrGame(user, 150f).stream().filter(player -> player.getGameMode().isSurvivalLike()).collect(Collectors.toList());
				if (players.size() < 2) return ActionResult.FAIL;

				user.getStackInHand(hand).decrementUnlessCreative(1, user);

				Collections.shuffle(players);

				final Vec3d firstDestination = players.getFirst().getPos();
				for (int i = 0; i < players.size() - 1; i++) {
					final Vec3d destination = players.get((i + 1) % players.size()).getPos();
					players.get(i).requestTeleport(destination.x, destination.y, destination.z);
				}
				players.getLast().requestTeleport(firstDestination.x, firstDestination.y, firstDestination.z);

				if (user.isSneaking()) Collections.shuffle(players);

				final ServerPlayerEntity firstPlayer = players.getFirst();
				final Vec3d firstVelocity = firstPlayer.getVelocity();
				final float firstYaw = firstPlayer.getYaw();
				final float firstPitch = firstPlayer.getPitch();
				for (int i = 0; i < players.size(); i++) {
					final ServerPlayerEntity givingPlayer = players.get((i + 1) % players.size());
					final ServerPlayerEntity receivingPlayer = players.get(i);

					final Vec3d givingVelocity = givingPlayer.getVelocity();

					receivingPlayer.setVelocity(givingVelocity);
					receivingPlayer.setAngles(givingPlayer.getYaw(), givingPlayer.getPitch());
					ServerPlayNetworking.send(receivingPlayer, new SetVelocityAndAnglesPayload(givingVelocity, givingPlayer.getYaw(), givingPlayer.getPitch()));
				}
				final ServerPlayerEntity lastPlayer = players.getLast();
				lastPlayer.setVelocity(firstVelocity);
				ServerPlayNetworking.send(lastPlayer, new SetVelocityAndAnglesPayload(firstVelocity, firstYaw, firstPitch));

				return ActionResult.SUCCESS;
			})
			.rarity(Rarity.EPIC)
			.maxDamage(2),
			ItemGroups.TOOLS
	);
	@GenerateItem(GENERATED)
	Item SPINACH_CAN = registerAndGroup("spinach_can", SocWarsItem::new, new ExtendedItemSettings()
			.foodWithPotionTooltip(new FoodComponent(1, 6, true), ModConsumeEffects.SPINACH_CAN)
			.rarity(Rarity.RARE),
			ItemGroups.FOOD_AND_DRINK
	);



	Item DEPOSITABLE_CHEST = registerAndGroup("depositable_chest", DepositableChestBlockItem::new, new ExtendedItemSettings(),
			ModItemGroups.MAP_MAKING_TOOLS_KEY
	);
	Item DEPOSITABLE_ENDER_CHEST = registerAndGroup("depositable_ender_chest", DepositableEnderChestBlockItem::new, new ExtendedItemSettings(),
			ModItemGroups.MAP_MAKING_TOOLS_KEY
	);
	List<Item> CHEST_PLACEHOLDERS = mapFromRange(0, 4, i -> registerAndGroup("chest_placeholder_tier_" + i, settings -> new TierBlockItem(CHEST_PLACEHOLDER, settings, i), new ExtendedItemSettings(),
			ModItemGroups.MAP_MAKING_TOOLS_KEY)
	);
	Map<DyeColourWithEmpty, Item> MANY_BEDS_BLOCKS = Arrays.stream(DyeColourWithEmpty.values()).filter(DyeColourWithEmpty::isPresent).collect(Collectors.toMap(Function.identity(), colour -> registerAndGroup("many_beds_block_" + colour.asString(), settings -> new ColourStateBlockItem(MANY_BEDS_BLOCK, settings, colour), new ExtendedItemSettings(),
			ModItemGroups.BLOCKS_KEY))
	);







	static void initialise() {}

	static Item register(String name, Function<Item.Settings, Item> itemFactory, Item.Settings settings) {
		// Create the item key.
		final RegistryKey<Item> itemKey = RegistryKey.of(RegistryKeys.ITEM, Identifier.of(SocWars.MOD_ID, name));

		// Create the item instance.
		final Item item = itemFactory.apply(settings.registryKey(itemKey));

		// Register the item.
		Registry.register(Registries.ITEM, itemKey, item);

		return item;
	}













	//region Garbage section filled with all the code that I don't want to think about for now
	enum ReplaceMode {
		PRESENT,
		NOT_LEATHER
	}

	static void modifyEquipment(LivingEntity target, LivingEntity attacker, ReplaceMode replaceMode, ModifyEquipmentFunction armourFunction, ModifyEquipmentFunction handFunction) {
		final ArrayList<EquipmentSlot> armour = new ArrayList<>();
		for (EquipmentSlot slot : ARMOUR_SLOTS) {
			if (replaceMode == ReplaceMode.PRESENT ? target.hasStackEquipped(slot) : target.getEquippedStack(slot).getItem() != leatherArmour(slot)) { //Maybe lambda-ify this
				armour.add(slot);
			}
		}

		if (!armour.isEmpty() || target.getStackInHand(Hand.MAIN_HAND) != ItemStack.EMPTY) {
			target.playSound(SoundEvents.ENTITY_ITEM_BREAK.value());
			attacker.playSound(SoundEvents.ENTITY_ITEM_BREAK.value());

			attacker.getStackInHand(Hand.MAIN_HAND).decrementUnlessCreative(1, attacker);
		}

		if (!armour.isEmpty()) {
			armourFunction.modifyEquipment(target, armour.get(target.getWorld().random.nextBetween(0, armour.size() - 1)));
		} else {
			handFunction.modifyEquipment(target, null);
		}
	}

	@SuppressWarnings("SameParameterValue")
	private static boolean shootEntity(PlayerEntity user, Hand hand, int missDamage, int hitDamage, int missCooldown, int hitCooldown, Consumer<LivingEntity> effect) {
		final EntityHitResult hit = ProjectileUtil.raycast(
				user,
				user.getEyePos(),
				user.getEyePos().add(user.getRotationVector().multiply(250d)),
				user.getBoundingBox().stretch(user.getRotationVector().multiply(250d)),
				entity -> entity instanceof LivingEntity,
				15f * 15f
		);

		final ItemStack stack = user.getStackInHand(hand);

		if (hit == null) {
			stack.damage(missDamage, user, hand);
			user.getItemCooldownManager().set(user.getStackInHand(hand), missCooldown);
			return false;
		} else {
			stack.damage(hitDamage, user, hand);
			user.getItemCooldownManager().set(user.getStackInHand(hand), hitCooldown);

			effect.accept((LivingEntity)hit.getEntity()); //I hereby declare this cast safe because I already filter for living entities
			return true;
		}
	}

	private static void dash(PlayerEntity user, Hand hand, float strength) {
		final float pitchClosenessToHorizontal = 1f - Math.abs(user.getPitch() / 90f);
		final float pitchStrength = pitchClosenessToHorizontal * 0.5f + 0.5f;
		final float dashStrength = (float)Math.sqrt(pitchStrength) * (user.isOnGround() ? 2f : 0.75f) * strength;

		user.addVelocity(user.getRotationVector().multiply(dashStrength));

		user.getStackInHand(hand).damage(Math.round(pitchStrength * 10), user, hand);
	}

	private static BlockPos shootScroll(World world, PlayerEntity user, Hand hand, Consumer<BlockPos> blockPosConsumer) {
		final BlockHitResult hit = world.raycast(new RaycastContext(user.getEyePos(), user.getEyePos().add(user.getRotationVector().multiply(25f)), RaycastContext.ShapeType.OUTLINE, RaycastContext.FluidHandling.ANY, user));
		final ItemStack stack = user.getStackInHand(hand);

		if (hit != null && !world.isAir(hit.getBlockPos())) {
			iterateInSphere(hit.getBlockPos(), 4.5f, 0f, blockPosConsumer);
			stack.damage(3, user, hand);
		}

		stack.damage(1, user, hand);

		return mapIfNotNull(hit, BlockHitResult::getBlockPos);
	}

	private static void giveItem(PlayerEntity user, ItemStack item, Hand hand) {
		if (user.getStackInHand(hand).isEmpty()) {
			user.setStackInHand(hand, item);
		} else {
			user.giveItemStack(item);
		}
	}

	static boolean canCreativelyMine(PlayerEntity player, BlockPos blockPos) {
		final Boolean creativeMining = Objects.requireNonNull(player).getMainHandStack().get(ModItemComponents.CREATIVE_MINING);
		return creativeMining != null && (creativeMining || !player.getWorld().getBlockState(blockPos).isIn(ModBlockTags.SURVIVAL_CREATIVE_MINING_IMMUNE));
	}
	//endregion
}
