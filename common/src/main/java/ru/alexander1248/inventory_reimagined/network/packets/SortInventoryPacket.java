package ru.alexander1248.inventory_reimagined.network.packets;

import dev.architectury.networking.NetworkManager;
import dev.architectury.networking.simple.BaseC2SMessage;
import dev.architectury.networking.simple.MessageType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import ru.alexander1248.inventory_reimagined.inventory.InventorySorter;
import ru.alexander1248.inventory_reimagined.inventory.SortableContainer;
import ru.alexander1248.inventory_reimagined.inventory.SortingOptions;
import ru.alexander1248.inventory_reimagined.network.InventoryReimaginedNetwork;

public class SortInventoryPacket extends BaseC2SMessage {

    private final SortingOptions options;
    private final int menuSlot;

    public SortInventoryPacket(SortingOptions options, int menuSlot) {
        this.options = options;
        this.menuSlot = menuSlot;
    }

    public SortInventoryPacket(RegistryFriendlyByteBuf buf) {
        this.menuSlot = buf.readVarInt();
        this.options = new SortingOptions();
        this.options.countPriority = buf.readFloat();
        this.options.damagePriority = buf.readFloat();
        this.options.alphabetOrderPriority = buf.readFloat();
        this.options.ascending = buf.readBoolean();
        this.options.allowForeignPinnedSlots = buf.readBoolean();
    }
    @Override
    public MessageType getType() { return InventoryReimaginedNetwork.SORT_INVENTORY; }

    @Override
    public void write(RegistryFriendlyByteBuf buf) {
        buf.writeVarInt(menuSlot);
        buf.writeFloat(options.countPriority);
        buf.writeFloat(options.damagePriority);
        buf.writeFloat(options.alphabetOrderPriority);
        buf.writeBoolean(options.ascending);
        buf.writeBoolean(options.allowForeignPinnedSlots);
    }

    @Override
    public void handle(NetworkManager.PacketContext context) {
        ServerPlayer player = (ServerPlayer) context.getPlayer();
        Container container = findContainerToSort(player, menuSlot);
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

    private static Container findContainerToSort(ServerPlayer player, int menuSlot) {
        Inventory inventory = player.getInventory();
        if (menuSlot >= 0 && menuSlot < player.containerMenu.slots.size()) {
            var selectedSlot = player.containerMenu.getSlot(menuSlot);
            if (selectedSlot.isActive() && isSortableTargetContainer(selectedSlot.container, inventory, player.containerMenu)) {
                return selectedSlot.container;
            }
        }

        for (var slot : player.containerMenu.slots) {
            if (slot.isActive() && slot.container != inventory && isSortableTargetContainer(slot.container, inventory, player.containerMenu)) {
                return slot.container;
            }
        }

        if (player.containerMenu == player.inventoryMenu) {
            return inventory;
        }
        return null;
    }

    private static boolean isSortableTargetContainer(Container container, Inventory inventory, AbstractContainerMenu menu) {
        if (menu == inventory.player.inventoryMenu) {
            return container == inventory;
        }

        return container instanceof SortableContainer;
    }
}
