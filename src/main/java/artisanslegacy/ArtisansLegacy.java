package artisanslegacy;

import artisanslegacy.core.attributes.AttackDamageBonus;
import artisanslegacy.core.rarity.Rarities;
import artisanslegacy.registry.ItemRegristry;
import artisanslegacy.registry.QualityRegistry;
import artisanslegacy.registry.RarityRegistry;
import artisanslegacy.skills.progression.MiningSkill;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class ArtisansLegacy implements ModInitializer {

    public static final String modID = "artisanslegacy";

    @Override
    public void onInitialize() {
        ItemRegristry.initialize();
        RarityRegistry.initialize();
        QualityRegistry.initialize();
        MiningSkill.initialize();

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            dispatcher.register(Commands.literal("al_test_sword")
                    .requires(source -> source.hasPermission(2))
                    .executes(context -> {
                        var player = context.getSource().getPlayerOrException();
                        var sword = new ItemStack(Items.IRON_SWORD);

                        AttackDamageBonus.roll(
                                sword, Rarities.RARE, player.getRandom()
                        );

                        if (!player.addItem(sword)) {
                            player.drop(sword, false);
                        }

                        return 1;
                    }));
            dispatcher.register(Commands.literal("mining").executes(context -> {
                var player = context.getSource().getPlayerOrException();

                context.getSource().sendSuccess(() -> Component.literal(
                        "Mining level " + MiningSkill.level(player)
                                + "/50 (" + MiningSkill.xp(player) + " XP)"
                ), false);

                return 1;
            }));
        });
    }
}