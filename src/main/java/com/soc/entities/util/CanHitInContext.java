package com.soc.entities.util;

import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Vec3d;

public interface CanHitInContext {
	///Requires {@link Entity#canHit} to return true; this can only restrict the ability for the entity to be hit
	boolean canHit(Entity interactor, Vec3d interactionStartPos, Vec3d viewDirection, Vec3d interactionEndPos);

	default boolean canHit(PlayerEntity player) {
		return this.canHit(player, player.getEyePos(), player.getRotationVector(), player.getEyePos().add(player.getRotationVector().multiply(player.getEntityInteractionRange())));
	}
}
