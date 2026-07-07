package ru.alexander1248.inventory_reimagined.network;

import dev.architectury.networking.simple.MessageType;
import dev.architectury.networking.simple.SimpleNetworkManager;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import ru.alexander1248.inventory_reimagined.InventoryReimagined;
import ru.alexander1248.inventory_reimagined.inventory.ContainerPinning;
import ru.alexander1248.inventory_reimagined.inventory.SortableContainer;
import ru.alexander1248.inventory_reimagined.network.packets.*;
import ru.alexander1248.inventory_reimagined.radial.RadialInventoryHolder;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public final class InventoryReimaginedNetwork {
    private static final SimpleNetworkManager NETWORK = SimpleNetworkManager.create(InventoryReimagined.MOD_ID);
    private static boolean initialized;

    public static MessageType REQUEST_RADIAL_INVENTORY;
    public static MessageType PUT_RADIAL_ITEM;
    public static MessageType QUICK_MOVE_RADIAL_ITEM;
    public static MessageType DROP_RADIAL_ITEM;
    public static MessageType SWAP_HOTBAR_RADIAL;
    public static MessageType SWAP_INVENTORY_RADIAL;
    public static MessageType SWAP_MAIN_HAND_RADIAL;
    public static MessageType SWAP_MAIN_HAND_INVENTORY_SLOT;
    public static MessageType SYNC_RADIAL_INVENTORY;
    public static MessageType SYNC_PINNED_SLOTS;
    public static MessageType SYNC_SORTABLE_SLOTS;
    public static MessageType SORT_INVENTORY;
    public static MessageType PIN_SLOT;

    private InventoryReimaginedNetwork() {
    }

    public static void init() {
        if (initialized) {
            return;
        }
        initialized = true;

        REQUEST_RADIAL_INVENTORY = NETWORK.registerC2S("request_radial_inventory", RequestRadialInventoryPacket::new);
        PUT_RADIAL_ITEM = NETWORK.registerC2S("put_radial_item", PutRadialItemPacket::new);
        QUICK_MOVE_RADIAL_ITEM = NETWORK.registerC2S("quick_move_radial_item", QuickMoveRadialItemPacket::new);
        DROP_RADIAL_ITEM = NETWORK.registerC2S("drop_radial_item", DropRadialItemPacket::new);
        SWAP_HOTBAR_RADIAL = NETWORK.registerC2S("swap_hotbar_radial", SwapHotbarRadialPacket::new);
        SWAP_INVENTORY_RADIAL = NETWORK.registerC2S("swap_inventory_radial", SwapInventoryRadialPacket::new);
        SWAP_MAIN_HAND_RADIAL = NETWORK.registerC2S("swap_main_hand_radial", SwapMainHandRadialPacket::new);
        SWAP_MAIN_HAND_INVENTORY_SLOT = NETWORK.registerC2S("swap_main_hand_inventory_slot", SwapMainHandInventorySlotPacket::new);
        SYNC_RADIAL_INVENTORY = NETWORK.registerS2C("sync_radial_inventory", SyncRadialInventoryPacket::new);
        SYNC_PINNED_SLOTS = NETWORK.registerS2C("sync_pinned_slots", SyncPinnedSlotsPacket::new);
        SYNC_SORTABLE_SLOTS = NETWORK.registerS2C("sync_sortable_slots", SyncSortableSlotsPacket::new);
        SORT_INVENTORY = NETWORK.registerC2S("sort_inventory", SortInventoryPacket::new);
        PIN_SLOT = NETWORK.registerC2S("pin_slot", PinSlotPacket::new);
    }

    public static void syncRadialInventory(ServerPlayer player) {
        new SyncRadialInventoryPacket(((RadialInventoryHolder) player).inventory_reimagined$getRadialInventory()).sendTo(player);
    }

    public static void syncPinnedSlots(ServerPlayer player) {
        Map<Integer, Item> pinnedSlots = new HashMap<>();
        for (int menuSlot = 0; menuSlot < player.containerMenu.slots.size(); menuSlot++) {
            var slot = player.containerMenu.slots.get(menuSlot);
            if (!(slot.container instanceof ContainerPinning pinning)) {
                continue;
            }

            int containerSlot = slot.getContainerSlot();
            if (!pinning.inventory_reimagined$isPinned(containerSlot)) {
                continue;
            }

            Item pinnedItem = pinning.inventory_reimagined$getPinnedItem(containerSlot);
            if (pinnedItem != null) {
                pinnedSlots.put(menuSlot, pinnedItem);
            }
        }

        new SyncPinnedSlotsPacket(player.containerMenu.containerId, pinnedSlots).sendTo(player);
    }

    public static void syncSortableSlots(ServerPlayer player) {
        Set<Integer> sortableSlots = new HashSet<>();
        for (int menuSlot = 0; menuSlot < player.containerMenu.slots.size(); menuSlot++) {
            var slot = player.containerMenu.slots.get(menuSlot);
            if (slot.isActive() && slot.container instanceof SortableContainer) {
                sortableSlots.add(menuSlot);
            }
        }

        new SyncSortableSlotsPacket(player.containerMenu.containerId, sortableSlots).sendTo(player);
    }
}
