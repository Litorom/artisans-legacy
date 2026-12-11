package artisanslegacy.core.rarity;

import artisanslegacy.core.materials.MaterialDefaults;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

public final class MaterialRarity {

    public static Rarity getTier(double score) {
        if (score >= 95.0) return Rarities.LEGENDARY;
        if (score >= 80.0) return Rarities.EPIC;
        if (score >= 60.0) return Rarities.RARE;
        if (score >= 40.0) return Rarities.UNCOMMON;

        return Rarities.COMMON;
    }

    public static Component getName(ItemStack stack, Component name) {
        if (!MaterialDefaults.isMaterial(stack)) {
            return name;
        }

        double score = MaterialDefaults.getRarityScore(stack);
        Rarity rarity = getTier(score);

        return Component.translatable(rarity.translationKey())
                .append(" ")
                .append(name.copy())
                .withStyle(rarity.color());
    }

    private MaterialRarity() {
    }
}