package com.soc.items.components;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.util.Identifier;
import org.jetbrains.annotations.Nullable;

import java.util.Optional;

public record FullDeathProtectionComponent(float health, boolean used) {
	public static final Codec<FullDeathProtectionComponent> CODEC = RecordCodecBuilder.create(instance -> instance.group(
			Codec.FLOAT.fieldOf("health").orElse(5f).forGetter(FullDeathProtectionComponent::health),
			Codec.BOOL.fieldOf("used").forGetter(FullDeathProtectionComponent::used)
	).apply(instance, FullDeathProtectionComponent::new));

	public FullDeathProtectionComponent use() {
		return new FullDeathProtectionComponent(this.health, true);
	}
}
