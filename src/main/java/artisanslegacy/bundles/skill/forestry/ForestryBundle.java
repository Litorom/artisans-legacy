package artisanslegacy.bundles.skill.forestry;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.BundleItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public class ForestryBundle extends BundleItem {
    public ForestryBundle(Properties properties) {
        super(properties);
    }

    @Override
    public boolean canFitInsideContainerItems() {
        return true;
    }

    private static boolean accepts(ItemStack stack) {
        return stack.is(Items.OAK_LOG)
                || stack.is(Items.SPRUCE_LOG)
                || stack.is(Items.BIRCH_LOG)
                || stack.is(Items.ACACIA_LOG)
                || stack.is(Items.JUNGLE_LOG)
                || stack.is(Items.DARK_OAK_LOG)
                || stack.is(Items.MANGROVE_LOG)
                || stack.is(Items.CHERRY_LOG)
                || stack.is(Items.PALE_OAK_LOG);
                // I think that's all the logs?
    }

    // The player is holding the bundle and clicks an inventory slot.
    @Override
    public boolean overrideStackedOnOther(
            ItemStack bundle, Slot slot, ClickAction action, Player player) {
        ItemStack incoming = slot.getItem();
        if (action == ClickAction.PRIMARY && !incoming.isEmpty() && !accepts(incoming)) {
            player.playSound(SoundEvents.BUNDLE_INSERT_FAIL, 1.0F, 1.0F);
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
            player.playSound(SoundEvents.BUNDLE_INSERT_FAIL, 1.0F, 1.0F);
            return true;
        }
        return super.overrideOtherStackedOnMe(bundle, incoming, slot, action, player, cursor);
    }
}
