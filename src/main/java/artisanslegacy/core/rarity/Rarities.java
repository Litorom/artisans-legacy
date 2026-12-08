package artisanslegacy.core.rarity;

import net.minecraft.ChatFormatting;
import net.minecraft.util.RandomSource;

public final class Rarities {
    public static final Rarity COMMON = new Rarity("common", ChatFormatting.WHITE, 0, 0);
    public static final Rarity UNCOMMON = new Rarity("uncommon", ChatFormatting.GREEN, 0 , 1);
    public static final Rarity RARE = new Rarity("rare", ChatFormatting.AQUA, 1, 2);
    public static final Rarity EPIC = new Rarity("epic", ChatFormatting.LIGHT_PURPLE, 2, 3);
    public static final Rarity LEGENDARY = new Rarity("legendary", ChatFormatting.GOLD, 3, 4);

    private Rarities() {
    }

    public static Rarity byId(String id) {
        if (id == null) {
            return null;
        }

        return switch (id) {
            case "common" -> COMMON;
            case "uncommon" -> UNCOMMON;
            case "rare" -> RARE;
            case "epic" -> EPIC;
            case "legendary" -> LEGENDARY;
            default -> null;
        };
    }

    public static Rarity roll(RandomSource random, Rarity maxTier) {
        return roll(random, maxTier, 0.0);
    }

    public static Rarity roll(RandomSource random, Rarity maxTier, double quality) {
        int upperBound;
        if (maxTier == COMMON) {
            upperBound = 70;
        } else if (maxTier == UNCOMMON) {
            upperBound = 90;
        } else if (maxTier == RARE) {
            upperBound = 97;
        } else if (maxTier == EPIC) {
            upperBound = 99;
        } else {
            upperBound = 100;
        }

        int roll = random.nextInt(upperBound);
        // Higher quality makes a second roll more likely. Both draws share the material cap.
        if (quality > 0.0 && random.nextDouble() * 100.0 < quality) {
            roll = Math.max(roll, random.nextInt(upperBound));
        }
        if (roll < 70) return COMMON;
        if (roll < 90) return UNCOMMON;
        if (roll < 97) return RARE;
        if (roll < 99) return EPIC;
        return LEGENDARY;
    }

    public static Rarity roll(RandomSource random) {
        return roll(random, LEGENDARY);
    }
}
