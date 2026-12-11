package artisanslegacy.registry;

import artisanslegacy.commands.PerkCommand;
import artisanslegacy.skills.progression.MiningSkill;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;

public final class CommandRegistry {
    private CommandRegistry() {
    }

    public static void initialize() {
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> {
            var setMining = Commands.literal("set")
                    .requires(source -> source.hasPermission(2))
                    .then(Commands.literal("xp")
                            .then(Commands.argument("amount", IntegerArgumentType.integer(0, MiningSkill.MAX_XP))
                                    .executes(context -> {
                                        var player = context.getSource().getPlayerOrException();
                                        MiningSkill.setXp(player, IntegerArgumentType.getInteger(context, "amount"));
                                        return showMiningSkill(context);
                                    })))
                    .then(Commands.literal("level")
                            .then(Commands.argument("level", IntegerArgumentType.integer(0, MiningSkill.MAX_LEVEL))
                                    .executes(context -> {
                                        var player = context.getSource().getPlayerOrException();
                                        MiningSkill.setLevel(player, IntegerArgumentType.getInteger(context, "level"));
                                        return showMiningSkill(context);
                                    })));

            dispatcher.register(Commands.literal("skill")
                    .executes(CommandRegistry::showMiningSkill)
                    .then(Commands.literal("mining")
                            .then(Commands.literal("get").executes(CommandRegistry::showMiningSkill))
                            .then(setMining)));
            PerkCommand.register(dispatcher);
        });
    }

    private static int showMiningSkill(CommandContext<CommandSourceStack> context)
            throws CommandSyntaxException {
        var player = context.getSource().getPlayerOrException();
        context.getSource().sendSuccess(() -> Component.literal(
                "Mining level " + MiningSkill.level(player)
                        + "/" + MiningSkill.MAX_LEVEL
                        + " (" + MiningSkill.xp(player) + " XP)"
        ), false);
        return 1;
    }
}
