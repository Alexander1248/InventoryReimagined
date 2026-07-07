package ru.alexander1248.inventory_reimagined.compat;

import dev.emi.emi.api.EmiEntrypoint;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.widget.Bounds;
import net.minecraft.client.gui.screens.Screen;
import ru.alexander1248.inventory_reimagined.client.InventoryReimaginedOverlayAreas;

@EmiEntrypoint
public class EmiCompat implements EmiPlugin {
    @Override
    public void register(EmiRegistry registry) {
        registry.addGenericExclusionArea((Screen screen, java.util.function.Consumer<Bounds> consumer) -> {
            for (var area : InventoryReimaginedOverlayAreas.get(screen)) {
                consumer.accept(new Bounds(area.getX(), area.getY(), area.getWidth(), area.getHeight()));
            }
        });
    }
}
