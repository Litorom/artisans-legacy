package artisanslegacy.skills.progression;

import artisanslegacy.ArtisansLegacy;
import artisanslegacy.core.materials.GradedOres;
import artisanslegacy.core.materials.PlacedOreTracker;
import artisanslegacy.skills.Skills;
import com.mojang.serialization.Codec;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

public final class MiningSkill {
    public static final int MAX_LEVEL = Skills.MINING.maxLevel();
    public static final int MAX_XP = Skills.MINING.maxXp();
    private static final int LEGACY_MAX_XP = 500;

    private static final AttachmentType<Integer> XP = AttachmentRegistry.create(
            ResourceLocation.fromNamespaceAndPath(ArtisansLegacy.modID, "mining_xp"),
            builder -> builder.persistent(Codec.intRange(0, LEGACY_MAX_XP)).copyOnDeath()
    );

    private MiningSkill() {
    }

    public static int xp(Player player) {
        return SkillProgression.xp(player, Skills.MINING);
    }

    public static int level(Player player) {
        return SkillProgression.level(player, Skills.MINING);
    }

    public static double progress(Player player) {
        return SkillProgression.progress(player, Skills.MINING);
    }

    public static void setXp(Player player, int xp) {
        SkillProgression.setXp(player, Skills.MINING, xp);
    }

    public static void setLevel(Player player, int level) {
        SkillProgression.setLevel(player, Skills.MINING, level);
    }

    public static void migrateLegacyXp(ServerPlayer player) {
        Integer legacyXp = player.getAttached(XP);

        if (legacyXp == null) {
            return;
        }

        if (!SkillProgression.hasStoredXp(
                player, Skills.MINING
        )) {
            SkillProgression.setXp(
                    player, Skills.MINING, legacyXp
            );
        }

        player.removeAttached(XP);
    }

    public static void initialize() {
        PlacedOreTracker.initialize();
        PlayerBlockBreakEvents.AFTER.register((world, player, pos, state, entity) -> {
            if (world instanceof ServerLevel level
                    && !player.isCreative()
                    && GradedOres.minedItem(state) != null
                    && PlacedOreTracker.get(level, pos) == null) {
                SkillProgression.addXp(player, Skills.MINING, 1);
            }
        });
        ServerPlayConnectionEvents.JOIN.register(
                (handler, sender, server) -> {
                    migrateLegacyXp(handler.player);
                }
        );
    }
}