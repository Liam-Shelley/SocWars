package com.soc.resourcedata.listeners;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.soc.SocWars;
import com.soc.resourcedata.containers.ChestLootDataContainer;
import com.soc.resourcedata.deserialisation.SkywarsItemData;
import net.fabricmc.fabric.api.resource.SimpleSynchronousResourceReloadListener;
import net.minecraft.item.Item;
import net.minecraft.item.Items;
import net.minecraft.registry.Registries;
import net.minecraft.resource.ResourceManager;
import net.minecraft.util.Identifier;
import net.minecraft.util.JsonHelper;

import java.util.Map;
import java.util.function.Function;

import static com.soc.resourcedata.ResourceManager.BASE_PATH_PREDICATE;
import static com.soc.resourcedata.ResourceManager.readResources;
import static com.soc.resourcedata.deserialisation.SkywarsItemData.POOL_KEY;

public class ChestLootData implements SimpleSynchronousResourceReloadListener {
    public static final ChestLootData INSTANCE = new ChestLootData();

    public static final String ID = "chest_loot_data";
    public static final String ITEM_ID_KEY = "id";

    public final Map<String, ChestLootDataContainer> lootDataMap = Map.of(
            "skywars", this.skywarsItemDataContainer,
            "duels", this.duelsItemDataContainer
    );

    private final ChestLootDataContainer skywarsItemDataContainer = new ChestLootDataContainer();
    public ChestLootDataContainer getSkywarsItemData() { return this.skywarsItemDataContainer; }

    private final ChestLootDataContainer duelsItemDataContainer = new ChestLootDataContainer();
    public ChestLootDataContainer getDuelsItemData() { return this.duelsItemDataContainer; }

    private ChestLootData() {}

    @Override
    public Identifier getFabricId() {
        return Identifier.of(SocWars.MOD_ID, ID);
    }

    @Override
    public void reload(ResourceManager manager) {
        this.lootDataMap.forEach((path, container) -> loadLootData(manager, path, container));
    }

    private static void loadLootData(ResourceManager manager, String path, ChestLootDataContainer container) {
        container.clear();

        readResources(manager, ID + "/" + path, BASE_PATH_PREDICATE, (reader, id) -> {
			if (id.toString().endsWith("population.json")) {
		        container.readPoolPopulations(reader);
			} else {
                for (JsonElement jsonElement : JsonHelper.deserializeArray(reader)) {
                    final JsonObject object = jsonElement.getAsJsonObject();
                    final Item item = Registries.ITEM.get(Identifier.of(object.get(ITEM_ID_KEY).getAsString()));
                    final Integer pool = object.has(POOL_KEY) ? object.get(POOL_KEY).getAsInt() : 0;

                    if (item == Items.AIR) SocWars.LOGGER.warn("Skipped loading weights for {} as there is no corresponding registered item", object.get(ITEM_ID_KEY).getAsString());

                    final SkywarsItemData skywarsItemData = new SkywarsItemData(jsonElement.getAsJsonObject());

                    container.acceptData(skywarsItemData, pool, item);
                }
            }
        });

        container.cache();
    }
}
