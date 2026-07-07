package ru.alexander1248.inventory_reimagined.mixin;

import net.minecraft.world.Container;
import net.minecraft.world.CompoundContainer;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import ru.alexander1248.inventory_reimagined.inventory.ContainerPinning;
import ru.alexander1248.inventory_reimagined.inventory.SortableContainer;

import java.util.Arrays;
import java.util.stream.IntStream;

@Mixin(CompoundContainer.class)
public abstract class CompoundContainerMixin implements SortableContainer {
    @Shadow
    @Final
    private Container container1;
    @Shadow
    @Final
    private Container container2;

    @Override
    public boolean inventory_reimagined$isPinned(int slot) {
        return inventory_reimagined$pinningFor(slot).inventory_reimagined$isPinned(inventory_reimagined$localSlot(slot));
    }

    @Override
    public Item inventory_reimagined$getPinnedItem(int slot) {
        return inventory_reimagined$pinningFor(slot).inventory_reimagined$getPinnedItem(inventory_reimagined$localSlot(slot));
    }

    @Override
    public void inventory_reimagined$pin(int slot, Item item) {
        inventory_reimagined$pinningFor(slot).inventory_reimagined$pin(inventory_reimagined$localSlot(slot), item);
    }

    @Override
    public void inventory_reimagined$unpin(int slot) {
        inventory_reimagined$pinningFor(slot).inventory_reimagined$unpin(inventory_reimagined$localSlot(slot));
    }

    @Override
    public void inventory_reimagined$clearPinned() {
        ((ContainerPinning) container1).inventory_reimagined$clearPinned();
        ((ContainerPinning) container2).inventory_reimagined$clearPinned();
    }

    @Override
    public int[] inventory_reimagined$getPinnedSlots() {
        int firstSize = container1.getContainerSize();
        int[] firstSlots = ((ContainerPinning) container1).inventory_reimagined$getPinnedSlots();
        int[] secondSlots = Arrays.stream(((ContainerPinning) container2).inventory_reimagined$getPinnedSlots())
                .map(slot -> slot + firstSize)
                .toArray();
        return IntStream.concat(Arrays.stream(firstSlots), Arrays.stream(secondSlots)).toArray();
    }

    @Unique
    private ContainerPinning inventory_reimagined$pinningFor(int slot) {
        return (ContainerPinning) (slot < container1.getContainerSize() ? container1 : container2);
    }

    @Unique
    private int inventory_reimagined$localSlot(int slot) {
        return slot < container1.getContainerSize() ? slot : slot - container1.getContainerSize();
    }
}
