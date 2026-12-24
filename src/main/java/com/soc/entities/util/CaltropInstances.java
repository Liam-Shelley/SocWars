package com.soc.entities.util;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.entity.EntityDimensions;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Consumer;

import static com.soc.lib.SocWarsLib.max;
import static com.soc.lib.SocWarsLib.min;

public record CaltropInstances(List<Vec3d> instances) {

	public record Modified(CaltropInstances instances, Vec3d offset) {}

	public static final Codec<CaltropInstances> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			Codec.list(Vec3d.CODEC).fieldOf("instances").forGetter(CaltropInstances::instances)
	).apply(instance, CaltropInstances::new));

	public static final PacketCodec<ByteBuf, CaltropInstances> PACKET_CODEC = PacketCodec.tuple(
			PacketCodecs.collection(ArrayList::new, Vec3d.PACKET_CODEC),
			CaltropInstances::instances,
			CaltropInstances::new
	);

	public static final CaltropInstances DEFAULT = new CaltropInstances(List.of(Vec3d.ZERO));

	public Modified merge(CaltropInstances other, Vec3d otherOffset) {
		final double minX = Math.min(min(this.instances, Vec3d::getX), min(other.instances, instance -> instance.getX() + otherOffset.x));
		final double minZ = Math.min(min(this.instances, Vec3d::getZ), min(other.instances, instance -> instance.getZ() + otherOffset.z));
		final double maxX = Math.max(max(this.instances, Vec3d::getX), max(other.instances, instance -> instance.getX() + otherOffset.x));
		final double maxZ = Math.max(max(this.instances, Vec3d::getZ), max(other.instances, instance -> instance.getZ() + otherOffset.z));

		final Vec3d offset = new Vec3d((maxX + minX) * 0.5d, 0d, (maxZ + minZ) * 0.5d);

		final List<Vec3d> instances = new ArrayList<>(this.instances.size() + other.instances.size());

		for (Vec3d instance : this.instances) {
			instances.add(instance.subtract(offset));
		}
		for (Vec3d instance : other.instances) {
			instances.add(instance.add(otherOffset).subtract(offset)); //sorry gc
		}

		return new Modified(new CaltropInstances(instances), offset);
	}

	public Modified remove(int i) {
		return this.removeInternal(list -> list.remove(i));
	}

	public Modified remove(Vec3d o) {
		return this.removeInternal(list -> list.remove(o));
	}

	private Modified removeInternal(Consumer<List<?>> removeFunction) {
		final List<Vec3d> instances = new ArrayList<>(this.instances);
		removeFunction.accept(instances);

		final double minX = min(instances, Vec3d::getX);
		final double minZ = min(instances, Vec3d::getZ);
		final double maxX = max(instances, Vec3d::getX);
		final double maxZ = max(instances, Vec3d::getZ);

		final Vec3d offset = new Vec3d((maxX + minX) * 0.5d, 0d, (maxZ + minZ) * 0.5d);

		instances.replaceAll(instance -> instance.subtract(offset));

		return new Modified(new CaltropInstances(instances), offset);
	}

	public float getWidth() {
		return (float)Math.max(max(this.instances, Vec3d::getX), max(this.instances, Vec3d::getZ)) * 2f;
	}

	public EntityDimensions getDimensions(EntityDimensions defaultDimensions) {
		return EntityDimensions.changing(
				this.getWidth() + defaultDimensions.width(), //Hinges on it having been correctly centred; let's hope half an hour ago me was a competent programmer
				defaultDimensions.height()
		);
	}

	public int size() {
		return this.instances.size();
	}

	@Override
	public boolean equals(Object o) {
		return
				this == o ||
				o instanceof CaltropInstances(List<Vec3d> otherInstances) && this.instances.equals(otherInstances);
	}
}
