package artisanslegacy.mixin;

import artisanslegacy.core.attributes.PurityDurability;
import artisanslegacy.core.materials.MaterialCompression;
import artisanslegacy.core.materials.MaterialDefaults;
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
    private static final double artisanslegacy$ungradedMaterialQuality =
            MaterialDefaults.QUALITY;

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

        MaterialCompression.process(input, result);

        Item material;
        if (result.is(Items.IRON_SWORD)
                || result.is(Items.IRON_PICKAXE)
                || result.is(Items.IRON_AXE)
                || result.is(Items.IRON_SHOVEL)
                || result.is(Items.IRON_HOE)
                || result.is(Items.IRON_HELMET)
                || result.is(Items.IRON_CHESTPLATE)
                || result.is(Items.IRON_LEGGINGS)
                || result.is(Items.IRON_BOOTS)) {
            material = Items.IRON_INGOT;
        } else if (result.is(Items.DIAMOND_SWORD)
                || result.is(Items.DIAMOND_PICKAXE)
                || result.is(Items.DIAMOND_AXE)
                || result.is(Items.DIAMOND_SHOVEL)
                || result.is(Items.DIAMOND_HOE)
                || result.is(Items.DIAMOND_HELMET)
                || result.is(Items.DIAMOND_CHESTPLATE)
                || result.is(Items.DIAMOND_LEGGINGS)
                || result.is(Items.DIAMOND_BOOTS)) {
            material = Items.DIAMOND;
        } else if (result.is(Items.GOLDEN_SWORD)
                || result.is(Items.GOLDEN_PICKAXE)
                || result.is(Items.GOLDEN_AXE)
                || result.is(Items.GOLDEN_SHOVEL)
                || result.is(Items.GOLDEN_HOE)
                || result.is(Items.GOLDEN_HELMET)
                || result.is(Items.GOLDEN_CHESTPLATE)
                || result.is(Items.GOLDEN_LEGGINGS)
                || result.is(Items.GOLDEN_BOOTS)) {
            material = Items.GOLD_INGOT;
        } else if (result.is(Items.GOLD_INGOT)) {
            material = Items.GOLD_NUGGET;
        } else {
            return;
        }

        double total = 0.0;
        double totalPurity = 0.0;
        int ingredientCount = 0;
        int purityCount = 0;
        boolean hasGradedIngredient = false;
        for (ItemStack ingredient : input.items()) {
            if (!ingredient.is(material)) {
                continue;
            }

            Double quality = ingredient.get(QualityRegistry.QUALITY);
            hasGradedIngredient |= quality != null;
            total += quality == null ? artisanslegacy$ungradedMaterialQuality : quality;
            Double purity = ingredient.get(QualityRegistry.PURITY);
            if (purity != null) {
                totalPurity += purity;
                purityCount++;
            }
            ingredientCount++;
        }

        if (hasGradedIngredient) {
            double average = Math.round((total / ingredientCount) * 100.0) / 100.0;
            result.set(QualityRegistry.QUALITY, average);
        }

        if (ingredientCount > 0 && purityCount == ingredientCount) {
            double averagePurity = Math.round((totalPurity / ingredientCount) * 100.0) / 100.0;
            result.set(QualityRegistry.PURITY, averagePurity);
            PurityDurability.apply(result, result.getMaxDamage(), averagePurity);
        }
    }
}
