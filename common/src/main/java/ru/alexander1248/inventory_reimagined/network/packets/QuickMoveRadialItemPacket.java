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

public class QuickMoveRadialItemPacket extends BaseC2SMessage {
    private final int slot;

    public QuickMoveRadialItemPacket(int slot) {
        this.slot = slot;
    }

    public QuickMoveRadialItemPacket(RegistryFriendlyByteBuf buf) {
        this.slot = buf.readVarInt();
    }

    @Override
    public MessageType getType() {
        return InventoryReimaginedNetwork.QUICK_MOVE_RADIAL_ITEM;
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
        ItemStack radialStack = radialInventory.get(slot);
        if (radialStack.isEmpty()) {
            return;
        }

        ItemStack remaining = radialStack.copy();
        player.getInventory().add(remaining);
        radialInventory.set(slot, remaining.isEmpty() ? ItemStack.EMPTY : remaining);

        player.containerMenu.broadcastChanges();
        InventoryReimaginedNetwork.syncRadialInventory(player);
    }
}
