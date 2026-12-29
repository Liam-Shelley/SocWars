package com.soc.entities;

import com.soc.entities.util.ModEntities;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.projectile.WindChargeEntity;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.registry.Registries;
import net.minecraft.registry.tag.BlockTags;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;
import net.minecraft.world.explosion.AdvancedExplosionBehavior;

import java.util.Optional;
import java.util.function.Function;

public class WindSuperchargeEntity extends WindChargeEntity {
	public WindSuperchargeEntity(EntityType<WindSuperchargeEntity> entityType, World world) {
		super(entityType, world);
	}

	public WindSuperchargeEntity(LivingEntity user) {
		super(ModEntities.WIND_SUPERCHARGE_ENTITY, user.getWorld());
		this.setOwner(user);
	}
	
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
}
