package com.sthons.inkinessgold.util;

import com.sthons.inkinessgold.config.ExperienceConfig;

import java.util.List;

/**
 * 经验体系数值工具：厚积（经验之击）曲线、前鉴（经验护盾）扣除倍率、原版等级经验换算。
 */
public final class ExperienceUtils {
    private ExperienceUtils() {
    }

    /**
     * 达到指定等级所需的累计经验点（与玩家升级公式一致）。
     * 0~16 级：L² + 6L；17~31 级：2.5L² - 40.5L + 360；32 级起：4.5L² - 162.5L + 2220。
     * 为避免浮点误差，使用整数运算（公式乘以 2 后再除以 2）。
     */
    public static long totalXpForLevel(long level) {
        if (level <= 0L) {
            return 0L;
        }
        if (level <= 16L) {
            return level * level + 6L * level;
        }
        if (level <= 31L) {
            return (5L * level * level - 81L * level + 720L) / 2L;
        }
        return (9L * level * level - 325L * level + 4440L) / 2L;
    }

    /**
     * 厚积（经验之击）额外伤害：按分段系数累计，再按 词条等级/最高等级 缩放。
     */
    public static float strikeBonus(int totalXp, int modifierLevel) {
        if (totalXp <= 0 || modifierLevel <= 0) {
            return 0.0F;
        }
        ExperienceConfig.Config config = ExperienceConfig.CONFIG;
        if (!config.strikeEnabled.get()) {
            return 0.0F;
        }
        int maxLevel = Math.max(1, config.maxLevel.get());
        int level = Math.min(modifierLevel, maxLevel);
        double levelScale = (double) level / (double) maxLevel;

        List<? extends String> rawRates = config.strikeBracketRates.get();
        double bonus = 0.0D;
        long startXp = 0L;
        long bracketLevel = 10L;
        double lastRate = 0.0D;
        for (String raw : rawRates) {
            lastRate = parseRate(raw);
            long endXp = totalXpForLevel(bracketLevel);
            if (totalXp <= startXp) {
                break;
            }
            long upper = Math.min(totalXp, endXp);
            bonus += (double) (upper - startXp) * lastRate;
            if (totalXp <= endXp) {
                startXp = totalXp;
                break;
            }
            startXp = endXp;
            bracketLevel *= 10L;
        }
        // 系数列表用尽后，剩余经验继续按最后一个系数累计
        if (totalXp > startXp) {
            bonus += (double) (totalXp - startXp) * lastRate;
        }

        double maxBonus = config.strikeMaxBonus.get();
        if (maxBonus >= 0.0D && bonus > maxBonus) {
            bonus = maxBonus;
        }
        return (float) (bonus * levelScale);
    }

    /**
     * 前鉴（经验护盾）抵消 1 点伤害需要扣除的经验点。
     */
    public static double shieldCostPerDamage(int modifierLevel) {
        ExperienceConfig.Config config = ExperienceConfig.CONFIG;
        int maxLevel = Math.max(1, config.maxLevel.get());
        int level = Math.max(1, Math.min(modifierLevel, maxLevel));
        double cost = config.shieldBaseCostPerDamage.get()
                - config.shieldCostReductionPerLevel.get() * (level - 1);
        return Math.max(config.shieldMinCostPerDamage.get(), cost);
    }

    private static double parseRate(String raw) {
        if (raw == null) {
            return 0.0D;
        }
        try {
            return Math.max(0.0D, Double.parseDouble(raw.trim()));
        } catch (NumberFormatException e) {
            return 0.0D;
        }
    }
}
