package artisanslegacy.mixin;

import artisanslegacy.core.materials.*;
import artisanslegacy.registry.QualityRegistry;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(BlockItem.class)
abstract class OrePlacementMixin {
    @Inject(method = "placeBlock", at = @At("RETURN"))
    private void artisanslegacy$recordPlacement(
            BlockPlaceContext context, BlockState state, CallbackInfoReturnable<Boolean> callback) {
        if (callback.getReturnValueZ()
                && context.getLevel() instanceof ServerLevel level
                && GradedOres.minedItem(state) != null) {
            double quality = context.getItemInHand().getOrDefault(
                    QualityRegistry.QUALITY, PlacedOreTracker.UNGRADED
            );
            double purity = context.getItemInHand().getOrDefault(
                    QualityRegistry.PURITY, PlacedOreTracker.UNGRADED
            );
            PlacedOreTracker.record(level, context.getClickedPos(), new PlacedOreTracker.Grade(quality, purity));
        }
        if (callback.getReturnValueZ()
                && context.getLevel() instanceof ServerLevel level
                && MaterialCompression.isStorageBlock(state.getBlock().asItem())) {

            double quality = MaterialDefaults.getQuality(context.getItemInHand());
            double purity = MaterialDefaults.getPurity(context.getItemInHand());

            PlacedStorageTracker.record(
                    level,
                    context.getClickedPos(),
                    new PlacedStorageTracker.Grade(quality, purity)
            );
        }
    }
}
