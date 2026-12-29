package com.soc.entities;

import com.soc.entities.util.ModEntities;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.entity.EntityType;
import net.minecraft.entity.attribute.DefaultAttributeContainer;
import net.minecraft.entity.attribute.EntityAttributes;
import net.minecraft.entity.damage.DamageSource;
import net.minecraft.entity.mob.ZombieEntity;
import net.minecraft.world.World;

import java.util.Objects;

public class RussianNestingZombieEntity extends ZombieEntity {
	static {
		FabricDefaultAttributeRegistry.register(ModEntities.RUSSIAN_NESTING_ZOMBIE, createRussianNestingZombieAttributes());
	}

	public RussianNestingZombieEntity(EntityType<? extends ZombieEntity> entityType, World world) {
		super(entityType, world);
	}

	public RussianNestingZombieEntity(World world) {
		this(ModEntities.RUSSIAN_NESTING_ZOMBIE, world);
	}

	public RussianNestingZombieEntity(World world, double scale, double x, double y, double z) {
		this(ModEntities.RUSSIAN_NESTING_ZOMBIE, world);
		this.setPos(x, y, z);

		Objects.requireNonNull(this.getAttributeInstance(EntityAttributes.SCALE)).setBaseValue(scale);
		Objects.requireNonNull(this.getAttributeInstance(EntityAttributes.MAX_HEALTH)).setBaseValue(scale * 20d);
	}

	@Override
	public void onDeath(DamageSource damageSource) {
		super.onDeath(damageSource);
		final double scale = this.getAttributeValue(EntityAttributes.SCALE);
		if (scale > 0.4d) this.getWorld().spawnEntity(new RussianNestingZombieEntity(this.getWorld(), scale * 0.9f, this.getX(), this.getY(), this.getZ()));
	}

	@Override
	protected void initAttributes() {
		this.getAttributeInstance(EntityAttributes.SPAWN_REINFORCEMENTS).setBaseValue(0d);
	}

	private static DefaultAttributeContainer.Builder createRussianNestingZombieAttributes() {
		return ZombieEntity.createZombieAttributes();
	}
}
