package ru.alexander1248.inventory_reimagined.radial;

import net.minecraft.core.RegistryAccess;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.item.ItemStack;
import ru.alexander1248.inventory_reimagined.InventoryReimagined;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public final class RadialInventoryData {
    public static final String TAG_NAME = "InventoryReimaginedRadialSlots";

    private RadialInventoryData() {
    }

    public static int slotCount() {
        return Math.max(0, InventoryReimagined.CONFIG.radialSlotCount());
    }

    public static List<ItemStack> createEmpty() {
        return new ArrayList<>(Collections.nCopies(slotCount(), ItemStack.EMPTY));
    }

    public static List<ItemStack> copyOf(List<ItemStack> stacks) {
        List<ItemStack> normalized = createEmpty();
        for (int index = 0; index < Math.min(slotCount(), stacks.size()); index++) {
            ItemStack stack = stacks.get(index);
            normalized.set(index, stack == null ? ItemStack.EMPTY : stack.copy());
        }
        return normalized;
    }

    public static List<ItemStack> getOverflow(List<ItemStack> stacks) {
        List<ItemStack> overflow = new ArrayList<>();
        for (int index = slotCount(); index < stacks.size(); index++) {
            ItemStack stack = stacks.get(index);
            if (stack != null && !stack.isEmpty()) {
                overflow.add(stack.copy());
            }
        }
        return overflow;
    }

    public static List<ItemStack> read(CompoundTag root, RegistryAccess registryAccess) {
        ListTag items = inventory_reimagined$getList(root, TAG_NAME);
        int size = slotCount();
        for (int index = 0; index < items.size(); index++) {
            CompoundTag entry = inventory_reimagined$getCompound(items, index);
            size = Math.max(size, inventory_reimagined$getInt(entry, "Slot", -1) + 1);
        }

        List<ItemStack> stacks = new ArrayList<>(Collections.nCopies(size, ItemStack.EMPTY));
        for (int index = 0; index < items.size(); index++) {
            CompoundTag entry = inventory_reimagined$getCompound(items, index);
            int slot = inventory_reimagined$getInt(entry, "Slot", -1);
            if (slot < 0 || slot >= stacks.size()) {
                continue;
            }

            ItemStack.parse(registryAccess, inventory_reimagined$getNamedCompound(entry, "Stack"))
                    .ifPresent(stack -> stacks.set(slot, stack));
        }
        return stacks;
    }

    public static void write(CompoundTag root, List<ItemStack> stacks, RegistryAccess registryAccess) {
        ListTag items = new ListTag();
        for (int index = 0; index < Math.min(slotCount(), stacks.size()); index++) {
            ItemStack stack = stacks.get(index);
            if (stack == null || stack.isEmpty()) {
                continue;
            }

            CompoundTag entry = new CompoundTag();
            entry.putInt("Slot", index);
            entry.put("Stack", stack.save(registryAccess, new CompoundTag()));
            items.add(entry);
        }
        root.put(TAG_NAME, items);
    }

    private static ListTag inventory_reimagined$getList(CompoundTag tag, String key) {
        return tag.getList(key, 10);
    }

    private static CompoundTag inventory_reimagined$getCompound(ListTag tag, int index) {
        return tag.getCompound(index);
    }

    private static CompoundTag inventory_reimagined$getNamedCompound(CompoundTag tag, String key) {
        return tag.getCompound(key);
    }

    private static int inventory_reimagined$getInt(CompoundTag tag, String key, int fallback) {
        return tag.getInt(key);
    }
}
