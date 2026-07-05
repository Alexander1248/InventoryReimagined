package ru.alexander1248.inventory_reimagined.network.packets;

import dev.architectury.networking.NetworkManager;
import dev.architectury.networking.simple.BaseC2SMessage;
import dev.architectury.networking.simple.MessageType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import ru.alexander1248.inventory_reimagined.inventory.SortingOptions;
import ru.alexander1248.inventory_reimagined.network.InventoryReimaginedNetwork;

public class PinSlotPacket extends BaseC2SMessage {


    public PinSlotPacket() {

    }

    public PinSlotPacket(RegistryFriendlyByteBuf buf) {

    }
    @Override
    public MessageType getType() { return InventoryReimaginedNetwork.PIN_SLOT; }

    @Override
    public void write(RegistryFriendlyByteBuf buf) {

    }

    @Override
    public void handle(NetworkManager.PacketContext context) {

    }
}
