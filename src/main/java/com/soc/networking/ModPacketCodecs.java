package com.soc.networking;

import io.netty.buffer.ByteBuf;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.registry.RegistryKey;
import net.minecraft.registry.RegistryKeys;
import net.minecraft.util.Uuids;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.World;

import java.util.UUID;

public interface ModPacketCodecs {
    PacketCodec<ByteBuf, UUID> NULLABLE_UUID = nullable(Uuids.PACKET_CODEC);
    PacketCodec<ByteBuf, RegistryKey<World>> WORLD_KEY = RegistryKey.createPacketCodec(RegistryKeys.WORLD);
    PacketCodec<ByteBuf, BlockPos> BLOCK_POS = PacketCodecs.LONG.xmap(BlockPos::fromLong, BlockPos::asLong);
    PacketCodec<ByteBuf, BlockState> BLOCK_STATE = PacketCodecs.entryOf(Block.STATE_IDS);
    PacketCodec<ByteBuf, Box> BOX = PacketCodec.tuple(
            Vec3d.PACKET_CODEC, Box::getMinPos,
            Vec3d.PACKET_CODEC, Box::getMaxPos,
            Box::new
    );

    private static <T> PacketCodec<ByteBuf, T> nullable(PacketCodec<ByteBuf, T> packetCodec) {
        return new PacketCodec<>() {
            @Override
            public T decode(ByteBuf buf) {
                return buf.readBoolean() ? packetCodec.decode(buf) : null;
            }

            @Override
            public void encode(ByteBuf buf, T value) {
                if (value == null) {
                    buf.writeBoolean(false);
                } else {
                    buf.writeBoolean(true);
                    packetCodec.encode(buf, value);
                }
            }
        };
    }





//    PacketCodec<ByteBuf, BufferedImage> IMAGE = new PacketCodec<>() {
//        @Override
//        public void encode(ByteBuf buf, BufferedImage value) {
//
//        }
//
//        @Override
//        public BufferedImage decode(ByteBuf buf) {
//            return null;
//        }
//    };
}
