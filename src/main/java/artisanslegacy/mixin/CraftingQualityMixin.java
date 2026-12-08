package artisanslegacy.mixin;

import artisanslegacy.registry.QualityRegistry;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.ShapedRecipe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ShapedRecipe.class)
abstract class CraftingQualityMixin {
    @Unique
    private static final double artisanslegacy$ungradedMaterialQuality = 25.0;

    @Inject(
            method = "assemble(Lnet/minecraft/world/item/crafting/CraftingInput;"
                    + "Lnet/minecraft/core/HolderLookup$Provider;)"
                    + "Lnet/minecraft/world/item/ItemStack;",
            at = @At("RETURN")
    )
    private void artisanslegacy$carryIngotQuality(
            CraftingInput input, HolderLookup.Provider registries,
            CallbackInfoReturnable<ItemStack> callback) {
        ItemStack result = callback.getReturnValue();
        Item material;
        if (result.is(Items.IRON_SWORD)
                || result.is(Items.IRON_PICKAXE)
                || result.is(Items.IRON_AXE)
                || result.is(Items.IRON_SHOVEL)
                || result.is(Items.IRON_HOE)) {
            material = Items.IRON_INGOT;
        } else if (result.is(Items.GOLDEN_SWORD)
                || result.is(Items.GOLDEN_PICKAXE)
                || result.is(Items.GOLDEN_AXE)
                || result.is(Items.GOLDEN_SHOVEL)
                || result.is(Items.GOLDEN_HOE)) {
            material = Items.GOLD_INGOT;
        } else if (result.is(Items.GOLD_INGOT)) {
            material = Items.GOLD_NUGGET;
        } else {
            return;
        }

        double total = 0.0;
        int ingredientCount = 0;
        boolean hasGradedIngredient = false;
        for (ItemStack ingredient : input.items()) {
            if (!ingredient.is(material)) {
                continue;
            }

            Double quality = ingredient.get(QualityRegistry.QUALITY);
            hasGradedIngredient |= quality != null;
            total += quality == null ? artisanslegacy$ungradedMaterialQuality : quality;
            ingredientCount++;
        }

        if (hasGradedIngredient) {
            double average = Math.round((total / ingredientCount) * 100.0) / 100.0;
            result.set(QualityRegistry.QUALITY, average);
        }
    }
}