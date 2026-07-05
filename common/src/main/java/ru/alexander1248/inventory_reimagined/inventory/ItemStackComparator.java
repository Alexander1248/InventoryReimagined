package ru.alexander1248.inventory_reimagined.inventory;


import net.minecraft.world.item.ItemStack;

import java.util.Comparator;

public record ItemStackComparator(SortingOptions options) implements Comparator<ItemStack> {
    @Override
    public int compare(ItemStack stack1, ItemStack stack2) {
        if (stack1.isEmpty() && stack2.isEmpty()) return 0;
        if (stack1.isEmpty()) return 1;
        if (stack2.isEmpty()) return -1;
        return stack1.getItem().getDescription().getString().compareTo(stack2.getItem().getDescription().getString());
    }
}
