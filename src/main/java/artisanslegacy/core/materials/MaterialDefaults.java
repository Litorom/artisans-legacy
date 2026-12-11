package artisanslegacy.core.materials;

import artisanslegacy.registry.QualityRegistry;
import artisanslegacy.registry.RarityRegistry;
import net.fabricmc.fabric.api.item.v1.DefaultItemComponentEvents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.Set;

public final class MaterialDefaults {

    public static final double QUALITY = 50.0;
    public static final double PURITY = 50.0;
    public static final double RARITY_SCORE = 50.0;

    private static final Set<Item> MATERIALS = Set.of(
            // Raws
            Items.RAW_IRON, Items.RAW_COPPER, Items.RAW_GOLD,

            //Ingot
            Items.IRON_INGOT, Items.COPPER_INGOT, Items.GOLD_INGOT, Items.GOLD_NUGGET, Items.NETHERITE_SCRAP, Items.NETHERITE_INGOT,

            // Other
            Items.DIAMOND, Items.EMERALD, Items.LAPIS_LAZULI, Items.REDSTONE, Items.COAL, Items.QUARTZ, Items.ANCIENT_DEBRIS,

            //Blocks
            Items.RAW_IRON_BLOCK, Items.RAW_COPPER_BLOCK, Items.RAW_GOLD_BLOCK,

            Items.IRON_BLOCK, Items.COPPER_BLOCK, Items.GOLD_BLOCK, Items.NETHERITE_BLOCK,

            Items.DIAMOND_BLOCK, Items.EMERALD_BLOCK, Items.LAPIS_BLOCK, Items.REDSTONE_BLOCK, Items.COAL_BLOCK);

    private MaterialDefaults() {
    }

    public static boolean isMaterial(ItemStack stack) {
        return MATERIALS.contains(stack.getItem());
    }

    public static boolean isMaterial(Item item) {
        return MATERIALS.contains(item);
    }

    public static Double getQuality(ItemStack stack) {
        return isMaterial(stack) ? stack.getOrDefault(QualityRegistry.QUALITY, QUALITY) : stack.get(QualityRegistry.QUALITY);
    }

    public static Double getPurity(ItemStack stack) {
        return isMaterial(stack) ? stack.getOrDefault(QualityRegistry.PURITY, PURITY) : stack.get(QualityRegistry.PURITY);
    }

    public static Double getRarityScore(ItemStack stack) {
        return isMaterial(stack)
                ? stack.getOrDefault(
                RarityRegistry.RARITY_SCORE, RARITY_SCORE)
                : stack.get(RarityRegistry.RARITY_SCORE);
    }

    public static void initialize() {
        DefaultItemComponentEvents.MODIFY.register(context -> {
            context.modify(MaterialDefaults::isMaterial, (builder, item) -> {
                builder.set(QualityRegistry.QUALITY, QUALITY);
                builder.set(QualityRegistry.PURITY, PURITY);
                builder.set(RarityRegistry.RARITY_SCORE, RARITY_SCORE);
            });
        });
    }
}
