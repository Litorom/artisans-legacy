package artisanslegacy.registry;

import artisanslegacy.skills.Skill;
import net.minecraft.resources.ResourceLocation;

import java.util.Collection;
import java.util.HashMap;
import java.util.Map;

public final class SkillRegistry {
    private static final Map<ResourceLocation, Skill> SKILLS =
            new HashMap<>();

    public static Skill register(Skill skill) {
        if (SKILLS.putIfAbsent(skill.id(), skill) != null) {
            throw new IllegalArgumentException(
                    "Duplicate skill ID: " + skill.id()
            );
        }

        return skill;
    }

    public static Skill get(ResourceLocation id) {
        return SKILLS.get(id);
    }

    public static Collection<Skill> getAll() {
        return java.util.List.copyOf(SKILLS.values());
    }

    public static void initialize() {
    }

    private SkillRegistry() {
    }
}

