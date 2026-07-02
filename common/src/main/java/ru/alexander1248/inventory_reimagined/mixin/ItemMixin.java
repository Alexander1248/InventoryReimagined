package ru.alexander1248.inventory_reimagined.mixin;

import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.alexander1248.inventory_reimagined.InventoryReimagined;

@Mixin(Item.class)
public class ItemMixin {
    @Mutable
    @Final
    @Shadow
    public static int ABSOLUTE_MAX_STACK_SIZE;

    @Inject(method = "<clinit>", at = @org.spongepowered.asm.mixin.injection.At("RETURN"))
    private static void init(CallbackInfo ci) {
        ABSOLUTE_MAX_STACK_SIZE = InventoryReimagined.CONFIG.containerMaxStackSize();
    }
}
