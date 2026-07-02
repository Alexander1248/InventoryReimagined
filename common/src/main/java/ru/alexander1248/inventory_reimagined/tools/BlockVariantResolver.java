package ru.alexander1248.inventory_reimagined.tools;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import ru.alexander1248.inventory_reimagined.InventoryReimagined;
import ru.alexander1248.inventory_reimagined.configs.InventoryReimaginedModel;

import java.util.*;

public final class BlockVariantResolver {
    private static final List<String> COLOR_TOKENS = List.of(
            "white",
            "light",
            "gray",
            "black",
            "brown",
            "red",
            "orange",
            "yellow",
            "lime",
            "green",
            "cyan",
            "light_blue",
            "blue",
            "purple",
            "magenta",
            "pink"
    );

    private static final List<String> REMOVED_TOKENS = List.of(
            "waxed",
            "stripped",
            "stairs",
            "slab",
            "wall",
            "fence",
            "gate",
            "trapdoor",
            "door",
            "dark",
            "bars",
            "chain",
            "gilded",
            "cracked",
            "mossy",
            "button",
            "pressure",
            "plate",
            "planks",
            "sign",
            "hanging",
            "log",
            "wood",
            "cut",
            "chiseled",
            "reinforced",
            "packed",
            "polished",
            "smooth",
            "bricks",
            "brick",
            "grate",
            "bulb",
            "block",
            "raw",
            "pillar",
            "dead",
            "wet",
            "carved",
            "carpet",
            "coarse",
            "rooted",
            "verdant",
            "ochre",
            "pearlescent"
    );
    private static final Map<String, List<ResourceLocation>> CANDIDATE_CACHE = new HashMap<>();

    private BlockVariantResolver() {
    }

    public static List<Entry> resolve(ItemStack heldStack, Inventory inventory, boolean isCreative) {
        if (!(heldStack.getItem() instanceof BlockItem heldBlockItem)) {
            return List.of();
        }

        ResourceLocation heldId = BuiltInRegistries.ITEM.getKey(heldStack.getItem());
        if (heldId == null) {
            return List.of();
        }

        String material = normalizeMaterial(heldId.getPath());
        if (material.isEmpty()) {
            return List.of();
        }

        List<ResourceLocation> candidateIds = findCandidateIds(heldId.getNamespace(), material);
        if (candidateIds.size() <= 1) {
            candidateIds = findFallbackCandidateIds(heldId.getNamespace(), heldId.getPath(), candidateIds);
        }
        List<Entry> entries = new ArrayList<>();
        InventoryReimaginedModel.MissingRadialEntryMode missingMode = InventoryReimagined.CONFIG.blockVariantOverlayMissingMode();
        float missingAlpha = Mth.clamp(InventoryReimagined.CONFIG.blockVariantOverlayMissingAlpha(), 0.0f, 1.0f);

        for (ResourceLocation candidateId : candidateIds) {
            Item candidateItem = BuiltInRegistries.ITEM.get(candidateId);
            if (!(candidateItem instanceof BlockItem)) {
                continue;
            }

            int slot = findInventorySlot(inventory, candidateItem);
            if (slot >= 0) {
                entries.add(new Entry(inventory.getItem(slot).copy(), slot, 1.0f, true));
            } else if (missingMode == InventoryReimaginedModel.MissingRadialEntryMode.DIM || isCreative) {
                entries.add(new Entry(new ItemStack(candidateItem), -1, missingAlpha, false));
            }
        }

        entries.sort(Comparator.comparingInt(entry -> sortKey(heldBlockItem, entry.stack())));
        return entries;
    }

    private static List<ResourceLocation> findCandidateIds(String namespace, String material) {
        String cacheKey = namespace + ":" + material;
        return CANDIDATE_CACHE.computeIfAbsent(cacheKey, ignored -> {
            List<ResourceLocation> result = new ArrayList<>();
            for (Item item : BuiltInRegistries.ITEM) {
                if (!(item instanceof BlockItem)) {
                    continue;
                }

                ResourceLocation id = BuiltInRegistries.ITEM.getKey(item);
                if (id == null || !namespace.equals(id.getNamespace())) {
                    continue;
                }

                if (normalizeMaterial(id.getPath()).equals(material)) {
                    result.add(id);
                }
            }
            return result;
        });
    }

    private static List<ResourceLocation> findFallbackCandidateIds(String namespace, String heldPath, List<ResourceLocation> baseCandidates) {
        List<String> heldColors = extractColors(heldPath);
        if (heldColors.isEmpty()) {
            return baseCandidates;
        }

        String cacheKey = namespace + ":colors:" + String.join("_", heldColors);
        List<ResourceLocation> colorMatches = CANDIDATE_CACHE.computeIfAbsent(cacheKey, ignored -> {
            List<ResourceLocation> result = new ArrayList<>();
            for (Item item : BuiltInRegistries.ITEM) {
                if (!(item instanceof BlockItem)) {
                    continue;
                }

                ResourceLocation id = BuiltInRegistries.ITEM.getKey(item);
                if (id == null || !namespace.equals(id.getNamespace())) {
                    continue;
                }

                List<String> colors = extractColors(id.getPath());
                if (!colors.isEmpty() && colors.equals(heldColors)) {
                    result.add(id);
                }
            }
            return result;
        });

        if (colorMatches.isEmpty()) {
            return baseCandidates;
        }

        List<ResourceLocation> merged = new ArrayList<>(baseCandidates);
        for (ResourceLocation id : colorMatches) {
            if (!merged.contains(id)) {
                merged.add(id);
            }
        }
        return merged;
    }

    private static List<String> tokenize(String path) {
        return List.of(path.toLowerCase(Locale.ROOT).split("_"));
    }

    private static List<String> extractColors(String path) {
        List<String> tokens = tokenize(path);
        List<String> colors = new ArrayList<>();
        for (int index = 0; index < tokens.size(); index++) {
            String token = tokens.get(index);
            if ("light".equals(token) && index + 1 < tokens.size()) {
                String pair = token + "_" + tokens.get(index + 1);
                if (COLOR_TOKENS.contains(pair)) {
                    colors.add(pair);
                    index++;
                    continue;
                }
            }

            if (COLOR_TOKENS.contains(token)) {
                colors.add(token);
            }
        }
        return colors;
    }

    private static String normalizeMaterial(String path) {
        List<String> materialTokens = new ArrayList<>();
        for (String token : tokenize(path)) {
            if (!REMOVED_TOKENS.contains(token)) {
                materialTokens.add(token);
            }
        }

        if (materialTokens.isEmpty()) {
            return "";
        }

        return String.join("_", materialTokens);
    }

    private static int sortKey(BlockItem heldItem, ItemStack candidate) {
//        ResourceLocation heldId = BuiltInRegistries.ITEM.getKey(heldItem);
        ResourceLocation candidateId = BuiltInRegistries.ITEM.getKey(candidate.getItem());
//        if (heldId != null && heldId.equals(candidateId)) {
//            return Integer.MIN_VALUE;
//        }

        String path = candidateId.getPath().toLowerCase(Locale.ROOT);
        return tokenize(path).size() * 1000 + path.length();
    }

    private static int findInventorySlot(Inventory inventory, Item item) {
        for (int slot = 0; slot < 36 && slot < inventory.getContainerSize(); slot++) {
            ItemStack stack = inventory.getItem(slot);
            if (stack.is(item)) {
                return slot;
            }
        }
        return -1;
    }

    public record Entry(ItemStack stack, int inventorySlot, float alpha, boolean available) {
    }
}
