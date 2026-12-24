package com.soc.entities.util;

import net.minecraft.entity.Entity;
import net.minecraft.util.math.Box;
import net.minecraft.world.World;

public interface PreExplosion {
	void beforeExplosion();

	static void applyForWorld(World world, Box box, Entity except) {
		for (Entity otherEntity : world.getOtherEntities(except, box, entity -> entity instanceof PreExplosion)) {
			((PreExplosion)otherEntity).beforeExplosion();
		}
	}

	static void applyForWorld(World world, Box box) {
		applyForWorld(world, box, null);
	}
}
