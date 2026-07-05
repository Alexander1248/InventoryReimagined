package ru.alexander1248.inventory_reimagined.network.packets;

import dev.architectury.networking.NetworkManager;
import dev.architectury.networking.simple.BaseC2SMessage;
import dev.architectury.networking.simple.MessageType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import ru.alexander1248.inventory_reimagined.inventory.InventorySorter;
import ru.alexander1248.inventory_reimagined.inventory.SortingOptions;
import ru.alexander1248.inventory_reimagined.network.InventoryReimaginedNetwork;

public class SortInventoryPacket extends BaseC2SMessage {

    private final SortingOptions options;

    public SortInventoryPacket(SortingOptions options) {
        this.options = options;
    }

    public SortInventoryPacket(RegistryFriendlyByteBuf buf) {
        this.options = new SortingOptions();
        this.options.countPriority = buf.readFloat();
        this.options.damagePriority = buf.readFloat();
        this.options.alphabetOrderPriority = buf.readFloat();
        this.options.ascending = buf.readBoolean();
    }
    @Override
    public MessageType getType() { return InventoryReimaginedNetwork.SORT_INVENTORY; }

    @Override
    public void write(RegistryFriendlyByteBuf buf) {
        buf.writeFloat(options.countPriority);
        buf.writeFloat(options.damagePriority);
        buf.writeFloat(options.alphabetOrderPriority);
        buf.writeBoolean(options.ascending);
    }

    @Override
    public void handle(NetworkManager.PacketContext context) {
        ServerPlayer player = (ServerPlayer) context.getPlayer();
        Container container = findContainerToSort(player);
        if (container == null) {
            return;
        }

        InventorySorter.sort(container, options, stack -> {
            if (!stack.isEmpty()) {
                player.getInventory().placeItemBackInInventory(stack);
            }
        });

        player.containerMenu.broadcastChanges();
    }

    private static Container findContainerToSort(ServerPlayer player) {
        Inventory inventory = player.getInventory();
        for (var slot : player.containerMenu.slots) {
            if (slot.isActive() && slot.container != inventory) {
                return slot.container;
            }
        }
        return inventory;
    }
}
