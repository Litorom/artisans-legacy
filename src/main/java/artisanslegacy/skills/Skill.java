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
}