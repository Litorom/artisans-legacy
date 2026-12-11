package artisanslegacy.client.keybind;

import artisanslegacy.client.gui.screen.SkillTreeScreen;
import net.minecraft.client.KeyMapping;
import com.mojang.blaze3d.platform.InputConstants;
import org.lwjgl.glfw.GLFW;

public class Keybinds {

    public static final KeyMapping SKILL_TREE =
            KeybindRegistry.register(
                    new KeyMapping(
                            "key.artisanslegacy.skill_tree",
                            InputConstants.Type.KEYSYM,
                            GLFW.GLFW_KEY_K,
                            "key.categories.artisanslegacy"
                    ),
                    client -> {
                        if (client.player != null
                                && client.screen == null) {
                            client.setScreen(new SkillTreeScreen());
                        }
                    }
            );

    public static void initialize() {}

    private Keybinds() {}
}
