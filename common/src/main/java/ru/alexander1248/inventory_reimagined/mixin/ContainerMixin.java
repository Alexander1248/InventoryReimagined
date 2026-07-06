package ru.alexander1248.inventory_reimagined.mixin;

import net.minecraft.world.Container;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.alexander1248.inventory_reimagined.InventoryReimagined;
import ru.alexander1248.inventory_reimagined.inventory.ContainerPinning;

import java.util.HashMap;
import java.util.Map;

@Mixin(Container.class)
public interface ContainerMixin extends ContainerPinning {
    @Inject(method = "getMaxStackSize()I", at = @At("RETURN"), cancellable = true)
    private void inventory_reimagined$getMaxStackSize(CallbackInfoReturnable<Integer> cir) {
        cir.setReturnValue(InventoryReimagined.CONFIG.containerMaxStackSize());
    }

    default boolean inventory_reimagined$isPinned(int slot) {
        return false;
    }
    default Item inventory_reimagined$getPinnedItem(int slot) {
        return null;
    }
    default void inventory_reimagined$setPinned(int slot, boolean pinned) {
    }
    default void inventory_reimagined$pin(int slot, Item item) {
    }
    default void inventory_reimagined$unpin(int slot) {
    }
    default void inventory_reimagined$clearPinned() {
    }
    default int[] inventory_reimagined$getPinnedSlots() {
        return new int[0];
    }
}
