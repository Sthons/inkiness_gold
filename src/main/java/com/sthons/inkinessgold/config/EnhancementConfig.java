package com.sthons.inkinessgold.config;

import net.minecraftforge.common.ForgeConfigSpec;
import org.apache.commons.lang3.tuple.Pair;

import java.util.Arrays;
import java.util.List;

/**
 * 强化系统配置（配置文件：config/inkinessgold-enhancement.toml）。
 * <p>
 * 所有数值均可在配置文件中调整，方便调整难度；
 * 强化等级本身没有硬上限，靠成功率指数衰减形成软上限。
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

        /* 强化获得的槽位 */
        public final ForgeConfigSpec.IntValue upgradeSlotStartLevel;
        public final ForgeConfigSpec.IntValue upgradeSlotInterval;
        public final ForgeConfigSpec.IntValue defenseSlotStartLevel;
        public final ForgeConfigSpec.IntValue defenseSlotInterval;
        public final ForgeConfigSpec.IntValue abilitySlotStartLevel;
        public final ForgeConfigSpec.IntValue abilitySlotInterval;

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
            builder.comment(
                            "强化系统配置（强化台与强化属性） / Enhancement system configuration",
                            "强化等级无硬上限，通过成功率的指数衰减形成软上限；",
                            "强化成功后可三选一获得属性，属性数值 = 每级数值 × S × 本次强化提升的等级数。",
                            "Enhancement level has no hard cap; an exponentially decaying success rate creates a soft cap.",
                            "Each success offers a choice of three attributes; value = per-level value × S × levels gained.")
                    .push("enhancement");

            builder.comment(
                            "成功率：等级 L 的基础成功率 = clamp(baseChance × chanceDecay^L, minChance, maxChance)",
                            "其中 L 为强化前工具当前的强化等级",
                            "Success rate: base chance at level L = clamp(baseChance × chanceDecay^L, minChance, maxChance),",
                            "where L is the tool's enhancement level before enhancing")
                    .push("chance");
            baseChance = builder.comment(
                            "0 级时的基础成功率，范围 0.0 ~ 1.0，默认 0.90",
                            "Base success chance at level 0, range 0.0 ~ 1.0, default 0.90")
                    .defineInRange("baseChance", 0.90D, 0.0D, 1.0D);
            chanceDecay = builder.comment(
                            "每提升 1 级成功率的衰减乘数，范围 0.01 ~ 1.0，默认 0.90",
                            "Success chance multiplier applied per level, range 0.01 ~ 1.0, default 0.90")
                    .defineInRange("chanceDecay", 0.90D, 0.01D, 1.0D);
            minChance = builder.comment(
                            "成功率下限，范围 0.0 ~ 1.0，默认 0.05",
                            "Minimum success chance, range 0.0 ~ 1.0, default 0.05")
                    .defineInRange("minChance", 0.05D, 0.0D, 1.0D);
            maxChance = builder.comment(
                            "成功率上限，范围 0.0 ~ 1.0，默认 0.95",
                            "Maximum success chance, range 0.0 ~ 1.0, default 0.95")
                    .defineInRange("maxChance", 0.95D, 0.0D, 1.0D);
            builder.pop();

            builder.comment(
                            "强化材料：每次点击强化消耗 1 份材料，无论成功或失败都会消耗",
                            "Enhancement materials: each enhance attempt consumes 1 item, whether it succeeds or fails")
                    .push("material");
            diamondLevels = builder.comment(
                            "钻石：成功后提升的强化等级，范围 1 ~ 100，默认 1",
                            "Diamond: enhancement levels gained on success, range 1 ~ 100, default 1")
                    .defineInRange("diamondLevels", 1, 1, 100);
            netheriteLevels = builder.comment(
                            "下界合金碎片：成功后提升的强化等级，范围 1 ~ 100，默认 2",
                            "Netherite scrap: enhancement levels gained on success, range 1 ~ 100, default 2")
                    .defineInRange("netheriteLevels", 2, 1, 100);
            inkinessGoldNuggetChance = builder.comment(
                            "玄金粒：固定成功率，不受等级衰减影响，范围 0.0 ~ 1.0，默认 0.75",
                            "Inkiness gold nugget: fixed success chance, ignores level decay, range 0.0 ~ 1.0, default 0.75")
                    .defineInRange("inkinessGoldNuggetChance", 0.75D, 0.0D, 1.0D);
            whiteGoldNuggetChanceMultiplier = builder.comment(
                            "灵白金粒：在当前基础成功率上乘以该系数（结果不超过 maxChance），范围 0.0 ~ 10.0，默认 1.2",
                            "White gold nugget: multiplies the current base chance (capped by maxChance), range 0.0 ~ 10.0, default 1.2")
                    .defineInRange("whiteGoldNuggetChanceMultiplier", 1.2D, 0.0D, 10.0D);
            zhenNuggetChanceMultiplier = builder.comment(
                            "鸩石碎片：在当前基础成功率上乘以该系数（减半填 0.5），范围 0.0 ~ 10.0，默认 0.5",
                            "Zhen debris: multiplies the current base chance (use 0.5 to halve), range 0.0 ~ 10.0, default 0.5")
                    .defineInRange("zhenNuggetChanceMultiplier", 0.5D, 0.0D, 10.0D);
            brokenGoldNuggetChance = builder.comment(
                            "碎灵金粒：固定成功率（不受等级衰减影响），失败后强化等级归零，范围 0.0 ~ 1.0，默认 0.5",
                            "Broken gold nugget: fixed success chance (ignores level decay), resets level to 0 on failure, range 0.0 ~ 1.0, default 0.5")
                    .defineInRange("brokenGoldNuggetChance", 0.5D, 0.0D, 1.0D);
            zhenNuggetCritWeights = builder.comment(
                            "鸩石碎片暴击额外等级的抽取权重，依次对应额外 +1、+2、+3、+4、+5 级",
                            "Zhen debris critical bonus level weights, corresponding to +1, +2, +3, +4, +5 extra levels",
                            "鸩石碎片基础 +1 级，成功时必定再按权重抽取一次额外等级",
                            "Zhen debris grants +1 level and, on success, always rolls one extra bonus level using these weights",
                            "权重为 0 表示不会抽到该档；权重全为 0 时按 +1 处理",
                            "A weight of 0 disables that tier; if all weights are 0, the bonus is +1",
                            "默认 / Default：[50, 25, 15, 8, 2]")
                    .defineList("zhenNuggetCritWeights", Arrays.asList(50, 25, 15, 8, 2),
                            o -> o instanceof Integer i && i >= 0);
            builder.pop();

            builder.comment(
                            "失败惩罚：普通材料强化失败时按权重抽取扣除的强化等级，依次对应 -1、-2、-3 级",
                            "Failure penalty: on failure with normal materials, rolls levels lost using weights for -1, -2, -3",
                            "权重为 0 表示不会抽到该档；权重全为 0 时按 -1 处理",
                            "A weight of 0 disables that tier; if all weights are 0, the penalty is -1",
                            "碎灵金粒失败不走此惩罚，而是强化等级直接归零",
                            "Broken gold nugget bypasses this penalty and resets the enhancement level to 0 instead")
                    .push("penalty");
            penaltyWeights = builder.comment(
                            "扣除等级的抽取权重，默认 [70, 28, 2]",
                            "Level-loss roll weights, default [70, 28, 2]")
                    .defineList("penaltyWeights", Arrays.asList(70, 28, 2),
                            o -> o instanceof Integer i && i >= 0);
            builder.pop();

            builder.comment(
                            "强化获得的槽位 / Slots gained from enhancement",
                            "达到等级 L 时累计槽位数 = max(0, floor((L - 起始等级) / 间隔))",
                            "默认：升级槽 起始 0、间隔 6（6/12/18… 级各 1 个）；防御槽 起始 3、间隔 6（9/15/21… 级各 1 个）；",
                            "      能力槽 起始 0、间隔 9（9/18/27… 级各 1 个）",
                            "起始等级为计数基准，等级未达到 起始等级 + 间隔 时不会获得该槽位",
                            "强化等级下降或归零不会回收已获得的槽位；按历史最高等级结算，掉级后重新升回不会重复发放",
                            "Slots at level L = max(0, floor((L - startLevel) / interval))",
                            "Defaults: upgrade start 0 interval 6 (levels 6/12/18...); defense start 3 interval 6 (levels 9/15/21...);",
                            "          ability start 0 interval 9 (levels 9/18/27...)",
                            "startLevel is the base offset; no slot is granted until level reaches startLevel + interval",
                            "Lowering or resetting the level does not remove slots; settled by historical max level so re-leveling never grants twice")
                    .push("slots");
            upgradeSlotStartLevel = builder.comment(
                            "升级槽起始等级，范围 0 ~ 100000，默认 0",
                            "Upgrade slot start level, range 0 ~ 100000, default 0")
                    .defineInRange("upgradeStartLevel", 0, 0, 100000);
            upgradeSlotInterval = builder.comment(
                            "每强化多少级获得 1 个升级槽，范围 1 ~ 100000，默认 6",
                            "Enhancement levels per upgrade slot, range 1 ~ 100000, default 6")
                    .defineInRange("upgradeInterval", 6, 1, 100000);
            defenseSlotStartLevel = builder.comment(
                            "防御槽起始等级，范围 0 ~ 100000，默认 3",
                            "Defense slot start level, range 0 ~ 100000, default 3")
                    .defineInRange("defenseStartLevel", 3, 0, 100000);
            defenseSlotInterval = builder.comment(
                            "每强化多少级获得 1 个防御槽，范围 1 ~ 100000，默认 6",
                            "Enhancement levels per defense slot, range 1 ~ 100000, default 6")
                    .defineInRange("defenseInterval", 6, 1, 100000);
            abilitySlotStartLevel = builder.comment(
                            "能力槽起始等级，范围 0 ~ 100000，默认 0",
                            "Ability slot start level, range 0 ~ 100000, default 0")
                    .defineInRange("abilityStartLevel", 0, 0, 100000);
            abilitySlotInterval = builder.comment(
                            "每强化多少级获得 1 个能力槽，范围 1 ~ 100000，默认 9",
                            "Enhancement levels per ability slot, range 1 ~ 100000, default 9")
                    .defineInRange("abilityInterval", 9, 1, 100000);
            builder.pop();

            builder.comment(
                            "材料单位系数：S = clamp(unitBase + unitCoefficient × 全部部件材料单位之和, unitMin, unitMax)",
                            "部件材料单位由工具各部件材料决定；S 会乘到全部强化属性数值上",
                            "Material scale: S = clamp(unitBase + unitCoefficient × sum of all part material units, unitMin, unitMax)",
                            "Part units depend on tool part materials; S multiplies every enhancement attribute value")
                    .push("scale");
            unitBase = builder.comment(
                            "公式常数项，范围 0.0 ~ 100.0，默认 0.0",
                            "Constant term of the formula, range 0.0 ~ 100.0, default 0.0")
                    .defineInRange("unitBase", 0.0D, 0.0D, 100.0D);
            unitCoefficient = builder.comment(
                            "每 1 点材料单位折算的系数，范围 0.0 ~ 10.0，默认 0.2",
                            "Coefficient per material unit, range 0.0 ~ 10.0, default 0.2")
                    .defineInRange("unitCoefficient", 0.2D, 0.0D, 10.0D);
            unitMin = builder.comment(
                            "S 的下限，范围 0.0 ~ 100.0，默认 0.2",
                            "Minimum value of S, range 0.0 ~ 100.0, default 0.2")
                    .defineInRange("unitMin", 0.2D, 0.0D, 100.0D);
            unitMax = builder.comment(
                            "S 的上限，范围 0.0 ~ 1000.0，默认 5.0",
                            "Maximum value of S, range 0.0 ~ 1000.0, default 5.0")
                    .defineInRange("unitMax", 5.0D, 0.0D, 1000.0D);
            builder.pop();

            builder.comment(
                            "强化属性每级数值",
                            "最终数值 = 每级数值 × S（材料单位系数）× 本次强化提升的等级数",
                            "百分比类属性填写小数，例如 0.03 表示 3%",
                            "Enhancement attribute values per level",
                            "Final value = per-level value × S (material scale) × levels gained",
                            "Percentage attributes use decimals, e.g. 0.03 means 3%")
                    .push("attribute");
            miningSpeed = builder.comment(
                            "采掘速度（百分比/级），范围 0.0 ~ 100.0，默认 0.03",
                            "Mining speed (percentage per level), range 0.0 ~ 100.0, default 0.03")
                    .defineInRange("miningSpeed", 0.03D, 0.0D, 100.0D);
            durability = builder.comment(
                            "最大耐久（百分比/级），范围 0.0 ~ 100.0，默认 0.04",
                            "Max durability (percentage per level), range 0.0 ~ 100.0, default 0.04")
                    .defineInRange("durability", 0.04D, 0.0D, 100.0D);
            attackDamage = builder.comment(
                            "攻击伤害（固定值/级），范围 0.0 ~ 1000.0，默认 0.4",
                            "Attack damage (flat per level), range 0.0 ~ 1000.0, default 0.4")
                    .defineInRange("attackDamage", 0.4D, 0.0D, 1000.0D);
            attackSpeed = builder.comment(
                            "攻击速度（百分比/级），范围 0.0 ~ 100.0，默认 0.02",
                            "Attack speed (percentage per level), range 0.0 ~ 100.0, default 0.02")
                    .defineInRange("attackSpeed", 0.02D, 0.0D, 100.0D);
            critDamage = builder.comment(
                            "暴击伤害（固定值/级，仅暴击时追加），范围 0.0 ~ 1000.0，默认 0.6",
                            "Critical damage (flat per level, only applied on critical hits), range 0.0 ~ 1000.0, default 0.6")
                    .defineInRange("critDamage", 0.6D, 0.0D, 1000.0D);
            armor = builder.comment(
                            "护甲值（固定值/级），范围 0.0 ~ 1000.0，默认 0.3",
                            "Armor (flat per level), range 0.0 ~ 1000.0, default 0.3")
                    .defineInRange("armor", 0.3D, 0.0D, 1000.0D);
            armorToughness = builder.comment(
                            "盔甲韧性（固定值/级），范围 0.0 ~ 1000.0，默认 0.25",
                            "Armor toughness (flat per level), range 0.0 ~ 1000.0, default 0.25")
                    .defineInRange("armorToughness", 0.25D, 0.0D, 1000.0D);
            knockbackResistance = builder.comment(
                            "击退抗性（百分比/级，0.01 即 1%），范围 0.0 ~ 1.0，默认 0.01",
                            "Knockback resistance (percentage per level, 0.01 = 1%), range 0.0 ~ 1.0, default 0.01")
                    .defineInRange("knockbackResistance", 0.01D, 0.0D, 1.0D);
            projectileDamage = builder.comment(
                            "弹射伤害（固定值/级），范围 0.0 ~ 1000.0，默认 0.4",
                            "Projectile damage (flat per level), range 0.0 ~ 1000.0, default 0.4")
                    .defineInRange("projectileDamage", 0.4D, 0.0D, 1000.0D);
            drawSpeed = builder.comment(
                            "拉弓速度（百分比/级），范围 0.0 ~ 100.0，默认 0.03",
                            "Draw speed (percentage per level), range 0.0 ~ 100.0, default 0.03")
                    .defineInRange("drawSpeed", 0.03D, 0.0D, 100.0D);
            velocity = builder.comment(
                            "初速度（百分比/级），范围 0.0 ~ 100.0，默认 0.02",
                            "Velocity (percentage per level), range 0.0 ~ 100.0, default 0.02")
                    .defineInRange("velocity", 0.02D, 0.0D, 100.0D);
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
