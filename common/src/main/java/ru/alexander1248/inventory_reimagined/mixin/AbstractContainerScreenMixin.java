package ru.alexander1248.inventory_reimagined.mixin;

import net.minecraft.Util;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.alexander1248.inventory_reimagined.InventoryReimagined;
import ru.alexander1248.inventory_reimagined.client.InventoryReimaginedClientKeys;
import ru.alexander1248.inventory_reimagined.inventory.ContainerPinning;
import ru.alexander1248.inventory_reimagined.inventory.SortingOptions;
import ru.alexander1248.inventory_reimagined.network.packets.PinSlotPacket;
import ru.alexander1248.inventory_reimagined.network.packets.SortInventoryPacket;

import java.util.HashMap;
import java.util.Map;

@Mixin(AbstractContainerScreen.class)
public abstract class AbstractContainerScreenMixin<T extends AbstractContainerMenu> extends Screen implements ru.alexander1248.inventory_reimagined.client.PinnedSlotsScreenAccess {
    @Unique
    private static final ResourceLocation INVENTORY_REIMAGINED_SORT_TEXTURE = ResourceLocation.fromNamespaceAndPath(
            InventoryReimagined.MOD_ID,
            "textures/gui/sort_button.png"
    );
    @Unique
    private static final ResourceLocation INVENTORY_REIMAGINED_PIN_TEXTURE = ResourceLocation.fromNamespaceAndPath(
            InventoryReimagined.MOD_ID,
            "textures/gui/pin.png"
    );
    @Unique
    private static final int INVENTORY_REIMAGINED_PANEL_WIDTH = 112;
    @Unique
    private static final int INVENTORY_REIMAGINED_PANEL_HEIGHT = 132;

    @Shadow
    protected int leftPos;
    @Shadow
    protected int topPos;
    @Shadow
    protected int imageWidth;
    @Shadow
    protected int imageHeight;
    @Shadow
    protected Slot hoveredSlot;
    @Shadow
    @Final
    protected T menu;

    @Unique
    private final SortingOptions inventory_reimagined$sortingOptions = new SortingOptions();
    @Unique
    private boolean inventory_reimagined$sortPanelOpen;
    @Unique
    private long inventory_reimagined$sortPanelToggleTime;
    @Unique
    private int inventory_reimagined$draggedSlider = -1;
    @Unique
    private int inventory_reimagined$lastHoveredMenuSlot = -1;
    @Unique
    private int inventory_reimagined$sortTargetMenuSlot = -1;
    @Unique
    private final Map<Integer, Item> inventory_reimagined$screenPinnedSlots = new HashMap<>();

