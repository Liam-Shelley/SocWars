package com.soc.networking.helper;

import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.block.entity.BlockEntity;

public interface HoldsBlockEntity {
    BlockEntity getBlockEntity(ServerPlayNetworking.Context context);

    default BlockEntity getBlockEntity(ServerPlayNetworking.Context context, BlockLocation block) {
        return context.server().getWorld(block.world()).getBlockEntity(block.pos());
    }
}
