package artisanslegacy.networking.payload;

import artisanslegacy.ArtisansLegacy;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record ProspectingRequestPayload(BlockPos pos)
        implements CustomPacketPayload {

    public static final Type<ProspectingRequestPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(
                    ArtisansLegacy.modID, "prospecting_request"));

    public static final StreamCodec<RegistryFriendlyByteBuf,
            ProspectingRequestPayload> CODEC =
            StreamCodec.composite(
                    BlockPos.STREAM_CODEC,
                    ProspectingRequestPayload::pos,
                    ProspectingRequestPayload::new
            );

    @Override
    public Type<ProspectingRequestPayload> type() {
        return TYPE;
    }
}