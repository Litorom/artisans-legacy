package artisanslegacy.client.gui.skill;

import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Items;

import java.util.List;

public final class MiningSkillTree {
    public static final List<SkillNode> NODES = List.of(
            new SkillNode(
                    "mining",
                    null,
                    Items.IRON_PICKAXE,
                    1, 0,
                    true,
                    "Mining",
                    "Base",
                    1
            ),
            new SkillNode(
                    "ore_extraction",
                    "mining",
                    Items.COPPER_ORE,
                    0, 1,
                    false,
                    "Ore Extraction",
                    "Increases resource extraction yield.",
                    5
            ),
                    new SkillNode(
                            "excavation",
                            "mining",
                            Items.STONE,
                            2, 1,
                            false,
                            "Excavation",
                            "Increases resource extraction efficiency.",
                            5
                    ),
                    new SkillNode(
                            "ore_extraction_ii",
                            "ore_extraction",
                            Items.IRON_ORE,
                            0, 2,
                            false,
                            "Ore Extraction II",
                            "Increases resource extraction yield.",
                            10
                    ),
                    new SkillNode(
                            "excavation_ii",
                            "excavation",
                            Items.DEEPSLATE,
                            2, 2,
                            false,
                            "Excavation II",
                            "Increases resource extraction efficiency.",
                            10
                    )
                );
}