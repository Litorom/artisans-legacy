package artisanslegacy.registry;

import artisanslegacy.ArtisansLegacy;
import artisanslegacy.items.skill.forestry.ForestryBundle;
import artisanslegacy.items.skill.mining.OreBundle;
import artisanslegacy.items.skill.mining.ProspectingLens;
import artisanslegacy.items.skill.smithing.IngotBundle;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.component.BundleContents;

public final class ItemRegristry {

    private static final ResourceKey<Item> ORE_BUNDLE_KEY = ResourceKey.create(
            Registries.ITEM,
            ResourceLocation.fromNamespaceAndPath(ArtisansLegacy.modID, "ore_bundle")
    );
    private static final ResourceKey<Item> FORESTRY_BUNDLE_KEY = ResourceKey.create(
            Registries.ITEM,
            ResourceLocation.fromNamespaceAndPath(ArtisansLegacy.modID, "forestry_bundle")
    );
    private static final ResourceKey<Item> INGOT_BUNDLE_KEY = ResourceKey.create(
            Registries.ITEM,
            ResourceLocation.fromNamespaceAndPath(ArtisansLegacy.modID, "ingot_bundle")
    );
    private static final ResourceKey<Item> PROSPECTING_LENS_KEY = ResourceKey.create(
            Registries.ITEM,
            ResourceLocation.fromNamespaceAndPath(ArtisansLegacy.modID, "prospecting_lens")
    );

    public static final Item ORE_BUNDLE = Registry.register(
            BuiltInRegistries.ITEM,
            ORE_BUNDLE_KEY,
            new OreBundle(new Item.Properties()
                    .setId(ORE_BUNDLE_KEY)
                    .stacksTo(1)
                    .component(DataComponents.BUNDLE_CONTENTS, BundleContents.EMPTY))
    );

    public static final Item FORESTRY_BUNDLE = Registry.register(
            BuiltInRegistries.ITEM,
            FORESTRY_BUNDLE_KEY,
            new ForestryBundle(new Item.Properties()
                    .setId(FORESTRY_BUNDLE_KEY)
                    .stacksTo(1)
                    .component(DataComponents.BUNDLE_CONTENTS, BundleContents.EMPTY))
    );
    public static final Item INGOT_BUNDLE = Registry.register(
            BuiltInRegistries.ITEM,
            INGOT_BUNDLE_KEY,
            new IngotBundle(new Item.Properties()
                    .setId(INGOT_BUNDLE_KEY)
                    .stacksTo(1)
                    .component(DataComponents.BUNDLE_CONTENTS, BundleContents.EMPTY))
    );
    public static final Item PROSPECTING_LENS = Registry.register(
            BuiltInRegistries.ITEM,
            PROSPECTING_LENS_KEY,
            new ProspectingLens(new Item.Properties()
                    .setId(PROSPECTING_LENS_KEY)
                    .stacksTo(1)
            )
    );

    public static void initialize() {
    }
}
