package com.soc.entities.util;

import com.soc.SocWars;
import com.soc.entities.*;
import com.soc.game.manager.bedwars.ShopType;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.SpawnGroup;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Identifier;

public interface ModEntities {
	static void initialise() {}

    EntityType<BWFireballEntity> FIREBALL = ModEntities.registerType(Identifier.of(SocWars.MOD_ID, "fireball"), EntityType.Builder.<BWFireballEntity>create((type, world) -> new BWFireballEntity(type, world, 4f, BWFireballEntity::fireballExplosion), SpawnGroup.MISC)
            .dropsNothing()
            .dimensions(0.25f, 0.25f)
            .maxTrackingRange(4)
            .trackingTickInterval(1)
    );
    EntityType<BWFireballEntity> WATERBALL = ModEntities.registerType(Identifier.of(SocWars.MOD_ID, "waterball"), EntityType.Builder.<BWFireballEntity>create((type, world) -> new BWFireballEntity(type, world, 0f, BWFireballEntity::waterballExplosion), SpawnGroup.MISC)
            .dropsNothing()
            .dimensions(0.25f, 0.25f)
            .maxTrackingRange(4)
            .trackingTickInterval(1)
    );
    EntityType<BWFireballEntity> SNAIL_FIREBALL = ModEntities.registerType(Identifier.of(SocWars.MOD_ID, "snail_fireball"), EntityType.Builder.<BWFireballEntity>create((type, world) -> new BWFireballEntity(type, world, 20f, BWFireballEntity::snailExplosion), SpawnGroup.MISC)
            .dropsNothing()
            .dimensions(0.25f, 0.25f)
            .maxTrackingRange(4)
            .trackingTickInterval(1)
    );
    EntityType<BWFireballEntity> LIGHTNING_ORB = ModEntities.registerType(Identifier.of(SocWars.MOD_ID, "lighting_orb"), EntityType.Builder.<BWFireballEntity>create((type, world) -> new BWFireballEntity(type, world, 0f, BWFireballEntity::lightningOrbExplosion), SpawnGroup.MISC)
            .dropsNothing()
            .dimensions(0.25f, 0.25f)
            .maxTrackingRange(4)
            .trackingTickInterval(1)
    );
    EntityType<BigTntEntity> NUCLEAR_BOMB = ModEntities.registerType(Identifier.of(SocWars.MOD_ID, "nuclear_bomb"), EntityType.Builder.<BigTntEntity>create((type, world) -> new BigTntEntity(type, world, BigTntEntity.BigTntType.NUCLEAR), SpawnGroup.MISC)
            .dropsNothing()
            .makeFireImmune()
            .dimensions(0.98f, 0.98f)
            .maxTrackingRange(10)
            .trackingTickInterval(10)
    );
    EntityType<BigTntEntity> HYDROGEN_BOMB = ModEntities.registerType(Identifier.of(SocWars.MOD_ID, "hydrogen_bomb"), EntityType.Builder.<BigTntEntity>create((type, world) -> new BigTntEntity(type, world, BigTntEntity.BigTntType.HYDROGEN), SpawnGroup.MISC)
            .dropsNothing()
            .makeFireImmune()
            .dimensions(0.98f, 0.98f)
            .maxTrackingRange(10)
            .trackingTickInterval(10)
    );
    EntityType<BigTntEntity> DOOM = ModEntities.registerType(Identifier.of(SocWars.MOD_ID, "doom"), EntityType.Builder.<BigTntEntity>create((type, world) -> new BigTntEntity(type, world, BigTntEntity.BigTntType.DOOM), SpawnGroup.MISC)
            .dropsNothing()
            .makeFireImmune()
            .dimensions(0.98f, 0.98f)
            .maxTrackingRange(10)
            .trackingTickInterval(10)
    );
    EntityType<EnderBeamEntity> ENDER_BEAM = ModEntities.registerType(Identifier.of(SocWars.MOD_ID, "ender_beam"), EntityType.Builder.<EnderBeamEntity>create(EnderBeamEntity::new, SpawnGroup.MISC)
            .dropsNothing()
            .dimensions(0.25f, 0.25f)
            .maxTrackingRange(4)
            .trackingTickInterval(10)
    );
    EntityType<BedwarsShopEntity> INDIVIDUAL_BEDWARS_SHOP = ModEntities.registerType(Identifier.of(SocWars.MOD_ID, "individual_bedwars_shop"), EntityType.Builder.<BedwarsShopEntity>create((type, world) -> new BedwarsShopEntity(type, world, ShopType.INDIVIDUAL), SpawnGroup.MISC)
            .dropsNothing()
            .dimensions(0.6f, 1.95f)
            .maxTrackingRange(4)
            .eyeHeight(1.62f)
    );
    EntityType<BedwarsShopEntity> TEAM_BEDWARS_SHOP = ModEntities.registerType(Identifier.of(SocWars.MOD_ID, "team_bedwars_shop"), EntityType.Builder.<BedwarsShopEntity>create((type, world) -> new BedwarsShopEntity(type, world, ShopType.TEAM), SpawnGroup.MISC)
            .dropsNothing()
            .dimensions(0.6f, 1.95f)
            .maxTrackingRange(4)
            .eyeHeight(1.62f)
    );
    EntityType<HandGrenadeEntity> HAND_GRENADE = ModEntities.registerType(Identifier.of(SocWars.MOD_ID, "hand_grenade"), EntityType.Builder.<HandGrenadeEntity>create((type, world) -> new HandGrenadeEntity(type, world, 0.5f), SpawnGroup.MISC)
            .dropsNothing()
            .dimensions(0.5f, 0.625f)
            .maxTrackingRange(4)
    );
    EntityType<HolyHandGrenadeEntity> HOLY_HAND_GRENADE = ModEntities.registerType(Identifier.of(SocWars.MOD_ID, "holy_hand_grenade"), EntityType.Builder.<HolyHandGrenadeEntity>create((type, world) -> new HolyHandGrenadeEntity(type, world, 0.5f), SpawnGroup.MISC)
            .dropsNothing()
            .dimensions(0.5f, 0.85f)
            .maxTrackingRange(4)
    );
    EntityType<MolotovCocktailEntity> MOLOTOV_COCKTAIL = ModEntities.registerType(Identifier.of(SocWars.MOD_ID, "molotov_cocktail"), EntityType.Builder.<MolotovCocktailEntity>create(MolotovCocktailEntity::new, SpawnGroup.MISC)
            .dropsNothing()
            .dimensions(0.2f, 0.5f)
            .maxTrackingRange(2)
    );
    EntityType<RedShellEntity> RED_SHELL = ModEntities.registerType(Identifier.of(SocWars.MOD_ID, "red_shell"), EntityType.Builder.<RedShellEntity>create(RedShellEntity::new, SpawnGroup.MISC)
            .dropsNothing()
            .dimensions(0.2f, 0.2f)
            .maxTrackingRange(8)
    );
    EntityType<BlueShellEntity> BLUE_SHELL = ModEntities.registerType(Identifier.of(SocWars.MOD_ID, "blue_shell"), EntityType.Builder.<BlueShellEntity>create(BlueShellEntity::new, SpawnGroup.MISC)
            .dropsNothing()
            .dimensions(0.2f, 0.2f)
            .maxTrackingRange(8)
    );
    EntityType<PocketSandEntity> POCKET_SAND = ModEntities.registerType(Identifier.of(SocWars.MOD_ID, "pocket_sand"), EntityType.Builder.<PocketSandEntity>create(PocketSandEntity::new, SpawnGroup.MISC)
            .dropsNothing()
            .dimensions(0.3f, 0.3f)
            .maxTrackingRange(2)
    );
    EntityType<JetShoppingTrolleyEntity> JET_SHOPPING_TROLLEY = ModEntities.registerType(Identifier.of(SocWars.MOD_ID, "jet_shopping_trolley"), EntityType.Builder.<JetShoppingTrolleyEntity>create(JetShoppingTrolleyEntity::new, SpawnGroup.MISC)
            .dropsNothing()
            .dimensions(0.7f, 0.7f)
            .maxTrackingRange(8)
    );
    EntityType<PowerupEntity> POWERUP = ModEntities.registerType(Identifier.of(SocWars.MOD_ID, "powerup"), EntityType.Builder.<PowerupEntity>create(PowerupEntity::new, SpawnGroup.MISC)
            .dropsNothing()
            .dimensions(0.75f, 1f)
            .maxTrackingRange(4)
    );
    EntityType<ArrowBoomBowEntity> BOOM_BOW_ARROW = ModEntities.registerType(Identifier.of(SocWars.MOD_ID, "boom_bow_arrow"), EntityType.Builder.create(ArrowBoomBowEntity::new, SpawnGroup.MISC)
            .dropsNothing()
            .dimensions(0.5F, 0.5F)
            .maxTrackingRange(6)
            .trackingTickInterval(20)
    );
    EntityType<ArrowMegaboomBowEntity> MEGABOOM_BOW_ARROW = ModEntities.registerType(Identifier.of(SocWars.MOD_ID, "megaboom_bow_arrow"), EntityType.Builder.create(ArrowMegaboomBowEntity::new, SpawnGroup.MISC)
            .dropsNothing()
            .dimensions(0.5F, 0.5F)
            .maxTrackingRange(6)
            .trackingTickInterval(20)
    );
    EntityType<ArrowFalconBowEntity> FALCON_BOW_ARROW = ModEntities.registerType(Identifier.of(SocWars.MOD_ID, "falcon_bow_arrow"), EntityType.Builder.create(ArrowFalconBowEntity::new, SpawnGroup.MISC)
            .dropsNothing()
            .dimensions(0.5F, 0.5F)
            .maxTrackingRange(6)
            .trackingTickInterval(20)
    );
    EntityType<ArrowHeaterBowEntity> HEATER_BOW_ARROW = ModEntities.registerType(Identifier.of(SocWars.MOD_ID, "heater_bow_arrow"), EntityType.Builder.create(ArrowHeaterBowEntity::new, SpawnGroup.MISC)
            .dropsNothing()
            .dimensions(0.5F, 0.5F)
            .maxTrackingRange(6)
            .trackingTickInterval(20)
    );
    EntityType<ArrowChorusBowEntity> CHORUS_BOW_ARROW = ModEntities.registerType(Identifier.of(SocWars.MOD_ID, "chorus_bow_arrow"), EntityType.Builder.create(ArrowChorusBowEntity::new, SpawnGroup.MISC)
            .dropsNothing()
            .dimensions(0.5F, 0.5F)
            .maxTrackingRange(6)
            .trackingTickInterval(20)
    );
    EntityType<ArrowCatastropheBowEntity> CATASTROPHE_BOW_ARROW = ModEntities.registerType(Identifier.of(SocWars.MOD_ID, "catastrophe_bow_arrow"), EntityType.Builder.create(ArrowCatastropheBowEntity::new, SpawnGroup.MISC)
            .dropsNothing()
            .dimensions(0.5F, 0.5F)
            .maxTrackingRange(6)
            .trackingTickInterval(20)
    );
    EntityType<ArrowAntiGravityBowEntity> ANTI_GRAVITY_BOW_ARROW = ModEntities.registerType(Identifier.of(SocWars.MOD_ID, "anti_gravity_bow_arrow"), EntityType.Builder.create(ArrowAntiGravityBowEntity::new, SpawnGroup.MISC)
            .dropsNothing()
            .dimensions(0.5F, 0.5F)
            .maxTrackingRange(6)
            .trackingTickInterval(20)
    );
    EntityType<ArrowUnstoppableBowEntity> UNSTOPPABLE_BOW_ARROW = ModEntities.registerType(Identifier.of(SocWars.MOD_ID, "unstoppable_bow_arrow"), EntityType.Builder.create(ArrowUnstoppableBowEntity::new, SpawnGroup.MISC)
            .dropsNothing()
            .dimensions(0.5F, 0.5F)
            .maxTrackingRange(6)
            .trackingTickInterval(20)
    );
    EntityType<ArrowSeekingBowEntity> SEEKING_BOW_ARROW = ModEntities.registerType(Identifier.of(SocWars.MOD_ID, "seeking_bow_arrow"), EntityType.Builder.create(ArrowSeekingBowEntity::new, SpawnGroup.MISC)
            .dropsNothing()
            .dimensions(0.5F, 0.5F)
            .maxTrackingRange(6)
            .trackingTickInterval(20)
    );
    EntityType<DecoyEntity> DECOY = ModEntities.registerType(Identifier.of(SocWars.MOD_ID, "decoy"), EntityType.Builder.create(DecoyEntity::new, SpawnGroup.MISC)
            .dropsNothing()
            .dimensions(0.6f, 1.8f)
            .maxTrackingRange(4)
            .eyeHeight(1.62f)
    );
    EntityType<CaltropEntity> CALTROP = ModEntities.registerType(Identifier.of(SocWars.MOD_ID, "caltrop"), EntityType.Builder.<CaltropEntity>create(CaltropEntity::new, SpawnGroup.MISC)
            .dropsNothing()
            .dimensions(0.4f, 0.35f)
            .maxTrackingRange(2)
    );
    EntityType<RussianNestingZombieEntity> RUSSIAN_NESTING_ZOMBIE = ModEntities.registerType(Identifier.of(SocWars.MOD_ID, "russian_nesting_zombie"), EntityType.Builder.<RussianNestingZombieEntity>create(RussianNestingZombieEntity::new, SpawnGroup.MONSTER)
            .dimensions(0.6f, 1.95f) //Yeah these are just the same as the normal zombie
            .eyeHeight(1.74f)
            .passengerAttachments(2.0125f)
            .vehicleAttachment(-0.7f)
            .maxTrackingRange(8)
    );
    EntityType<WindSuperchargeEntity> WIND_SUPERCHARGE_ENTITY = ModEntities.registerType(Identifier.of(SocWars.MOD_ID, "wind_supercharge"), EntityType.Builder.<WindSuperchargeEntity>create(WindSuperchargeEntity::new, SpawnGroup.MISC)
            .dropsNothing() //Ditto with the wind charge
            .dimensions(0.3125f, 0.3125f)
            .eyeHeight(0f)
            .maxTrackingRange(4)
            .trackingTickInterval(10)
    );

    static <T extends Entity> EntityType<T> registerType(Identifier id, EntityType.Builder<T> type) {
        RegistryKey<EntityType<?>> key = RegistryKey.of(RegistryKeys.ENTITY_TYPE, id);
        return Registry.register(Registries.ENTITY_TYPE, key, type.build(key));
    }
}
