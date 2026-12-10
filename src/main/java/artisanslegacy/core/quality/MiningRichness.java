package artisanslegacy.core.quality;

import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.server.level.ServerLevel;

public final class MiningRichness {

    public static double getRichness(ServerLevel level, BlockPos pos) {
        long seed = level.getSeed() ^ pos.asLong();

        RandomSource random = RandomSource.create(seed);

        double richness = random.nextDouble() * 100.0;

        return Math.round(richness * 100.0) / 100.0;
    }
    private MiningRichness() {

    }

}