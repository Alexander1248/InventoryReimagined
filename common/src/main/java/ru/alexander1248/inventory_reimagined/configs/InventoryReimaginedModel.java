package ru.alexander1248.inventory_reimagined.configs;

import io.wispforest.owo.config.Option;
import io.wispforest.owo.config.annotation.*;

import java.util.List;


@Modmenu(modId = "inventory_reimagined")
@Config(name = "inventory_reimagined", wrapperName = "InventoryReimaginedConfig")
public class InventoryReimaginedModel {
    @SectionHeader("inventory_sorting")
    @Sync(Option.SyncMode.OVERRIDE_CLIENT)
    public boolean enableInventorySorting = true;
    @Sync(Option.SyncMode.OVERRIDE_CLIENT)
    public boolean enableItemPinning = true;


    @SectionHeader("item_stacks")
    @Hook
    @Sync(Option.SyncMode.OVERRIDE_CLIENT)
    public int containerMaxStackSize = 1024;
    @Sync(Option.SyncMode.OVERRIDE_CLIENT)
    @RangeConstraint(min = 1000, max = 10000)
    public int slotTextCompactionLimit = 1024;
    @Sync(Option.SyncMode.OVERRIDE_CLIENT)
    public StackEditMode defaultStackEditMode = StackEditMode.MULTIPLY;
    @Sync(Option.SyncMode.OVERRIDE_CLIENT)
    public int defaultStackValue = 1;
    @Sync(Option.SyncMode.OVERRIDE_CLIENT)
    public List<String> itemStackConditions = List.of();

    @SectionHeader("radial_inventory")
    @Hook
    @RangeConstraint(min = 0, max = 16)
    @Sync(Option.SyncMode.OVERRIDE_CLIENT)
    public int radialSlotCount = 6;
    public MissingRadialEntryMode blockVariantOverlayMissingMode = MissingRadialEntryMode.DIM;
    @RangeConstraint(min = 0, max = 1)
    public float blockVariantOverlayMissingAlpha = 0.30f;

    public enum StackEditMode {
        SET,
        ADD,
        MULTIPLY
    }

    public enum MissingRadialEntryMode {
        DIM,
        HIDE
    }
}
