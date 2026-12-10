package artisanslegacy.mixin;

import artisanslegacy.core.materials.MaterialDefaults;
import artisanslegacy.registry.QualityRegistry;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ShapelessRecipe.class)
abstract class NetheriteIngotQualityMixin {
    @Inject(
            method = "assemble(Lnet/minecraft/world/item/crafting/CraftingInput;"
                    + "Lnet/minecraft/core/HolderLookup$Provider;)"
                    + "Lnet/minecraft/world/item/ItemStack;",
            at = @At("RETURN")
    )
    private void artisanslegacy$applyIngotQuality(
            CraftingInput input, HolderLookup.Provider registries,
            CallbackInfoReturnable<ItemStack> callback) {
        ItemStack result = callback.getReturnValue();
        if (!result.is(Items.NETHERITE_INGOT)) {
            return;
        }

        double total = 0.0;
        double totalPurity = 0.0;
        int purityCount = 0;
        int scrapCount = 0;
        int goldCount = 0;
        boolean hasGradedIngredient = false;

        for (ItemStack ingredient : input.items()) {
            if (ingredient.is(Items.NETHERITE_SCRAP)) {
                scrapCount++;
            } else if (ingredient.is(Items.GOLD_INGOT)) {
                goldCount++;
            } else {
                continue;
            }

            Double quality = ingredient.get(QualityRegistry.QUALITY);
            hasGradedIngredient |= quality != null;
            total += quality == null ? MaterialDefaults.QUALITY : quality;
            Double purity = ingredient.get(QualityRegistry.PURITY);
            if (purity != null) {
                totalPurity += purity;
                purityCount++;
            }
        }

        if (scrapCount != 4 || goldCount != 4) {
            return;
        }

        if (hasGradedIngredient) {
            double average = Math.round((total / 8.0) * 100.0) / 100.0;
            result.set(QualityRegistry.QUALITY, average);
        }
        if (purityCount == 8) {
            double averagePurity = Math.round((totalPurity / 8.0) * 100.0) / 100.0;
            result.set(QualityRegistry.PURITY, averagePurity);
        }
    }
}
