package com.soc.game.map;

import com.soc.SocWars;
import com.soc.lib.SparseVoxelOctree;
import com.soc.nbt.LootChest;
import com.soc.nbt.SpawnPosition;
import com.soc.resourcedata.containers.ChestLootDataContainer;
import com.soc.resourcedata.listeners.ChestLootData;
import net.minecraft.block.Blocks;
import net.minecraft.block.HorizontalFacingBlock;
import net.minecraft.nbt.NbtCompound;
import net.minecraft.nbt.NbtList;
import net.minecraft.server.world.ServerWorld;
import net.minecraft.structure.StructureTemplate;
import net.minecraft.structure.StructureTemplateManager;
import net.minecraft.util.math.BlockPos;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.io.File;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

public class DuelsGameMap extends AbstractGameMap {
	public static final String FILE_EXTENSION = "dmap";
	private static final int DEFAULT_GAME_DURATION = 5 * 60 * 20;
	public static final Map<String, RangedIntField> MAP_FIELDS = buildFields(
			new RangedIntField("game_duration", 0, 24 * 60 * 60, AbstractGameMap::setGameDurationSeconds)
	);

	public DuelsGameMap(
			StructureTemplate structure,
			@NotNull Set<SpawnPosition> spawnPositions,
			@NotNull BlockPos centrePos,
			BlockPos absoluteCentrePos,
			@Nullable SparseVoxelOctree<Boolean> blockProtectionOverlay,
			int minBuildY,
			int maxBuildY,
			int gameDuration,
			Set<LootChest> lootChests,
			ServerWorld world,
			File file) {
		super(structure, spawnPositions, centrePos, absoluteCentrePos, blockProtectionOverlay, minBuildY, maxBuildY, gameDuration, lootChests, world, file);
	}

	public DuelsGameMap(
			StructureTemplate structure,
			@NotNull Set<SpawnPosition> spawnPositions,
			@NotNull BlockPos centrePos,
			SparseVoxelOctree<Boolean> blockProtectionOverlay,
			Set<LootChest> lootChests,
			Map<String, Integer> fields
	) {
		super(structure, spawnPositions, centrePos, blockProtectionOverlay, lootChests, fields);
	}

	@Override
	public void tick() {

	}

	public static Optional<DuelsGameMap> fromNbt(NbtCompound compound, ServerWorld world, BlockPos centrePos, File file) {
		final StructureTemplateManager templateManager = world.getStructureTemplateManager();
		final Optional<NbtCompound> structureCompound = compound.getCompound(STRUCTURE_KEY);
		final StructureTemplate template = structureCompound.map(templateManager::createTemplate).orElse(null);

		final Optional<Long> centrePosLong = compound.getLong(CENTRE_POS_KEY);
		if (centrePosLong.isEmpty()) {
			SocWars.LOGGER.error("Failed to load centre position for map; aborting load");
			return Optional.empty();
		}

		final Set<SpawnPosition> spawns = compound.getListOrEmpty(SpawnPosition.LIST_KEY).stream().map(element -> new SpawnPosition(element.asCompound().orElseThrow())).collect(Collectors.toSet());
		final Set<LootChest> chests = compound.getListOrEmpty(LOOT_CHESTS_KEY).stream().map(element -> new LootChest(element.asCompound().orElseThrow())).collect(Collectors.toSet());

		return Optional.of(new DuelsGameMap(
				template,
				spawns,
				BlockPos.fromLong(centrePosLong.get()),
				centrePos,
				SparseVoxelOctree.fromNbtBooleanOnly(BLOCK_PROTECTION_OVERLAY_KEY, compound),
				compound.getInt(MIN_BUILD_Y_KEY, 0) + centrePos.getY(),
				compound.getInt(MAX_BUILD_Y_KEY, 60) + centrePos.getY(),
				compound.getInt(GAME_DURATION_KEY, DEFAULT_GAME_DURATION) + centrePos.getY(),
				chests,
				world,
				file
		));
	}

	@Override
	protected Map<String, RangedIntField> getMapFields() {
		return MAP_FIELDS;
	}

	@Override
	protected ChestLootDataContainer getLootContext() {
		return ChestLootData.INSTANCE.getDuelsItemData();
	}
}
