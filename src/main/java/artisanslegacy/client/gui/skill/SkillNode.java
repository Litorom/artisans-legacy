package artisanslegacy.client.gui.skill;

import net.minecraft.ChatFormatting;
import net.minecraft.world.item.Item;
import net.minecraft.network.chat.Component;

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
        int requiredLevel
) {
    public List<Component> tooltip() {
        return List.of(
                Component.literal(name)
                        .withStyle(ChatFormatting.GOLD),

                Component.literal(description)
                        .withStyle(ChatFormatting.GRAY),

                Component.literal("Required Level: " + requiredLevel)
                        .withStyle(ChatFormatting.YELLOW),

                Component.literal(unlocked ? "Unlocked" : "Locked")
                        .withStyle(unlocked
                                ? ChatFormatting.GREEN
                                : ChatFormatting.RED)
        );
    }
}