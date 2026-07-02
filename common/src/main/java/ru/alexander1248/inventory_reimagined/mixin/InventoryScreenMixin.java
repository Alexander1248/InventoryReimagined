package ru.alexander1248.inventory_reimagined.mixin;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.alexander1248.inventory_reimagined.network.packets.*;
import ru.alexander1248.inventory_reimagined.radial.InventoryScreenRadialAccess;
import ru.alexander1248.inventory_reimagined.radial.RadialInventoryData;
import ru.alexander1248.inventory_reimagined.radial.RadialInventoryHolder;
import ru.alexander1248.inventory_reimagined.radial.ui.RadialMenuComponent;

@Mixin(InventoryScreen.class)
public abstract class InventoryScreenMixin extends AbstractContainerScreen<AbstractContainerMenu> implements InventoryScreenRadialAccess {
    @Unique
    private RadialMenuComponent inventory_reimagined$radialMenu;

    @Unique
    private boolean inventory_reimagined$consumeNextRelease;

    @Unique
    private int inventory_reimagined$lastMouseX;

    @Unique
    private int inventory_reimagined$lastMouseY;

    public InventoryScreenMixin(AbstractContainerMenu menu, Inventory inventory, net.minecraft.network.chat.Component title) {
        super(menu, inventory, title);
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void inventory_reimagined$initRadialMenu(CallbackInfo ci) {
        if (RadialInventoryData.slotCount() <= 0) {
            inventory_reimagined$radialMenu = null;
            return;
        }

        var settings = RadialMenuComponent.Settings.defaults();
        settings.innerRadius = 18.0f;
        settings.outerRadius = 54.0f;
        settings.centerRadius = 15.0f;
        settings.deadzoneRadius = 10.0f;
        settings.hitboxSize = 26;
        settings.hoverScaleBoost = 0.05f;
        settings.hoverScalePulse = 0.02f;
        settings.hoverItemOffset = 1.5f;
        settings.openAnimationMs = 120L;

        if (this.minecraft == null || this.minecraft.player == null) {
            inventory_reimagined$radialMenu = null;
            return;
        }
        inventory_reimagined$radialMenu = new RadialMenuComponent(
                ((RadialInventoryHolder) this.minecraft.player).inventory_reimagined$getRadialInventory(),
                index -> {},
                settings
        );
        inventory_reimagined$radialMenu.setSelectionMode(RadialMenuComponent.SelectionMode.INTERSECTION);
        inventory_reimagined$radialMenu.open();
        new RequestRadialInventoryPacket().sendToServer();
    }

    @Inject(method = "render", at = @At("TAIL"))
    private void inventory_reimagined$renderRadialMenu(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        if (inventory_reimagined$radialMenu == null) {
            return;
        }

        inventory_reimagined$lastMouseX = mouseX;
        inventory_reimagined$lastMouseY = mouseY;

        int centerX = this.leftPos - 60;
        int centerY = this.topPos + 84;

        inventory_reimagined$radialMenu.setCenter(centerX, centerY);
        inventory_reimagined$radialMenu.render(guiGraphics, this.font, mouseX, mouseY, partialTick);
    }

    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    private void inventory_reimagined$interactWithRadialMenu(double mouseX, double mouseY, int button, CallbackInfoReturnable<Boolean> cir) {
        if (button != 0 || inventory_reimagined$radialMenu == null) {
            return;
        }

        int index = inventory_reimagined$radialMenu.findIndexAt(mouseX, mouseY);
        if (index >= 0) {
            if (hasShiftDown()) {
                new QuickMoveRadialItemPacket(index).sendToServer();
                cir.setReturnValue(true);
                return;
            }

            inventory_reimagined$consumeNextRelease = this.menu.getCarried().isEmpty();
            new PutRadialItemPacket(index).sendToServer();
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "mouseReleased", at = @At("HEAD"), cancellable = true)
    private void inventory_reimagined$consumeReleaseAfterRadialPickup(double mouseX, double mouseY, int button, CallbackInfoReturnable<Boolean> cir) {
        if (button == 0 && inventory_reimagined$consumeNextRelease) {
            inventory_reimagined$consumeNextRelease = false;
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
    private void inventory_reimagined$handleRadialHotkeys(int keyCode, int scanCode, int modifiers, CallbackInfoReturnable<Boolean> cir) {
        if (inventory_reimagined$radialMenu == null || this.minecraft == null || this.minecraft.player == null) {
            return;
        }

        int radialIndex = inventory_reimagined$radialMenu.findIndexAt(inventory_reimagined$lastMouseX, inventory_reimagined$lastMouseY);
        if (radialIndex >= 0) {
            if (this.minecraft.options.keyDrop.matches(keyCode, scanCode)) {
                new DropRadialItemPacket(radialIndex, hasControlDown()).sendToServer();
                cir.setReturnValue(true);
                return;
            }

            int hotbarIndex = inventory_reimagined$findHotbarIndex(keyCode, scanCode);
            if (hotbarIndex >= 0 && !hasShiftDown()) {
                new SwapHotbarRadialPacket(radialIndex, hotbarIndex).sendToServer();
                cir.setReturnValue(true);
                return;
            }
        }

        int radialShortcut = inventory_reimagined$findHotbarIndex(keyCode, scanCode);
        if (!hasShiftDown() || radialShortcut < 0 || radialShortcut >= ((RadialInventoryHolder) this.minecraft.player).inventory_reimagined$getRadialInventory().size()) {
            return;
        }

        Slot slot = this.hoveredSlot;
        if (slot == null) {
            return;
        }

        int menuSlot = this.menu.slots.indexOf(slot);
        if (menuSlot < 0) {
            return;
        }

        new SwapInventoryRadialPacket(menuSlot, radialShortcut).sendToServer();
        cir.setReturnValue(true);
    }

    @Unique
    private int inventory_reimagined$findHotbarIndex(int keyCode, int scanCode) {
        for (int index = 0; index < this.minecraft.options.keyHotbarSlots.length; index++) {
            if (this.minecraft.options.keyHotbarSlots[index].matches(keyCode, scanCode)) {
                return index;
            }
        }
        return -1;
    }

    @Override
    public RadialMenuComponent inventory_reimagined$getRadialMenu() {
        return inventory_reimagined$radialMenu;
    }

    @Override
    public boolean inventory_reimagined$getConsumeNextRelease() {
        return inventory_reimagined$consumeNextRelease;
    }

    @Override
    public void inventory_reimagined$setConsumeNextRelease(boolean consumeNextRelease) {
        inventory_reimagined$consumeNextRelease = consumeNextRelease;
    }

    @Override
    public int inventory_reimagined$getLastMouseX() {
        return inventory_reimagined$lastMouseX;
    }

    @Override
    public int inventory_reimagined$getLastMouseY() {
        return inventory_reimagined$lastMouseY;
    }
}
