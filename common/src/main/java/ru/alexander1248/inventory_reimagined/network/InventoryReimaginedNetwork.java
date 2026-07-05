package ru.alexander1248.inventory_reimagined.network;

import dev.architectury.networking.simple.MessageType;
import dev.architectury.networking.simple.SimpleNetworkManager;
import net.minecraft.server.level.ServerPlayer;
import ru.alexander1248.inventory_reimagined.InventoryReimagined;
import ru.alexander1248.inventory_reimagined.network.packets.*;
import ru.alexander1248.inventory_reimagined.radial.RadialInventoryHolder;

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
        SORT_INVENTORY = NETWORK.registerC2S("sort_inventory", SortInventoryPacket::new);
        PIN_SLOT = NETWORK.registerC2S("pin_slot", PinSlotPacket::new);
    }

    public static void syncRadialInventory(ServerPlayer player) {
        new SyncRadialInventoryPacket(((RadialInventoryHolder) player).inventory_reimagined$getRadialInventory()).sendTo(player);
    }
}
