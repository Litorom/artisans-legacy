package artisanslegacy.commands;

import artisanslegacy.registry.SkillRegistry;
import artisanslegacy.skills.Skill;
import artisanslegacy.skills.progression.SkillProgression;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.context.CommandContext;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.mojang.brigadier.suggestion.Suggestions;
import com.mojang.brigadier.suggestion.SuggestionsBuilder;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

import java.util.concurrent.CompletableFuture;

public final class SkillCommand {
    private static CompletableFuture<Suggestions> suggestSkills(
            CommandContext<CommandSourceStack> context,
            SuggestionsBuilder builder
    ) {
        return SharedSuggestionProvider.suggestResource(
                SkillRegistry.getAll().stream()
                        .map(Skill::id),
                builder
        );
    }

    private static boolean canView(
            CommandSourceStack source,
            ServerPlayer target
    ) {
        return source.hasPermission(2)
                || source.getEntity() == target;
    }

    private static void showSkill(
            CommandSourceStack source,
            ServerPlayer player,
            Skill skill
    ) {
        source.sendSuccess(
                () -> Component.translatable(skill.translationKey())
                        .append(": Level ")
                        .append(
                                SkillProgression.level(player, skill)
                                        + "/" + skill.maxLevel()
                        )
                        .append(
                                " (" + SkillProgression.xp(player, skill)
                                        + "/" + skill.maxXp() + " XP)"
                        ),
                false
        );
    }

    private static Skill getSkill(
            CommandContext<CommandSourceStack> context
    ) {
        ResourceLocation id =
                ResourceLocationArgument.getId(context, "skill");

        return SkillRegistry.get(id);
    }

    private static int listSkills(
            CommandSourceStack source,
            ServerPlayer player
    ) {
        if (!canView(source, player)) {
            source.sendFailure(
                    Component.literal(
                            "You cannot view another player's skills."
                    )
            );
            return 0;
        }

        source.sendSuccess(
                () -> Component.literal("Professions: ")
                        .append(player.getDisplayName()),
                false
        );

        for (Skill skill : SkillRegistry.getAll()) {
            showSkill(source, player, skill);
        }

        return SkillRegistry.getAll().size();
    }

    private static int listSelf(
            CommandContext<CommandSourceStack> context
    ) throws CommandSyntaxException {
        return listSkills(
                context.getSource(),
                context.getSource().getPlayerOrException()
        );
    }

    private static int listTarget(
            CommandContext<CommandSourceStack> context
    ) throws CommandSyntaxException {
        return listSkills(
                context.getSource(),
                EntityArgument.getPlayer(context, "player")
        );
    }

    private static int getTargetSkill(
            CommandContext<CommandSourceStack> context
    ) throws CommandSyntaxException {
        CommandSourceStack source = context.getSource();

        ServerPlayer player =
                EntityArgument.getPlayer(context, "player");

        if (!canView(source, player)) {
            source.sendFailure(
                    Component.literal(
                            "You cannot view another player's skills."
                    )
            );
            return 0;
        }

        Skill skill = getSkill(context);

        if (skill == null) {
            source.sendFailure(
                    Component.literal("Unknown skill.")
            );
            return 0;
        }

        showSkill(source, player, skill);
        return 1;
    }

    private static int setXp(
            CommandContext<CommandSourceStack> context
    ) throws CommandSyntaxException {
        CommandSourceStack source = context.getSource();

        ServerPlayer player =
                EntityArgument.getPlayer(context, "player");

        Skill skill = getSkill(context);

        if (skill == null) {
            source.sendFailure(
                    Component.literal("Unknown skill.")
            );
            return 0;
        }

        int amount = IntegerArgumentType.getInteger(
                context, "amount"
        );

        if (amount < 0 || amount > skill.maxXp()) {
            source.sendFailure(
                    Component.literal(
                            "XP must be between 0 and "
                                    + skill.maxXp()
                    )
            );
            return 0;
        }

        SkillProgression.setXp(player, skill, amount);

        source.sendSuccess(
                () -> Component.literal(
                        "Set profession XP to " + amount + " for "
                ).append(player.getDisplayName()),
                true
        );

        showSkill(source, player, skill);
        return 1;
    }

