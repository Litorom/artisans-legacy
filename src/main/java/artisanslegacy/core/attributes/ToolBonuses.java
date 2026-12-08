package artisanslegacy.core.attributes;

import artisanslegacy.core.materials.MaterialRarityCaps;
import artisanslegacy.core.rarity.Rarities;
import artisanslegacy.core.rarity.Rarity;
import artisanslegacy.registry.QualityRegistry;
import artisanslegacy.registry.RarityRegistry;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public final class ToolBonuses {
    private ToolBonuses() {
    }

    public static void apply(Player player, ItemStack stack) {
        if (player.level().isClientSide() || stack.has(RarityRegistry.RARITY)) {
            return;
        }

        boolean axe = stack.is(ItemTags.AXES);
        boolean attack = axe || stack.is(ItemTags.SWORDS);
        boolean mining = axe || stack.is(ItemTags.PICKAXES)
                || stack.is(ItemTags.SHOVELS) || stack.is(ItemTags.HOES);

        Rarity maxTier = MaterialRarityCaps.maxTier(stack.getItem());
        if (maxTier == null || !(attack || mining)) {
            return;
        }

        RandomSource random = player.getRandom();
        double quality = stack.getOrDefault(QualityRegistry.QUALITY, 0.0);
        Rarity rarity = Rarities.roll(random, maxTier, quality);

        if (attack) {
            AttackDamageBonus.roll(stack, rarity, random);
        }
        if (mining) {
            MiningSpeedBonus.roll(stack, rarity, random);
        }
    }
}