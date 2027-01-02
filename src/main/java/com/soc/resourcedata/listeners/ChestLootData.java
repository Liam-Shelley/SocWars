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
import net.minecraft.text.MutableText;
import net.minecraft.text.PlainTextContent;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.JsonHelper;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.stream.Collectors;

import static com.soc.resourcedata.ResourceManager.BASE_PATH_PREDICATE;
import static com.soc.resourcedata.ResourceManager.readResources;
import static com.soc.resourcedata.deserialisation.SkywarsItemData.POOL_KEY;

public class ChestLootData implements SimpleSynchronousResourceReloadListener {
    public static final ChestLootData INSTANCE = new ChestLootData();

    public static final String ID = "chest_loot_data";
    public static final String ITEM_ID_KEY = "id";

    private static final Map<String, Function<ChestLootData, ChestLootDataContainer>> LOOT_DATA_MAP = Map.of(
            "skywars", ChestLootData::getSkywarsItemData,
            "duels", ChestLootData::getDuelsItemData
    );

    public Map<String, ChestLootDataContainer> getLootDataMap() {
        return LOOT_DATA_MAP.entrySet().stream().collect(Collectors.toMap(Map.Entry::getKey, entry -> entry.getValue().apply(INSTANCE)));
    }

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
        LOOT_DATA_MAP.forEach((path, containerGetter) -> loadLootData(manager, path, containerGetter.apply(this)));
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

                    if (item == Items.AIR) {
                        SocWars.LOGGER.warn("Skipped loading weights for {} as there is no corresponding registered item", object.get(ITEM_ID_KEY).getAsString());
                    } else {
                        final Integer pool = object.has(POOL_KEY) ? object.get(POOL_KEY).getAsInt() : 0;
                        final SkywarsItemData skywarsItemData = new SkywarsItemData(jsonElement.getAsJsonObject());

                        container.acceptData(skywarsItemData, pool, item);
                    }
                }
            }
        });

        container.cache();
    }

    public void createDebugMessage(Item item, Consumer<Text> textConsumer) {
        final Map<String, ChestLootDataContainer> lootDataMap = this.getLootDataMap();
        textConsumer.accept(Text.translatable("debug.chest_loot_data"));

        final AtomicBoolean isInLoot = new AtomicBoolean(false);

        lootDataMap.forEach((context, container) -> {
            final Map<Integer, SkywarsItemData> dataMap = container.getPoolsForKey(item);
            if (!dataMap.isEmpty()) {
                textConsumer.accept(Text.translatable("debug.chest_loot_data.context", Text.translatable("loot_context." + context)));
                isInLoot.set(true);
            }

            dataMap.forEach((pool, data) -> {
                container.getPoolName(pool);
                textConsumer.accept(container.getPoolName(pool));
                textConsumer.accept(data.buildInfoText());
            });
        });

        if (!isInLoot.get()) textConsumer.accept(Text.translatable("debug.chest_loot_data.empty"));
    }

    public Text createDebugMessage(Item item) {
        final MutableText message = Text.empty();
        this.createDebugMessage(item, text -> {
            if (!message.getSiblings().isEmpty()) message.append("\n");
            message.append(text);
        });

        return message;
    }
}
