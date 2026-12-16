package com.sthons.inkinessgold.enhancement;

import com.sthons.inkinessgold.config.EnhancementConfig;
import com.sthons.inkinessgold.item.ModCommonItems;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * 强化材料。
 */
public enum EnhancementMaterial {
    /** 钻石：基础成功率，成功 +1 级 */
    DIAMOND(ChanceMode.BASE, 1, false, false),
    /** 下界合金碎片：基础成功率，成功 +2 级 */
    NETHERITE_SCRAP(ChanceMode.BASE, 2, false, false),
    /** 玄金粒：固定成功率 75% */
    INKINESS_GOLD_NUGGET(ChanceMode.FIXED, 1, false, false),
    /** 灵白金粒：成功率乘以 1.2 */
    WHITE_GOLD_NUGGET(ChanceMode.MULTIPLY, 1, false, false),
    /** 鸩石碎片：成功率减半，但必定触发暴击额外等级 */
    ZHEN_NUGGET(ChanceMode.HALF, 1, false, true),
    /** 碎灵金粒：固定成功率 50%，失败后强化等级归零 */
    BROKEN_GOLD_NUGGET(ChanceMode.FIXED, 1, true, false);

    public enum ChanceMode {
        /** 使用等级衰减后的基础成功率 */
        BASE,
        /** 使用固定成功率 */
        FIXED,
        /** 基础成功率按配置乘数降低（鸩石碎片） */
        HALF,
        /** 基础成功率按配置乘数提升（灵白金粒） */
        MULTIPLY
    }

    private final ChanceMode chanceMode;
    private final int levels;
    private final boolean resetsOnFailure;
    private final boolean critical;

    EnhancementMaterial(ChanceMode chanceMode, int levels, boolean resetsOnFailure, boolean critical) {
        this.chanceMode = chanceMode;
        this.levels = levels;
        this.resetsOnFailure = resetsOnFailure;
        this.critical = critical;
    }

    public ChanceMode getChanceMode() {
        return chanceMode;
    }

    /** 成功后提升的基础等级数 */
    public int getLevels() {
        return levels;
    }

    /** 失败后是否直接归零 */
    public boolean resetsOnFailure() {
        return resetsOnFailure;
    }

    /** 成功后是否触发暴击额外等级 */
    public boolean isCritical() {
        return critical;
    }

    /** 固定成功率（仅 FIXED 模式使用） */
    public double getFixedChance() {
        EnhancementConfig.Config config = EnhancementConfig.CONFIG;
        return switch (this) {
            case INKINESS_GOLD_NUGGET -> config.inkinessGoldNuggetChance.get();
            case BROKEN_GOLD_NUGGET -> config.brokenGoldNuggetChance.get();
            default -> 1.0D;
        };
    }

    /** 成功率乘数（HALF / MULTIPLY 模式使用） */
    public double getChanceMultiplier() {
        EnhancementConfig.Config config = EnhancementConfig.CONFIG;
        return switch (this) {
            case ZHEN_NUGGET -> config.zhenNuggetChanceMultiplier.get();
            case WHITE_GOLD_NUGGET -> config.whiteGoldNuggetChanceMultiplier.get();
            default -> 1.0D;
        };
    }

    public boolean matches(ItemStack stack) {
        return switch (this) {
            case DIAMOND -> stack.is(Items.DIAMOND);
            case NETHERITE_SCRAP -> stack.is(Items.NETHERITE_SCRAP);
            case INKINESS_GOLD_NUGGET -> stack.is(ModCommonItems.INKINESS_GOLD.getNugget());
            case WHITE_GOLD_NUGGET -> stack.is(ModCommonItems.WHITE_GOLD.getNugget());
            case ZHEN_NUGGET -> stack.is(ModCommonItems.ZHEN.getNugget());
            case BROKEN_GOLD_NUGGET -> stack.is(ModCommonItems.BROKEN_GOLD.getNugget());
        };
    }

    /** 依据物品堆判断材料，无法识别时返回 null */
    public static EnhancementMaterial byStack(ItemStack stack) {
        if (stack.isEmpty()) {
            return null;
        }
        for (EnhancementMaterial material : values()) {
            if (material.matches(stack)) {
                return material;
            }
        }
        return null;
    }
}
