package artisanslegacy.client.gui.skill;

import artisanslegacy.registry.PerkRegistry;
import artisanslegacy.skills.Skill;
import artisanslegacy.skills.progression.PerkProgression;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.List;

public final class ProfessionSkillTree {

    public static List<SkillNode> getNodes(Skill skill) {
        List<SkillNode> nodes = new ArrayList<>();
        var player = Minecraft.getInstance().player;

        nodes.add(new SkillNode(
                skill.id().toString(),
                List.of(),
                skill.icon(),
                1, 0,
                true,
                I18n.get(skill.translationKey()),
                I18n.get(skill.descriptionKey()),
                0,
                0
        ));

        for (var perk : PerkRegistry.getBySkill(skill.id())) {
            nodes.add(new SkillNode(
                    perk.id().toString(),
                    perk.prerequisites().isEmpty()
                            ? List.of(skill.id().toString())
                            : perk.prerequisites().stream()
                            .map(ResourceLocation::toString)
                            .toList(),
                    perk.icon(),
                    perk.column(),
                    perk.row(),
                    player != null
                            && PerkProgression.hasPerk(player, perk.id()),
                    I18n.get(perk.translationKey()),
                    I18n.get(perk.descriptionKey()),
                    perk.requiredLevel(),
                    perk.xpCost()
            ));
        }

        return nodes;
    }
}