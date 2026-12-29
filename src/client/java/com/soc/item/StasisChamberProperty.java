package com.soc.item;

import com.mojang.serialization.MapCodec;
import com.soc.items.components.ModItemComponents;
import net.minecraft.client.render.item.property.bool.BooleanProperty;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemDisplayContext;
import net.minecraft.item.ItemStack;
import org.jetbrains.annotations.Nullable;

import static com.soc.lib.SocWarsLib.mapIfNotNull;

public record StasisChamberProperty() implements BooleanProperty {
	public static final StasisChamberProperty DEFAULT = new StasisChamberProperty();
	public static final MapCodec<StasisChamberProperty> CODEC = MapCodec.unit(DEFAULT);

	public boolean test(ItemStack stack, @Nullable ClientWorld world, @Nullable LivingEntity entity, int seed, ItemDisplayContext displayContext) {
		return mapIfNotNull(stack.get(ModItemComponents.STASIS_CHAMBER), component -> component.pos().isPresent(), false);
	}

	public MapCodec<StasisChamberProperty> getCodec() {
		return CODEC;
	}
}
