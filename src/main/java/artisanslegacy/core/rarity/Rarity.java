package artisanslegacy.core.rarity;

import net.minecraft.ChatFormatting;

public record Rarity(
        String id,
        ChatFormatting color,
        double minBonusStat,
        double maxBonusStat
) {
    public String translationKey() {
        return "rarity.artisanslegacy." + id;
    }
}
