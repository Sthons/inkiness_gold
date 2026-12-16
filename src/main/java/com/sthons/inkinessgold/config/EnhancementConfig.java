package com.sthons.inkinessgold.config;

import net.minecraftforge.common.ForgeConfigSpec;
import org.apache.commons.lang3.tuple.Pair;

import java.util.Arrays;
import java.util.List;

/**
 * 强化系统配置。
 * <p>
 * 所有数值均可在 config/inkinessgold-common.toml 中调整，方便调整难度，
 * 强化等级本身没有上限，靠成功率指数衰减形成软上限。
 */
public class EnhancementConfig {
    public static final ForgeConfigSpec CONFIG_SPEC;
    public static final Config CONFIG;

    static {
        final Pair<Config, ForgeConfigSpec> specPair = new ForgeConfigSpec.Builder().configure(Config::new);
        CONFIG_SPEC = specPair.getRight();
        CONFIG = specPair.getLeft();
    }

    public static class Config {
        /* 成功率 */
        public final ForgeConfigSpec.DoubleValue baseChance;
        public final ForgeConfigSpec.DoubleValue chanceDecay;
        public final ForgeConfigSpec.DoubleValue minChance;
        public final ForgeConfigSpec.DoubleValue maxChance;

        /* 材料 */
        public final ForgeConfigSpec.IntValue diamondLevels;
        public final ForgeConfigSpec.IntValue netheriteLevels;
        public final ForgeConfigSpec.DoubleValue zhenNuggetChanceMultiplier;
        public final ForgeConfigSpec.DoubleValue whiteGoldNuggetChanceMultiplier;
        public final ForgeConfigSpec.DoubleValue brokenGoldNuggetChance;
        public final ForgeConfigSpec.DoubleValue inkinessGoldNuggetChance;
        public final ForgeConfigSpec.ConfigValue<List<? extends Integer>> zhenNuggetCritWeights;

        /* 失败惩罚 */
        public final ForgeConfigSpec.ConfigValue<List<? extends Integer>> penaltyWeights;

        /* 能力槽 */
        public final ForgeConfigSpec.IntValue abilitySlotLevels;

        /* 材料单位系数 S */
        public final ForgeConfigSpec.DoubleValue unitBase;
        public final ForgeConfigSpec.DoubleValue unitCoefficient;
        public final ForgeConfigSpec.DoubleValue unitMin;
        public final ForgeConfigSpec.DoubleValue unitMax;

        /* 属性每级数值（工具） */
        public final ForgeConfigSpec.DoubleValue miningSpeed;
        public final ForgeConfigSpec.DoubleValue durability;
        public final ForgeConfigSpec.DoubleValue attackDamage;
        public final ForgeConfigSpec.DoubleValue attackSpeed;
        /* 属性每级数值（武器） */
        public final ForgeConfigSpec.DoubleValue critDamage;
        /* 属性每级数值（护甲） */
        public final ForgeConfigSpec.DoubleValue armor;
        public final ForgeConfigSpec.DoubleValue armorToughness;
        public final ForgeConfigSpec.DoubleValue knockbackResistance;
        /* 属性每级数值（其他） */
        public final ForgeConfigSpec.DoubleValue projectileDamage;
        public final ForgeConfigSpec.DoubleValue drawSpeed;
        public final ForgeConfigSpec.DoubleValue velocity;

