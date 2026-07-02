package ru.alexander1248.inventory_reimagined.radial;


import ru.alexander1248.inventory_reimagined.radial.ui.RadialMenuComponent;

public interface InventoryScreenRadialAccess {
    RadialMenuComponent inventory_reimagined$getRadialMenu();

    boolean inventory_reimagined$getConsumeNextRelease();

    void inventory_reimagined$setConsumeNextRelease(boolean consumeNextRelease);

    int inventory_reimagined$getLastMouseX();

    int inventory_reimagined$getLastMouseY();
}
