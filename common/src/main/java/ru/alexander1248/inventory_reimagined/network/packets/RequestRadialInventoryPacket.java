package ru.alexander1248.inventory_reimagined.network.packets;

import dev.architectury.networking.NetworkManager;
import dev.architectury.networking.simple.BaseC2SMessage;
import dev.architectury.networking.simple.MessageType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import ru.alexander1248.inventory_reimagined.network.InventoryReimaginedNetwork;

public class RequestRadialInventoryPacket extends BaseC2SMessage {
    public RequestRadialInventoryPacket() {
    }

    public RequestRadialInventoryPacket(RegistryFriendlyByteBuf buf) {
    }

    @Override
    public MessageType getType() {
        return InventoryReimaginedNetwork.REQUEST_RADIAL_INVENTORY;
    }

    @Override
    public void write(RegistryFriendlyByteBuf buf) {
    }

    @Override
    public void handle(NetworkManager.PacketContext context) {
        ServerPlayer player = (ServerPlayer) context.getPlayer();
        InventoryReimaginedNetwork.syncRadialInventory(player);
    }
}
