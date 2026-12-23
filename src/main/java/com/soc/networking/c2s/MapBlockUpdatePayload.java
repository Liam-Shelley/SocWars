package com.soc.networking.c2s;

import com.soc.SocWars;
import com.soc.networking.helper.HoldsBlockEntity;
import com.soc.networking.helper.BlockLocation;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.block.entity.BlockEntity;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

import java.util.HashMap;
import java.util.Map;

public record MapBlockUpdatePayload(BlockLocation block, long regionSize, String mapName, int mapType, boolean blockProtection, Map<String, Integer> fields) implements CustomPayload, HoldsBlockEntity {
    public static final Identifier MAP_BLOCK_UPDATE_ID = Identifier.of(SocWars.MOD_ID, "map_block_update");
    public static final Id<MapBlockUpdatePayload> ID = new Id<>(MAP_BLOCK_UPDATE_ID);
    public static final PacketCodec<RegistryByteBuf, MapBlockUpdatePayload> CODEC = PacketCodec.tuple(
            BlockLocation.PACKET_CODEC, MapBlockUpdatePayload::block,
            PacketCodecs.LONG, MapBlockUpdatePayload::regionSize,
            PacketCodecs.STRING, MapBlockUpdatePayload::mapName,
            PacketCodecs.INTEGER, MapBlockUpdatePayload::mapType,
            PacketCodecs.BOOLEAN, MapBlockUpdatePayload::blockProtection,
            PacketCodecs.map(HashMap::new, PacketCodecs.STRING, PacketCodecs.INTEGER), MapBlockUpdatePayload::fields,
            MapBlockUpdatePayload::new);

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }

    @Override
    public BlockEntity getBlockEntity(ServerPlayNetworking.Context context) {
        return this.getBlockEntity(context, this.block);
    }
}
