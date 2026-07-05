package ru.alexander1248.inventory_reimagined.mixin;

import net.minecraft.world.Container;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import ru.alexander1248.inventory_reimagined.InventoryReimagined;
import ru.alexander1248.inventory_reimagined.inventory.ContainerPinning;

import java.util.HashMap;
import java.util.Map;

@Mixin(BaseContainerBlockEntity.class)
public class BaseContainerBlockEntityMixin implements ContainerPinning {
    @Unique
    private final Map<Integer, Item> inventory_reimagined$pinnedSlots = new HashMap<>();

    @Override
    public boolean inventory_reimagined$isPinned(int slot) {
        if (!InventoryReimagined.CONFIG.enableItemPinning()) return false;
        return inventory_reimagined$pinnedSlots.containsKey(slot);
    }

    @Override
    public Item inventory_reimagined$getPinnedItem(int slot) {
        if (!InventoryReimagined.CONFIG.enableItemPinning()) return null;
        return inventory_reimagined$pinnedSlots.get(slot);
    }

    @Override
    public void inventory_reimagined$setPinned(int slot, boolean pinned) {
        if (!InventoryReimagined.CONFIG.enableItemPinning()) return;
        if (pinned)
            inventory_reimagined$pinnedSlots.put(
                    slot,
                    ((Container) this).getItem(slot).getItem()
            );
         else inventory_reimagined$pinnedSlots.remove(slot);
    }
    @Override
    public void inventory_reimagined$clearPinnedSlots() {
        if (!InventoryReimagined.CONFIG.enableItemPinning()) return;
        inventory_reimagined$pinnedSlots.clear();
    }
    @Override
    public int[] inventory_reimagined$getPinnedSlots() {
        if (!InventoryReimagined.CONFIG.enableItemPinning()) return new int[0];
        return inventory_reimagined$pinnedSlots.keySet().stream().mapToInt(Integer::intValue).toArray();
    }
}
