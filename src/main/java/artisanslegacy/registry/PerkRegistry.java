package artisanslegacy.registry;

import artisanslegacy.skills.perks.Perk;
import net.minecraft.resources.ResourceLocation;

import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class PerkRegistry {
    private static final Map<ResourceLocation, Perk> PERKS =
            new HashMap<>();

    public static Perk register(Perk perk) {
        if (PERKS.putIfAbsent(perk.id(), perk) != null) {
            throw new IllegalArgumentException(
                    "Duplicate perk ID: " + perk.id()
            );
        }

        return perk;
    }

    public static Perk get(ResourceLocation id) {
        return PERKS.get(id);
    }

    public static Collection<Perk> getAll() {
        return java.util.List.copyOf(PERKS.values());
    }

    public static List<Perk> getBySkill(ResourceLocation skillId) {
        return PERKS.values().stream()
                .filter(perk -> perk.skillId().equals(skillId))
                .toList();
    }

    public static void initialize() {
    }

    private PerkRegistry() {
    }
}
