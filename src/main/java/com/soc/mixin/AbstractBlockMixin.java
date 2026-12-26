package com.soc.mixin;

import net.minecraft.block.AbstractBlock;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.world.BlockView;
import net.minecraft.world.World;
import net.minecraft.world.WorldView;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(AbstractBlock.class)
public abstract class AbstractBlockMixin {
	@Inject(method = "onBlockBreakStart", at = @At("HEAD"))
	protected void socwars$deposit(BlockState state, World world, BlockPos pos, PlayerEntity player, CallbackInfo ci) {}

    @SuppressWarnings("CancellableInjectionUsage")
    @Inject(method = "getPickStack", at = @At("HEAD"), cancellable = true)
    protected void socwars$pickStack(WorldView world, BlockPos pos, BlockState state, boolean includeData, CallbackInfoReturnable<ItemStack> cir) {}
	
	@SuppressWarnings("CancellableInjectionUsage")
	@Inject(method = "getCollisionShape", at = @At("HEAD"), cancellable = true)
	protected void socwars$getCollisionShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context, CallbackInfoReturnable<VoxelShape> cir) {}
}