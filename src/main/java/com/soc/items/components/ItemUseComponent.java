package com.soc.items.components;

import com.mojang.serialization.Codec;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.world.World;

@FunctionalInterface
public interface ItemUseComponent {
	Codec<ItemUseComponent> CODEC = Codec.unit(null);

	ActionResult use(World world, PlayerEntity user, Hand hand);

	default int priority() {
		return 0;
	}

	static ItemUseComponent withPriority(ItemUseComponent original, int priority) {
		return new ItemUseComponent() {
			@Override
			public ActionResult use(World world, PlayerEntity user, Hand hand) {
				return original.use(world, user, hand);
			}

			@Override
			public int priority() {
				return priority;
			}
		};
	}
}
