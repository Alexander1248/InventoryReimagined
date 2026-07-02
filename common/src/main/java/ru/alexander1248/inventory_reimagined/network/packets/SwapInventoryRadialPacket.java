package ru.alexander1248.inventory_reimagined.network.packets;

import dev.architectury.networking.NetworkManager;
import dev.architectury.networking.simple.BaseC2SMessage;
import dev.architectury.networking.simple.MessageType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import ru.alexander1248.inventory_reimagined.network.InventoryReimaginedNetwork;
import ru.alexander1248.inventory_reimagined.radial.RadialInventoryData;
import ru.alexander1248.inventory_reimagined.radial.RadialInventoryHolder;

import java.util.List;

public class SwapInventoryRadialPacket extends BaseC2SMessage {
    private final int menuSlot;
    private final int radialSlot;

    public SwapInventoryRadialPacket(int menuSlot, int radialSlot) {
        this.menuSlot = menuSlot;
        this.radialSlot = radialSlot;
    }

    public SwapInventoryRadialPacket(RegistryFriendlyByteBuf buf) {
        this.menuSlot = buf.readVarInt();
        this.radialSlot = buf.readVarInt();
    }

    @Override
    public MessageType getType() {
        return InventoryReimaginedNetwork.SWAP_INVENTORY_RADIAL;
    }

    @Override
    public void write(RegistryFriendlyByteBuf buf) {
        buf.writeVarInt(menuSlot);
        buf.writeVarInt(radialSlot);
    }

    @Override
    public void handle(NetworkManager.PacketContext context) {
        if (radialSlot < 0 || radialSlot >= RadialInventoryData.slotCount()) {
            return;
        }

        ServerPlayer player = (ServerPlayer) context.getPlayer();
        if (menuSlot < 0 || menuSlot >= player.containerMenu.slots.size()) {
            return;
        }

        Slot slot = player.containerMenu.getSlot(menuSlot);
        List<ItemStack> radialInventory = ((RadialInventoryHolder) player).inventory_reimagined$getRadialInventory();
        ItemStack slotStack = slot.getItem().copy();
        ItemStack radialStack = radialInventory.get(radialSlot).copy();

        if (!slot.mayPickup(player)) {
            return;
        }
        if (!radialStack.isEmpty() && !slot.mayPlace(radialStack)) {
            return;
        }

        slot.set(radialStack);
        slot.setChanged();
        radialInventory.set(radialSlot, slotStack);

        player.containerMenu.broadcastChanges();
        InventoryReimaginedNetwork.syncRadialInventory(player);
    }
}
