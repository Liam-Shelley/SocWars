package com.soc.resourcedata.containers;

import net.minecraft.item.Item;
import org.apache.commons.lang3.tuple.Pair;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public abstract class ItemDataContainer<T extends ItemDataAccess<T>> implements CachedData {
    protected final HashMap<Integer, HashMap<Item, T>> itemDataPools = new HashMap<>();

    @Override
    public void clear() {
        this.itemDataPools.clear();
    }

    public void acceptData(T data, Integer pool, Item key) {
        data.acceptFunction(pool, key).accept(this.itemDataPools);
    }

    public Map<Integer, T> getPoolsForKey(Item key) {
        return this.itemDataPools
                .entrySet()
                .stream()
                .filter(entry -> entry.getValue().get(key) != null)
                .collect(Collectors.toMap(Map.Entry::getKey, entry -> entry.getValue().get(key))
        );
    }

    @Override
    public void cache() {}
}
