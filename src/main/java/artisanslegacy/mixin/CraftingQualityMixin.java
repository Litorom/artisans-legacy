package artisanslegacy.mixin;

import artisanslegacy.registry.QualityRegistry;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.ShapedRecipe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ShapedRecipe.class)
abstract class CraftingQualityMixin {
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
        boolean ironTool = result.is(Items.IRON_SWORD)
                || result.is(Items.IRON_PICKAXE)
                || result.is(Items.IRON_AXE)
                || result.is(Items.IRON_SHOVEL)
                || result.is(Items.IRON_HOE);

        if (!ironTool) {
            return;
        }

        double total = 0.0;
        int ingots = 0;
        for (ItemStack ingredient : input.items()) {
            if (!ingredient.is(Items.IRON_INGOT)) {
                continue;
            }

            Double quality = ingredient.get(QualityRegistry.QUALITY);
            if (quality == null) {
                return;
            }

            total += quality;
            ingots++;
        }

        if (ingots > 0) {
            double average = Math.round((total / ingots) * 100.0) / 100.0;
            result.set(QualityRegistry.QUALITY, average);
        }
    }
}