        public Config(ForgeConfigSpec.Builder builder) {
            builder.comment("强化系统配置", "Enhancement system configuration").push("enhancement");

            builder.comment("成功率：等级 L 的基础成功率 = clamp(baseChance * chanceDecay^L, minChance, maxChance)")
                    .push("chance");
            baseChance = builder.defineInRange("baseChance", 0.90D, 0.0D, 1.0D);
            chanceDecay = builder.defineInRange("chanceDecay", 0.90D, 0.01D, 1.0D);
            minChance = builder.defineInRange("minChance", 0.05D, 0.0D, 1.0D);
            maxChance = builder.defineInRange("maxChance", 0.95D, 0.0D, 1.0D);
            builder.pop();

            builder.comment("强化材料").push("material");
            diamondLevels = builder.comment("钻石：成功后提升的强化等级")
                    .defineInRange("diamondLevels", 1, 1, 100);
            netheriteLevels = builder.comment("下界合金碎片：成功后提升的强化等级")
                    .defineInRange("netheriteLevels", 2, 1, 100);
            inkinessGoldNuggetChance = builder.comment("玄金粒：固定成功率")
                    .defineInRange("inkinessGoldNuggetChance", 0.75D, 0.0D, 1.0D);
            whiteGoldNuggetChanceMultiplier = builder.comment("灵白金粒：成功率乘数")
                    .defineInRange("whiteGoldNuggetChanceMultiplier", 1.2D, 0.0D, 10.0D);
            zhenNuggetChanceMultiplier = builder.comment("鸩石碎片：成功率乘数（减半填 0.5）")
                    .defineInRange("zhenNuggetChanceMultiplier", 0.5D, 0.0D, 10.0D);
            brokenGoldNuggetChance = builder.comment("碎灵金粒：固定成功率")
                    .defineInRange("brokenGoldNuggetChance", 0.5D, 0.0D, 1.0D);
            zhenNuggetCritWeights = builder.comment("鸩石碎片暴击权重：依次对应额外 +1、+2、+3、+4、+5 级")
                    .defineList("zhenNuggetCritWeights", Arrays.asList(50, 25, 15, 8, 2),
                            o -> o instanceof Integer i && i >= 0);
            builder.pop();

            builder.comment("失败惩罚：按权重抽取扣除等级，依次对应 -1、-2、-3 级")
                    .push("penalty");
            penaltyWeights = builder.defineList("penaltyWeights", Arrays.asList(70, 28, 2),
                    o -> o instanceof Integer i && i >= 0);
            builder.pop();

            abilitySlotLevels = builder.comment("强化等级每提升 N 级额外获得 1 个能力槽")
                    .defineInRange("abilitySlotLevels", 3, 1, 1000);

            builder.comment("材料单位系数：S = clamp(unitBase + unitCoefficient * 全部部件材料单位之和, unitMin, unitMax)")
                    .push("scale");
            unitBase = builder.defineInRange("unitBase", 0.0D, 0.0D, 100.0D);
            unitCoefficient = builder.defineInRange("unitCoefficient", 0.2D, 0.0D, 10.0D);
            unitMin = builder.defineInRange("unitMin", 0.2D, 0.0D, 100.0D);
            unitMax = builder.defineInRange("unitMax", 5.0D, 0.0D, 1000.0D);
            builder.pop();

            builder.comment("属性每级数值（最终数值 = 每级数值 * S * 本次提升等级数）")
                    .push("attribute");
            miningSpeed = builder.comment("采掘速度（百分比）").defineInRange("miningSpeed", 0.03D, 0.0D, 100.0D);
            durability = builder.comment("最大耐久（百分比）").defineInRange("durability", 0.04D, 0.0D, 100.0D);
            attackDamage = builder.comment("攻击伤害（固定值）").defineInRange("attackDamage", 0.4D, 0.0D, 1000.0D);
            attackSpeed = builder.comment("攻击速度（百分比）").defineInRange("attackSpeed", 0.02D, 0.0D, 100.0D);
            critDamage = builder.comment("暴击伤害（固定值，仅暴击时生效）").defineInRange("critDamage", 0.6D, 0.0D, 1000.0D);
            armor = builder.comment("护甲值（固定值）").defineInRange("armor", 0.3D, 0.0D, 1000.0D);
            armorToughness = builder.comment("盔甲韧性（固定值）").defineInRange("armorToughness", 0.25D, 0.0D, 1000.0D);
            knockbackResistance = builder.comment("击退抗性（百分比）").defineInRange("knockbackResistance", 0.01D, 0.0D, 1.0D);
            projectileDamage = builder.comment("弹射伤害（固定值）").defineInRange("projectileDamage", 0.4D, 0.0D, 1000.0D);
            drawSpeed = builder.comment("拉弓速度（百分比）").defineInRange("drawSpeed", 0.03D, 0.0D, 100.0D);
            velocity = builder.comment("初速度（百分比）").defineInRange("velocity", 0.02D, 0.0D, 100.0D);
            builder.pop();

            builder.pop();
        }
    }

    /** 读取整型列表配置（避免使用方重复处理通配符） */
    public static int[] readWeights(ForgeConfigSpec.ConfigValue<List<? extends Integer>> value) {
        List<? extends Integer> list = value.get();
        int[] weights = new int[list.size()];
        for (int i = 0; i < weights.length; i++) {
            Integer weight = list.get(i);
            weights[i] = weight == null ? 0 : Math.max(0, weight);
        }
        return weights;
    }
}
