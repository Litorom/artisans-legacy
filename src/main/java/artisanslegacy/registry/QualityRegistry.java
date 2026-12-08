package artisanslegacy.registry;

import artisanslegacy.ArtisansLegacy;
import com.mojang.serialization.Codec;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.ResourceLocation;

public final class QualityRegistry {
    public static final DataComponentType<Double> QUALITY = Registry.register(
            BuiltInRegistries.DATA_COMPONENT_TYPE,
            ResourceLocation.fromNamespaceAndPath(ArtisansLegacy.modID, "quality"),
            DataComponentType.<Double>builder()
                    .persistent(Codec.doubleRange(0.0, 100.0))
                    .networkSynchronized(ByteBufCodecs.DOUBLE)
                    .build()
    );
    public static final DataComponentType<Double> PURITY = Registry.register(
            BuiltInRegistries.DATA_COMPONENT_TYPE,
            ResourceLocation.fromNamespaceAndPath(ArtisansLegacy.modID, "purity"),
            DataComponentType.<Double>builder()
                    .persistent(Codec.doubleRange(0.0, 100.0))
                    .networkSynchronized(ByteBufCodecs.DOUBLE)
                    .build()
    );

    private QualityRegistry() {
    }

    public static void initialize() {
    }
}