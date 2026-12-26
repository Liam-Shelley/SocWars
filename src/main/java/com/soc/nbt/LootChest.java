package com.soc.nbt;

import com.soc.blocks.TierBlock;
import com.soc.game.map.IngameLootChest;
import com.soc.game.map.SubtractPos;
import net.minecraft.block.BlockState;
import net.minecraft.block.Blocks;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

public record LootChest(BlockPos pos, int tier, Direction facing) implements ToNbt, SubtractPos<LootChest> {
    public static final String POSITION_KEY = "position";
    public static final String TIER_KEY = "tier";
    public static final String DIRECTION_KEY = "direction";

    public LootChest(NbtCompound nbt) {
        this(
                BlockPos.fromLong(nbt.getLong(POSITION_KEY).orElseThrow()),
                nbt.getInt(TIER_KEY, 1),
                Direction.byIndex(nbt.getInt(DIRECTION_KEY, 0))
        );
    }

    public LootChest(BlockPos pos, IngameLootChest chest) {
        this(
                pos,
                chest.getTier(),
                chest.getFacing()
        );
    }

    public LootChest(BlockPos pos, BlockState state) {
        this(pos, state.get(TierBlock.TIER), state.get(HorizontalFacingBlock.FACING).getOpposite());
    }

    public BlockState getChestState() {
        return getChestState(this.facing);
    }

    public static BlockState getChestState(Direction facing) {
        return Blocks.CHEST.getDefaultState().with(HorizontalFacingBlock.FACING, facing);
    }

    @Override
    public NbtCompound toNbt() {
        final NbtCompound nbt = new NbtCompound();
        nbt.putLong(POSITION_KEY, this.pos.asLong());
        nbt.putInt(TIER_KEY, this.tier);
        nbt.putInt(DIRECTION_KEY, this.facing.getIndex());

        return nbt;
    }

    public LootChest withPos(BlockPos pos) {
        return new LootChest(pos, this.tier, this.facing);
    }

    @Override
    public LootChest subtractPos(BlockPos pos) {
        return this.withPos(this.pos.subtract(pos));
    }
}
