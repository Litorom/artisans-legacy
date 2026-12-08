package artisanslegacy.mixin;

import artisanslegacy.registry.QualityRegistry;
import artisanslegacy.registry.RarityRegistry;
import java.util.Map;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.HolderLookup;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.crafting.SmithingRecipeInput;
import net.minecraft.world.item.crafting.SmithingTransformRecipe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SmithingTransformRecipe.class)
abstract class ToolSmithingMixin {
    @Unique
    private static final Map<Item, Item> artisanslegacy$netheriteUpgrades = Map.of(
            Items.DIAMOND_SWORD, Items.NETHERITE_SWORD,
            Items.DIAMOND_PICKAXE, Items.NETHERITE_PICKAXE,
            Items.DIAMOND_AXE, Items.NETHERITE_AXE,
            Items.DIAMOND_SHOVEL, Items.NETHERITE_SHOVEL,
            Items.DIAMOND_HOE, Items.NETHERITE_HOE
    );

    @Inject(
            method = "assemble(Lnet/minecraft/world/item/crafting/SmithingRecipeInput;Lnet/minecraft/core/HolderLookup$Provider;)Lnet/minecraft/world/item/ItemStack;",
            at = @At("RETURN")
    )
    private void artisanslegacy$preserveToolBonuses(
            SmithingRecipeInput input, HolderLookup.Provider registries,
            CallbackInfoReturnable<ItemStack> callback) {
        ItemStack base = input.base();
        ItemStack result = callback.getReturnValue();
        if (artisanslegacy$netheriteUpgrades.get(base.getItem()) != result.getItem()) {
            return;
        }

        Double baseQuality = base.get(QualityRegistry.QUALITY);
        Double ingotQuality = input.addition().get(QualityRegistry.QUALITY);

        if (baseQuality != null || ingotQuality != null) {
            double tool = baseQuality == null ? 25.0 : baseQuality;
            double ingot = ingotQuality == null ? 25.0 : ingotQuality;
            double combined = Math.round((tool * 0.75 + ingot * 0.25) * 100.0) / 100.0;
            result.set(QualityRegistry.QUALITY, combined);
        }

        if (!base.has(RarityRegistry.RARITY)) {
            return;
        }

        if (!base.has(RarityRegistry.RARITY)
                || artisanslegacy$netheriteUpgrades.get(base.getItem()) != result.getItem()) {
            return;
        }

        ItemAttributeModifiers inherited = result.getOrDefault(
                DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY
        );
        // An explicit attribute component on the recipe result takes precedence.
        if (!inherited.equals(base.get(DataComponents.ATTRIBUTE_MODIFIERS))) {
            return;
        }

        ItemAttributeModifiers diamondDefaults = base.getItem().components()
                .getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY);
        if (inherited.equals(diamondDefaults)) {
            return;
        }

        // Keep the rolled modifiers and use the upgraded tool's vanilla base stats.
        ItemAttributeModifiers upgraded = result.getItem().components()
                .getOrDefault(DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY);
        for (ItemAttributeModifiers.Entry entry : inherited.modifiers()) {
            if (!diamondDefaults.modifiers().contains(entry)) {
                upgraded = upgraded.withModifierAdded(entry.attribute(), entry.modifier(), entry.slot());
            }
        }
        result.set(DataComponents.ATTRIBUTE_MODIFIERS, upgraded);
    }
}
