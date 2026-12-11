package artisanslegacy.client.gui;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;

public class GuiIcons {
    private static final ResourceLocation ICON_FONT =
            ResourceLocation.fromNamespaceAndPath(
                    "artisanslegacy", "icons"
            );

    public static MutableComponent icon(String character) {
        return Component.literal(character)
                .withStyle(style -> style
                        .withFont(ICON_FONT)
                        .withColor(ChatFormatting.WHITE));
    }

    public static MutableComponent experienceOrb() {
        return icon("\uE000");
    }

    private GuiIcons() {
    }
}
