package ru.alexander1248.inventory_reimagined.network.packets;

import dev.architectury.networking.NetworkManager;
import dev.architectury.networking.simple.BaseC2SMessage;
import dev.architectury.networking.simple.MessageType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import ru.alexander1248.inventory_reimagined.network.InventoryReimaginedNetwork;
import ru.alexander1248.inventory_reimagined.radial.RadialInventoryData;
import ru.alexander1248.inventory_reimagined.radial.RadialInventoryHolder;

import java.util.List;

public class DropRadialItemPacket extends BaseC2SMessage {
    private final int slot;
    private final boolean fullStack;

    public DropRadialItemPacket(int slot, boolean fullStack) {
        this.slot = slot;
        this.fullStack = fullStack;
    }

    public DropRadialItemPacket(RegistryFriendlyByteBuf buf) {
        this.slot = buf.readVarInt();
        this.fullStack = buf.readBoolean();
    }

    @Override
    public MessageType getType() {
        return InventoryReimaginedNetwork.DROP_RADIAL_ITEM;
    }

    @Override
    public void write(RegistryFriendlyByteBuf buf) {
        buf.writeVarInt(slot);
        buf.writeBoolean(fullStack);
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

        ItemStack dropped = fullStack ? radialStack.copy() : radialStack.split(1);
        if (fullStack) {
            radialInventory.set(slot, ItemStack.EMPTY);
        } else if (radialStack.isEmpty()) {
            radialInventory.set(slot, ItemStack.EMPTY);
        }

        ItemEntity entity = player.drop(dropped, false);
        if (entity != null) {
            entity.setNoPickUpDelay();
            entity.setTarget(player.getUUID());
        }

        player.containerMenu.broadcastChanges();
        InventoryReimaginedNetwork.syncRadialInventory(player);
    }
}
