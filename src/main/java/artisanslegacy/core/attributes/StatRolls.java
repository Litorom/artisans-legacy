package artisanslegacy.core.attributes;

import artisanslegacy.core.rarity.Rarity;
import artisanslegacy.registry.QualityRegistry;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;

public final class StatRolls {
    private StatRolls() {
    }

    public static double roll(ItemStack item, Rarity rarity, RandomSource random) {
        int min = (int) Math.round(rarity.minBonusStat() * 100);
        int max = (int) Math.round(rarity.maxBonusStat() * 100);
        int range = max - min + 1;
        int rolled = random.nextInt(range);

        double quality = item.getOrDefault(QualityRegistry.QUALITY, 0.0);
        if (quality > 0.0 && random.nextDouble() < quality / 200.0) {
            rolled = Math.max(rolled, random.nextInt(range));
        }

        return (min + rolled) / 100.0;
    }
}