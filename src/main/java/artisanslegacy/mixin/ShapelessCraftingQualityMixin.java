package artisanslegacy.mixin;

import artisanslegacy.core.materials.MaterialCompression;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.ShapelessRecipe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(ShapelessRecipe.class)
abstract class ShapelessCraftingQualityMixin {

    @Inject(
            method = "assemble(Lnet/minecraft/world/item/crafting/CraftingInput;"
                    + "Lnet/minecraft/core/HolderLookup$Provider;)"
                    + "Lnet/minecraft/world/item/ItemStack;",
            at = @At("RETURN")
    )
    private void artisanslegacy$processMaterials(
            CraftingInput input,
            HolderLookup.Provider registries,
            CallbackInfoReturnable<ItemStack> callback) {

        MaterialCompression.process(input, callback.getReturnValue());
    }
}