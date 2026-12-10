package artisanslegacy.client.prospecting;

import artisanslegacy.core.materials.GradedOres;
import artisanslegacy.networking.payload.ProspectingRequestPayload;
import artisanslegacy.networking.payload.ProspectingResultPayload;
import artisanslegacy.registry.ItemRegristry;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public final class ProspectingHandler {

    private static BlockPos targetPos = null;
    private static Double richness = null;
    private static int requestCooldown = 0;

    public static void tick(Minecraft client) {
        if (client.player == null || client.level == null) {
            reset();
            return;
        }

        if (!client.player.getMainHandItem()
                .is(ItemRegristry.PROSPECTING_LENS)) {
            reset();
            return;
        }

        if (!(client.hitResult instanceof BlockHitResult hit)) {
            reset();
            return;
        }

        BlockPos pos = hit.getBlockPos();
        if (!client.player.canInteractWithBlock(pos, 0.0)) {
            reset();
            return;
        }
        BlockState state = client.level.getBlockState(pos);

        if (GradedOres.minedItem(state) == null) {
            reset();
            return;
        }

        if (!pos.equals(targetPos)) {
            targetPos = pos;
            richness = null;
            requestCooldown = 0;
        }

        if (requestCooldown > 0) {
            requestCooldown--;
        }

        if (richness == null && requestCooldown == 0) {
            ClientPlayNetworking.send(
                    new ProspectingRequestPayload(pos)
            );

            requestCooldown = 2;
        }
    }

    public static Double getRichness() {
        return richness;
    }

    public static void initialize() {
        ClientPlayNetworking.registerGlobalReceiver(
                ProspectingResultPayload.TYPE,
                (payload, context) -> {
                    if (payload.pos().equals(targetPos)) {
                        richness = payload.richness();
                    }
                }
        );
    }

    private static void reset() {
        targetPos = null;
        richness = null;
        requestCooldown = 0;
    }

    private ProspectingHandler() {
    }
}