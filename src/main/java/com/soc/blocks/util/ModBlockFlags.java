package com.soc.blocks.util;

import net.minecraft.block.BlockState;
import net.minecraft.structure.StructurePlacementData;
import net.minecraft.structure.StructureTemplate;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.ServerWorldAccess;
import org.jetbrains.annotations.Nullable;

public class ModBlockFlags {
	public interface StructurePlacementCallback {
		///Returning {@code null} cancels setting the blockstate
		@Nullable BlockState getOutState(BlockPos pos, BlockState inState);
	}

	private ModBlockFlags() {}

	public static @Nullable ModBlockFlags.StructurePlacementCallback structurePlacementCallback; //Maybe this bit could be moved to a more appropriate class

	@SuppressWarnings("UnusedReturnValue")
	public static boolean placeStructureWithCallback(StructureTemplate structure, ServerWorldAccess world, BlockPos pos, BlockPos pivot, StructurePlacementData placementData, Random random, int flags, StructurePlacementCallback callback) {
		structurePlacementCallback = callback;

		final boolean result = structure.place(world, pos, pivot, placementData, random, flags | WITH_PLACEMENT_CALLBACK);

		structurePlacementCallback = null;

		return result;
	}

	public static final int WITH_PLACEMENT_CALLBACK = 2 << 28;
	public static final int REPLACE_ONLY_REPLACEABLE = 2 << 29;
	public static final int REPLACE_ONLY_AIR = 2 << 30;
}
