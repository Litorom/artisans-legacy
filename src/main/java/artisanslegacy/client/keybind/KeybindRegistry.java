package artisanslegacy.client.keybind;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

public final class KeybindRegistry {

    private static final Map<KeyMapping, Consumer<Minecraft>> KEYBINDS =
            new LinkedHashMap<>();

    public static KeyMapping register(
            KeyMapping keybind,
            Consumer<Minecraft> action
    ) {
        KeyBindingHelper.registerKeyBinding(keybind);
        KEYBINDS.put(keybind, action);

        return keybind;
    }

    public static Map<KeyMapping, Consumer<Minecraft>> getAll() {
        return Map.copyOf(KEYBINDS);
    }

    public static void tick(Minecraft client) {
        KEYBINDS.forEach((keybind, action) -> {
            while (keybind.consumeClick()) {
                action.accept(client);
            }
        });
    }

    public static void initialize() {
        ClientTickEvents.END_CLIENT_TICK.register(
                KeybindRegistry::tick
        );
    }

    private KeybindRegistry() {}
}