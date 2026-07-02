package ru.alexander1248.inventory_reimagined.network.packets;

import dev.architectury.networking.NetworkManager;
import dev.architectury.networking.simple.BaseS2CMessage;
import dev.architectury.networking.simple.MessageType;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.item.ItemStack;
import ru.alexander1248.inventory_reimagined.network.InventoryReimaginedNetwork;
import ru.alexander1248.inventory_reimagined.radial.RadialInventoryData;
import ru.alexander1248.inventory_reimagined.radial.RadialInventoryHolder;

import java.util.List;

public class SyncRadialInventoryPacket extends BaseS2CMessage {
    private final List<ItemStack> stacks;

    public SyncRadialInventoryPacket(List<ItemStack> stacks) {
        this.stacks = RadialInventoryData.copyOf(stacks);
    }

    public SyncRadialInventoryPacket(RegistryFriendlyByteBuf buf) {
        CompoundTag root = buf.readNbt();
        this.stacks = root == null
                ? RadialInventoryData.createEmpty()
                : RadialInventoryData.read(root, buf.registryAccess());
    }

    @Override
    public MessageType getType() {
        return InventoryReimaginedNetwork.SYNC_RADIAL_INVENTORY;
    }

    @Override
    public void write(RegistryFriendlyByteBuf buf) {
        CompoundTag root = new CompoundTag();
        RadialInventoryData.write(root, stacks, buf.registryAccess());
        buf.writeNbt(root);
    }

    @Override
    public void handle(NetworkManager.PacketContext context) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null) {
            return;
        }

        ((RadialInventoryHolder) minecraft.player).inventory_reimagined$setRadialInventory(stacks);
    }
}
