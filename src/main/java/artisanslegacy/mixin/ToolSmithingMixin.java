package artisanslegacy.mixin;

import artisanslegacy.core.attributes.PurityDurability;
import artisanslegacy.core.materials.MaterialDefaults;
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
            Items.DIAMOND_HOE, Items.NETHERITE_HOE,
            Items.DIAMOND_HELMET, Items.NETHERITE_HELMET,
            Items.DIAMOND_CHESTPLATE, Items.NETHERITE_CHESTPLATE,
            Items.DIAMOND_LEGGINGS, Items.NETHERITE_LEGGINGS,
            Items.DIAMOND_BOOTS, Items.NETHERITE_BOOTS
    );

    @Inject(
            method = "assemble(Lnet/minecraft/world/item/crafting/SmithingRecipeInput;Lnet/minecraft/core/HolderLookup$Provider;)Lnet/minecraft/world/item/ItemStack;",
            at = @At("RETURN")
    )
    private void artisanslegacy$preserveUpgradeBonuses(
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
            double equipment = baseQuality == null
                    ? MaterialDefaults.QUALITY : baseQuality;
            double ingot = ingotQuality == null
                    ? MaterialDefaults.QUALITY : ingotQuality;
            double combined = Math.round((equipment * 0.75 + ingot * 0.25) * 100.0) / 100.0;
            result.set(QualityRegistry.QUALITY, combined);
        }

        Double basePurity = base.get(QualityRegistry.PURITY);
        Double ingotPurity = input.addition().get(QualityRegistry.PURITY);
        if (basePurity != null || ingotPurity != null) {
            double equipment = basePurity == null
                    ? MaterialDefaults.PURITY : basePurity;
            double ingot = ingotPurity == null
                    ? MaterialDefaults.PURITY : ingotPurity;
            double combined = Math.round((equipment * 0.75 + ingot * 0.25) * 100.0) / 100.0;
            result.set(QualityRegistry.PURITY, combined);
            int vanillaDurability = result.getItem().components().getOrDefault(DataComponents.MAX_DAMAGE, 0);
            PurityDurability.apply(result, vanillaDurability, combined);
        }

        if (!base.has(RarityRegistry.RARITY)) {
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

        // Keep the rolled modifiers and use the upgraded item's vanilla base stats.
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
