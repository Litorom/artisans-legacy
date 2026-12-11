package artisanslegacy.skills;

import artisanslegacy.ArtisansLegacy;
import artisanslegacy.registry.SkillRegistry;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;

public final class Skills {

    public static final Skill MINING = SkillRegistry.register(
            new Skill(
                    ResourceLocation.fromNamespaceAndPath(
                            ArtisansLegacy.modID, "mining"
                    ),
                    50,
                    10,
                    Items.IRON_PICKAXE
            )
    );

    public static void initialize() {}

    private Skills() {}
}