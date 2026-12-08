package artisanslegacy.mixin;

import artisanslegacy.core.attributes.AttackDamageBonus;
import artisanslegacy.core.attributes.DefenseBonus;
import artisanslegacy.core.attributes.MiningSpeedBonus;
import artisanslegacy.core.attributes.ToolBonuses;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.CraftingMenu;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.ResultSlot;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({CraftingMenu.class, InventoryMenu.class})
abstract class CraftingQuickMoveMixin {
    @Inject(method = "quickMoveStack", at = @At("HEAD"))
    private void artisanslegacy$applyBeforeTransfer(
            Player player, int index, CallbackInfoReturnable<ItemStack> callback) {
        AbstractContainerMenu menu = (AbstractContainerMenu) (Object) this;
        Slot slot = menu.getSlot(index);

        if (slot instanceof ResultSlot) {
            ToolBonuses.apply(player, slot.getItem());
            DefenseBonus.apply(player, slot.getItem());
        }
    }
}