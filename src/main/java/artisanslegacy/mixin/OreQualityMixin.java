package artisanslegacy.mixin;

import artisanslegacy.core.quality.MiningQuality;
import artisanslegacy.registry.QualityRegistry;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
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
    private static void artisanslegacy$rollIronQuality(
            BlockState state, ServerLevel level, BlockPos pos,
            BlockEntity blockEntity, Entity breaker, ItemStack tool,
            CallbackInfoReturnable<List<ItemStack>> callback) {
        if (!(breaker instanceof Player player) || !state.is(BlockTags.IRON_ORES)) {
            return;
        }

        Double quality = null;
        for (ItemStack drop : callback.getReturnValue()) {
            if (drop.is(Items.RAW_IRON) && !drop.has(QualityRegistry.QUALITY)) {
                if (quality == null) {
                    double pickaxeQuality = tool.getOrDefault(
                            QualityRegistry.QUALITY, MiningQuality.DEFAULT_TOOL_QUALITY
                    );
                    // Supply the player's normalized Mining skill here when progression is available.
                    quality = MiningQuality.roll(player.getRandom(), pickaxeQuality, 0.0);
                }
                drop.set(QualityRegistry.QUALITY, quality);
            }
        }
    }
}