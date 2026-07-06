package ru.alexander1248.inventory_reimagined.network.packets;

import dev.architectury.networking.NetworkManager;
import dev.architectury.networking.simple.BaseS2CMessage;
import dev.architectury.networking.simple.MessageType;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import ru.alexander1248.inventory_reimagined.client.InventoryReimaginedClientKeys;
import ru.alexander1248.inventory_reimagined.client.PinnedSlotsScreenAccess;
import ru.alexander1248.inventory_reimagined.network.InventoryReimaginedNetwork;

import java.util.HashMap;
import java.util.Map;

public class SyncPinnedSlotsPacket extends BaseS2CMessage {
    private final int containerId;
    private final Map<Integer, Item> pinnedSlots;

    public SyncPinnedSlotsPacket(int containerId, Map<Integer, Item> pinnedSlots) {
        this.containerId = containerId;
        this.pinnedSlots = Map.copyOf(pinnedSlots);
    }

    public SyncPinnedSlotsPacket(RegistryFriendlyByteBuf buf) {
        this.containerId = buf.readVarInt();
        int size = buf.readVarInt();
        this.pinnedSlots = new HashMap<>();
        for (int index = 0; index < size; index++) {
            int menuSlot = buf.readVarInt();
            ResourceLocation itemId = ResourceLocation.tryParse(buf.readUtf());
            if (itemId != null) {
                Item item = BuiltInRegistries.ITEM.get(itemId);
                if (item != null) {
                    pinnedSlots.put(menuSlot, item);
                }
            }
        }
    }

    @Override
    public MessageType getType() {
        return InventoryReimaginedNetwork.SYNC_PINNED_SLOTS;
    }

    @Override
    public void write(RegistryFriendlyByteBuf buf) {
        buf.writeVarInt(containerId);
        buf.writeVarInt(pinnedSlots.size());
        for (Map.Entry<Integer, Item> entry : pinnedSlots.entrySet()) {
            buf.writeVarInt(entry.getKey());
            buf.writeUtf(BuiltInRegistries.ITEM.getKey(entry.getValue()).toString());
        }
    }

    @Override
    public void handle(NetworkManager.PacketContext context) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.screen instanceof PinnedSlotsScreenAccess access && access.inventory_reimagined$getContainerId() == containerId) {
            access.inventory_reimagined$setPinnedSlots(pinnedSlots);
            return;
        }

        if (minecraft.player == null || minecraft.player.containerMenu.containerId != containerId) {
            InventoryReimaginedClientKeys.setPendingPinnedSlots(containerId, pinnedSlots);
            return;
        }

        InventoryReimaginedClientKeys.setPendingPinnedSlots(containerId, pinnedSlots);
    }
}
