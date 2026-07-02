package ru.alexander1248.inventory_reimagined.radial.ui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.Arrays;
import java.util.List;
import java.util.function.IntConsumer;

public class RadialMenu extends Screen {
    private final RadialMenuComponent radialMenu;

    public RadialMenu(ItemStack... items) {
        this(Arrays.asList(items), index -> {});
    }

    public RadialMenu(List<ItemStack> items) {
        this(items, index -> {});
    }

    public RadialMenu(List<ItemStack> items, IntConsumer onSelect) {
        this(items, onSelect, RadialMenuComponent.Settings.defaults(), RadialMenuComponent.SelectionMode.DIRECTIONAL);
    }

    public RadialMenu(List<ItemStack> items, IntConsumer onSelect, RadialMenuComponent.Settings settings, RadialMenuComponent.SelectionMode selectionMode) {
        super(Component.empty());
        this.radialMenu = new RadialMenuComponent(items, onSelect, settings);
        this.radialMenu.setSelectionMode(selectionMode);
    }

    @Override
    protected void init() {
        super.init();
        this.radialMenu.setCenter(this.width / 2, this.height / 2);
        this.radialMenu.open();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        guiGraphics.fill(0, 0, this.width, this.height, 0x70000000);
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        this.radialMenu.render(guiGraphics, this.font, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (this.radialMenu.mouseClicked(mouseX, mouseY, button)) {
            this.onClose();
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (this.minecraft != null && this.minecraft.options.keyInventory.matches(keyCode, scanCode)) {
            this.onClose();
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public void onClose() {
        Minecraft minecraft = this.minecraft;
        if (minecraft != null) {
            minecraft.setScreen(null);
        }
    }
}
