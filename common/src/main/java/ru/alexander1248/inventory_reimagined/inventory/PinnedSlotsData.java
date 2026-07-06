package ru.alexander1248.inventory_reimagined.inventory;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

public final class PinnedSlotsData {
    private static final String TAG_NAME = "InventoryReimaginedPinnedSlots";
    private static final String SLOT_TAG = "Slot";
    private static final String ITEM_TAG = "Item";

    private PinnedSlotsData() {
    }

    public static void write(CompoundTag tag, ContainerPinning pinning) {
        ListTag entries = new ListTag();
        for (int slot : pinning.inventory_reimagined$getPinnedSlots()) {
            Item item = pinning.inventory_reimagined$getPinnedItem(slot);
            if (item == null) {
                continue;
            }

            CompoundTag entry = new CompoundTag();
            entry.putInt(SLOT_TAG, slot);
            entry.putString(ITEM_TAG, BuiltInRegistries.ITEM.getKey(item).toString());
            entries.add(entry);
        }
        tag.put(TAG_NAME, entries);
    }

    public static void read(CompoundTag tag, ContainerPinning pinning) {
        pinning.inventory_reimagined$clearPinned();
        if (!tag.contains(TAG_NAME, Tag.TAG_LIST)) {
            return;
        }

        ListTag entries = tag.getList(TAG_NAME, Tag.TAG_COMPOUND);
        for (int index = 0; index < entries.size(); index++) {
            CompoundTag entry = entries.getCompound(index);
            ResourceLocation itemId = ResourceLocation.tryParse(entry.getString(ITEM_TAG));
            if (itemId == null) {
                continue;
            }

            Item item = BuiltInRegistries.ITEM.get(itemId);
            if (item != null) {
                pinning.inventory_reimagined$pin(entry.getInt(SLOT_TAG), item);
            }
        }
    }
}
