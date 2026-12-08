package artisanslegacy.bundles.skill.mining;

import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.BundleItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class OreBundle extends BundleItem {
    public OreBundle(Properties properties) {
        super(properties);
    }

    @Override
    public boolean canFitInsideContainerItems() {
        return true;
    }

    private static boolean accepts(ItemStack stack) {
        return stack.is(Items.RAW_IRON)
                || stack.is(Items.RAW_GOLD)
                || stack.is(Items.RAW_COPPER)
                || stack.is(Items.ANCIENT_DEBRIS)
                || stack.is(Items.NETHERITE_SCRAP);
    }

    // The player is holding the bundle and clicks an inventory slot.
    @Override
    public boolean overrideStackedOnOther(
            ItemStack bundle, Slot slot, ClickAction action, Player player) {
        ItemStack incoming = slot.getItem();
        if (action == ClickAction.PRIMARY && !incoming.isEmpty() && !accepts(incoming)) {
            return true;
        }
        return super.overrideStackedOnOther(bundle, slot, action, player);
    }

    // The bundle is in the inventory slot and the player is holding an item.
    @Override
    public boolean overrideOtherStackedOnMe(
            ItemStack bundle, ItemStack incoming, Slot slot,
            ClickAction action, Player player, SlotAccess cursor) {
        if (action == ClickAction.PRIMARY && !incoming.isEmpty() && !accepts(incoming)) {
            return true;
        }
        return super.overrideOtherStackedOnMe(bundle, incoming, slot, action, player, cursor);
    }
}
