package artisanslegacy.bundles.skill.mining;

import java.util.Optional;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.tooltip.BundleTooltip;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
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

    @Override
    public Optional<TooltipComponent> getTooltipImage(ItemStack stack) {
        return super.getTooltipImage(stack).map(tooltip ->
                tooltip instanceof BundleTooltip bundle && bundle.contents().isEmpty()
                        ? EmptyTooltip.INSTANCE : tooltip
        );
    }

    public enum EmptyTooltip implements TooltipComponent {
        INSTANCE
    }

    private static boolean accepts(ItemStack stack) {
        return stack.is(Items.RAW_IRON)
                || stack.is(Items.RAW_GOLD)
                || stack.is(Items.RAW_COPPER)
                || stack.is(Items.DIAMOND)
                || stack.is(Items.ANCIENT_DEBRIS)
                || stack.is(Items.NETHERITE_SCRAP)
                || stack.is(Items.EMERALD)
                || stack.is(Items.QUARTZ)
                || stack.is(Items.LAPIS_LAZULI)
                || stack.is(Items.COAL);
                // TODO: Add ore blocks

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
