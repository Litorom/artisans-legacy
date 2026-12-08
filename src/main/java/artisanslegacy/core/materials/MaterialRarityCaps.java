package artisanslegacy.core.materials;

import artisanslegacy.core.rarity.Rarities;
import artisanslegacy.core.rarity.Rarity;
import java.util.Map;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;

public final class MaterialRarityCaps {
    private static final Map<Item, Rarity> CAPS = Map.ofEntries(
            // Sword
            Map.entry(Items.WOODEN_SWORD, Rarities.UNCOMMON),
            Map.entry(Items.STONE_SWORD, Rarities.RARE),
            Map.entry(Items.IRON_SWORD, Rarities.LEGENDARY),
            Map.entry(Items.GOLDEN_SWORD, Rarities.LEGENDARY),
            Map.entry(Items.DIAMOND_SWORD, Rarities.LEGENDARY),
            Map.entry(Items.NETHERITE_SWORD, Rarities.LEGENDARY),

            // Pick
            Map.entry(Items.WOODEN_PICKAXE, Rarities.UNCOMMON),
            Map.entry(Items.STONE_PICKAXE, Rarities.RARE),
            Map.entry(Items.IRON_PICKAXE, Rarities.LEGENDARY),
            Map.entry(Items.GOLDEN_PICKAXE, Rarities.LEGENDARY),
            Map.entry(Items.DIAMOND_PICKAXE, Rarities.LEGENDARY),

            // Axe
            Map.entry(Items.WOODEN_AXE, Rarities.UNCOMMON),
            Map.entry(Items.STONE_AXE, Rarities.RARE),
            Map.entry(Items.IRON_AXE, Rarities.LEGENDARY),
            Map.entry(Items.GOLDEN_AXE, Rarities.LEGENDARY),
            Map.entry(Items.DIAMOND_AXE, Rarities.LEGENDARY),

            // Shovel
            Map.entry(Items.WOODEN_SHOVEL, Rarities.UNCOMMON),
            Map.entry(Items.STONE_SHOVEL, Rarities.RARE),
            Map.entry(Items.IRON_SHOVEL, Rarities.LEGENDARY),
            Map.entry(Items.GOLDEN_SHOVEL, Rarities.LEGENDARY),
            Map.entry(Items.DIAMOND_SHOVEL, Rarities.LEGENDARY),

            // Hoes
            Map.entry(Items.WOODEN_HOE, Rarities.UNCOMMON),
            Map.entry(Items.STONE_HOE, Rarities.RARE),
            Map.entry(Items.IRON_HOE, Rarities.LEGENDARY),
            Map.entry(Items.GOLDEN_HOE, Rarities.LEGENDARY),
            Map.entry(Items.DIAMOND_HOE, Rarities.LEGENDARY)
    );

    private MaterialRarityCaps() {
    }

    public static Rarity maxTier(Item item) {
        return CAPS.get(item);
    }
}