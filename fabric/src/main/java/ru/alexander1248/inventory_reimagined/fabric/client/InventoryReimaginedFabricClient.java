package ru.alexander1248.inventory_reimagined.fabric.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.KeyMapping;
import org.lwjgl.glfw.GLFW;
import ru.alexander1248.inventory_reimagined.client.InventoryReimaginedClientKeys;

public final class InventoryReimaginedFabricClient implements ClientModInitializer {
    private static KeyMapping radialOverlayKey;
    private static KeyMapping blockVariantOverlayKey;
    private static KeyMapping pinSlotKey;
    private static RadialMenuOverlayController radialMenuOverlayController;
    private static BlockVariantOverlayController blockVariantOverlayController;

    @Override
    public void onInitializeClient() {
        radialOverlayKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.inventory_reimagined.radial_overlay",
                GLFW.GLFW_KEY_R,
                "category.inventory_reimagined"
        ));
        blockVariantOverlayKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.inventory_reimagined.block_variant_overlay",
                GLFW.GLFW_KEY_V,
                "category.inventory_reimagined"
        ));
        pinSlotKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.inventory_reimagined.pin_slot",
                GLFW.GLFW_KEY_P,
                "category.inventory_reimagined"
        ));
        InventoryReimaginedClientKeys.setPinSlotKey(pinSlotKey);

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) {
                radialMenuOverlayController = null;
                blockVariantOverlayController = null;
                return;
            }

            if (radialMenuOverlayController == null) {
                radialMenuOverlayController = new RadialMenuOverlayController(client);
            }
            if (blockVariantOverlayController == null) {
                blockVariantOverlayController = new BlockVariantOverlayController(client);
            }

            radialMenuOverlayController.tick(radialOverlayKey.isDown());
            blockVariantOverlayController.tick(blockVariantOverlayKey.isDown());
        });

        HudRenderCallback.EVENT.register((guiGraphics, partialTick) -> {
            if (radialMenuOverlayController != null) {
                radialMenuOverlayController.render(guiGraphics);
            }
            if (blockVariantOverlayController != null) {
                blockVariantOverlayController.render(guiGraphics);
            }
        });
    }
}
