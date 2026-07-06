package ru.alexander1248.inventory_reimagined.mixin;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import ru.alexander1248.inventory_reimagined.inventory.ContainerPinning;
import ru.alexander1248.inventory_reimagined.inventory.PinnedSlotsData;
import ru.alexander1248.inventory_reimagined.radial.RadialInventoryData;
import ru.alexander1248.inventory_reimagined.radial.RadialInventoryHolder;
import ru.alexander1248.inventory_reimagined.radial.RadialInventoryManager;

import java.util.List;

@Mixin(Player.class)
public abstract class PlayerMixin extends LivingEntity implements RadialInventoryHolder {
    @Shadow
    public abstract Inventory getInventory();

    @Unique
    private final List<ItemStack> inventory_reimagined$radialInventory = RadialInventoryData.createEmpty();

    protected PlayerMixin(EntityType<? extends LivingEntity> entityType, Level level) {
        super(entityType, level);
    }

    @Inject(method = "<init>", at = @At("TAIL"))
    private void inventory_reimagined$registerRadialInventory(Level level, net.minecraft.core.BlockPos blockPos, float rotation, com.mojang.authlib.GameProfile gameProfile, CallbackInfo ci) {
        RadialInventoryManager.register((Player) (Object) this);
        inventory_reimagined$setRadialInventory(inventory_reimagined$radialInventory);
    }

    @Override
    public List<ItemStack> inventory_reimagined$getRadialInventory() {
        return inventory_reimagined$radialInventory;
    }

    @Override
    public void inventory_reimagined$setRadialInventory(List<ItemStack> stacks) {
        List<ItemStack> copy = RadialInventoryData.copyOf(stacks);
        while (inventory_reimagined$radialInventory.size() < copy.size()) {
            inventory_reimagined$radialInventory.add(ItemStack.EMPTY);
        }
        while (inventory_reimagined$radialInventory.size() > copy.size()) {
            inventory_reimagined$radialInventory.remove(inventory_reimagined$radialInventory.size() - 1);
        }
        for (int index = 0; index < copy.size(); index++) {
            inventory_reimagined$radialInventory.set(index, copy.get(index));
        }
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void inventory_reimagined$readRadialInventory(CompoundTag tag, CallbackInfo ci) {
        List<ItemStack> loaded = RadialInventoryData.read(tag, this.level().registryAccess());
        List<ItemStack> overflow = RadialInventoryData.getOverflow(loaded);
        inventory_reimagined$setRadialInventory(loaded);
        PinnedSlotsData.read(tag, (ContainerPinning) getInventory());

        if ((Object) this instanceof ServerPlayer serverPlayer) {
            RadialInventoryManager.storeOverflow(serverPlayer, overflow);
        }
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void inventory_reimagined$writeRadialInventory(CompoundTag tag, CallbackInfo ci) {
        RadialInventoryData.write(tag, inventory_reimagined$radialInventory, this.level().registryAccess());
        PinnedSlotsData.write(tag, (ContainerPinning) getInventory());
    }
}
