package artisanslegacy.core.attributes;

import artisanslegacy.ArtisansLegacy;
import artisanslegacy.core.rarity.Rarities;
import artisanslegacy.core.rarity.Rarity;
import artisanslegacy.registry.RarityRegistry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.equipment.Equippable;

public final class DefenseBonus {
    private DefenseBonus() {
    }

    public static void roll(
            ItemStack armor, Rarity rarity, RandomSource random) {
        Equippable equippable = armor.get(DataComponents.EQUIPPABLE);
        if (equippable == null || !equippable.slot().isArmor()) {
            return;
        }

        EquipmentSlot slot = equippable.slot();
        int min = (int) Math.round(rarity.minBonusStat() * 100);
        int max = (int) Math.round(rarity.maxBonusStat() * 100);
        double bonus = (min + random.nextInt(max - min + 1)) / 100.0;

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
                || !(stack.is(Items.IRON_HELMET)
                    || stack.is(Items.IRON_CHESTPLATE)
                    || stack.is(Items.IRON_LEGGINGS)
                    || stack.is(Items.IRON_BOOTS))
                || stack.has(RarityRegistry.RARITY)) {
            return;
        }

        RandomSource random = player.getRandom();
        Rarity rarity = Rarities.roll(random);
        roll(stack, rarity, random);
    }
}