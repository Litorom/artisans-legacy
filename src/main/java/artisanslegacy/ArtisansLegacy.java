package artisanslegacy;

import artisanslegacy.registry.ItemRegristry;
import artisanslegacy.registry.RarityRegistry;
import net.fabricmc.api.ModInitializer;

public final class ArtisansLegacy implements ModInitializer {

    public static final String modID = "artisanslegacy";

    @Override
    public void onInitialize() {
        ItemRegristry.initialize();
        RarityRegistry.initialize();
    }
}