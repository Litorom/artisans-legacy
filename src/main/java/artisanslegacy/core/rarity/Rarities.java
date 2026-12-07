package artisanslegacy.core.rarity;

import net.minecraft.ChatFormatting;

public final class Rarities {
    public static final Rarity COMMON = new Rarity("common", ChatFormatting.WHITE);
    public static final Rarity UNCOMMON = new Rarity("uncommon", ChatFormatting.GREEN);
    public static final Rarity RARE = new Rarity("rare", ChatFormatting.AQUA);
    public static final Rarity EPIC = new Rarity("epic", ChatFormatting.LIGHT_PURPLE);
    public static final Rarity LEGENDARY = new Rarity("legendary", ChatFormatting.GOLD);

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
}
