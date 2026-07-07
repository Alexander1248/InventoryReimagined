package ru.alexander1248.inventory_reimagined.network.packets;

import dev.architectury.networking.NetworkManager;
import dev.architectury.networking.simple.BaseS2CMessage;
import dev.architectury.networking.simple.MessageType;
import net.minecraft.client.Minecraft;
import net.minecraft.network.RegistryFriendlyByteBuf;
import ru.alexander1248.inventory_reimagined.client.InventoryReimaginedClientKeys;
import ru.alexander1248.inventory_reimagined.client.SortableSlotsScreenAccess;
import ru.alexander1248.inventory_reimagined.network.InventoryReimaginedNetwork;

import java.util.HashSet;
import java.util.Set;

public class SyncSortableSlotsPacket extends BaseS2CMessage {
    private final int containerId;
    private final Set<Integer> sortableSlots;

    public SyncSortableSlotsPacket(int containerId, Set<Integer> sortableSlots) {
        this.containerId = containerId;
        this.sortableSlots = Set.copyOf(sortableSlots);
    }

    public SyncSortableSlotsPacket(RegistryFriendlyByteBuf buf) {
        this.containerId = buf.readVarInt();
        int size = buf.readVarInt();
        this.sortableSlots = new HashSet<>();
        for (int index = 0; index < size; index++) {
            sortableSlots.add(buf.readVarInt());
        }
    }

    @Override
    public MessageType getType() {
        return InventoryReimaginedNetwork.SYNC_SORTABLE_SLOTS;
    }

    @Override
    public void write(RegistryFriendlyByteBuf buf) {
        buf.writeVarInt(containerId);
        buf.writeVarInt(sortableSlots.size());
        for (int menuSlot : sortableSlots) {
            buf.writeVarInt(menuSlot);
        }
    }

    @Override
    public void handle(NetworkManager.PacketContext context) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.screen instanceof SortableSlotsScreenAccess access && access.inventory_reimagined$getSortableContainerId() == containerId) {
            access.inventory_reimagined$setSortableSlots(sortableSlots);
            return;
        }

        if (minecraft.player == null || minecraft.player.containerMenu.containerId != containerId) {
            InventoryReimaginedClientKeys.setPendingSortableSlots(containerId, sortableSlots);
            return;
        }

        InventoryReimaginedClientKeys.setPendingSortableSlots(containerId, sortableSlots);
    }
}
