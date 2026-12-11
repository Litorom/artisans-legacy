package artisanslegacy.core.rarity;

import net.minecraft.util.RandomSource;

public final class MiningRarity {

    public static double roll(RandomSource random) {
        int roll = random.nextInt(100);

        if (roll < 65) {
            return random.nextInt(4000) / 100.0;
        }

        if (roll < 95) {
            return (4000 + random.nextInt(2000)) / 100.0;
        }

        return (6000 + random.nextInt(2000)) / 100.0;
    }

    private MiningRarity() {
    }
}