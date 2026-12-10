package artisanslegacy.networking;

import artisanslegacy.core.materials.GradedOres;
import artisanslegacy.core.quality.MiningRichness;
import artisanslegacy.networking.payload.ProspectingRequestPayload;
import artisanslegacy.networking.payload.ProspectingResultPayload;
import artisanslegacy.registry.ItemRegristry;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

public final class ProspectingNetworking {

    public static void initialize() {
        PayloadTypeRegistry.playC2S().register(
                ProspectingRequestPayload.TYPE,
                ProspectingRequestPayload.CODEC
        );

        PayloadTypeRegistry.playS2C().register(
                ProspectingResultPayload.TYPE,
                ProspectingResultPayload.CODEC
        );

        ServerPlayNetworking.registerGlobalReceiver(
                ProspectingRequestPayload.TYPE,
                (payload, context) -> {

                    var player = context.player();
                    ServerLevel level = player.serverLevel();
                    BlockPos pos = payload.pos();

                    if (!player.getMainHandItem()
                            .is(ItemRegristry.PROSPECTING_LENS)) {
                        return;
                    }

                    if (!level.hasChunkAt(pos)) {
                        return;
                    }

                    if (!player.canInteractWithBlock(pos, 0.0)) {
                        return;
                    }

                    var target = player.pick(
                            player.blockInteractionRange(), 0.0F, false
                    );

                    if (!(target instanceof BlockHitResult hit)
                            || hit.getType() != HitResult.Type.BLOCK
                            || !hit.getBlockPos().equals(pos)) {
                        return;
                    }

                    BlockState state = level.getBlockState(pos);

                    if (GradedOres.minedItem(state) == null) {
                        return;
                    }

                    double richness = MiningRichness.getRichness(level, pos);

                    ServerPlayNetworking.send(
                            player,
                            new ProspectingResultPayload(pos, richness)
                    );

                }
        );
    }

    private ProspectingNetworking() {
    }
}