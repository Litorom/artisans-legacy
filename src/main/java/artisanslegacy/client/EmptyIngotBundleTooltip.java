package artisanslegacy.client;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

final class EmptyIngotBundleTooltip implements ClientTooltipComponent {
    private static final int WIDTH = 96;
    private static final int BAR_HEIGHT = 13;
    private static final int BAR_GAP = 4;
    private static final ResourceLocation BAR_BORDER =
            ResourceLocation.withDefaultNamespace("container/bundle/bundle_progressbar_border");
    private static final Component DESCRIPTION = Component.translatable("tooltip.artisanslegacy.ingot_bundle.materials");
    private static final Component EMPTY = Component.translatable("item.minecraft.bundle.empty");

    @Override
    public int getWidth(Font font) {
        return WIDTH;
    }

    @Override
    public int getHeight(Font font) {
        return descriptionHeight(font) + BAR_HEIGHT + BAR_GAP * 2;
    }

    @Override
    public boolean showTooltipWithItemInHand() {
        return true;
    }

    @Override
    public void renderImage(Font font, int x, int y, int width, int height, GuiGraphics graphics) {
        int left = x + (width - WIDTH) / 2;
        graphics.drawWordWrap(font, DESCRIPTION, left, y, WIDTH, 0xAAAAAA);
        int barTop = y + descriptionHeight(font) + BAR_GAP;
        graphics.blitSprite(RenderType::guiTextured, BAR_BORDER, left, barTop, WIDTH, BAR_HEIGHT);
        graphics.drawCenteredString(font, EMPTY, left + WIDTH / 2, barTop + 3, 0xFFFFFF);
    }

    private static int descriptionHeight(Font font) {
        return font.split(DESCRIPTION, WIDTH).size() * font.lineHeight;
    }
}
