package artisanslegacy;

import artisanslegacy.core.materials.MaterialDefaults;
import artisanslegacy.core.materials.PlacedOreTracker;
import artisanslegacy.core.materials.PlacedStorageTracker;
import artisanslegacy.networking.PerkNetworking;
import artisanslegacy.networking.ProspectingNetworking;
import artisanslegacy.registry.CommandRegistry;
import artisanslegacy.registry.ItemRegistry;
import artisanslegacy.registry.QualityRegistry;
import artisanslegacy.registry.RarityRegistry;
import artisanslegacy.skills.Skills;
import artisanslegacy.skills.perks.Perks;
import artisanslegacy.skills.progression.MiningSkill;
import artisanslegacy.skills.progression.PerkProgression;
import artisanslegacy.skills.progression.SkillProgression;
import net.fabricmc.api.ModInitializer;

public final class ArtisansLegacy implements ModInitializer {

    public static final String modID = "artisanslegacy";

    @Override
    public void onInitialize() {
        ItemRegistry.initialize();
        RarityRegistry.initialize();
        QualityRegistry.initialize();
        CommandRegistry.initialize();

        MaterialDefaults.initialize();

        PlacedOreTracker.initialize();
        PlacedStorageTracker.initialize();

        PerkProgression.initialize();
        ProspectingNetworking.initialize();
        PerkNetworking.initialize();
        SkillProgression.initialize();

        // TODO: Finish Skills trees
        Skills.initialize();
        Perks.initialize();
        MiningSkill.initialize();
    }
}
