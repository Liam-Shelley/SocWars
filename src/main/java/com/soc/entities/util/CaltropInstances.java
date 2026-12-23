package com.soc.entities.util;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.List;

public record CaltropInstances(List<Vec3d> instances) {
	public static final Codec<CaltropInstances> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			Codec.list(Vec3d.CODEC).fieldOf("instances").forGetter(CaltropInstances::instances)
	).apply(instance, CaltropInstances::fromCodec));

	public static final PacketCodec<ByteBuf, CaltropInstances> PACKET_CODEC = PacketCodec.tuple(
			PacketCodecs.collection(ArrayList::new, Vec3d.PACKET_CODEC),
			CaltropInstances::instances,
			CaltropInstances::new
	);
	public static final List<Vec3d> DEFAULT_LIST = List.of(Vec3d.ZERO);

	private static CaltropInstances fromCodec(List<Vec3d> instances) { //God I love how the codecs use unmodifiable lists
		return new CaltropInstances(new ArrayList<>(instances));
	}

	public static CaltropInstances newDefault() {
		return new CaltropInstances(new ArrayList<>(DEFAULT_LIST));
	}
}
