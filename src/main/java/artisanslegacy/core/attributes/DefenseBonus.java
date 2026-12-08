package artisanslegacy.core.attributes;

import artisanslegacy.ArtisansLegacy;
import artisanslegacy.core.rarity.Rarities;
import artisanslegacy.core.rarity.Rarity;
import artisanslegacy.registry.QualityRegistry;
import artisanslegacy.registry.RarityRegistry;
import java.util.Set;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.equipment.Equippable;

public final class DefenseBonus {
    private static final Set<Item> CRAFTABLE_ARMOR = Set.of(
            Items.IRON_HELMET, Items.IRON_CHESTPLATE, Items.IRON_LEGGINGS, Items.IRON_BOOTS,
            Items.GOLDEN_HELMET, Items.GOLDEN_CHESTPLATE, Items.GOLDEN_LEGGINGS, Items.GOLDEN_BOOTS,
            Items.DIAMOND_HELMET, Items.DIAMOND_CHESTPLATE, Items.DIAMOND_LEGGINGS, Items.DIAMOND_BOOTS
    );

    private DefenseBonus() {
    }

    public static void roll(
            ItemStack armor, Rarity rarity, RandomSource random) {
        Equippable equippable = armor.get(DataComponents.EQUIPPABLE);
        if (equippable == null || !equippable.slot().isArmor()) {
            return;
        }

        EquipmentSlot slot = equippable.slot();
        double bonus = StatRolls.roll(armor, rarity, random);

        armor.set(RarityRegistry.RARITY, rarity.id());

        if (bonus == 0) {
            return;
        }

        ItemAttributeModifiers existing = armor.getOrDefault(
                DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY
        );

        ResourceLocation modifierId = ResourceLocation.fromNamespaceAndPath(
                ArtisansLegacy.modID, "rarity_defense_" + slot.getSerializedName()
        );
        armor.set(DataComponents.ATTRIBUTE_MODIFIERS, existing.withModifierAdded(
                Attributes.ARMOR,
                new AttributeModifier(
                        modifierId, bonus, AttributeModifier.Operation.ADD_VALUE
                ),
                EquipmentSlotGroup.bySlot(slot)
        ));
    }

    public static void apply(Player player, ItemStack stack) {
        if (player.level().isClientSide()
                || !CRAFTABLE_ARMOR.contains(stack.getItem())
                || stack.has(RarityRegistry.RARITY)) {
            return;
        }

        RandomSource random = player.getRandom();
        double quality = stack.getOrDefault(QualityRegistry.QUALITY, 0.0);
        Rarity rarity = Rarities.roll(random, Rarities.LEGENDARY, quality);
        roll(stack, rarity, random);
    }
}
