package artisanslegacy.client.prospecting;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.DeltaTracker;

import java.util.Locale;

public final class ProspectingHud {

    public static void render(
            GuiGraphics graphics, DeltaTracker deltaTracker) {
        Minecraft client = Minecraft.getInstance();
        Double richness = ProspectingHandler.getRichness();

        if (richness == null || client.player == null
                || client.screen != null || client.options.hideGui) {
            return;
        }

        String text = String.format(
                Locale.ROOT, "Richness: %.2f%%", richness
        );

        int x = graphics.guiWidth() / 2
                - client.font.width(text) / 2;

        int y = graphics.guiHeight() / 2 + 15;

        graphics.fill(
                x - 4,
                y - 3,
                x + client.font.width(text) + 4,
                y + client.font.lineHeight + 3,
                0xC0000000
        );

        graphics.drawString(
                client.font,
                text,
                x,
                y,
                0xFFFFFFFF,
                true
        );
    }

    private ProspectingHud() {
    }
}