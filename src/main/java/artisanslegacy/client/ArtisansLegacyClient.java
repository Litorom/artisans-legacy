package artisanslegacy.client;

import artisanslegacy.core.rarity.Rarities;
import artisanslegacy.core.rarity.Rarity;
import artisanslegacy.registry.QualityRegistry;
import artisanslegacy.registry.RarityRegistry;
import java.util.Locale;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.minecraft.network.chat.Component;

public final class ArtisansLegacyClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ItemTooltipCallback.EVENT.register((stack, context, flag, lines) -> {
            Rarity rarity = Rarities.byId(stack.get(RarityRegistry.RARITY));
            if (rarity == null || lines.isEmpty()) {
                return;
            }

            lines.add(1, Component.translatable(rarity.translationKey())
                    .withStyle(rarity.color()));
        });
        ItemTooltipCallback.EVENT.register((stack, context, flag, lines) -> {
            Double quality = stack.get(QualityRegistry.QUALITY);
            if (quality != null) {
                lines.add(Component.translatable("tooltip.artisanslegacy.quality",
                        String.format(Locale.ROOT, "%.2f", quality)));
            }
        });
    }
}