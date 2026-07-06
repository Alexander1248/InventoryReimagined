package ru.alexander1248.inventory_reimagined.inventory;


import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.Collection;
import java.util.Comparator;

public record ItemStackComparator(SortingOptions options, Collection<Item> pinnedItems) implements Comparator<ItemStack> {
    @Override
    public int compare(ItemStack stack1, ItemStack stack2) {
        if (stack1.isEmpty() && stack2.isEmpty()) return 0;
        if (stack1.isEmpty()) return 1;
        if (stack2.isEmpty()) return -1;

        int result = compareByConfiguredPriorities(stack1, stack2);
        if (result == 0) {
            result = stack1.getItem().getDescription().getString().compareTo(stack2.getItem().getDescription().getString());
        }
        int pinPriority = pinnedItems.contains(stack1.getItem()) ? -1 : pinnedItems.contains(stack2.getItem()) ? 1 : 0;
        return (options.ascending ? result : -result) + pinPriority * 5;
    }

    private int compareByConfiguredPriorities(ItemStack stack1, ItemStack stack2) {
        int countResult = Integer.compare(stack1.getCount(), stack2.getCount());
        int damageResult = Integer.compare(stack1.getDamageValue(), stack2.getDamageValue());
        int alphabetResult = stack1.getItem().getDescription().getString().compareTo(stack2.getItem().getDescription().getString());

        PriorityComparison[] comparisons = {
                new PriorityComparison(options.countPriority, countResult),
                new PriorityComparison(options.damagePriority, damageResult),
                new PriorityComparison(options.alphabetOrderPriority, alphabetResult)
        };

        java.util.Arrays.sort(comparisons, (first, second) -> Float.compare(second.priority, first.priority));
        for (PriorityComparison comparison : comparisons) {
            if (comparison.priority > 0.0f && comparison.result != 0) {
                return comparison.result;
            }
        }
        return 0;
    }

    private record PriorityComparison(float priority, int result) {
    }
}
