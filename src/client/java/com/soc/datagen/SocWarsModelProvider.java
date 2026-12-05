package com.soc.datagen;

import com.soc.items.util.ModItems;
import com.soc.items.util.GenerateItem;
import net.fabricmc.fabric.api.client.datagen.v1.provider.FabricModelProvider;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.minecraft.client.data.BlockStateModelGenerator;
import net.minecraft.client.data.ItemModelGenerator;
import net.minecraft.client.data.Model;
import net.minecraft.client.data.Models;
import net.minecraft.item.Item;

public class SocWarsModelProvider extends FabricModelProvider {
	public SocWarsModelProvider(FabricDataOutput output) {
		super(output);
	}

	@Override
	public void generateBlockStateModels(BlockStateModelGenerator blockStateModelGenerator) {

	}

	@Override
	public void generateItemModels(ItemModelGenerator itemModelGenerator) {
		SocWarsDataGenerator.forAnnotatedFieldInClass(ModItems.class, GenerateItem.class, Item.class, (item, annotation) -> {
			itemModelGenerator.register(item, getModel(annotation.value()));
		});
	}

	private static Model getModel(GenerateItem.Model value) {
		return switch(value) {
			case GENERATED -> Models.GENERATED;
			case HANDHELD -> Models.HANDHELD;
		};
	}
}