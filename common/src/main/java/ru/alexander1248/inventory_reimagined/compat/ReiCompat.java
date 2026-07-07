package ru.alexander1248.inventory_reimagined.compat;

import me.shedaniel.math.Rectangle;
import me.shedaniel.rei.api.client.plugins.REIClientPlugin;
import me.shedaniel.rei.api.client.registry.screen.ExclusionZones;
import net.minecraft.client.gui.screens.Screen;
import ru.alexander1248.inventory_reimagined.client.InventoryReimaginedOverlayAreas;

public class ReiCompat implements REIClientPlugin {
    @Override
    public void registerExclusionZones(ExclusionZones zones) {
        zones.register(Screen.class, screen -> InventoryReimaginedOverlayAreas.get(screen).stream()
                .map(area -> new Rectangle(area.getX(), area.getY(), area.getWidth(), area.getHeight()))
                .toList());
    }
}
