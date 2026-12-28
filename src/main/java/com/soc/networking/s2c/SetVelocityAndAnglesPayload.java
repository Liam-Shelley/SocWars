package com.soc.networking.s2c;

import com.soc.SocWars;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;

public record SetVelocityAndAnglesPayload(Vec3d velocity, float yaw, float pitch) implements CustomPayload {
    public static final Identifier SET_VELOCITY_AND_ANGLES_PAYLOAD_ID = Identifier.of(SocWars.MOD_ID, "set_velocity_and_angles");
    public static final Id<SetVelocityAndAnglesPayload> ID = new Id<>(SET_VELOCITY_AND_ANGLES_PAYLOAD_ID);
    public static final PacketCodec<RegistryByteBuf, SetVelocityAndAnglesPayload> CODEC = PacketCodec.tuple(
            Vec3d.PACKET_CODEC, SetVelocityAndAnglesPayload::velocity,
            PacketCodecs.FLOAT, SetVelocityAndAnglesPayload::yaw,
            PacketCodecs.FLOAT, SetVelocityAndAnglesPayload::pitch,
            SetVelocityAndAnglesPayload::new);

    @Override
    public Id<? extends CustomPayload> getId() {
        return ID;
    }
}
