package artisanslegacy.mixin;

import artisanslegacy.core.materials.GradedOres;
import artisanslegacy.core.materials.MaterialCompression;
import artisanslegacy.core.materials.PlacedOreTracker;
import artisanslegacy.core.materials.PlacedStorageTracker;
import artisanslegacy.core.quality.MiningQuality;
import artisanslegacy.core.rarity.MiningRarity;
import artisanslegacy.registry.QualityRegistry;
import java.util.List;

import artisanslegacy.registry.RarityRegistry;
import artisanslegacy.skills.progression.MiningSkill;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Block.class)
abstract class OreQualityMixin {
    @Inject(
            method = "getDrops(Lnet/minecraft/world/level/block/state/BlockState;"
                    + "Lnet/minecraft/server/level/ServerLevel;"
                    + "Lnet/minecraft/core/BlockPos;"
                    + "Lnet/minecraft/world/level/block/entity/BlockEntity;"
                    + "Lnet/minecraft/world/entity/Entity;"
                    + "Lnet/minecraft/world/item/ItemStack;)Ljava/util/List;",
            at = @At("RETURN")
    )
    private static void artisanslegacy$rollOreQuality(
            BlockState state, ServerLevel level, BlockPos pos,
            BlockEntity blockEntity, Entity breaker, ItemStack tool,
            CallbackInfoReturnable<List<ItemStack>> callback) {
        if (!(breaker instanceof Player player)) {
            return;
        }

        if (MaterialCompression.isStorageBlock(state.getBlock().asItem())) {
            PlacedStorageTracker.Grade storage =
                    PlacedStorageTracker.get(level, pos);

            if (storage != null) {
                for (ItemStack drop : callback.getReturnValue()) {
                    if (drop.is(state.getBlock().asItem())) {
                        drop.set(QualityRegistry.QUALITY, storage.quality());
                        drop.set(QualityRegistry.PURITY, storage.purity());
                    }
                }
            }

            return;
        }

        Item minedItem = GradedOres.minedItem(state);
        if (minedItem == null) {
            return;
        }

        PlacedOreTracker.Grade placed = PlacedOreTracker.get(level, pos);
        if (placed != null) {
            for (ItemStack drop : callback.getReturnValue()) {
                if (!drop.is(minedItem) && !drop.is(state.getBlock().asItem())) {
                    continue;
                }
                if (placed.quality() != PlacedOreTracker.UNGRADED) {
                    drop.set(QualityRegistry.QUALITY, placed.quality());
                }
                if (placed.purity() != PlacedOreTracker.UNGRADED) {
                    drop.set(QualityRegistry.PURITY, placed.purity());
                }
            }
            return;
        }

        Item oreBlock = state.getBlock().asItem();
        boolean gradeOreBlock = GradedOres.isGoldOre(state);
        Double quality = null;
        boolean supportsPurity = minedItem == Items.RAW_IRON
                || minedItem == Items.RAW_COPPER
                || gradeOreBlock
                || minedItem == Items.ANCIENT_DEBRIS
                || minedItem == Items.DIAMOND
                || minedItem == Items.REDSTONE
                || minedItem == Items.COAL
                || minedItem == Items.QUARTZ
                || minedItem == Items.LAPIS_LAZULI
                || minedItem == Items.EMERALD;
        Double purity = null;
        Double rarityScore = null;
        for (ItemStack drop : callback.getReturnValue()) {
            if ((drop.is(minedItem) || (gradeOreBlock && drop.is(oreBlock)))) {
                if (quality == null) {
                    double pickaxeQuality = tool.getOrDefault(
                            QualityRegistry.QUALITY, MiningQuality.DEFAULT_TOOL_QUALITY
                    );
                    quality = MiningQuality.roll(
                            player.getRandom(), pickaxeQuality, MiningSkill.progress(player)
                    );
                }
                drop.set(QualityRegistry.QUALITY, quality);
                if (rarityScore == null) {
                    rarityScore = MiningRarity.roll(player.getRandom());
                }

                drop.set(RarityRegistry.RARITY_SCORE, rarityScore);
            }
            if (supportsPurity
                    && (drop.is(minedItem) || (gradeOreBlock && drop.is(oreBlock)))) {
                if (purity == null) {
                    purity = (5500 + player.getRandom().nextInt(4001)) / 100.0;
                }
                drop.set(QualityRegistry.PURITY, purity);
            }
        }
    }
}
