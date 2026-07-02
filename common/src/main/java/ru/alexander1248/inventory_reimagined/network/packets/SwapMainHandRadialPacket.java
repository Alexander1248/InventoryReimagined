package ru.alexander1248.inventory_reimagined.network.packets;

import dev.architectury.networking.NetworkManager;
import dev.architectury.networking.simple.BaseC2SMessage;
import dev.architectury.networking.simple.MessageType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import ru.alexander1248.inventory_reimagined.network.InventoryReimaginedNetwork;
import ru.alexander1248.inventory_reimagined.radial.RadialInventoryData;
import ru.alexander1248.inventory_reimagined.radial.RadialInventoryHolder;

import java.util.List;

public class SwapMainHandRadialPacket extends BaseC2SMessage {
    private final int slot;

    public SwapMainHandRadialPacket(int slot) {
        this.slot = slot;
    }

    public SwapMainHandRadialPacket(RegistryFriendlyByteBuf buf) {
        this.slot = buf.readVarInt();
    }

    @Override
    public MessageType getType() {
        return InventoryReimaginedNetwork.SWAP_MAIN_HAND_RADIAL;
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
        Inventory inventory = player.getInventory();
        int selected = inventory.selected;

        List<ItemStack> radialInventory = ((RadialInventoryHolder) player).inventory_reimagined$getRadialInventory();
        ItemStack hand = inventory.getItem(selected).copy();
        ItemStack radial = radialInventory.get(slot).copy();

        inventory.setItem(selected, radial);
        radialInventory.set(slot, hand);

        player.containerMenu.broadcastChanges();
        InventoryReimaginedNetwork.syncRadialInventory(player);
    }
}
