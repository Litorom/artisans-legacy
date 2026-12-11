package artisanslegacy.skills.perks;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;

import java.util.List;

public record Perk(ResourceLocation id, ResourceLocation skillId, List<ResourceLocation> prerequisites,
                   int requiredLevel, int xpCost, Item icon, int column, int row) {
    public String translationKey() {
        return "perk." + id.getNamespace() + "." + id.getPath();
    }

    public String descriptionKey() {
        return translationKey() + ".description";
    }
}