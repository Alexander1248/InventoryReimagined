package ru.alexander1248.inventory_reimagined.mixin;

import net.minecraft.world.Container;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.entity.BaseContainerBlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.alexander1248.inventory_reimagined.InventoryReimagined;
import ru.alexander1248.inventory_reimagined.inventory.ContainerPinning;
import ru.alexander1248.inventory_reimagined.inventory.PinnedSlotsData;
import ru.alexander1248.inventory_reimagined.inventory.SortableContainer;

import java.util.HashMap;
import java.util.Map;

@Mixin(BaseContainerBlockEntity.class)
public class BaseContainerBlockEntityMixin implements SortableContainer {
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
    public void inventory_reimagined$pin(int slot, Item item) {
        if (!InventoryReimagined.CONFIG.enableItemPinning() || item == null) return;
        inventory_reimagined$pinnedSlots.put(slot, item);
    }

    @Override
    public void inventory_reimagined$unpin(int slot) {
        if (!InventoryReimagined.CONFIG.enableItemPinning()) return;
        inventory_reimagined$pinnedSlots.remove(slot);
    }

    @Override
    public void inventory_reimagined$clearPinned() {
        if (!InventoryReimagined.CONFIG.enableItemPinning()) return;
        inventory_reimagined$pinnedSlots.clear();
    }
    @Override
    public int[] inventory_reimagined$getPinnedSlots() {
        if (!InventoryReimagined.CONFIG.enableItemPinning()) return new int[0];
        return inventory_reimagined$pinnedSlots.keySet().stream().mapToInt(Integer::intValue).toArray();
    }

    @Inject(method = "loadAdditional", at = @At("TAIL"))
    private void inventory_reimagined$loadPinnedSlots(net.minecraft.nbt.CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries, CallbackInfo ci) {
        PinnedSlotsData.read(tag, this);
    }

    @Inject(method = "saveAdditional", at = @At("TAIL"))
    private void inventory_reimagined$savePinnedSlots(net.minecraft.nbt.CompoundTag tag, net.minecraft.core.HolderLookup.Provider registries, CallbackInfo ci) {
        PinnedSlotsData.write(tag, this);
    }
}
