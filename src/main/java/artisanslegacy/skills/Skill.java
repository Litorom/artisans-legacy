package artisanslegacy.skills;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

public record Skill(
        ResourceLocation id,
        int maxLevel,
        int xpPerLevel,
        Item icon
) {
    public String translationKey() {
        return "skill." + id.getNamespace() + "." + id.getPath();
    }

    public String descriptionKey() {
        return translationKey() + ".description";
    }

    public int maxXp() {
        return maxLevel * xpPerLevel;
    }

    public Skill {
        if (maxLevel <= 0) {
            throw new IllegalArgumentException(
                    "Maximum skill level must be positive"
            );
        }

        if (xpPerLevel <= 0) {
            throw new IllegalArgumentException(
                    "XP per level must be positive"
            );
        }

        Math.multiplyExact(maxLevel, xpPerLevel);
    }
}