package ru.alexander1248.inventory_reimagined.inventory;

import net.minecraft.world.Container;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import ru.alexander1248.inventory_reimagined.InventoryReimagined;

import java.util.*;
import java.util.function.Consumer;

public class InventorySorter {
    public static void sort(
            Container container,
            SortingOptions options,
            Consumer<ItemStack> itemOverflowHandler
    ) {
        if (!InventoryReimagined.CONFIG.enableInventorySorting()) return;
        Map<Item, Integer> itemCounts = new HashMap<>();
        for (int i = 0; i < container.getContainerSize(); i++) {
            ItemStack itemStack = container.getItem(i);
            if (!itemStack.isEmpty()) {
                Item item = itemStack.getItem();
                itemCounts.put(item, itemCounts.getOrDefault(item, 0) + itemStack.getCount());
                container.removeItemNoUpdate(i);
            }
        }
        ItemStack[] itemStacks = new ItemStack[itemCounts.size()];
        int index = 0;
        for (Map.Entry<Item, Integer> entry : itemCounts.entrySet())
            itemStacks[index++] = new ItemStack(entry.getKey(), entry.getValue());
        Arrays.sort(itemStacks, new ItemStackComparator(options));

        Map<Item, List<Integer>> pinnedSlots = new HashMap<>();
        for (int i : ((ContainerPinning) container).inventory_reimagined$getPinnedSlots())
            pinnedSlots.computeIfAbsent(
                    ((ContainerPinning) container).inventory_reimagined$getPinnedItem(i),
                    k -> new ArrayList<>()
            ).add(i);
        int slotIndex = 0;
        for (ItemStack itemStack : itemStacks) {
            var item = itemStack.getItem();
            var count = itemStack.getCount();
            if (pinnedSlots.containsKey(item)) {
                for (Integer slot : pinnedSlots.get(item)) {
                    int pinnedCount = Math.min(count, container.getMaxStackSize());
                    container.setItem(slot, new ItemStack(item, pinnedCount));
                    count -= pinnedCount;
                }
                if (count == 0) continue;
            }
            while (count > 0) {
                int slotCount = Math.min(count, container.getMaxStackSize());
                container.setItem(slotIndex++, new ItemStack(item, slotCount));
                count -= slotCount;
            }
            itemOverflowHandler.accept(new ItemStack(item, count));
        }
    }
}
