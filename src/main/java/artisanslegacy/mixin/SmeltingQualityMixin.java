package artisanslegacy.mixin;

import artisanslegacy.registry.QualityRegistry;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.SingleItemRecipe;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SingleItemRecipe.class)
abstract class SmeltingQualityMixin {
    @Inject(
            method = "assemble(Lnet/minecraft/world/item/crafting/SingleRecipeInput;"
                    + "Lnet/minecraft/core/HolderLookup$Provider;)"
                    + "Lnet/minecraft/world/item/ItemStack;",
            at = @At("RETURN")
    )
    private void artisanslegacy$copyIronQuality(
            SingleRecipeInput input,
            HolderLookup.Provider registries,
            CallbackInfoReturnable<ItemStack> callback) {
        ItemStack rawIron = input.item();
        ItemStack result = callback.getReturnValue();

        if (rawIron.is(Items.RAW_IRON) && result.is(Items.IRON_INGOT)) {
            Double quality = rawIron.get(QualityRegistry.QUALITY);
            if (quality != null) {
                result.set(QualityRegistry.QUALITY, quality);
            }
        }
    }
}