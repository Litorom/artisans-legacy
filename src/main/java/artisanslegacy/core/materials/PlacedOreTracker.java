package artisanslegacy.core.materials;

import artisanslegacy.ArtisansLegacy;
import com.mojang.datafixers.util.Either;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.HashMap;
import java.util.Map;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;

public final class PlacedOreTracker {
    public static final double UNGRADED = -1.0;

    public record Grade(double quality, double purity) {
        private static final Codec<Double> SCORE = Codec.doubleRange(UNGRADED, 100.0);
        private static final Codec<Grade> GRADED = RecordCodecBuilder.create(instance -> instance.group(
                SCORE.fieldOf("quality").forGetter(Grade::quality),
                SCORE.optionalFieldOf("purity", UNGRADED).forGetter(Grade::purity)
        ).apply(instance, Grade::new));

        // Old worlds saved just a number for each ore position.
        private static final Codec<Grade> CODEC = Codec.either(SCORE, GRADED).xmap(
                value -> value.map(quality -> new Grade(quality, UNGRADED), grade -> grade),
                Either::right
        );
    }

    private static final AttachmentType<Map<String, Grade>> PLACED_ORES =
            AttachmentRegistry.createPersistent(
                    ResourceLocation.fromNamespaceAndPath(
                            ArtisansLegacy.modID, "placed_ores"),
                    Codec.unboundedMap(Codec.STRING, Grade.CODEC)
            );

    private PlacedOreTracker() {
    }

    public static void initialize() {
    }

    public static Grade get(ServerLevel level, BlockPos pos) {
        return level.getChunkAt(pos)
                .getAttachedOrElse(PLACED_ORES, Map.of())
                .get(key(pos));
    }

    public static void record(ServerLevel level, BlockPos pos, Grade grade) {
        var chunk = level.getChunkAt(pos);
        var entries = new HashMap<>(chunk.getAttachedOrElse(PLACED_ORES, Map.of()));
        entries.put(key(pos), grade);
        chunk.setAttached(PLACED_ORES, Map.copyOf(entries));
        chunk.markUnsaved();
    }

    public static void clear(ServerLevel level, BlockPos pos) {
        var chunk = level.getChunkAt(pos);
        var saved = chunk.getAttachedOrElse(PLACED_ORES, Map.of());
        if (!saved.containsKey(key(pos))) {
            return;
        }

        var entries = new HashMap<>(saved);
        entries.remove(key(pos));
        if (entries.isEmpty()) {
            chunk.removeAttached(PLACED_ORES);
        } else {
            chunk.setAttached(PLACED_ORES, Map.copyOf(entries));
        }
        chunk.markUnsaved();
    }

    private static String key(BlockPos pos) {
        return Long.toString(pos.asLong());
    }
}
