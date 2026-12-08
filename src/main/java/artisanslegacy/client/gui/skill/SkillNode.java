package artisanslegacy.client.gui.skill;

import net.minecraft.world.item.Item;
import net.minecraft.network.chat.Component;

import java.util.List;

public record SkillNode(
        String id,
        String parentId,
        Item icon,
        int column,
        int row,
        boolean unlocked,
        List<Component> tooltip
) {
}