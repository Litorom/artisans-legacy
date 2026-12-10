package artisanslegacy;

import artisanslegacy.core.materials.MaterialDefaults;
import artisanslegacy.core.materials.PlacedOreTracker;
import artisanslegacy.core.materials.PlacedStorageTracker;
import artisanslegacy.networking.ProspectingNetworking;
import artisanslegacy.registry.CommandRegristry;
import artisanslegacy.registry.ItemRegristry;
import artisanslegacy.registry.QualityRegistry;
import artisanslegacy.registry.RarityRegistry;
import artisanslegacy.skills.progression.MiningSkill;
import net.fabricmc.api.ModInitializer;

public final class ArtisansLegacy implements ModInitializer {

    public static final String modID = "artisanslegacy";

    @Override
    public void onInitialize() {
        ItemRegristry.initialize();
        RarityRegistry.initialize();
        QualityRegistry.initialize();
        CommandRegristry.initialize();

        MaterialDefaults.initialize();

        PlacedOreTracker.initialize();
        PlacedStorageTracker.initialize();

        ProspectingNetworking.initialize();

        // TODO: Finish Skills trees
        // TODO: Make SkillRegistry and move this to said class
        MiningSkill.initialize();
    }
}
