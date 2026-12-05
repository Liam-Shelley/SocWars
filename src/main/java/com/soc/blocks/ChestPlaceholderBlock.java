package com.soc.blocks;

import com.soc.items.util.ModItems;
import net.minecraft.block.BlockState;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.WorldView;

public class ChestPlaceholderBlock extends TierBlock {
	public ChestPlaceholderBlock(Settings settings) {
		super(settings, 1);
	}

	@Override
	protected ItemStack getPickStack(WorldView world, BlockPos pos, BlockState state, boolean includeData) {
		return new ItemStack(ModItems.CHEST_PLACEHOLDERS.get(state.get(TierBlock.TIER)));
	}
}
