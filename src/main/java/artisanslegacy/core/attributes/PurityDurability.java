package artisanslegacy.core.attributes;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;

public final class PurityDurability {
    private PurityDurability() {
    }

    public static void apply(ItemStack equipment, int baseDurability, double purity) {
        if (!equipment.isDamageableItem() || baseDurability <= 0) {
            return;
        }

        double bonus = Math.max(0.0, purity - 50.0) * 0.004;
        int maximum = baseDurability + (int) Math.round(baseDurability * bonus);
        int damage = equipment.getDamageValue();
        equipment.set(DataComponents.MAX_DAMAGE, maximum);
        if (damage >= maximum) {
            equipment.setDamageValue(maximum - 1);
        }
    }
}
