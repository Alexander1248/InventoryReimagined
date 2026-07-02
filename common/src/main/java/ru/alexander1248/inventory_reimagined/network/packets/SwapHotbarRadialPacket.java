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

public class SwapHotbarRadialPacket extends BaseC2SMessage {
    private final int radialSlot;
    private final int hotbarSlot;

    public SwapHotbarRadialPacket(int radialSlot, int hotbarSlot) {
        this.radialSlot = radialSlot;
        this.hotbarSlot = hotbarSlot;
    }

    public SwapHotbarRadialPacket(RegistryFriendlyByteBuf buf) {
        this.radialSlot = buf.readVarInt();
        this.hotbarSlot = buf.readVarInt();
    }

    @Override
    public MessageType getType() {
        return InventoryReimaginedNetwork.SWAP_HOTBAR_RADIAL;
    }

    @Override
    public void write(RegistryFriendlyByteBuf buf) {
        buf.writeVarInt(radialSlot);
        buf.writeVarInt(hotbarSlot);
    }

    @Override
    public void handle(NetworkManager.PacketContext context) {
        if (radialSlot < 0 || radialSlot >= RadialInventoryData.slotCount()) {
            return;
        }
        if (hotbarSlot < 0 || hotbarSlot >= Inventory.getSelectionSize()) {
            return;
        }

        ServerPlayer player = (ServerPlayer) context.getPlayer();
        Inventory inventory = player.getInventory();
        List<ItemStack> radialInventory = ((RadialInventoryHolder) player).inventory_reimagined$getRadialInventory();

        ItemStack hotbarStack = inventory.getItem(hotbarSlot).copy();
        ItemStack radialStack = radialInventory.get(radialSlot).copy();

        inventory.setItem(hotbarSlot, radialStack);
        radialInventory.set(radialSlot, hotbarStack);

        player.containerMenu.broadcastChanges();
        InventoryReimaginedNetwork.syncRadialInventory(player);
    }
}
