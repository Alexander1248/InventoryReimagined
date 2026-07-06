package ru.alexander1248.inventory_reimagined.client;

import net.minecraft.world.item.Item;

import java.util.Map;

public interface PinnedSlotsScreenAccess {
    int inventory_reimagined$getContainerId();
    void inventory_reimagined$setPinnedSlots(Map<Integer, Item> pinnedSlots);
}
