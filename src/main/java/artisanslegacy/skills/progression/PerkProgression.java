package artisanslegacy.skills.progression;

import artisanslegacy.ArtisansLegacy;
import artisanslegacy.registry.PerkRegistry;
import artisanslegacy.registry.SkillRegistry;
import artisanslegacy.skills.Skill;
import artisanslegacy.skills.perks.Perk;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;

import java.util.HashSet;
import java.util.Set;

public class PerkProgression {

    private static final AttachmentType<Set<ResourceLocation>> OWNED_PERKS =
            AttachmentRegistry.create(
                    ResourceLocation.fromNamespaceAndPath(
                            ArtisansLegacy.modID, "owned_perks"
                    ),
                    builder -> builder
                            .persistent(ResourceLocation.CODEC.listOf()
                                    .xmap(Set::copyOf, java.util.List::copyOf))
                            .copyOnDeath()
                            .syncWith(
                                    ResourceLocation.STREAM_CODEC.apply(
                                            ByteBufCodecs.collection(HashSet::new)
                                    ),
                                    AttachmentSyncPredicate.targetOnly()
                            )
            );

    public static Set<ResourceLocation> getOwnedPerks(Player player) {
        return player.getAttachedOrElse(
                OWNED_PERKS, Set.of()
        );
    }

    public static boolean hasPerk(
            Player player, ResourceLocation perkId
    ) {
        return getOwnedPerks(player).contains(perkId);
    }

    private static int getSkillLevel(
            Player player, ResourceLocation skillId
    ) {
        Skill skill = SkillRegistry.get(skillId);

        if (skill == null) {
            return -1;
        }

        return SkillProgression.level(player, skill);
    }

    public static boolean canPurchase(
            Player player, ResourceLocation perkId
    ) {
        Perk perk = PerkRegistry.get(perkId);

        if (perk == null || hasPerk(player, perkId)) {
            return false;
        }

        if (getSkillLevel(player, perk.skillId())
                < perk.requiredLevel()) {
            return false;
        }

        if (!getOwnedPerks(player)
                .containsAll(perk.prerequisites())) {
            return false;
        }

        return perk.xpCost() >= 0
                && player.experienceLevel >= perk.xpCost();
    }

    public static boolean purchase(
            ServerPlayer player, ResourceLocation perkId
    ) {
        if (!canPurchase(player, perkId)) {
            player.playNotifySound(
                    SoundEvents.UI_BUTTON_CLICK.value(),
                    SoundSource.PLAYERS,
                    0.7F,
                    0.5F
            );
            return false;
        }

        Perk perk = PerkRegistry.get(perkId);

        Set<ResourceLocation> owned =
                new HashSet<>(getOwnedPerks(player));

        owned.add(perkId);

        player.giveExperienceLevels(-perk.xpCost());

        player.setAttached(
                OWNED_PERKS, Set.copyOf(owned)
        );

        player.playNotifySound(
                SoundEvents.PLAYER_LEVELUP,
                SoundSource.PLAYERS,
                0.7F,
                1.2F
        );

        return true;
    }

    public static boolean grant(
            ServerPlayer player, ResourceLocation perkId
    ) {
        if (PerkRegistry.get(perkId) == null
                || hasPerk(player, perkId)) {
            return false;
        }

        Set<ResourceLocation> owned =
                new HashSet<>(getOwnedPerks(player));

        owned.add(perkId);

        player.setAttached(
                OWNED_PERKS, Set.copyOf(owned)
        );

        return true;
    }

    public static int grantAll(ServerPlayer player) {
        Set<ResourceLocation> owned =
                new HashSet<>(getOwnedPerks(player));

        int previousCount = owned.size();

        for (Perk perk : PerkRegistry.getAll()) {
            owned.add(perk.id());
        }

        player.setAttached(
                OWNED_PERKS, Set.copyOf(owned)
        );

        return owned.size() - previousCount;
    }

    public static boolean revoke(
            ServerPlayer player, ResourceLocation perkId
    ) {
        Set<ResourceLocation> owned =
                new HashSet<>(getOwnedPerks(player));

        if (!owned.remove(perkId)) {
            return false;
        }

        player.setAttached(
                OWNED_PERKS, Set.copyOf(owned)
        );

        return true;
    }

    public static int revokeAll(ServerPlayer player) {
        int count = getOwnedPerks(player).size();

        player.setAttached(OWNED_PERKS, Set.of());

        return count;
    }

    public static void initialize() {
    }

    private PerkProgression() {
    }
}
