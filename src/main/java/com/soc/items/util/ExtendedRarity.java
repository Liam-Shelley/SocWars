package com.soc.items.util;

import com.google.common.collect.BiMap;
import com.google.common.collect.HashBiMap;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.mojang.serialization.Codec;
import com.soc.SocWars;
import com.soc.items.components.ModItemComponents;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Formatting;
import net.minecraft.util.Identifier;
import net.minecraft.util.Rarity;

public record ExtendedRarity(Formatting formatting) {
	private static final BiMap<Identifier, ExtendedRarity> RARITY_ID_MAP = HashBiMap.create();

	public static final Codec<ExtendedRarity> CODEC = Identifier.CODEC.xmap(RARITY_ID_MAP::get, RARITY_ID_MAP.inverse()::get);

	public static ExtendedRarity register(Identifier id, ExtendedRarity rarity) {
		RARITY_ID_MAP.put(id, rarity);
		return rarity;
	}

	public static ExtendedRarity register(Identifier id, Formatting formatting) {
		return register(id, new ExtendedRarity(formatting));
	}

	public static final ExtendedRarity LEGENDARY = register(Identifier.of(SocWars.MOD_ID, "legendary"), Formatting.GOLD);
	public static final ExtendedRarity MYTHIC = register(Identifier.of(SocWars.MOD_ID, "mythic"), Formatting.RED);


	public static Formatting getStackFormatting(ItemStack stack) {
		final ExtendedRarity extendedRarity = stack.get(ModItemComponents.EXTENDED_RARITY);
		if (extendedRarity != null) return extendedRarity.formatting();
		final Rarity rarity = stack.get(DataComponentTypes.RARITY);
		return rarity != null ? rarity.getFormatting() : Formatting.WHITE;
	}

	public static Formatting getStackFormattingMixin(ItemStack stack, Rarity instance, Operation<Formatting> original) {
		final ExtendedRarity extendedRarity = stack.get(ModItemComponents.EXTENDED_RARITY);
		return extendedRarity != null ? extendedRarity.formatting : original.call(instance);
	}
}
