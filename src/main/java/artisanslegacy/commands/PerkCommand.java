package artisanslegacy.commands;

import artisanslegacy.registry.PerkRegistry;
import artisanslegacy.skills.progression.PerkProgression;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

import java.util.concurrent.CompletableFuture;

public final class PerkCommand {

    private static int listPerks(
            CommandContext<CommandSourceStack> context
    ) throws CommandSyntaxException {
        var player = EntityArgument.getPlayer(context, "player");
        var owned = PerkProgression.getOwnedPerks(player);

        context.getSource().sendSuccess(
                () -> Component.literal(
                        player.getScoreboardName()
                                + " owns " + owned.size() + " perks."
                ),
                false
        );

        for (ResourceLocation perkId : owned.stream().sorted().toList()) {
            context.getSource().sendSuccess(
                    () -> Component.literal(" - " + perkId),
                    false
            );
        }

        return owned.size();
    }

    private static int checkPerk(
            CommandContext<CommandSourceStack> context
    ) throws CommandSyntaxException {
        var player = EntityArgument.getPlayer(context, "player");

        var perkId = ResourceLocationArgument.getId(
                context, "perk"
        );

        if (PerkRegistry.get(perkId) == null) {
            context.getSource().sendFailure(
                    Component.literal("Unknown perk: " + perkId)
            );

            return 0;
        }

        boolean owned = PerkProgression.hasPerk(player, perkId);

        context.getSource().sendSuccess(
                () -> Component.literal(
                        player.getScoreboardName()
                                + (owned ? " owns " : " does not own ")
                                + perkId
                ),
                false
        );

        return owned ? 1 : 0;
    }

    private static int grantPerk(
            CommandContext<CommandSourceStack> context
    ) throws CommandSyntaxException {
        var player = EntityArgument.getPlayer(context, "player");
        var perkId = ResourceLocationArgument.getId(context, "perk");

        if (!PerkProgression.grant(player, perkId)) {
            context.getSource().sendFailure(
                    Component.literal(
                            "Perk is unknown or already owned: " + perkId
                    )
            );

            return 0;
        }

        context.getSource().sendSuccess(
                () -> Component.literal(
                        "Granted " + perkId
                                + " to " + player.getScoreboardName()
                ),
                true
        );

        return 1;
    }

    private static int grantAll(
            CommandContext<CommandSourceStack> context
    ) throws CommandSyntaxException {
        var player = EntityArgument.getPlayer(context, "player");

        int count = PerkProgression.grantAll(player);

        context.getSource().sendSuccess(
                () -> Component.literal(
                        "Granted " + count + " perks to "
                                + player.getScoreboardName()
                ),
                true
        );

        return count;
    }

    private static int revokePerk(
            CommandContext<CommandSourceStack> context
    ) throws CommandSyntaxException {
        var player = EntityArgument.getPlayer(context, "player");
        var perkId = ResourceLocationArgument.getId(context, "perk");

        if (!PerkProgression.revoke(player, perkId)) {
            context.getSource().sendFailure(
                    Component.literal("Perk is not owned: " + perkId)
            );

            return 0;
        }

        context.getSource().sendSuccess(
                () -> Component.literal(
                        "Revoked " + perkId
                                + " from " + player.getScoreboardName()
                ),
                true
        );

        return 1;
    }

    private static int revokeAll(
            CommandContext<CommandSourceStack> context
    ) throws CommandSyntaxException {
        var player = EntityArgument.getPlayer(context, "player");

        int count = PerkProgression.revokeAll(player);

        context.getSource().sendSuccess(
                () -> Component.literal(
                        "Revoked " + count + " perks from "
                                + player.getScoreboardName()
                ),
                true
        );

        return count;
    }

    private static CompletableFuture<Suggestions> suggestPerks(
            CommandContext<CommandSourceStack> context,
            SuggestionsBuilder builder
    ) {
        return SharedSuggestionProvider.suggestResource(
                PerkRegistry.getAll().stream()
                        .map(perk -> perk.id()),
                builder
        );
    }

    public static void register(
            CommandDispatcher<CommandSourceStack> dispatcher
    ) {
        dispatcher.register(
                Commands.literal("perk")
                        .requires(source -> source.hasPermission(2))

                        .then(Commands.literal("list")
                                .then(Commands.argument(
                                        "player", EntityArgument.player()
                                ).executes(PerkCommand::listPerks)))

                        .then(Commands.literal("check")
                                .then(Commands.argument(
                                        "player", EntityArgument.player()
                                ).then(Commands.argument(
                                        "perk", ResourceLocationArgument.id()
                                ).suggests(PerkCommand::suggestPerks)
                                ).executes(PerkCommand::checkPerk)))
                        .then(Commands.literal("grant")
                                .then(Commands.argument(
                                                "player", EntityArgument.player()
                                        ).then(Commands.literal("all")
                                                .executes(PerkCommand::grantAll))
                                        .then(Commands.argument(
                                                        "perk", ResourceLocationArgument.id()
                                                ).suggests(PerkCommand::suggestPerks)
                                                .executes(PerkCommand::grantPerk))))
                        .then(Commands.literal("revoke")
                                .then(Commands.argument(
                                                "player", EntityArgument.player()
                                        ).then(Commands.literal("all")
                                                .executes(PerkCommand::revokeAll))
                                        .then(Commands.argument(
                                                        "perk", ResourceLocationArgument.id()
                                                ).suggests(PerkCommand::suggestPerks)
                                                .executes(PerkCommand::revokePerk))))
        );
    }

    private PerkCommand() {}

}