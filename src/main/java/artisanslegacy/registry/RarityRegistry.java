package artisanslegacy.registry;

import artisanslegacy.ArtisansLegacy;
import com.mojang.serialization.Codec;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.ResourceLocation;

public final class RarityRegistry {
    public static final DataComponentType<String> RARITY = Registry.register(
            BuiltInRegistries.DATA_COMPONENT_TYPE,
            ResourceLocation.fromNamespaceAndPath(ArtisansLegacy.modID, "rarity"),
            DataComponentType.<String>builder()
                    .persistent(Codec.STRING)
                    .networkSynchronized(ByteBufCodecs.STRING_UTF8)
                    .build()
    );
    public static final DataComponentType<Double> RARITY_SCORE = Registry.register(
            BuiltInRegistries.DATA_COMPONENT_TYPE,
            ResourceLocation.fromNamespaceAndPath(
                    ArtisansLegacy.modID, "rarity_score"),
            DataComponentType.<Double>builder()
                    .persistent(Codec.doubleRange(0.0, 100.0))
                    .networkSynchronized(ByteBufCodecs.DOUBLE)
                    .build()
    );

    private RarityRegistry() {
    }

    public static void initialize() {
    }
}
