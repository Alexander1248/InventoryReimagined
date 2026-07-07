package ru.alexander1248.inventory_reimagined.mixin;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.AbstractContainerMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.alexander1248.inventory_reimagined.network.InventoryReimaginedNetwork;
import ru.alexander1248.inventory_reimagined.radial.RadialInventoryHolder;

@Mixin(ServerPlayer.class)
public abstract class ServerPlayerMixin {
    @Unique
    private int inventory_reimagined$pinnedSlotSyncTicks;

    @Inject(method = "restoreFrom", at = @At("TAIL"))
    private void inventory_reimagined$restoreRadialInventory(ServerPlayer oldPlayer, boolean keepEverything, CallbackInfo ci) {
        ((RadialInventoryHolder) this).inventory_reimagined$setRadialInventory(
                ((RadialInventoryHolder) oldPlayer).inventory_reimagined$getRadialInventory()
        );
    }

    @Inject(method = "initMenu", at = @At("TAIL"))
    private void inventory_reimagined$syncPinnedSlots(AbstractContainerMenu menu, CallbackInfo ci) {
        inventory_reimagined$schedulePinnedSlotSync();
    }

    @Inject(method = "initInventoryMenu", at = @At("TAIL"))
    private void inventory_reimagined$syncInventoryPinnedSlots(CallbackInfo ci) {
        inventory_reimagined$schedulePinnedSlotSync();
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void inventory_reimagined$syncPinnedSlotsAfterMenuOpen(CallbackInfo ci) {
        if (inventory_reimagined$pinnedSlotSyncTicks <= 0) {
            return;
        }

        inventory_reimagined$pinnedSlotSyncTicks--;
        InventoryReimaginedNetwork.syncPinnedSlots((ServerPlayer) (Object) this);
        InventoryReimaginedNetwork.syncSortableSlots((ServerPlayer) (Object) this);
    }

    @Unique
    private void inventory_reimagined$schedulePinnedSlotSync() {
        inventory_reimagined$pinnedSlotSyncTicks = 10;
    }
}
