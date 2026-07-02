package ru.alexander1248.inventory_reimagined.neoforge.client;

import com.mojang.blaze3d.platform.Window;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;
import ru.alexander1248.inventory_reimagined.network.packets.RequestRadialInventoryPacket;
import ru.alexander1248.inventory_reimagined.network.packets.SwapMainHandRadialPacket;
import ru.alexander1248.inventory_reimagined.radial.RadialInventoryData;
import ru.alexander1248.inventory_reimagined.radial.RadialInventoryHolder;
import ru.alexander1248.inventory_reimagined.radial.ui.RadialMenuComponent;

public final class RadialMenuOverlayControllerNeoForge {
    private final Minecraft minecraft;
    private final RadialMenuComponent radialMenu;
    private boolean active;
    private boolean mouseWasGrabbed;

    public RadialMenuOverlayControllerNeoForge(Minecraft minecraft) {
        this.minecraft = minecraft;

        var settings = RadialMenuComponent.Settings.defaults();
        settings.innerRadius = 28.0f;
        settings.outerRadius = 82.0f;
        settings.deadzoneRadius = 18.0f;
        settings.hitboxSize = 32;
        settings.openAnimationMs = 120L;

        if (minecraft.player == null) {
            this.radialMenu = null;
            return;
        }
        this.radialMenu = new RadialMenuComponent(
                ((RadialInventoryHolder) minecraft.player).inventory_reimagined$getRadialInventory(),
                index -> {},
                settings
        );
        this.radialMenu.setSelectionMode(RadialMenuComponent.SelectionMode.DIRECTIONAL);
    }

    public void tick(boolean keyPressed) {
        if (minecraft.player == null || minecraft.level == null || minecraft.screen != null || RadialInventoryData.slotCount() <= 0) {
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
        if (!active || minecraft.player == null) {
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
        if (RadialInventoryData.slotCount() <= 0) {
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
        new RequestRadialInventoryPacket().sendToServer();
    }

    private void deactivate(boolean applySelection) {
        if (applySelection && minecraft.player != null) {
            Window window = minecraft.getWindow();
            int mouseX = (int) Math.round(minecraft.mouseHandler.xpos() * window.getGuiScaledWidth() / (double) window.getScreenWidth());
            int mouseY = (int) Math.round(minecraft.mouseHandler.ypos() * window.getGuiScaledHeight() / (double) window.getScreenHeight());
            int selectedIndex = radialMenu.findIndexAt(mouseX, mouseY);
            if (selectedIndex >= 0) {
                new SwapMainHandRadialPacket(selectedIndex).sendToServer();
            }
        }

        active = false;
        if (mouseWasGrabbed) {
            minecraft.mouseHandler.grabMouse();
        }
    }
}
