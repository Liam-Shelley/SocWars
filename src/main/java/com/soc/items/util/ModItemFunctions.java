package com.soc.items.util;

import com.soc.SocWars;
import com.soc.game.manager.GamesManager;
import com.soc.game.map.AbstractGameMap;
import com.soc.lib.Events;
import com.soc.lib.YSplitStructureTemplate;
import com.soc.nbt.LootChest;
import net.minecraft.block.Block;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.structure.StructurePlacementData;
import net.minecraft.structure.StructureTemplate;
import net.minecraft.util.BlockRotation;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;

import static com.soc.blocks.util.ModBlocks.CHEST_PLACEHOLDER;
import static com.soc.lib.SocWarsLib.iterateInCubeInclusive;

public interface ModItemFunctions {
	static void placePortafort(ServerWorld serverWorld, PlayerEntity user, BlockPos pos, Direction face) {
		serverWorld.getStructureTemplateManager().getTemplate(Identifier.of(SocWars.MOD_ID, "portafort")).ifPresent(portafort -> {
			final YSplitStructureTemplate portafortLayers = new YSplitStructureTemplate(portafort);
			final StructurePlacementData placementData = new StructurePlacementData().setRotation(BlockRotation.values()[(user.getHorizontalFacing().getHorizontalQuarterTurns() + 1) & 3]);

			final BlockPos pivot = pos.offset(face);
			final BlockPos originPos = pivot.subtract(new BlockPos(portafort.getSize().getX() >> 1, 0, portafort.getSize().getZ() >> 1).rotate(placementData.getRotation()));
			final BlockPos endPos = originPos.add(new BlockPos(portafort.getSize().getX() - 1, 0, portafort.getSize().getZ() - 1).rotate(placementData.getRotation()));

			for (int i = 0; i < portafortLayers.getLayers().size(); i++) {
				final int finalI = i;
				Events.getInstance().scheduleEvent(() -> {
					placePortafortLayer(serverWorld, user, originPos, pivot, placementData, portafortLayers.getLayer(finalI), originPos.up(finalI), endPos.up(finalI));

					serverWorld.playSound(null, pos, SoundEvents.BLOCK_NYLIUM_PLACE, SoundCategory.BLOCKS);
				}, i * 5L);
			}
		});
	}

	private static void placePortafortLayer(ServerWorld serverWorld, PlayerEntity user, BlockPos originPos, BlockPos pivot, StructurePlacementData placementData, StructureTemplate layer, BlockPos startPos, BlockPos endPos) {
		layer.place(serverWorld, originPos, pivot, placementData, serverWorld.random, AbstractGameMap.PLACING_FLAGS);

		iterateInCubeInclusive(startPos, endPos, currentPos -> {
			final BlockState currentState = serverWorld.getBlockState(currentPos);
			if (currentState.isOf(CHEST_PLACEHOLDER)) {
				final LootChest lootChest = new LootChest(currentPos, currentState);
				serverWorld.setBlockState(currentPos, lootChest.getChestState());
				GamesManager.getInstance().getGame(user).ifPresent(manager -> manager.addLootChest(lootChest));
			}
		});
	}
}
