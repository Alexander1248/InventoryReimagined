package ru.alexander1248.inventory_reimagined.inventory;

import net.minecraft.world.item.Item;

public interface ContainerPinning {
    boolean inventory_reimagined$isPinned(int slot);
    Item inventory_reimagined$getPinnedItem(int slot);
    void inventory_reimagined$pin(int slot, Item item);
    void inventory_reimagined$unpin(int slot);
    void inventory_reimagined$clearPinned();
    int[] inventory_reimagined$getPinnedSlots();
}
