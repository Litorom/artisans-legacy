package artisanslegacy.skills.perks;

import artisanslegacy.ArtisansLegacy;
import com.mojang.serialization.Codec;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;

public final class MiningPerks {

    private static final AttachmentType<Integer> RARITY_STAGE =
            AttachmentRegistry.create(
                    ResourceLocation.fromNamespaceAndPath(
                            ArtisansLegacy.modID, "mining_rarity_stage"),
                    builder -> builder
                            .persistent(Codec.intRange(0, 3))
                            .copyOnDeath()
            );

    public static int rarityStage(Player player) {
        return player.getAttachedOrElse(RARITY_STAGE, 0);
    }

    public static void initialize() {
    }

    private MiningPerks() {
    }
}