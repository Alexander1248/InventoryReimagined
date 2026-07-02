package ru.alexander1248.inventory_reimagined.radial;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import ru.alexander1248.inventory_reimagined.network.InventoryReimaginedNetwork;

import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;

public final class RadialInventoryManager {
    private static final Set<Player> PLAYERS = Collections.newSetFromMap(new WeakHashMap<>());

    private RadialInventoryManager() {
    }

    public static void register(Player player) {
        PLAYERS.add(player);
    }

    public static void resizeAll() {
        for (Player player : PLAYERS) {
            if (player == null) {
                continue;
            }

            RadialInventoryHolder holder = (RadialInventoryHolder) player;
            List<ItemStack> current = holder.inventory_reimagined$getRadialInventory();
            List<ItemStack> overflow = RadialInventoryData.getOverflow(current);
            holder.inventory_reimagined$setRadialInventory(current);

            if (player instanceof ServerPlayer serverPlayer) {
                storeOverflow(serverPlayer, overflow);
                InventoryReimaginedNetwork.syncRadialInventory(serverPlayer);
            }
        }
    }

    public static void storeOverflow(ServerPlayer player, List<ItemStack> overflow) {
        for (ItemStack stack : overflow) {
            if (stack.isEmpty()) {
                continue;
            }

            ItemStack remaining = stack.copy();
            boolean fullyAdded = player.getInventory().add(remaining);
            if (fullyAdded || remaining.isEmpty()) {
                continue;
            }

            ItemEntity dropped = player.drop(remaining, false);
            if (dropped != null) {
                dropped.setNoPickUpDelay();
                dropped.setTarget(player.getUUID());
            }
        }
    }
}
