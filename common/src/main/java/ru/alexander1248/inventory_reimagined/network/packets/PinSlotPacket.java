package ru.alexander1248.inventory_reimagined.network.packets;

import com.mojang.serialization.DynamicOps;
import com.mojang.serialization.JavaOps;
import com.mojang.serialization.JsonOps;
import dev.architectury.networking.NetworkManager;
import dev.architectury.networking.simple.BaseC2SMessage;
import dev.architectury.networking.simple.MessageType;
import io.netty.handler.codec.DecoderException;
import io.wispforest.endec.Endec;
import io.wispforest.owo.ops.ItemOps;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import ru.alexander1248.inventory_reimagined.inventory.ContainerPinning;
import ru.alexander1248.inventory_reimagined.network.InventoryReimaginedNetwork;

public class PinSlotPacket extends BaseC2SMessage {
    private final int menuSlot;
    private final boolean pinned;
    private Item item;

    public PinSlotPacket(int menuSlot, Item item) {
        this.menuSlot = menuSlot;
        this.pinned = true;
        this.item = item;
    }
    public PinSlotPacket(int menuSlot) {
        this.menuSlot = menuSlot;
        this.pinned = false;
    }

    public PinSlotPacket(RegistryFriendlyByteBuf buf) {
        this.menuSlot = buf.readVarInt();
        this.pinned = buf.readBoolean();
        if (pinned) this.item = buf.readJsonWithCodec(BuiltInRegistries.ITEM.holderByNameCodec()).value();
    }
    @Override
    public MessageType getType() { return InventoryReimaginedNetwork.PIN_SLOT; }

    @Override
    public void write(RegistryFriendlyByteBuf buf) {
        buf.writeVarInt(menuSlot);
        buf.writeBoolean(pinned);
        if (pinned)
            buf.writeJsonWithCodec(
                    BuiltInRegistries.ITEM.holderByNameCodec(),
                    BuiltInRegistries.ITEM.wrapAsHolder(item)
            );
    }

    @Override
    public void handle(NetworkManager.PacketContext context) {
        ServerPlayer player = (ServerPlayer) context.getPlayer();
        if (menuSlot < 0 || menuSlot >= player.containerMenu.slots.size()) {
            return;
        }

        Slot slot = player.containerMenu.getSlot(menuSlot);
        if (!slot.isActive() || !(slot.container instanceof ContainerPinning pinning)) {
            return;
        }
        if (pinned && item == null) return;

        if (pinned)
            pinning.inventory_reimagined$pin(slot.getContainerSlot(), item);
        else
            pinning.inventory_reimagined$unpin(slot.getContainerSlot());
        slot.container.setChanged();
        player.containerMenu.broadcastChanges();
        InventoryReimaginedNetwork.syncPinnedSlots(player);
    }
}
