package artisanslegacy.registry;

import artisanslegacy.commands.PerkCommand;
import artisanslegacy.commands.SkillCommand;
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
        CommandRegistrationCallback.EVENT.register(
                (dispatcher, registryAccess, environment) -> {
                    SkillCommand.register(dispatcher);
                    PerkCommand.register(dispatcher);
                }
        );
    }
}
