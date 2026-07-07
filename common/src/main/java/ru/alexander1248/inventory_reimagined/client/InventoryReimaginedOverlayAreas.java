package ru.alexander1248.inventory_reimagined.client;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.Rect2i;

import java.util.List;

public interface InventoryReimaginedOverlayAreas {
    List<Rect2i> inventory_reimagined$getOverlayAreas();

    static List<Rect2i> get(Screen screen) {
        if (screen instanceof InventoryReimaginedOverlayAreas areas) {
            return areas.inventory_reimagined$getOverlayAreas();
        }
        return List.of();
    }
}
