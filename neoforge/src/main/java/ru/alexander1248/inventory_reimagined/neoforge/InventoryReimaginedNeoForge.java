package ru.alexander1248.inventory_reimagined.neoforge;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.loading.FMLEnvironment;
import ru.alexander1248.inventory_reimagined.InventoryReimagined;
import net.neoforged.fml.common.Mod;
import ru.alexander1248.inventory_reimagined.neoforge.client.InventoryReimaginedNeoForgeClient;

@Mod(InventoryReimagined.MOD_ID)
public final class InventoryReimaginedNeoForge {
    public InventoryReimaginedNeoForge() {
        // Run our common setup.
        InventoryReimagined.init();
        if (FMLEnvironment.dist == Dist.CLIENT) {
            InventoryReimaginedNeoForgeClient.class.getName();
        }
    }
}
