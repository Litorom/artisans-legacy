package artisanslegacy.networking.payload;

import artisanslegacy.ArtisansLegacy;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record ProspectingResultPayload(BlockPos pos, double richness)
        implements CustomPacketPayload {

    public static final Type<ProspectingResultPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(
                    ArtisansLegacy.modID, "prospecting_result"));

    public static final StreamCodec<RegistryFriendlyByteBuf,
            ProspectingResultPayload> CODEC =
            StreamCodec.composite(
                    BlockPos.STREAM_CODEC,
                    ProspectingResultPayload::pos,
                    ByteBufCodecs.DOUBLE,
                    ProspectingResultPayload::richness,
                    ProspectingResultPayload::new
            );

    @Override
    public Type<ProspectingResultPayload> type() {
        return TYPE;
    }
}