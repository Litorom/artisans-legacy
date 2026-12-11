package artisanslegacy.core.materials;

import artisanslegacy.registry.QualityRegistry;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;

import java.util.Map;

public final class MaterialCompression {

    private static final Map<Item, Item> STORAGE_BLOCKS =
            Map.ofEntries(
                    Map.entry(Items.RAW_IRON, Items.RAW_IRON_BLOCK),
                    Map.entry(Items.RAW_COPPER, Items.RAW_COPPER_BLOCK),
                    Map.entry(Items.RAW_GOLD, Items.RAW_GOLD_BLOCK),

                    Map.entry(Items.IRON_INGOT, Items.IRON_BLOCK),
                    Map.entry(Items.COPPER_INGOT, Items.COPPER_BLOCK),
                    Map.entry(Items.GOLD_INGOT, Items.GOLD_BLOCK),
                    Map.entry(Items.NETHERITE_INGOT, Items.NETHERITE_BLOCK),

                    Map.entry(Items.DIAMOND, Items.DIAMOND_BLOCK),
                    Map.entry(Items.EMERALD, Items.EMERALD_BLOCK),
                    Map.entry(Items.LAPIS_LAZULI, Items.LAPIS_BLOCK),
                    Map.entry(Items.REDSTONE, Items.REDSTONE_BLOCK),
                    Map.entry(Items.COAL, Items.COAL_BLOCK)
            );

    public static boolean isCompression(Item material, Item result) {
        return STORAGE_BLOCKS.get(material) == result;
    }

    public static void compress(CraftingInput input, ItemStack result) {
        double totalQuality = 0.0;
        double totalPurity = 0.0;
        int count = 0;

        for (ItemStack stack : input.items()) {
            if (stack.isEmpty()) {
                continue;
            }

            if (!isCompression(stack.getItem(), result.getItem())) {
                return;
            }

            totalQuality += MaterialDefaults.getQuality(stack);
            totalPurity += MaterialDefaults.getPurity(stack);
            count++;
        }

        if (count != 9) {
            return;
        }

        result.set(QualityRegistry.QUALITY, totalQuality / count);
        result.set(QualityRegistry.PURITY, totalPurity / count);
    }

    public static boolean isDecompression(Item block, Item result) {
        return STORAGE_BLOCKS.get(result) == block;
    }

    public static void decompress(ItemStack block, ItemStack result) {
        if (!isDecompression(block.getItem(), result.getItem())) {
            return;
        }

        result.set(
                QualityRegistry.QUALITY,
                MaterialDefaults.getQuality(block)
        );

        result.set(
                QualityRegistry.PURITY,
                MaterialDefaults.getPurity(block)
        );
    }

    public static void process(CraftingInput input, ItemStack result) {
        if (result.isEmpty()) {
            return;
        }

        if (result.getCount() == 1) {
            compress(input, result);
        } else if (result.getCount() == 9) {
            ItemStack block = ItemStack.EMPTY;
            int count = 0;

            for (ItemStack stack : input.items()) {
                if (!stack.isEmpty()) {
                    block = stack;
                    count++;
                }
            }

            if (count == 1) {
                decompress(block, result);
            }
        }
    }

    public static boolean isStorageBlock(Item item) {
        return STORAGE_BLOCKS.containsValue(item);
    }

    private MaterialCompression() {
    }
}