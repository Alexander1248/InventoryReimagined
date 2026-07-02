package ru.alexander1248.inventory_reimagined.network.packets;

import dev.architectury.networking.NetworkManager;
import dev.architectury.networking.simple.BaseC2SMessage;
import dev.architectury.networking.simple.MessageType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import ru.alexander1248.inventory_reimagined.network.InventoryReimaginedNetwork;
import ru.alexander1248.inventory_reimagined.radial.RadialInventoryData;
import ru.alexander1248.inventory_reimagined.radial.RadialInventoryHolder;

import java.util.List;

public class PutRadialItemPacket extends BaseC2SMessage {
    private final int slot;

    public PutRadialItemPacket(int slot) {
        this.slot = slot;
    }

    public PutRadialItemPacket(RegistryFriendlyByteBuf buf) {
        this.slot = buf.readVarInt();
    }

    @Override
    public MessageType getType() {
        return InventoryReimaginedNetwork.PUT_RADIAL_ITEM;
    }

    @Override
    public void write(RegistryFriendlyByteBuf buf) {
        buf.writeVarInt(slot);
    }

    @Override
    public void handle(NetworkManager.PacketContext context) {
        if (slot < 0 || slot >= RadialInventoryData.slotCount()) {
            return;
        }

        ServerPlayer player = (ServerPlayer) context.getPlayer();
        List<ItemStack> radialInventory = ((RadialInventoryHolder) player).inventory_reimagined$getRadialInventory();
        ItemStack carried = player.containerMenu.getCarried();
        ItemStack radialStack = radialInventory.get(slot).copy();

        radialInventory.set(slot, carried.isEmpty() ? ItemStack.EMPTY : carried.copy());
        player.containerMenu.setCarried(radialStack);
        player.containerMenu.broadcastChanges();

        InventoryReimaginedNetwork.syncRadialInventory(player);
    }
}
