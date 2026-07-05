package ru.alexander1248.inventory_reimagined.network.packets;

import dev.architectury.networking.NetworkManager;
import dev.architectury.networking.simple.BaseC2SMessage;
import dev.architectury.networking.simple.MessageType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.Slot;
import ru.alexander1248.inventory_reimagined.inventory.ContainerPinning;
import ru.alexander1248.inventory_reimagined.network.InventoryReimaginedNetwork;

public class PinSlotPacket extends BaseC2SMessage {
    private final int menuSlot;
    private final boolean pinned;

    public PinSlotPacket(int menuSlot, boolean pinned) {
        this.menuSlot = menuSlot;
        this.pinned = pinned;
    }

    public PinSlotPacket(RegistryFriendlyByteBuf buf) {
        this.menuSlot = buf.readVarInt();
        this.pinned = buf.readBoolean();
    }
    @Override
    public MessageType getType() { return InventoryReimaginedNetwork.PIN_SLOT; }

    @Override
    public void write(RegistryFriendlyByteBuf buf) {
        buf.writeVarInt(menuSlot);
        buf.writeBoolean(pinned);
    }

    @Override
    public void handle(NetworkManager.PacketContext context) {
        ServerPlayer player = (ServerPlayer) context.getPlayer();
        if (menuSlot < 0 || menuSlot >= player.containerMenu.slots.size()) {
            return;
        }

        Slot slot = player.containerMenu.getSlot(menuSlot);
        if (!slot.isActive() || slot.getItem().isEmpty() || !(slot.container instanceof ContainerPinning pinning)) {
            return;
        }

        pinning.inventory_reimagined$setPinned(slot.getContainerSlot(), pinned);
        player.containerMenu.broadcastChanges();
    }
}
