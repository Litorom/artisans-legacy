package artisanslegacy.client;

import artisanslegacy.client.prospecting.ProspectingHandler;
import artisanslegacy.client.prospecting.ProspectingHud;
import artisanslegacy.core.materials.MaterialDefaults;
import artisanslegacy.core.rarity.MaterialRarity;
import artisanslegacy.items.skill.mining.OreBundle;
import artisanslegacy.items.skill.smithing.IngotBundle;
import artisanslegacy.client.gui.screen.SkillTreeScreen;
import artisanslegacy.core.rarity.Rarities;
import artisanslegacy.core.rarity.Rarity;
import artisanslegacy.registry.ItemRegistry;
import artisanslegacy.registry.RarityRegistry;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.item.v1.ItemTooltipCallback;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.TooltipComponentCallback;
import net.minecraft.ChatFormatting;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BundleItem;
import org.lwjgl.glfw.GLFW;

import java.util.Locale;

public final class ArtisansLegacyClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        TooltipComponentCallback.EVENT.register(data ->
                data == OreBundle.EmptyTooltip.INSTANCE ? new EmptyOreBundleTooltip() : null
        );
        TooltipComponentCallback.EVENT.register(data ->
                data == IngotBundle.EmptyTooltip.INSTANCE ? new EmptyIngotBundleTooltip() : null
        );
        ItemTooltipCallback.EVENT.register((stack, context, flag, lines) -> {
            if (MaterialDefaults.isMaterial(stack) && !lines.isEmpty()) {
                lines.set(0, MaterialRarity.getName(stack, lines.getFirst()));
            }
        });
        ItemTooltipCallback.EVENT.register((stack, context, flag, lines) -> {
            Rarity rarity = Rarities.byId(stack.get(RarityRegistry.RARITY));
            if (rarity == null || lines.isEmpty()) {
                return;
            }

            lines.add(1, Component.translatable(rarity.translationKey())
                    .withStyle(rarity.color()));
        });
        ItemTooltipCallback.EVENT.register((stack, context, flag, lines) -> {
            Double quality = MaterialDefaults.getQuality(stack);
            if (quality != null) {
                lines.add(Component.translatable("tooltip.artisanslegacy.quality",
                        String.format(Locale.ROOT, "%.2f", quality)));
            }
        });
        ItemTooltipCallback.EVENT.register((stack, context, flag, lines) -> {
            Double quality = MaterialDefaults.getPurity(stack);
            if (quality != null) {
                lines.add(Component.translatable("tooltip.artisanslegacy.purity",
                        String.format(Locale.ROOT, "%.2f", quality)));
            }
        });
        ItemTooltipCallback.EVENT.register((bundle, context, flag, lines) -> {
            if (!bundle.is(ItemRegistry.ORE_BUNDLE)
                    && !bundle.is(ItemRegistry.FORESTRY_BUNDLE)
                    && !bundle.is(ItemRegistry.INGOT_BUNDLE)) {
                return;
            }

            var contents = bundle.get(DataComponents.BUNDLE_CONTENTS);
            if (contents == null || contents.isEmpty()) {
                return;
            }

            var selected = BundleItem.getSelectedItemStack(bundle);
            if (selected.isEmpty()) {
                selected = contents.getItemUnsafe(0);
            }
            if (contents.size() > 1) {
                lines.add(Component.translatable("tooltip.artisanslegacy.bundle.scroll")
                        .withStyle(ChatFormatting.GRAY));
            }

            lines.add(MaterialRarity.getName(selected, selected.getHoverName())
        .copy().append(" ×" + selected.getCount()));

            var rarity = Rarities.byId(selected.get(RarityRegistry.RARITY));
            if (rarity != null) {
                lines.add(Component.translatable(rarity.translationKey()).withStyle(rarity.color()));
            }

            Double quality = MaterialDefaults.getQuality(selected);
            if (quality != null) {
                lines.add(Component.translatable("tooltip.artisanslegacy.quality",
                        String.format(Locale.ROOT, "%.2f", quality)));
            }

            Double purity = MaterialDefaults.getPurity(selected);
            if (purity != null) {
                lines.add(Component.translatable("tooltip.artisanslegacy.purity",
                        String.format(Locale.ROOT, "%.2f", purity)));
            }
        });

        ClientTickEvents.END_CLIENT_TICK.register(
                ProspectingHandler::tick
        );

        ProspectingHandler.initialize();

        HudRenderCallback.EVENT.register(
                ProspectingHud::render
        );

        // TODO: Skill tree UI
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player != null && client.screen == null) {
                if (GLFW.glfwGetKey(client.getWindow().getWindow(),
                        GLFW.GLFW_KEY_K) == GLFW.GLFW_PRESS) {
                    client.setScreen(new SkillTreeScreen());
                }
            }
        });
    }
}
