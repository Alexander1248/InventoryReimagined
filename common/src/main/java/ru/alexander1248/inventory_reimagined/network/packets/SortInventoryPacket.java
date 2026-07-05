package ru.alexander1248.inventory_reimagined.network.packets;

import dev.architectury.networking.NetworkManager;
import dev.architectury.networking.simple.BaseC2SMessage;
import dev.architectury.networking.simple.MessageType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import ru.alexander1248.inventory_reimagined.inventory.SortingOptions;
import ru.alexander1248.inventory_reimagined.network.InventoryReimaginedNetwork;

public class SortInventoryPacket extends BaseC2SMessage {

    private SortingOptions options;

    public SortInventoryPacket(SortingOptions options) {
        this.options = options;
    }

    public SortInventoryPacket(RegistryFriendlyByteBuf buf) {

    }
    @Override
    public MessageType getType() { return InventoryReimaginedNetwork.SORT_INVENTORY; }

    @Override
    public void write(RegistryFriendlyByteBuf buf) {

    }

    @Override
    public void handle(NetworkManager.PacketContext context) {

    }
}
