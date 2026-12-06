package com.soc.blocks;

import com.soc.items.util.ModItems;
import net.minecraft.block.BlockState;
import net.minecraft.block.ShapeContext;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.loot.context.LootWorldContext;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;
import net.minecraft.util.shape.VoxelShapes;
import net.minecraft.world.BlockView;
import net.minecraft.world.WorldView;

import java.util.List;
import java.util.Objects;

public class ManyBedsBlock extends ColourStateBlock {
    private static final VoxelShape VOXEL_SHAPE = VoxelShapes.cuboid(0d, 0d, 0d, 1d, 9d/16d, 1d);

    public ManyBedsBlock(Settings settings) {
        super(settings);
    }

    @Override
    protected VoxelShape getOutlineShape(BlockState state, BlockView world, BlockPos pos, ShapeContext context) {
        return VOXEL_SHAPE;
    }

    @Override
    public void onEntityLand(BlockView world, Entity entity) {
        if (entity.bypassesLandingEffects()) {
            super.onEntityLand(world, entity);
        } else {
            final Vec3d velocity = entity.getVelocity();
            if (velocity.y < 0d) {
                entity.setVelocity(velocity.x, velocity.y * -0.4f, velocity.z);
            }
        }
    }

    @Override
    protected ItemStack getPickStack(WorldView world, BlockPos pos, BlockState state, boolean includeData) {
        return new ItemStack(Objects.requireNonNullElse(ModItems.MANY_BEDS_BLOCKS.get(state.get(ColourStateBlock.COLOUR)), Items.AIR));
    }

    //TODO: Redo this in a way that actually makes sense because this is awful
    @Override
    protected List<ItemStack> getDroppedStacks(BlockState state, LootWorldContext.Builder builder) {
        final List<ItemStack> droppedStacks = super.getDroppedStacks(state, builder);

		droppedStacks.replaceAll(stack -> new ItemStack(Objects.requireNonNullElse(ModItems.MANY_BEDS_BLOCKS.get(state.get(ColourStateBlock.COLOUR)), Items.AIR), stack.getCount()));

        return droppedStacks;
    }
}
