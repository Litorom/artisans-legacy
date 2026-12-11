package artisanslegacy.skills.progression;

import artisanslegacy.ArtisansLegacy;
import artisanslegacy.skills.Skill;
import com.mojang.serialization.Codec;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;

import java.util.HashMap;
import java.util.Map;

public class SkillProgression {
    private static final AttachmentType<Map<ResourceLocation, Integer>> SKILL_XP =
            AttachmentRegistry.create(
                    ResourceLocation.fromNamespaceAndPath(
                            ArtisansLegacy.modID, "skill_xp"
                    ),
                    builder -> builder
                            .persistent(
                                    Codec.unboundedMap(
                                            ResourceLocation.CODEC,
                                            Codec.intRange(0, Integer.MAX_VALUE)
                                    )
                            )
                            .copyOnDeath()
                            .syncWith(
                                    ByteBufCodecs.map(
                                            HashMap::new,
                                            ResourceLocation.STREAM_CODEC,
                                            ByteBufCodecs.VAR_INT
                                    ),
                                    AttachmentSyncPredicate.targetOnly()
                            )
            );

    public static int xp(Player player, Skill skill) {
        return player.getAttachedOrElse(SKILL_XP, Map.of())
                .getOrDefault(skill.id(), 0);
    }

    public static int level(Player player, Skill skill) {
        return Math.min(
                skill.maxLevel(),
                xp(player, skill) / skill.xpPerLevel()
        );
    }

    public static double progress(Player player, Skill skill) {
        return level(player, skill) / (double) skill.maxLevel();
    }

    public static void setXp(
            Player player, Skill skill, int amount
    ) {
        Map<ResourceLocation, Integer> stored =
                new HashMap<>(
                        player.getAttachedOrElse(SKILL_XP, Map.of())
                );

        int boundedXp = Math.clamp(amount, 0, skill.maxXp());

        if (hasStoredXp(player, skill)
                && xp(player, skill) == boundedXp) {
            return;
        }

        stored.put(skill.id(), boundedXp);

        player.setAttached(SKILL_XP, Map.copyOf(stored));
    }

    public static void setLevel(
            Player player, Skill skill, int level
    ) {
        int boundedLevel = Math.clamp(
                level, 0, skill.maxLevel()
        );

        setXp(
                player,
                skill,
                boundedLevel * skill.xpPerLevel()
        );
    }

    public static void addXp(
            Player player, Skill skill, int amount
    ) {
        if (amount <= 0) {
            return;
        }

        long total = (long) xp(player, skill) + amount;

        setXp(
                player,
                skill,
                (int) Math.min(total, skill.maxXp())
        );
    }

    public static boolean hasStoredXp(
            Player player, Skill skill
    ) {
        return player.getAttachedOrElse(SKILL_XP, Map.of())
                .containsKey(skill.id());
    }

    public static void initialize() {
    }

    private SkillProgression() {
    }
}
