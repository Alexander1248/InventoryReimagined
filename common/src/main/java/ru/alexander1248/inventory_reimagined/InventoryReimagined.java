package ru.alexander1248.inventory_reimagined;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import ru.alexander1248.inventory_reimagined.configs.InventoryReimaginedConfig;
import ru.alexander1248.inventory_reimagined.network.InventoryReimaginedNetwork;
import ru.alexander1248.inventory_reimagined.radial.RadialInventoryManager;

public final class InventoryReimagined {
    public static final String MOD_ID = "inventory_reimagined";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    public static final InventoryReimaginedConfig CONFIG = InventoryReimaginedConfig.createAndLoad();

    public static void init() {
        InventoryReimaginedNetwork.init();
        CONFIG.subscribeToRadialSlotCount(value -> RadialInventoryManager.resizeAll());
    }
}
