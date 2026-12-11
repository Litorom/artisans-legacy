package artisanslegacy.skills.perks;

import artisanslegacy.ArtisansLegacy;
import artisanslegacy.registry.PerkRegistry;
import artisanslegacy.skills.Skills;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Items;

import java.util.List;

public final class Perks {

    public static final Perk ORE_EXTRACTION_I =
            PerkRegistry.register(new Perk(
                    ResourceLocation.fromNamespaceAndPath(
                            ArtisansLegacy.modID, "ore_extraction_i"
                    ),
                    Skills.MINING.id(),
                    List.of(),
                    5,
                    5,
                    Items.COPPER_ORE,
                    0,
                    1
            ));

    public static final Perk PROSPECTING_I =
            PerkRegistry.register(new Perk(
                    ResourceLocation.fromNamespaceAndPath(
                            ArtisansLegacy.modID, "prospecting_i"
                    ),
                    Skills.MINING.id(),
                    List.of(),
                    5,
                    5,
                    Items.SPYGLASS,
                    1,
                    1
            ));

    public static final Perk EXCAVATION_I =
            PerkRegistry.register(new Perk(
                    ResourceLocation.fromNamespaceAndPath(
                            ArtisansLegacy.modID, "excavation_i"
                    ),
                    Skills.MINING.id(),
                    List.of(),
                    5,
                    5,
                    Items.STONE,
                    2,
                    1
            ));
    public static final Perk EXCEPTIONAL_EXTRACTION =
            PerkRegistry.register(new Perk(
                    ResourceLocation.fromNamespaceAndPath(
                            ArtisansLegacy.modID,
                            "exceptional_extraction"
                    ),
                    Skills.MINING.id(),
                    List.of(
                            ORE_EXTRACTION_I.id(),
                            PROSPECTING_I.id()
                    ),
                    15,
                    5,
                    Items.AMETHYST_SHARD,
                    1,
                    2
            ));

    public static void initialize() {}

    private Perks() {}
}