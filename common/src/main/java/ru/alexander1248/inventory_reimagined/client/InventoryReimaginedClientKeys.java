package ru.alexander1248.inventory_reimagined.client;

import net.minecraft.client.KeyMapping;
import net.minecraft.world.item.Item;

import java.util.HashMap;
import java.util.Map;

public final class InventoryReimaginedClientKeys {
    private static KeyMapping pinSlotKey;
    private static final Map<Integer, Map<Integer, Item>> pendingPinnedSlots = new HashMap<>();

    private InventoryReimaginedClientKeys() {
    }

    public static void setPinSlotKey(KeyMapping keyMapping) {
        pinSlotKey = keyMapping;
    }

    public static boolean matchesPinSlotKey(int keyCode, int scanCode) {
        return pinSlotKey != null && pinSlotKey.matches(keyCode, scanCode);
    }

    public static void setPendingPinnedSlots(int containerId, Map<Integer, Item> pinnedSlots) {
        pendingPinnedSlots.put(containerId, Map.copyOf(pinnedSlots));
    }

    public static boolean hasPendingPinnedSlots(int containerId) {
        return pendingPinnedSlots.containsKey(containerId);
    }

    public static Map<Integer, Item> consumePendingPinnedSlots(int containerId) {
        Map<Integer, Item> pinnedSlots = pendingPinnedSlots.remove(containerId);
        return pinnedSlots == null ? Map.of() : pinnedSlots;
    }
}
