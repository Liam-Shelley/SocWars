package com.soc.datagen;

import com.soc.blocks.util.GenerateBlockLoot;
import com.soc.blocks.util.ModBlocks;
import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricBlockLootTableProvider;
import net.minecraft.block.Block;
import net.minecraft.registry.RegistryWrapper;

import java.util.concurrent.CompletableFuture;

public class SocWarsBlockLootTableProvider extends FabricBlockLootTableProvider {
	protected SocWarsBlockLootTableProvider(FabricDataOutput dataOutput, CompletableFuture<RegistryWrapper.WrapperLookup> registryLookup) {
		super(dataOutput, registryLookup);
	}

	@Override
	public void generate() {
		SocWarsDataGenerator.forAnnotatedFieldInClass(ModBlocks.class, GenerateBlockLoot.class, Block.class, (block, annotation) -> {
			switch(annotation.value()) {
				case SELF -> this.addDrop(block);
				case SELF_SILK_TOUCH -> this.addDropWithSilkTouch(block);
			}
		});
	}
}
