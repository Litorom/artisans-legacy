package artisanslegacy.core.quality;

import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;

public final class MiningQuality {
    public static final double DEFAULT_TOOL_QUALITY = 25.0;

    private MiningQuality() {
    }

    public static double roll(RandomSource random, double toolQuality, double miningSkillProgress) {
        double toolBonus = Mth.clamp(toolQuality, 0.0, 100.0) * 0.25;
        double skillBonus = Mth.clamp(miningSkillProgress, 0.0, 1.0) * 25.0;
        double roll = random.nextDouble();
        // Squaring the roll makes high-quality ore less common.
        double quality = 10.0 + toolBonus + skillBonus + 40.0 * roll * roll;
        return Math.round(quality * 100.0) / 100.0;
    }
}
