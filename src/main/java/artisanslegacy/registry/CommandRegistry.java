package artisanslegacy.registry;

import artisanslegacy.commands.PerkCommand;
import artisanslegacy.commands.SkillCommand;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;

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
