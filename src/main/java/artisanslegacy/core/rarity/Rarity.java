package artisanslegacy.core.rarity;

import net.minecraft.ChatFormatting;

public record Rarity(String id, ChatFormatting color) {
    public String translationKey() {
        return "rarity.artisanslegacy." + id;
    }
}
