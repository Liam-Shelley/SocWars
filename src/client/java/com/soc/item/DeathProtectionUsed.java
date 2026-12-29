package com.soc.item;

import com.mojang.serialization.MapCodec;
import com.soc.items.components.FullDeathProtectionComponent;
import com.soc.items.components.ModItemComponents;
import net.minecraft.client.render.item.property.bool.BooleanProperty;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemDisplayContext;
import net.minecraft.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import static com.soc.lib.SocWarsLib.mapIfNotNull;

public record DeathProtectionUsed() implements BooleanProperty {
	public static final DeathProtectionUsed DEFAULT = new DeathProtectionUsed();
	public static final MapCodec<DeathProtectionUsed> CODEC = MapCodec.unit(DEFAULT);

	public boolean test(ItemStack stack, @Nullable ClientWorld world, @Nullable LivingEntity entity, int seed, ItemDisplayContext displayContext) {
		return mapIfNotNull(stack.get(ModItemComponents.FULL_DEATH_PROTECTION), FullDeathProtectionComponent::used, false);
	}

	public MapCodec<DeathProtectionUsed> getCodec() {
		return CODEC;
	}
}
