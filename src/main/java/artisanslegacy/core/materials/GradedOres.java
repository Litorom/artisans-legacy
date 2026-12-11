package artisanslegacy.core.materials;

import java.util.Map;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public final class GradedOres {
    private static final Map<Item, Item> SMELTED_ITEMS = Map.of(
            Items.RAW_IRON, Items.IRON_INGOT,
            Items.RAW_COPPER, Items.COPPER_INGOT,
            Items.RAW_GOLD, Items.GOLD_INGOT,
            Items.GOLD_ORE, Items.GOLD_INGOT,
            Items.DEEPSLATE_GOLD_ORE, Items.GOLD_INGOT,
            Items.NETHER_GOLD_ORE, Items.GOLD_INGOT,
            Items.ANCIENT_DEBRIS, Items.NETHERITE_SCRAP
    );

    private GradedOres() {
    }

    public static Item minedItem(BlockState state) {
        if (state.is(BlockTags.IRON_ORES)) {
            return Items.RAW_IRON;
        }
        if (state.is(BlockTags.COPPER_ORES)) {
            return Items.RAW_COPPER;
        }
        if (isGoldOre(state)) {
            return state.is(Blocks.NETHER_GOLD_ORE) ? Items.GOLD_NUGGET : Items.RAW_GOLD;
        }
        if (state.is(BlockTags.DIAMOND_ORES)) {
            return Items.DIAMOND;
        }
        if (state.is(BlockTags.EMERALD_ORES)) {
            return Items.EMERALD;
        }
        if (state.is(BlockTags.REDSTONE_ORES)) {
            return Items.REDSTONE;
        }
        if (state.is(BlockTags.COAL_ORES)) {
            return Items.COAL;
        }
        if (state.is(Blocks.NETHER_QUARTZ_ORE)) {
            return Items.QUARTZ;
        }
        if (state.is(BlockTags.LAPIS_ORES)) {
            return Items.LAPIS_LAZULI;
        }
        return state.is(Blocks.ANCIENT_DEBRIS) ? Items.ANCIENT_DEBRIS : null;
    }

    public static boolean isGoldOre(BlockState state) {
        return state.is(BlockTags.GOLD_ORES);
    }

    public static Item smeltedItem(Item input) {
        return SMELTED_ITEMS.get(input);
    }
}
