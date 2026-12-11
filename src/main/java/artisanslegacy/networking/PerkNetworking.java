package artisanslegacy.networking;

import artisanslegacy.networking.payload.PerkPurchasePayload;
import artisanslegacy.skills.progression.PerkProgression;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;

public class PerkNetworking {

    public static void initialize() {
        PayloadTypeRegistry.playC2S().register(
                PerkPurchasePayload.TYPE,
                PerkPurchasePayload.CODEC
        );

        ServerPlayNetworking.registerGlobalReceiver(
                PerkPurchasePayload.TYPE,
                (payload, context) -> {
                    PerkProgression.purchase(
                            context.player(),
                            payload.perkId()
                    );
                }
        );
    }

    private PerkNetworking() {}

}
