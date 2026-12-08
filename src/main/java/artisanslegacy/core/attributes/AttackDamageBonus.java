package artisanslegacy.core.attributes;

import artisanslegacy.ArtisansLegacy;
import artisanslegacy.core.materials.MaterialRarityCaps;
import artisanslegacy.core.rarity.Rarities;
import artisanslegacy.core.rarity.Rarity;
import artisanslegacy.registry.QualityRegistry;
import artisanslegacy.registry.RarityRegistry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemAttributeModifiers;


public final class AttackDamageBonus {
    private static final ResourceLocation MODIFIER_ID =
            ResourceLocation.fromNamespaceAndPath(
                    ArtisansLegacy.modID, "rarity_attack_damage"
            );

    private AttackDamageBonus() {
    }

    public static void roll(
            ItemStack sword, Rarity rarity, RandomSource random) {
        int min = (int) Math.round(rarity.minBonusStat() * 100);
        int max = (int) Math.round(rarity.maxBonusStat() * 100);
        int range = max - min + 1;
        int rolled = random.nextInt(range);

        double quality = sword.getOrDefault(QualityRegistry.QUALITY, 0.0);
        if (quality > 0.0 && random.nextDouble() < quality / 200.0) {
            rolled = Math.max(rolled, random.nextInt(range));
        }

        double bonus = (min + rolled) / 100.0;
        sword.set(RarityRegistry.RARITY, rarity.id());

        if (bonus == 0) {
            return;
        }

        ItemAttributeModifiers existing = sword.getOrDefault(
                DataComponents.ATTRIBUTE_MODIFIERS, ItemAttributeModifiers.EMPTY
        );

        sword.set(DataComponents.ATTRIBUTE_MODIFIERS, existing.withModifierAdded(
                Attributes.ATTACK_DAMAGE,
                new AttributeModifier(
                        MODIFIER_ID, bonus, AttributeModifier.Operation.ADD_VALUE
                ),
                EquipmentSlotGroup.MAINHAND
        ));
    }

    public static void apply(Player player, ItemStack stack) {
        boolean attackWeapon = stack.is(ItemTags.SWORDS)
                || stack.is(ItemTags.AXES);

        if (player.level().isClientSide()
                || !attackWeapon
                || stack.has(RarityRegistry.RARITY)) {
            return;
        }

        if (player.level().isClientSide() || stack.has(RarityRegistry.RARITY)) {
            return;
        }

        Rarity maxTier = MaterialRarityCaps.maxTier(stack.getItem());
        if (maxTier == null) {
            return;
        }

        RandomSource random = player.getRandom();
        roll(stack, Rarities.roll(random, maxTier), random);
    }
}
