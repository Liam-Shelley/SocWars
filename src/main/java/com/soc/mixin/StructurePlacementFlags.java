package com.soc.mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.soc.blocks.util.ModBlockFlags;
import net.minecraft.block.BlockState;
import net.minecraft.structure.StructurePlacementData;
import net.minecraft.structure.StructureTemplate;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.random.Random;
import net.minecraft.world.ServerWorldAccess;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(StructureTemplate.class)
abstract class StructurePlacementFlags {
	@WrapMethod(method = "place")
	private boolean socwars$verifyStructurePlacementCallbackFlag(ServerWorldAccess world, BlockPos pos, BlockPos pivot, StructurePlacementData placementData, Random random, int flags, Operation<Boolean> original) {
		if (ModBlockFlags.structurePlacementCallback == null) flags &= ~ModBlockFlags.WITH_PLACEMENT_CALLBACK;
		return original.call(world, pos, pivot, placementData, random, flags);
	}

	@ModifyVariable(method = "place", at = @At(value = "STORE", target = "Lnet/minecraft/block/BlockState;rotate(Lnet/minecraft/util/BlockRotation;)Lnet/minecraft/block/BlockState;"))
	private BlockState socwars$applyBlockPlacementCallback(BlockState inState, @Local(argsOnly = true) int flags, @Local(ordinal = 2) BlockPos pos) {
		if ((flags & ModBlockFlags.WITH_PLACEMENT_CALLBACK) > 0) {
			assert ModBlockFlags.structurePlacementCallback != null; //If this fails something has really gone hella wrong

			return ModBlockFlags.structurePlacementCallback.getOutState(pos, inState);
		}

		return inState;
	}

	@WrapOperation(method = "place", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/ServerWorldAccess;setBlockState(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/block/BlockState;I)Z"))
	private boolean socwars$applyStructurePlacementFlags(ServerWorldAccess instance, BlockPos pos, BlockState state, int flags, Operation<Boolean> original) {
		if (state == null) return false;

		final BlockState oldBlockState = instance.getBlockState(pos);
		if ((flags & ModBlockFlags.REPLACE_ONLY_AIR) > 0 && !oldBlockState.isAir()) return false;
		if ((flags & ModBlockFlags.REPLACE_ONLY_REPLACEABLE) > 0 && !oldBlockState.isReplaceable()) return false;

		return original.call(instance, pos, state, flags);
	}
}
