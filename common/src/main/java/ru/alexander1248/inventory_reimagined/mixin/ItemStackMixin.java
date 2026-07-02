package ru.alexander1248.inventory_reimagined.mixin;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import ru.alexander1248.inventory_reimagined.InventoryReimagined;
import ru.alexander1248.inventory_reimagined.conditions.ConditionException;
import ru.alexander1248.inventory_reimagined.conditions.StackRuleCompiler;
import ru.alexander1248.inventory_reimagined.configs.InventoryReimaginedModel;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.lang.reflect.Field;
import java.util.stream.Collectors;

@Mixin(ItemStack.class)
public abstract class ItemStackMixin {
    @Mutable
    @Final
    @Shadow
    public static Codec<ItemStack> CODEC;
    @Inject(method = "<clinit>", at = @At("TAIL"))
    private static void initCodec(CallbackInfo ci) {
        inventory_reimagined$recreateCodec(InventoryReimagined.CONFIG.containerMaxStackSize());
        InventoryReimagined.CONFIG.subscribeToContainerMaxStackSize(ItemStackMixin::inventory_reimagined$recreateCodec);
    }

    @Unique
    private static void inventory_reimagined$recreateCodec(int max) {
        Codec<Holder<Item>> itemHolderCodec = inventory_reimagined$itemHolderCodec();
        CODEC = Codec.lazyInitialized(() ->
                RecordCodecBuilder.create((instance) -> instance.group(itemHolderCodec.fieldOf("id").forGetter(ItemStack::getItemHolder),
                                ExtraCodecs
                                        .intRange(1, max)
                                        .fieldOf("count")
                                        .orElse(1)
                                        .forGetter(ItemStack::getCount),
                                DataComponentPatch.CODEC
                                        .optionalFieldOf("components", DataComponentPatch.EMPTY)
                                        .forGetter(ItemStack::getComponentsPatch)
                        )
                        .apply(instance, ItemStack::new))
        );
        InventoryReimagined.LOGGER.info("Item codec recreated for range [1;{}]", max);
    }

    @SuppressWarnings("unchecked")
    @Unique
    private static Codec<Holder<Item>> inventory_reimagined$itemHolderCodec() {
        try {
            Field itemNonAirCodec = ItemStack.class.getField("ITEM_NON_AIR_CODEC");
            return (Codec<Holder<Item>>) itemNonAirCodec.get(null);
        } catch (NoSuchFieldException ignored) {
            try {
                Field itemCodec = Item.class.getField("CODEC");
                return (Codec<Holder<Item>>) itemCodec.get(null);
            } catch (ReflectiveOperationException exception) {
                throw new IllegalStateException("Failed to resolve item holder codec", exception);
            }
        } catch (ReflectiveOperationException exception) {
            throw new IllegalStateException("Failed to resolve ITEM_NON_AIR_CODEC", exception);
        }
    }


    @Shadow
    public Item getItem() {
        return Items.AIR;
    }


    @Inject(method = "getMaxStackSize", at = @At("RETURN"), cancellable = true)
    private void getMaxStackSize(CallbackInfoReturnable<Integer> cir) {
        Item item = getItem();
        ItemStack self = (ItemStack) (Object) this;
        if (self == null) return;
        ResourceLocation itemId = BuiltInRegistries.ITEM.getKey(item);
        List<String> tags = item.builtInRegistryHolder()
                .tags()
                .map(TagKey::location)
                .map(ResourceLocation::toString)
                .sorted()
                .collect(Collectors.toList());

        Map<String, Object> map = new LinkedHashMap<>();
        map.put("item", itemId.toString());
        map.put("id", itemId.toString());
        map.put("namespace", itemId.getNamespace());
        map.put("path", itemId.getPath());
        map.put("item_class", item.getClass().getName());
        map.put("count", self.getCount());
        map.put("max_count", cir.getReturnValue());
        map.put("damage", self.getDamageValue());
        map.put("max_damage", self.getMaxDamage());
        map.put("durability", self.getMaxDamage() - self.getDamageValue());
        map.put("damaged", self.isDamaged());
        map.put("damageable", self.isDamageableItem());
        map.put("enchanted", self.isEnchanted());
        map.put("empty", self.isEmpty());
        map.put("tags", tags);

        for (String ruleSource : InventoryReimagined.CONFIG.itemStackConditions()) {
            if (ruleSource.isBlank()) continue;

            try {
                var rule = StackRuleCompiler.compile(ruleSource);
                if (rule.matches(map)) {
                    cir.setReturnValue(inventory_reimagined$recomputeStackSize(cir.getReturnValue(), rule.mode(), rule.value()));
                    return;
                }
            } catch (ConditionException exception) {
                InventoryReimagined.LOGGER.warn("Failed to evaluate stack rule '{}': {}", ruleSource, exception.getMessage());
                continue;
            }
        }
        cir.setReturnValue(
                inventory_reimagined$recomputeStackSize(
                        cir.getReturnValue(),
                        InventoryReimagined.CONFIG.defaultStackEditMode(),
                        InventoryReimagined.CONFIG.defaultStackValue()
                )
        );
    }

    @Unique
    private int inventory_reimagined$recomputeStackSize(int baseSize, InventoryReimaginedModel.StackEditMode mode, int value) {
        return switch (mode) {
            case SET -> value;
            case ADD -> baseSize + value;
            case MULTIPLY -> baseSize * value;
        };
    }
}
