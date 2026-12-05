package com.soc.blocks;

import com.soc.items.util.ToolMaterials;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.loot.context.LootWorldContext;
import net.minecraft.state.StateManager;
import net.minecraft.state.property.IntProperty;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.BlockView;

import java.util.List;

public class Omniblock extends Block {
	public static final int MAX_DAMAGE = 30;
	public static final float DAMAGE_CONVERSION_FACTOR = (ToolMaterials.OMNI.durability() * 1.5f / Omniblock.MAX_DAMAGE);
	public static final IntProperty DAMAGE = IntProperty.of("damage", 0, MAX_DAMAGE - 1);

	public Omniblock(Settings settings) {
		super(settings);
		this.setDefaultState(this.getDefaultState().with(DAMAGE, 0));
	}

	@Override
	protected void appendProperties(StateManager.Builder<Block, BlockState> builder) {
		builder.add(DAMAGE);
		super.appendProperties(builder);
	}

	@Override
	protected float calcBlockBreakingDelta(BlockState state, PlayerEntity player, BlockView world, BlockPos pos) {
		final float hardness = state.getHardness(world, pos) - state.get(DAMAGE) * 2f;

		return player.getBlockBreakingSpeed(state) / (hardness * (player.canHarvest(state) ? 30f : 100f));
	}

	@Override
	protected List<ItemStack> getDroppedStacks(BlockState state, LootWorldContext.Builder builder) {
		final List<ItemStack> droppedStacks = super.getDroppedStacks(state, builder);

		final int blockDamage = state.get(DAMAGE);
		final int damage = (int)((blockDamage + 0.5f + builder.getWorld().random.nextFloat()) * DAMAGE_CONVERSION_FACTOR);

		for (int i = droppedStacks.size() - 1; i >= 0; i--) {
			droppedStacks.get(i).set(DataComponentTypes.DAMAGE, damage);
			if (droppedStacks.get(i).shouldBreak()) droppedStacks.remove(i);
		}

		return droppedStacks;
	}
}
