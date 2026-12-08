package artisanslegacy.skills.progression;

import artisanslegacy.ArtisansLegacy;
import artisanslegacy.core.materials.GradedOres;
import artisanslegacy.core.materials.PlacedOreTracker;
import com.mojang.serialization.Codec;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;

public final class MiningSkill {
    private static final int XP_PER_LEVEL = 10;
    public static final int MAX_LEVEL = 50;
    public static final int MAX_XP = XP_PER_LEVEL * MAX_LEVEL;

    private static final AttachmentType<Integer> XP = AttachmentRegistry.create(
            ResourceLocation.fromNamespaceAndPath(ArtisansLegacy.modID, "mining_xp"),
            builder -> builder.persistent(Codec.intRange(0, MAX_XP)).copyOnDeath()
    );

    private MiningSkill() {
    }

    public static int xp(Player player) {
        return player.getAttachedOrElse(XP, 0);
    }

    public static int level(Player player) {
        return xp(player) / XP_PER_LEVEL;
    }

    public static double progress(Player player) {
        return level(player) / (double) MAX_LEVEL;
    }

    public static void setXp(Player player, int xp) {
        player.setAttached(XP, Math.clamp(xp, 0, MAX_XP));
    }

    public static void setLevel(Player player, int level) {
        int boundedLevel = Math.clamp(level, 0, MAX_LEVEL);
        setXp(player, boundedLevel * XP_PER_LEVEL);
    }

    public static void initialize() {
        PlacedOreTracker.initialize();
        PlayerBlockBreakEvents.AFTER.register((world, player, pos, state, entity) -> {
            if (world instanceof ServerLevel level
                    && !player.isCreative()
                    && GradedOres.minedItem(state) != null
                    && PlacedOreTracker.get(level, pos) == null) {
                player.setAttached(XP, Math.min(MAX_XP, xp(player) + 1));
            }
        });
    }
}