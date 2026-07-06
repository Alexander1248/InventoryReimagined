package ru.alexander1248.inventory_reimagined.neoforge.client;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import org.lwjgl.glfw.GLFW;
import ru.alexander1248.inventory_reimagined.InventoryReimagined;
import ru.alexander1248.inventory_reimagined.client.InventoryReimaginedClientKeys;

public final class InventoryReimaginedNeoForgeClient {
    private static final KeyMapping RADIAL_OVERLAY_KEY = new KeyMapping(
            "key.inventory_reimagined.radial_overlay",
            GLFW.GLFW_KEY_R,
            "category.inventory_reimagined"
    );
    private static final KeyMapping BLOCK_VARIANT_OVERLAY_KEY = new KeyMapping(
            "key.inventory_reimagined.block_variant_overlay",
            GLFW.GLFW_KEY_V,
            "category.inventory_reimagined"
    );
    private static final KeyMapping PIN_SLOT_KEY = new KeyMapping(
            "key.inventory_reimagined.pin_slot",
            GLFW.GLFW_KEY_P,
            "category.inventory_reimagined"
    );

    private static RadialMenuOverlayControllerNeoForge radialMenuOverlayController;
    private static BlockVariantOverlayControllerNeoForge blockVariantOverlayController;

    private InventoryReimaginedNeoForgeClient() {
    }

    @EventBusSubscriber(modid = InventoryReimagined.MOD_ID, value = Dist.CLIENT)
    public static final class ModBusEvents {
        private ModBusEvents() {
        }

        @SubscribeEvent
        public static void registerKeyMappings(RegisterKeyMappingsEvent event) {
            event.register(RADIAL_OVERLAY_KEY);
            event.register(BLOCK_VARIANT_OVERLAY_KEY);
            event.register(PIN_SLOT_KEY);
            InventoryReimaginedClientKeys.setPinSlotKey(PIN_SLOT_KEY);
        }
    }

    @EventBusSubscriber(modid = InventoryReimagined.MOD_ID, value = Dist.CLIENT)
    public static final class GameBusEvents {
        private GameBusEvents() {
        }

        @SubscribeEvent
        public static void onClientTick(ClientTickEvent.Post event) {
            Minecraft client = Minecraft.getInstance();
            if (client.player == null) {
                radialMenuOverlayController = null;
                blockVariantOverlayController = null;
                return;
            }

            if (radialMenuOverlayController == null) {
                radialMenuOverlayController = new RadialMenuOverlayControllerNeoForge(client);
            }
            if (blockVariantOverlayController == null) {
                blockVariantOverlayController = new BlockVariantOverlayControllerNeoForge(client);
            }

            radialMenuOverlayController.tick(RADIAL_OVERLAY_KEY.isDown());
            blockVariantOverlayController.tick(BLOCK_VARIANT_OVERLAY_KEY.isDown());
        }

        @SubscribeEvent
        public static void onRenderGui(RenderGuiEvent.Post event) {
            Minecraft client = Minecraft.getInstance();
            if (client.player == null || client.level == null || client.screen != null) {
                return;
            }

            if (radialMenuOverlayController != null) {
                radialMenuOverlayController.render(event.getGuiGraphics());
            }
            if (blockVariantOverlayController != null) {
                blockVariantOverlayController.render(event.getGuiGraphics());
            }
        }
    }
}
