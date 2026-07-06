package ru.alexander1248.inventory_reimagined.inventory;


import net.minecraft.util.Mth;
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

        float result = compareByConfiguredPriorities(stack1, stack2);
        if (result == 0) {
            result = stack1.getItem().getDescription().getString().compareTo(stack2.getItem().getDescription().getString());
        }
        int pinPriority = pinnedItems.contains(stack1.getItem()) ? -1 : pinnedItems.contains(stack2.getItem()) ? 1 : 0;
        return (int)(((options.ascending ? result : -result) + pinPriority * 5) * 100);
    }

    private float compareByConfiguredPriorities(ItemStack stack1, ItemStack stack2) {
        int countResult = Integer.compare(stack1.getCount(), stack2.getCount());
        int damageResult = Integer.compare(stack1.getDamageValue(), stack2.getDamageValue());
        int alphabetResult = Mth.clamp(
                stack1.getItem().getDescription().getString().compareTo(stack2.getItem().getDescription().getString()),
                -1, 1
        );
        return countResult * options.countPriority
                + damageResult * options.damagePriority
                + alphabetResult * options.alphabetOrderPriority
        ;
    }
}
