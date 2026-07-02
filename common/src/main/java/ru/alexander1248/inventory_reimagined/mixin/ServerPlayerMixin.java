package ru.alexander1248.inventory_reimagined.mixin;

import net.minecraft.server.level.ServerPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.alexander1248.inventory_reimagined.radial.RadialInventoryHolder;

@Mixin(ServerPlayer.class)
public abstract class ServerPlayerMixin {
    @Inject(method = "restoreFrom", at = @At("TAIL"))
    private void inventory_reimagined$restoreRadialInventory(ServerPlayer oldPlayer, boolean keepEverything, CallbackInfo ci) {
        ((RadialInventoryHolder) this).inventory_reimagined$setRadialInventory(
                ((RadialInventoryHolder) oldPlayer).inventory_reimagined$getRadialInventory()
        );
    }
}
