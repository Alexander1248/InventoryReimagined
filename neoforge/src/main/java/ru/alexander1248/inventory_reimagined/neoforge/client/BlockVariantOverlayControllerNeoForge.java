package ru.alexander1248.inventory_reimagined.neoforge.client;

import com.mojang.blaze3d.platform.Window;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.glfw.GLFW;
import ru.alexander1248.inventory_reimagined.network.packets.SwapMainHandInventorySlotPacket;
import ru.alexander1248.inventory_reimagined.radial.ui.RadialMenuComponent;
import ru.alexander1248.inventory_reimagined.tools.BlockVariantResolver;

import java.util.ArrayList;
import java.util.List;

public final class BlockVariantOverlayControllerNeoForge {
    private final Minecraft minecraft;
    private final List<ItemStack> items = new ArrayList<>();
    private final List<BlockVariantResolver.Entry> entries = new ArrayList<>();
    private final RadialMenuComponent radialMenu;
    private boolean active;
    private boolean mouseWasGrabbed;

    public BlockVariantOverlayControllerNeoForge(Minecraft minecraft) {
        this.minecraft = minecraft;

        var settings = RadialMenuComponent.Settings.defaults();
        settings.innerRadius = 28.0f;
        settings.outerRadius = 82.0f;
        settings.deadzoneRadius = 18.0f;
        settings.hitboxSize = 32;
        settings.openAnimationMs = 120L;

        this.radialMenu = new RadialMenuComponent(items, index -> {}, settings);
        this.radialMenu.setSelectionMode(RadialMenuComponent.SelectionMode.DIRECTIONAL);
    }

    public void tick(boolean keyPressed) {
        if (minecraft.player == null || minecraft.level == null || minecraft.screen != null) {
            if (active) {
                deactivate(false);
            }
            return;
        }

        if (keyPressed) {
            if (!active) {
                activate();
            }
        } else if (active) {
            deactivate(true);
        }
    }

    public void render(net.minecraft.client.gui.GuiGraphics guiGraphics) {
        if (!active || minecraft.player == null || items.isEmpty()) {
            return;
        }

        Window window = minecraft.getWindow();
        int centerX = window.getGuiScaledWidth() / 2;
        int centerY = window.getGuiScaledHeight() / 2;
        int mouseX = (int) Math.round(minecraft.mouseHandler.xpos() * window.getGuiScaledWidth() / (double) window.getScreenWidth());
        int mouseY = (int) Math.round(minecraft.mouseHandler.ypos() * window.getGuiScaledHeight() / (double) window.getScreenHeight());

        radialMenu.setCenter(centerX, centerY);
        radialMenu.render(guiGraphics, minecraft.font, mouseX, mouseY, 0.0f);
    }

    private void activate() {
        if (minecraft.player == null) {
            return;
        }

        rebuildEntries();
        if (entries.isEmpty()) {
            active = false;
            return;
        }

        active = true;
        mouseWasGrabbed = minecraft.mouseHandler.isMouseGrabbed();
        if (mouseWasGrabbed) {
            minecraft.mouseHandler.releaseMouse();
        }

        Window window = minecraft.getWindow();
        GLFW.glfwSetCursorPos(window.getWindow(), window.getScreenWidth() / 2.0d, window.getScreenHeight() / 2.0d);
        radialMenu.open();
    }

    private void deactivate(boolean applySelection) {
        if (applySelection && minecraft.player != null && !entries.isEmpty()) {
            Window window = minecraft.getWindow();
            int mouseX = (int) Math.round(minecraft.mouseHandler.xpos() * window.getGuiScaledWidth() / (double) window.getScreenWidth());
            int mouseY = (int) Math.round(minecraft.mouseHandler.ypos() * window.getGuiScaledHeight() / (double) window.getScreenHeight());
            int selectedIndex = radialMenu.findIndexAt(mouseX, mouseY);
            if (selectedIndex >= 0 && selectedIndex < entries.size()) {
                BlockVariantResolver.Entry entry = entries.get(selectedIndex);
                if (entry.available() || minecraft.player.getAbilities().instabuild) {
                    new SwapMainHandInventorySlotPacket(entry.inventorySlot(), entry.stack()).sendToServer();
                }
            }
        }

        active = false;
        if (mouseWasGrabbed) {
            minecraft.mouseHandler.grabMouse();
        }
    }

    private void rebuildEntries() {
        entries.clear();
        items.clear();
        radialMenu.resetSlotAlphas();

        if (minecraft.player == null) {
            return;
        }

        entries.addAll(BlockVariantResolver.resolve(
                minecraft.player.getMainHandItem(),
                minecraft.player.getInventory(),
                minecraft.player.isCreative()
        ));
        for (int index = 0; index < entries.size(); index++) {
            BlockVariantResolver.Entry entry = entries.get(index);
            items.add(entry.stack());
            radialMenu.setSlotAlpha(index, entry.alpha());
        }
    }
}
