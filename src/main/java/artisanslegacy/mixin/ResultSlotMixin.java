package artisanslegacy.mixin;

import artisanslegacy.core.attributes.AttackDamageBonus;
import artisanslegacy.core.attributes.DefenseBonus;
import artisanslegacy.core.attributes.MiningSpeedBonus;
import artisanslegacy.core.attributes.ToolBonuses;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ResultSlot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ResultSlot.class)
abstract class ResultSlotMixin {
    @Shadow @Final private Player player;

    @Inject(method = "remove", at = @At("RETURN"))
    private void artisanslegacy$applyOnPickup(
            int amount, CallbackInfoReturnable<ItemStack> callback) {
        ToolBonuses.apply(player, callback.getReturnValue());
        DefenseBonus.apply(player, callback.getReturnValue());
    }
}