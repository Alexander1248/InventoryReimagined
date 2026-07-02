package ru.alexander1248.inventory_reimagined.radial;

import net.minecraft.world.item.ItemStack;

import java.util.List;

public interface RadialInventoryHolder {
    List<ItemStack> inventory_reimagined$getRadialInventory();

    void inventory_reimagined$setRadialInventory(List<ItemStack> stacks);
}