    protected AbstractContainerScreenMixin(Component title) {
        super(title);
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void inventory_reimagined$initSortingControls(CallbackInfo ci) {
        inventory_reimagined$sortPanelOpen = false;
        inventory_reimagined$sortPanelToggleTime = Util.getMillis();
        inventory_reimagined$draggedSlider = -1;
        inventory_reimagined$lastHoveredMenuSlot = -1;
        inventory_reimagined$sortTargetMenuSlot = inventory_reimagined$defaultSortTargetMenuSlot();
        inventory_reimagined$screenPinnedSlots.clear();
        inventory_reimagined$screenPinnedSlots.putAll(InventoryReimaginedClientKeys.consumePendingPinnedSlots(menu.containerId));
    }

    @Inject(
            method = "renderSlot(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/world/inventory/Slot;)V",
            at = @At("TAIL")
    )
    private void inventory_reimagined$renderPinOverlay(GuiGraphics guiGraphics, Slot slot, CallbackInfo ci) {
        if (slot == hoveredSlot) {
            inventory_reimagined$lastHoveredMenuSlot = menu.slots.indexOf(slot);
        }

        if (InventoryReimagined.CONFIG.enableItemPinning() && slot.container instanceof ContainerPinning pinning) {
            int menuSlot = menu.slots.indexOf(slot);
            if (inventory_reimagined$isPinned(menuSlot, slot, pinning)) {
                inventory_reimagined$renderPinnedGhostItem(guiGraphics, menuSlot, slot, pinning);
            }
        }
    }

    @Inject(method = "render", at = @At("TAIL"))
    private void inventory_reimagined$renderSortingControls(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        inventory_reimagined$applyPendingPinnedSlots();
        inventory_reimagined$renderPinnedSlotOverlays(guiGraphics);

        if (!InventoryReimagined.CONFIG.enableInventorySorting()) {
            return;
        }

        inventory_reimagined$renderSortButton(guiGraphics, mouseX, mouseY);
        inventory_reimagined$renderSortPanel(guiGraphics, mouseX, mouseY);
    }

    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    private void inventory_reimagined$handleSortingClick(double mouseX, double mouseY, int button, CallbackInfoReturnable<Boolean> cir) {
        if (button != 0) {
            return;
        }

        if (!InventoryReimagined.CONFIG.enableInventorySorting()) {
            return;
        }

        if (inventory_reimagined$isInsideSortButton(mouseX, mouseY)) {
            inventory_reimagined$sortPanelOpen = !inventory_reimagined$sortPanelOpen;
            inventory_reimagined$sortPanelToggleTime = Util.getMillis();
            if (inventory_reimagined$sortPanelOpen) {
                inventory_reimagined$sortTargetMenuSlot = inventory_reimagined$resolveSortTargetMenuSlot();
            }
            cir.setReturnValue(true);
            return;
        }

        if (!inventory_reimagined$sortPanelOpen) {
            return;
        }

        if (inventory_reimagined$isInsideApplySortButton(mouseX, mouseY)) {
            new SortInventoryPacket(inventory_reimagined$sortingOptions, inventory_reimagined$sortTargetMenuSlot).sendToServer();
            cir.setReturnValue(true);
            return;
        }

        int slider = inventory_reimagined$sliderAt(mouseX, mouseY);
        if (slider >= 0) {
            inventory_reimagined$draggedSlider = slider;
            inventory_reimagined$updateSlider(slider, mouseX);
            cir.setReturnValue(true);
            return;
        }

        if (inventory_reimagined$isInsideAscendingToggle(mouseX, mouseY)) {
            inventory_reimagined$sortingOptions.ascending = !inventory_reimagined$sortingOptions.ascending;
            cir.setReturnValue(true);
            return;
        }

        if (inventory_reimagined$isInsideForeignPinnedSlotsToggle(mouseX, mouseY)) {
            inventory_reimagined$sortingOptions.allowForeignPinnedSlots = !inventory_reimagined$sortingOptions.allowForeignPinnedSlots;
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "mouseDragged", at = @At("HEAD"), cancellable = true)
    private void inventory_reimagined$handleSliderDrag(double mouseX, double mouseY, int button, double dragX, double dragY, CallbackInfoReturnable<Boolean> cir) {
        if (button == 0 && inventory_reimagined$draggedSlider >= 0) {
            inventory_reimagined$updateSlider(inventory_reimagined$draggedSlider, mouseX);
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "mouseReleased", at = @At("HEAD"))
    private void inventory_reimagined$releaseSlider(double mouseX, double mouseY, int button, CallbackInfoReturnable<Boolean> cir) {
        if (button == 0) {
            inventory_reimagined$draggedSlider = -1;
        }
    }

    @Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
    private void inventory_reimagined$handlePinSlotKeyPress(int keyCode, int scanCode, int modifiers, CallbackInfoReturnable<Boolean> cir) {
        if (InventoryReimagined.CONFIG.enableItemPinning() && InventoryReimaginedClientKeys.matchesPinSlotKey(keyCode, scanCode)) {
            if (inventory_reimagined$tryToggleHoveredPin()) {
                cir.setReturnValue(true);
            }
        }
    }

    @Unique
    private boolean inventory_reimagined$tryToggleHoveredPin() {
        if (hoveredSlot == null || !(hoveredSlot.container instanceof ContainerPinning pinning)) {
            return false;
        }

        int menuSlot = menu.slots.indexOf(hoveredSlot);
        boolean pinned = !inventory_reimagined$isPinned(menuSlot, hoveredSlot, pinning);
        var item = hoveredSlot.getItem();
        if (item.isEmpty()) item = menu.getCarried();
        if (pinned && item.isEmpty()) {
            return false;
        }

        if (pinned) {
            inventory_reimagined$screenPinnedSlots.put(menuSlot, item.getItem());
            pinning.inventory_reimagined$pin(hoveredSlot.getContainerSlot(), item.getItem());
            new PinSlotPacket(menuSlot, item.getItem()).sendToServer();
        } else {
            inventory_reimagined$screenPinnedSlots.remove(menuSlot);
            pinning.inventory_reimagined$unpin(hoveredSlot.getContainerSlot());
            new PinSlotPacket(menuSlot).sendToServer();
        }

        return true;
    }

    @Unique
    private void inventory_reimagined$applyPendingPinnedSlots() {
        if (!InventoryReimaginedClientKeys.hasPendingPinnedSlots(menu.containerId)) {
            return;
        }

        inventory_reimagined$setPinnedSlots(InventoryReimaginedClientKeys.consumePendingPinnedSlots(menu.containerId));
    }

    @Unique
    private void inventory_reimagined$renderPinnedSlotOverlays(GuiGraphics guiGraphics) {
        if (!InventoryReimagined.CONFIG.enableItemPinning()) {
            return;
        }

        for (int menuSlot = 0; menuSlot < menu.slots.size(); menuSlot++) {
            Slot slot = menu.slots.get(menuSlot);
            if (!(slot.container instanceof ContainerPinning pinning)) {
                continue;
            }

            boolean pinned = inventory_reimagined$isPinned(menuSlot, slot, pinning);
            if (!pinned) {
                continue;
            }

            inventory_reimagined$renderPinIcon(guiGraphics, slot);
        }
    }

    @Unique
    private void inventory_reimagined$renderPinnedGhostItem(GuiGraphics guiGraphics, int menuSlot, Slot slot, ContainerPinning pinning) {
        if (!slot.getItem().isEmpty()) {
            return;
        }

        Item pinnedItem = inventory_reimagined$getPinnedItem(menuSlot, slot, pinning);
        if (pinnedItem == null) {
            return;
        }

        int x = slot.x;
        int y = slot.y;
        PoseStack pose = guiGraphics.pose();

        pose.pushPose();
        pose.translate(x + 2.0f, y + 3.0f, 0.0f);
        pose.scale(0.75f, 0.75f, 1.0f);
        guiGraphics.renderItem(new ItemStack(pinnedItem), 0, 0);
        pose.popPose();
        guiGraphics.flush();

        RenderSystem.disableDepthTest();
        pose.pushPose();
        pose.translate(0.0f, 0.0f, 300.0f);
        guiGraphics.fill(x, y, x + 16, y + 16, 0xB8A0A0A0);
        pose.popPose();
        guiGraphics.flush();
        RenderSystem.enableDepthTest();
    }

    @Unique
    private void inventory_reimagined$renderPinIcon(GuiGraphics guiGraphics, Slot slot) {
        PoseStack pose = guiGraphics.pose();
        RenderSystem.disableDepthTest();
        pose.pushPose();
        pose.translate(0.0f, 0.0f, 700.0f);
        guiGraphics.setColor(1.0f, 1.0f, 1.0f, 1.0f);
        guiGraphics.blit(INVENTORY_REIMAGINED_PIN_TEXTURE, leftPos + slot.x + 9, topPos + slot.y - 1, 0, 0, 8, 8, 8, 8);
        guiGraphics.setColor(1.0f, 1.0f, 1.0f, 1.0f);
        pose.popPose();
        RenderSystem.enableDepthTest();
    }

    @Unique
    private boolean inventory_reimagined$isPinned(int menuSlot, Slot slot, ContainerPinning pinning) {
        return inventory_reimagined$screenPinnedSlots.containsKey(menuSlot) || pinning.inventory_reimagined$isPinned(slot.getContainerSlot());
    }

    @Unique
    private Item inventory_reimagined$getPinnedItem(int menuSlot, Slot slot, ContainerPinning pinning) {
        Item screenPinnedItem = inventory_reimagined$screenPinnedSlots.get(menuSlot);
        return screenPinnedItem != null ? screenPinnedItem : pinning.inventory_reimagined$getPinnedItem(slot.getContainerSlot());
    }

    @Override
    public int inventory_reimagined$getContainerId() {
        return menu.containerId;
    }

    @Override
    public void inventory_reimagined$setPinnedSlots(Map<Integer, Item> pinnedSlots) {
        inventory_reimagined$screenPinnedSlots.clear();
        inventory_reimagined$screenPinnedSlots.putAll(pinnedSlots);
    }

    @Unique
    private void inventory_reimagined$renderSortButton(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        int x = inventory_reimagined$sortButtonX();
        int y = inventory_reimagined$sortButtonY();
        boolean hovered = inventory_reimagined$isInsideSortButton(mouseX, mouseY);
        guiGraphics.fill(x - 1, y - 1, x + 18, y + 18, hovered || inventory_reimagined$sortPanelOpen ? 0xCC8F8F8F : 0xAA3F3F3F);
        guiGraphics.fill(x, y, x + 17, y + 17, hovered || inventory_reimagined$sortPanelOpen ? 0xFFDFDFDF : 0xFFC6C6C6);
        guiGraphics.blit(INVENTORY_REIMAGINED_SORT_TEXTURE, x + 1, y + 1, 0, 0, 16, 16, 16, 16);
    }

    @Unique
    private void inventory_reimagined$renderSortPanel(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        float progress = inventory_reimagined$panelProgress();
        if (progress <= 0.0f) {
            return;
        }

        int x = inventory_reimagined$panelX(progress);
        int y = inventory_reimagined$panelY();
        guiGraphics.fill(x, y, x + INVENTORY_REIMAGINED_PANEL_WIDTH, y + INVENTORY_REIMAGINED_PANEL_HEIGHT, 0xE81D1F24);
        guiGraphics.fill(x, y, x + INVENTORY_REIMAGINED_PANEL_WIDTH, y + 1, 0xFF6F7682);
        guiGraphics.fill(x, y, x + 1, y + INVENTORY_REIMAGINED_PANEL_HEIGHT, 0xFF6F7682);
        guiGraphics.fill(x + INVENTORY_REIMAGINED_PANEL_WIDTH - 1, y, x + INVENTORY_REIMAGINED_PANEL_WIDTH, y + INVENTORY_REIMAGINED_PANEL_HEIGHT, 0xFF111318);
        guiGraphics.fill(x, y + INVENTORY_REIMAGINED_PANEL_HEIGHT - 1, x + INVENTORY_REIMAGINED_PANEL_WIDTH, y + INVENTORY_REIMAGINED_PANEL_HEIGHT, 0xFF111318);

        guiGraphics.drawString(font, Component.translatable("gui.inventory_reimagined.sorting.title"), x + 8, y + 7, 0xFFECECEC, false);
        inventory_reimagined$renderSlider(guiGraphics, x, y, 0, Component.translatable("gui.inventory_reimagined.sorting.count"), inventory_reimagined$sortingOptions.countPriority);
        inventory_reimagined$renderSlider(guiGraphics, x, y, 1, Component.translatable("gui.inventory_reimagined.sorting.damage"), inventory_reimagined$sortingOptions.damagePriority);
        inventory_reimagined$renderSlider(guiGraphics, x, y, 2, Component.translatable("gui.inventory_reimagined.sorting.name"), inventory_reimagined$sortingOptions.alphabetOrderPriority);

        int toggleX = x + 8;
        int toggleY = y + 79;
        boolean toggleHovered = inventory_reimagined$isInsideAscendingToggle(mouseX, mouseY);
        guiGraphics.fill(toggleX, toggleY, toggleX + 96, toggleY + 12, toggleHovered ? 0xFF575D67 : 0xFF393E46);
        guiGraphics.drawString(
                font,
                inventory_reimagined$sortingOptions.ascending
                        ? Component.translatable("gui.inventory_reimagined.sorting.ascending")
                        : Component.translatable("gui.inventory_reimagined.sorting.descending"),
                toggleX + 5,
                toggleY + 2,
                0xFFECECEC,
                false
        );

        int pinToggleY = y + 93;
        boolean pinToggleHovered = inventory_reimagined$isInsideForeignPinnedSlotsToggle(mouseX, mouseY);
        guiGraphics.fill(toggleX, pinToggleY, toggleX + 96, pinToggleY + 12, pinToggleHovered ? 0xFF575D67 : 0xFF393E46);
        guiGraphics.drawString(
                font,
                inventory_reimagined$sortingOptions.allowForeignPinnedSlots
                        ? Component.translatable("gui.inventory_reimagined.sorting.foreign_pins.allowed")
                        : Component.translatable("gui.inventory_reimagined.sorting.foreign_pins.reserved"),
                toggleX + 5,
                pinToggleY + 2,
                0xFFECECEC,
                false
        );

        int sortX = inventory_reimagined$applySortButtonX();
        int sortY = inventory_reimagined$applySortButtonY();
        boolean sortHovered = inventory_reimagined$isInsideApplySortButton(mouseX, mouseY);
        guiGraphics.fill(sortX, sortY, sortX + 96, sortY + 16, sortHovered ? 0xFF78925E : 0xFF5E7448);
        guiGraphics.drawString(font, Component.translatable("gui.inventory_reimagined.sorting.apply"), sortX + 28, sortY + 4, 0xFFFFFFFF, false);
    }

    @Unique
    private void inventory_reimagined$renderSlider(GuiGraphics guiGraphics, int panelX, int panelY, int index, Component label, float value) {
        int x = panelX + 8;
        int y = panelY + 23 + index * 18;
        guiGraphics.drawString(font, label, x, y, 0xFFD8D8D8, false);
        int trackX = x + 44;
        int trackY = y + 4;
        guiGraphics.fill(trackX, trackY, trackX + 52, trackY + 3, 0xFF252830);
        int knobX = trackX + Math.round(inventory_reimagined$clamp01(value) * 52.0f);
        guiGraphics.fill(knobX - 2, trackY - 3, knobX + 3, trackY + 6, 0xFFE7E0B6);
    }

    @Unique
    private float inventory_reimagined$panelProgress() {
        float progress = Math.min(1.0f, (Util.getMillis() - inventory_reimagined$sortPanelToggleTime) / 140.0f);
        return inventory_reimagined$sortPanelOpen ? progress : 1.0f - progress;
    }

    @Unique
    private int inventory_reimagined$sortButtonX() {
        return leftPos + imageWidth + 5;
    }

    @Unique
    private int inventory_reimagined$sortButtonY() {
        return topPos + 5;
    }

    @Unique
    private int inventory_reimagined$panelX(float progress) {
        return leftPos + imageWidth + 8 - Math.round((1.0f - progress) * INVENTORY_REIMAGINED_PANEL_WIDTH);
    }

    @Unique
    private int inventory_reimagined$panelY() {
        return topPos + 26;
    }

    @Unique
    private int inventory_reimagined$applySortButtonX() {
        return inventory_reimagined$panelX(inventory_reimagined$panelProgress()) + 8;
    }

    @Unique
    private int inventory_reimagined$applySortButtonY() {
        return inventory_reimagined$panelY() + 112;
    }

    @Unique
    private boolean inventory_reimagined$isInsideSortButton(double mouseX, double mouseY) {
        return inventory_reimagined$inside(mouseX, mouseY, inventory_reimagined$sortButtonX(), inventory_reimagined$sortButtonY(), 17, 17);
    }

    @Unique
    private boolean inventory_reimagined$isInsideApplySortButton(double mouseX, double mouseY) {
        return inventory_reimagined$inside(mouseX, mouseY, inventory_reimagined$applySortButtonX(), inventory_reimagined$applySortButtonY(), 96, 16);
    }

    @Unique
    private boolean inventory_reimagined$isInsideAscendingToggle(double mouseX, double mouseY) {
        return inventory_reimagined$inside(mouseX, mouseY, inventory_reimagined$panelX(inventory_reimagined$panelProgress()) + 8, inventory_reimagined$panelY() + 79, 96, 12);
    }

    @Unique
    private boolean inventory_reimagined$isInsideForeignPinnedSlotsToggle(double mouseX, double mouseY) {
        return inventory_reimagined$inside(mouseX, mouseY, inventory_reimagined$panelX(inventory_reimagined$panelProgress()) + 8, inventory_reimagined$panelY() + 93, 96, 12);
    }

    @Unique
    private int inventory_reimagined$sliderAt(double mouseX, double mouseY) {
        int panelX = inventory_reimagined$panelX(inventory_reimagined$panelProgress());
        int panelY = inventory_reimagined$panelY();
        for (int index = 0; index < 3; index++) {
            if (inventory_reimagined$inside(mouseX, mouseY, panelX + 50, panelY + 20 + index * 18, 60, 14)) {
                return index;
            }
        }
        return -1;
    }

    @Unique
    private void inventory_reimagined$updateSlider(int slider, double mouseX) {
        int trackX = inventory_reimagined$panelX(inventory_reimagined$panelProgress()) + 52;
        float value = inventory_reimagined$clamp01((float) ((mouseX - trackX) / 52.0d));
        switch (slider) {
            case 0 -> inventory_reimagined$sortingOptions.countPriority = value;
            case 1 -> inventory_reimagined$sortingOptions.damagePriority = value;
            case 2 -> inventory_reimagined$sortingOptions.alphabetOrderPriority = value;
            default -> {
            }
        }
    }

    @Unique
    private float inventory_reimagined$clamp01(float value) {
        return Math.max(0.0f, Math.min(1.0f, value));
    }

    @Unique
    private int inventory_reimagined$resolveSortTargetMenuSlot() {
        if (inventory_reimagined$isValidSortTargetMenuSlot(inventory_reimagined$lastHoveredMenuSlot)) {
            return inventory_reimagined$lastHoveredMenuSlot;
        }
        return inventory_reimagined$defaultSortTargetMenuSlot();
    }

    @Unique
    private int inventory_reimagined$defaultSortTargetMenuSlot() {
        int firstActiveSlot = -1;
        int firstPlayerInventorySlot = -1;
        boolean playerInventoryMenu = minecraft != null && minecraft.player != null && menu == minecraft.player.inventoryMenu;
        for (int index = 0; index < menu.slots.size(); index++) {
            Slot slot = menu.slots.get(index);
            if (slot.isActive() && firstActiveSlot == -1) {
                firstActiveSlot = index;
            }
            if (slot.isActive() && minecraft != null && minecraft.player != null && slot.container == minecraft.player.getInventory() && firstPlayerInventorySlot == -1) {
                firstPlayerInventorySlot = index;
            }
            if (slot.isActive() && minecraft != null && minecraft.player != null && slot.container != minecraft.player.getInventory()) {
                if (playerInventoryMenu) {
                    continue;
                }
                return index;
            }
        }
        if (firstPlayerInventorySlot != -1) {
            return firstPlayerInventorySlot;
        }
        return firstActiveSlot;
    }

    @Unique
    private boolean inventory_reimagined$isValidMenuSlot(int menuSlot) {
        return menuSlot >= 0 && menuSlot < menu.slots.size() && menu.slots.get(menuSlot).isActive();
    }

    @Unique
    private boolean inventory_reimagined$isValidSortTargetMenuSlot(int menuSlot) {
        if (!inventory_reimagined$isValidMenuSlot(menuSlot)) {
            return false;
        }
        return minecraft == null || minecraft.player == null || menu != minecraft.player.inventoryMenu || menu.slots.get(menuSlot).container == minecraft.player.getInventory();
    }

    @Unique
    private boolean inventory_reimagined$inside(double mouseX, double mouseY, int x, int y, int width, int height) {
        return mouseX >= x && mouseX < x + width && mouseY >= y && mouseY < y + height;
    }
}
