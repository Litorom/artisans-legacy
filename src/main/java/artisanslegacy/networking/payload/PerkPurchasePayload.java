package artisanslegacy.networking.payload;

import artisanslegacy.ArtisansLegacy;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record PerkPurchasePayload(ResourceLocation perkId)
        implements CustomPacketPayload {

    public static final Type<PerkPurchasePayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(
                    ArtisansLegacy.modID, "perk_purchase"));

    public static final StreamCodec<RegistryFriendlyByteBuf,
            PerkPurchasePayload> CODEC =
            StreamCodec.composite(
                    ResourceLocation.STREAM_CODEC,
                    PerkPurchasePayload::perkId,
                    PerkPurchasePayload::new
            );

    @Override
    public Type<PerkPurchasePayload> type() {
        return TYPE;
    }
}