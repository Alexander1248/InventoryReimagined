package ru.alexander1248.inventory_reimagined.inventory;

import net.minecraft.world.Container;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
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
        ContainerPinning pinning = (ContainerPinning) container;
        ItemStack[] itemStacks = countAllItems(container, pinning);
        Map<Item, List<Integer>> pinnedSlots = getPinnedSlots(pinning);
        Arrays.sort(itemStacks, new ItemStackComparator(options, pinnedSlots.keySet()));

        int slotIndex = 0;
        for (ItemStack itemStack : itemStacks) {
            var item = itemStack.getItem();
            var count = itemStack.getCount();
            if (pinnedSlots.containsKey(item)) {
                for (Integer slot : pinnedSlots.get(item)) {
                    ItemStack pinnedStack = container.getItem(slot);
                    if (!pinnedStack.isEmpty() && !pinnedStack.is(item)) {
                        continue;
                    }

                    boolean samePinnedItem = !pinnedStack.isEmpty() && pinnedStack.is(item);
                    int currentCount = samePinnedItem ? pinnedStack.getCount() : 0;
                    int slotLimit = Math.min(container.getMaxStackSize(), samePinnedItem ? pinnedStack.getMaxStackSize() : new ItemStack(item).getMaxStackSize());
                    int space = Math.max(0, slotLimit - currentCount);
                    int movedCount = Math.min(count, space);
                    if (movedCount > 0) {
                        container.setItem(slot, new ItemStack(item, currentCount + movedCount));
                        count -= movedCount;
                    }
                }
                if (count == 0) continue;
            }
            while (count > 0) {
                while (slotIndex < container.getContainerSize() && !canPlaceSortedStack(container, pinning, slotIndex, item, options)) {
                    slotIndex++;
                }
                if (slotIndex >= container.getContainerSize()) {
                    itemOverflowHandler.accept(new ItemStack(item, count));
                    count = 0;
                    break;
                }
                int slotLimit = Math.min(container.getMaxStackSize(), itemStack.getMaxStackSize());
                int slotCount = Math.min(count, slotLimit);
                container.setItem(slotIndex++, new ItemStack(item, slotCount));
                count -= slotCount;
            }
        }
    }

    private static boolean canPlaceSortedStack(Container container, ContainerPinning pinning, int slot, Item item, SortingOptions options) {
        if (!container.getItem(slot).isEmpty()) {
            return false;
        }

        if (!pinning.inventory_reimagined$isPinned(slot)) {
            return true;
        }

        Item pinnedItem = pinning.inventory_reimagined$getPinnedItem(slot);
        return pinnedItem == item || options.allowForeignPinnedSlots;
    }

    private static @NotNull Map<Item, List<Integer>> getPinnedSlots(ContainerPinning pinning) {
        Map<Item, List<Integer>> pinnedSlots = new HashMap<>();
        for (int i : pinning.inventory_reimagined$getPinnedSlots()) {
            Item pinnedItem = pinning.inventory_reimagined$getPinnedItem(i);
            if (pinnedItem != null) {
                pinnedSlots.computeIfAbsent(pinnedItem, k -> new ArrayList<>()).add(i);
            }
        }
        return pinnedSlots;
    }

    private static ItemStack @NotNull [] countAllItems(Container container, ContainerPinning pinning) {
        Map<Item, Integer> itemCounts = new HashMap<>();
        for (int i = 0; i < container.getContainerSize(); i++) {
            if (isPinnedItemInItsSlot(container, pinning, i)) {
                continue;
            }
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
        return itemStacks;
    }

    private static boolean isPinnedItemInItsSlot(Container container, ContainerPinning pinning, int slot) {
        if (!pinning.inventory_reimagined$isPinned(slot)) {
            return false;
        }

        Item pinnedItem = pinning.inventory_reimagined$getPinnedItem(slot);
        ItemStack stack = container.getItem(slot);
        return pinnedItem != null && !stack.isEmpty() && stack.is(pinnedItem);
    }
}
