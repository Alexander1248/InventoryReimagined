package ru.alexander1248.inventory_reimagined.mixin;

import net.minecraft.world.Container;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import ru.alexander1248.inventory_reimagined.InventoryReimagined;

@Mixin(Container.class)
public interface ContainerMixin {

    @ModifyConstant(method = "getMaxStackSize()I", constant = @Constant(intValue = 99))
    private int inventory_reimagined$getMaxStackSize(int constant) {
        return InventoryReimagined.CONFIG.containerMaxStackSize();
    }
}
