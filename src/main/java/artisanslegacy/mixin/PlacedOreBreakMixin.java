package artisanslegacy.mixin;

import artisanslegacy.core.materials.PlacedOreTracker;
import artisanslegacy.core.materials.PlacedStorageTracker;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayerGameMode;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ServerPlayerGameMode.class)
abstract class PlacedOreBreakMixin {
    @Shadow protected ServerLevel level;

    @Inject(method = "destroyBlock", at = @At("RETURN"))
    private void artisanslegacy$clearPlacement(BlockPos pos, CallbackInfoReturnable<Boolean> callback) {
        // Keep the record available through the XP event and drop generation.
        if (callback.getReturnValueZ() && level.getBlockState(pos).isAir()) {
            PlacedOreTracker.clear(level, pos);
            PlacedStorageTracker.clear(level, pos);
        }
    }
}
