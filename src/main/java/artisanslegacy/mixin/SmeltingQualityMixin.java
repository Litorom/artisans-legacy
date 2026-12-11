package artisanslegacy.mixin;

import artisanslegacy.core.materials.GradedOres;
import artisanslegacy.core.materials.MaterialDefaults;
import artisanslegacy.registry.QualityRegistry;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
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
    private void artisanslegacy$copyOreQuality(
            SingleRecipeInput input,
            HolderLookup.Provider registries,
            CallbackInfoReturnable<ItemStack> callback) {
        ItemStack ore = input.item();
        ItemStack result = callback.getReturnValue();

        Item smeltedItem = GradedOres.smeltedItem(ore.getItem());
        if (smeltedItem != null && result.is(smeltedItem)) {
            Double purity = MaterialDefaults.getPurity(ore);
            if (purity != null) {
                double refined = purity + (100.0 - purity) * 0.25;
                double rounded = Math.round(refined * 100.0) / 100.0;
                result.set(QualityRegistry.PURITY, rounded);
            }
            Double quality = MaterialDefaults.getQuality(ore);
            if (quality != null) {
                result.set(QualityRegistry.QUALITY, quality);
            }
        }
    }
}