    private static int setLevel(
            CommandContext<CommandSourceStack> context
    ) throws CommandSyntaxException {
        CommandSourceStack source = context.getSource();

        ServerPlayer player =
                EntityArgument.getPlayer(context, "player");

        Skill skill = getSkill(context);

        if (skill == null) {
            source.sendFailure(
                    Component.literal("Unknown skill.")
            );
            return 0;
        }

        int level = IntegerArgumentType.getInteger(
                context, "level"
        );

        if (level < 0 || level > skill.maxLevel()) {
            source.sendFailure(
                    Component.literal(
                            "Level must be between 0 and "
                                    + skill.maxLevel()
                    )
            );
            return 0;
        }

        SkillProgression.setLevel(player, skill, level);

        source.sendSuccess(
                () -> Component.literal(
                        "Set profession level to " + level + " for "
                ).append(player.getDisplayName()),
                true
        );

        showSkill(source, player, skill);
        return 1;
    }

    private static int addXp(
            CommandContext<CommandSourceStack> context
    ) throws CommandSyntaxException {
        CommandSourceStack source = context.getSource();

        ServerPlayer player =
                EntityArgument.getPlayer(context, "player");

        Skill skill = getSkill(context);

        if (skill == null) {
            source.sendFailure(
                    Component.literal("Unknown skill.")
            );
            return 0;
        }

        int amount = IntegerArgumentType.getInteger(
                context, "amount"
        );

        if (amount <= 0) {
            source.sendFailure(
                    Component.literal("XP amount must be positive.")
            );
            return 0;
        }

        int previousXp = SkillProgression.xp(player, skill);

        SkillProgression.addXp(player, skill, amount);

        int awardedXp =
                SkillProgression.xp(player, skill) - previousXp;

        source.sendSuccess(
                () -> Component.literal(
                        "Awarded " + awardedXp + " profession XP to "
                ).append(player.getDisplayName()),
                true
        );

        showSkill(source, player, skill);
        return awardedXp;
    }

    public static void register(
            CommandDispatcher<CommandSourceStack> dispatcher
    ) {
        var root = Commands.literal("skill")
                .executes(SkillCommand::listSelf);

        dispatcher.register(root);

        root.then(
                Commands.literal("list")
                        .then(
                                Commands.argument(
                                        "player", EntityArgument.player()
                                ).executes(SkillCommand::listTarget)
                        )
        );

        root.then(
                Commands.literal("get")
                        .then(
                                Commands.argument(
                                        "player", EntityArgument.player()
                                ).then(
                                        Commands.argument(
                                                        "skill",
                                                        ResourceLocationArgument.id()
                                                ).suggests(SkillCommand::suggestSkills)
                                                .executes(SkillCommand::getTargetSkill)
                                )
                        )
        );

        root.then(
                Commands.literal("set")
                        .requires(source -> source.hasPermission(2))
                        .then(
                                Commands.argument(
                                        "player", EntityArgument.player()
                                ).then(
                                        Commands.argument(
                                                        "skill",
                                                        ResourceLocationArgument.id()
                                                ).suggests(SkillCommand::suggestSkills)
                                                .then(
                                                        Commands.literal("xp")
                                                                .then(
                                                                        Commands.argument(
                                                                                "amount",
                                                                                IntegerArgumentType.integer(0)
                                                                        ).executes(SkillCommand::setXp)
                                                                )
                                                )
                                                .then(
                                                        Commands.literal("level")
                                                                .then(
                                                                        Commands.argument(
                                                                                "level",
                                                                                IntegerArgumentType.integer(0)
                                                                        ).executes(SkillCommand::setLevel)
                                                                )
                                                )
                                )
                        )
        );

        root.then(
                Commands.literal("add")
                        .requires(source -> source.hasPermission(2))
                        .then(
                                Commands.argument(
                                        "player", EntityArgument.player()
                                ).then(
                                        Commands.argument(
                                                        "skill",
                                                        ResourceLocationArgument.id()
                                                ).suggests(SkillCommand::suggestSkills)
                                                .then(
                                                        Commands.literal("xp")
                                                                .then(
                                                                        Commands.argument(
                                                                                "amount",
                                                                                IntegerArgumentType.integer(1)
                                                                        ).executes(SkillCommand::addXp)
                                                                )
                                                )
                                )
                        )
        );

        dispatcher.register(root);
    }

    public static void initialize() {
        CommandRegistrationCallback.EVENT.register(
                (dispatcher, registryAccess, environment) -> {
                    SkillCommand.register(dispatcher);
                    PerkCommand.register(dispatcher);
                }
        );
    }
}
