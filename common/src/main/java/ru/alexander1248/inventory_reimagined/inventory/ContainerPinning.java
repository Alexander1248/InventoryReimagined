package ru.alexander1248.inventory_reimagined.inventory;

import net.minecraft.world.item.Item;

public interface ContainerPinning {
    boolean inventory_reimagined$isPinned(int slot);
    Item inventory_reimagined$getPinnedItem(int slot);
    void inventory_reimagined$setPinned(int slot, boolean pinned);
    void inventory_reimagined$clearPinnedSlots();
    int[] inventory_reimagined$getPinnedSlots();
}
