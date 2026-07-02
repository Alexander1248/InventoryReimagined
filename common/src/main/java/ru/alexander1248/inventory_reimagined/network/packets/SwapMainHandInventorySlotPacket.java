package ru.alexander1248.inventory_reimagined.network.packets;

import dev.architectury.networking.NetworkManager;
import dev.architectury.networking.simple.BaseC2SMessage;
import dev.architectury.networking.simple.MessageType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import ru.alexander1248.inventory_reimagined.network.InventoryReimaginedNetwork;

public class SwapMainHandInventorySlotPacket extends BaseC2SMessage {
    private final int inventorySlot;
    private final ItemStack targetStack;

    public SwapMainHandInventorySlotPacket(int inventorySlot, ItemStack targetStack) {
        this.inventorySlot = inventorySlot;
        this.targetStack = targetStack.copy();
    }

    public SwapMainHandInventorySlotPacket(RegistryFriendlyByteBuf buf) {
        this.inventorySlot = buf.readVarInt();
        this.targetStack = ItemStack.OPTIONAL_STREAM_CODEC.decode(buf);
    }

    @Override
    public MessageType getType() {
        return InventoryReimaginedNetwork.SWAP_MAIN_HAND_INVENTORY_SLOT;
    }

    @Override
    public void write(RegistryFriendlyByteBuf buf) {
        buf.writeVarInt(inventorySlot);
        ItemStack.OPTIONAL_STREAM_CODEC.encode(buf, targetStack);
    }

    @Override
    public void handle(NetworkManager.PacketContext context) {
        ServerPlayer player = (ServerPlayer) context.getPlayer();
        Inventory inventory = player.getInventory();
        int selected = inventory.selected;
        if (inventorySlot >= 0 && inventorySlot < inventory.getContainerSize()) {
            if (inventorySlot == selected) {
                return;
            }

            ItemStack selectedStack = inventory.getItem(selected).copy();
            ItemStack inventoryTargetStack = inventory.getItem(inventorySlot).copy();
            inventory.setItem(selected, inventoryTargetStack);
            inventory.setItem(inventorySlot, selectedStack);
            player.containerMenu.broadcastChanges();
            return;
        }

        if (!player.getAbilities().instabuild || targetStack.isEmpty()) {
            return;
        }

        inventory.setItem(selected, targetStack.copy());
        player.containerMenu.broadcastChanges();
    }
}
