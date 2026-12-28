package com.soc.items.util;

import com.soc.SocWars;
import com.soc.blocks.util.ModBlockFlags;
import com.soc.game.manager.AbstractGameManager;
import com.soc.game.manager.GamesManager;
import com.soc.game.map.AbstractGameMap;
import com.soc.lib.Events;
import com.soc.lib.YSplitStructureTemplate;
import com.soc.nbt.LootChest;
import com.soc.util.ModBlockTags;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.PlayerScreenHandler;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.structure.StructurePlacementData;
import net.minecraft.util.*;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;

import java.util.List;

import static com.soc.blocks.util.ModBlocks.CHEST_PLACEHOLDER;
import static com.soc.lib.SocWarsLib.getColourSwappedBlock;

public interface ModItemFunctions {
	static void placePortafort(ServerWorld serverWorld, PlayerEntity user, BlockPos pos, Direction face) {
		serverWorld.getStructureTemplateManager().getTemplate(Identifier.of(SocWars.MOD_ID, "portafort")).ifPresent(portafort -> {
			final YSplitStructureTemplate portafortLayers = new YSplitStructureTemplate(portafort);
			final StructurePlacementData placementData = new StructurePlacementData().setRotation(BlockRotation.values()[(user.getHorizontalFacing().getHorizontalQuarterTurns() + 1) & 3]);

			final BlockPos pivot = pos.offset(face);
			final BlockPos originPos = pivot.subtract(new BlockPos(portafort.getSize().getX() >> 1, 0, portafort.getSize().getZ() >> 1).rotate(placementData.getRotation()));

			final ModBlockFlags.StructurePlacementCallback callback = GamesManager.getInstance()
					.getGame(user)
					.map(manager -> (ModBlockFlags.StructurePlacementCallback)(pos1, inState) -> portafortGameCallback(pos1, inState, manager.getTeam(user), manager))
					.orElse((inPos, inState) -> {
						if (inState.isOf(CHEST_PLACEHOLDER)) {
							return new LootChest(inPos, inState).getChestState(); //TODO: Probably redo this without a constructor call but eh with the default portafort it literally only gets called once
						}
						return inState;
					});

			for (int i = 0; i < portafortLayers.getLayers().size(); i++) {
				final int finalI = i;
				Events.getInstance().scheduleEvent(() -> {
					ModBlockFlags.placeStructureWithCallback(portafortLayers.getLayer(finalI), serverWorld, originPos, pivot, placementData, serverWorld.random, AbstractGameMap.PLACING_FLAGS | ModBlockFlags.REPLACE_ONLY_REPLACEABLE, callback);

					serverWorld.playSound(null, pos.up(finalI), SoundEvents.BLOCK_NYLIUM_PLACE, SoundCategory.BLOCKS);
				}, i * 5L);
			}
		});
	}

	private static BlockState portafortGameCallback(BlockPos pos, BlockState inState, DyeColor team, AbstractGameManager<?, ?, ?> manager) {
		if (manager.isBlockProtected(pos, inState)) return null;

		if (inState.isOf(CHEST_PLACEHOLDER)) {
			final LootChest lootChest = new LootChest(pos, inState);
			manager.addLootChest(lootChest);
			return lootChest.getChestState();
		}
		if (inState.isIn(ModBlockTags.PORTAFORT_RECOLOURABLE)) {
			return getColourSwappedBlock(inState, team);
		}

		return inState;
	}

	static boolean rotatePlayerInventories(ServerPlayerEntity... players) {
		return rotatePlayerInventories(List.of(players));
	}

	static boolean rotatePlayerInventories(List<ServerPlayerEntity> players) {
		if (players.size() < 2) return false;

		final List<ItemStack> player1Stacks = players.getFirst().playerScreenHandler.getStacks();
		final ItemStack player1cursorStack = players.getFirst().playerScreenHandler.getCursorStack();

		for (int i = 0; i < players.size() - 1; i++) {
			transferInventory(players.get(i).playerScreenHandler, players.get(i + 1).playerScreenHandler);
		}

		final PlayerScreenHandler lastPlayerHandler = players.getLast().playerScreenHandler;
		for (int i = 0; i < lastPlayerHandler.slots.size(); i++) {
			lastPlayerHandler.setStackInSlot(i, lastPlayerHandler.nextRevision(), player1Stacks.get(i));
		}
		lastPlayerHandler.setCursorStack(player1cursorStack);

		return true;
	}

	private static void transferInventory(PlayerScreenHandler receivingHandler, PlayerScreenHandler givingHandler) {
		for (int i = 0; i < givingHandler.slots.size(); i++) {
			receivingHandler.setStackInSlot(i, receivingHandler.nextRevision(), givingHandler.getSlot(i).getStack());
		}
		receivingHandler.setCursorStack(givingHandler.getCursorStack());
	}

	@SuppressWarnings("unchecked")
	static List<ServerPlayerEntity> getPlayersInRangeOrGame(PlayerEntity user, double range) {
		return GamesManager.getInstance().getGame(user).map(AbstractGameManager::getAlivePlayers).orElseGet(() -> (List<ServerPlayerEntity>)(Object)user.getWorld().getOtherEntities(null, new Box(user.getX() - range, user.getY() - range, user.getZ() - range, user.getX() + range, user.getY() + range, user.getZ() + range), entity -> entity instanceof ServerPlayerEntity player && player.getGameMode().isSurvivalLike()));
	}
}
