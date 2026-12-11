package artisanslegacy.client.gui.skill;

import artisanslegacy.client.gui.GuiIcons;
import net.minecraft.ChatFormatting;
import net.minecraft.world.item.Item;
import net.minecraft.network.chat.Component;

import java.util.ArrayList;
import java.util.List;

public record SkillNode(
        String id,
        List<String> parentIds,
        Item icon,
        int column,
        int row,
        boolean unlocked,
        String name,
        String description,
        int requiredLevel,
        int xpCost
) {
    public List<Component> tooltip() {
        List<Component> lines = new ArrayList<>();

        lines.add(Component.literal(name)
                .withStyle(ChatFormatting.GOLD));

        lines.add(Component.literal(description)
                .withStyle(ChatFormatting.GRAY));

        lines.add(Component.literal("Required Level: " + requiredLevel)
                .withStyle(ChatFormatting.YELLOW));

        if (!parentIds.isEmpty() && !unlocked) {
            lines.add(Component.empty()
                    .append(GuiIcons.experienceOrb())
                    .append(Component.translatable(
                            "tooltip.artisanslegacy.xp_cost", xpCost
                    ).withStyle(style -> style
                            .withColor(0xB2E65C))));
        }

        lines.add(Component.literal(unlocked ? "Unlocked" : "Locked")
                .withStyle(unlocked
                        ? ChatFormatting.GREEN
                        : ChatFormatting.RED));

        return lines;
    }
}