package artisanslegacy.mixin;

import artisanslegacy.core.materials.GradedOres;
import artisanslegacy.core.materials.PlacedOreTracker;
import artisanslegacy.core.quality.MiningQuality;
import artisanslegacy.registry.QualityRegistry;
import java.util.List;

import artisanslegacy.skills.progression.MiningSkill;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;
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

        Item minedItem = GradedOres.minedItem(state);
        if (minedItem == null) {
            return;
        }

        Double placedQuality = PlacedOreTracker.get(level, pos);
        if (placedQuality != null) {
            if (placedQuality != PlacedOreTracker.UNGRADED) {
                for (ItemStack drop : callback.getReturnValue()) {
                    if (drop.is(minedItem) || drop.is(state.getBlock().asItem())) {
                        drop.set(QualityRegistry.QUALITY, placedQuality);
                    }
                }
            }
            return;
        }

        Item oreBlock = state.getBlock().asItem();
        boolean gradeOreBlock = GradedOres.isGoldOre(state);
        Double quality = null;
        for (ItemStack drop : callback.getReturnValue()) {
            if ((drop.is(minedItem) || (gradeOreBlock && drop.is(oreBlock)))
                    && !drop.has(QualityRegistry.QUALITY)) {
                if (quality == null) {
                    double pickaxeQuality = tool.getOrDefault(
                            QualityRegistry.QUALITY, MiningQuality.DEFAULT_TOOL_QUALITY
                    );
                    quality = MiningQuality.roll(
                            player.getRandom(), pickaxeQuality, MiningSkill.progress(player)
                    );
                }
                drop.set(QualityRegistry.QUALITY, quality);
            }
        }
    }
}