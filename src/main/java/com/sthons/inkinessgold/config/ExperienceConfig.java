package com.sthons.inkinessgold.config;

import net.minecraftforge.common.ForgeConfigSpec;
import org.apache.commons.lang3.tuple.Pair;

import java.util.Arrays;
import java.util.List;

/**
 * 经验体系配置（配置文件：config/inkinessgold-experience.toml）。
 * <p>
 * 忆金（Memory Gold）材料自带的三个词条：
 * 1. 经验修复 experience_repair：拾取经验时消耗经验修复带该词条的匠魂装备耐久；
 * 2. 前鉴（经验护盾） experience_shield：玩家穿戴带该词条的护甲受伤时，按伤害量扣除经验抵消伤害；
 * 3. 厚积（经验之击） experience_strike：玩家手持带该词条的武器攻击时，按当前总经验值追加额外伤害（不消耗经验）。
 * <p>
 * 三个词条均由忆金部件自带的材料词条获得，等级由使用忆金部件的数量累加（最高 maxLevel 级）。
 * <p>
 * Config for the experience system (config/inkinessgold-experience.toml).
 * Memory Gold parts carry three material traits:
 * 1. experience_repair: repairs durability of Tinkers' gear when picking up experience;
 * 2. experience_shield: wearing armor with this trait lets players spend experience to absorb damage;
 * 3. experience_strike: weapon trait adding bonus melee damage based on the player's total experience.
 * Trait levels are accumulated from the number of Memory Gold parts (capped at maxLevel).
 */
public class ExperienceConfig {
    public static final ForgeConfigSpec CONFIG_SPEC;
    public static final Config CONFIG;

    static {
        final Pair<Config, ForgeConfigSpec> specPair = new ForgeConfigSpec.Builder().configure(Config::new);
        CONFIG_SPEC = specPair.getRight();
        CONFIG = specPair.getLeft();
    }

    public static class Config {
        public final ForgeConfigSpec.IntValue maxLevel;

        public final ForgeConfigSpec.BooleanValue strikeEnabled;
        public final ForgeConfigSpec.DoubleValue strikeMaxBonus;
        public final ForgeConfigSpec.ConfigValue<List<? extends String>> strikeBracketRates;

        public final ForgeConfigSpec.BooleanValue shieldEnabled;
        public final ForgeConfigSpec.DoubleValue shieldBaseCostPerDamage;
        public final ForgeConfigSpec.DoubleValue shieldCostReductionPerLevel;
        public final ForgeConfigSpec.DoubleValue shieldMinCostPerDamage;

        public final ForgeConfigSpec.BooleanValue repairEnabled;
        public final ForgeConfigSpec.DoubleValue repairDurabilityPerXp;

        public Config(ForgeConfigSpec.Builder builder) {
            builder.comment(
                            "经验体系（忆金材料词条）配置 / Experience system (Memory Gold material traits) configuration",
                            "包含厚积（经验之击）、前鉴（经验护盾）、经验修复三项效果的开关与数值",
                            "Contains switches and values for Experience Strike, Experience Shield and Experience Repair",
                            "修改后通常无需重启游戏，但已穿戴装备的等级由部件数量决定，不会因配置改变而重新计算",
                            "Most values reload without restarting; trait levels come from the number of parts")
                    .push("experience");

            maxLevel = builder.comment(
                            "词条的最高等级，范围 1 ~ 20，默认 5",
                            "Maximum trait level, range 1 ~ 20, default 5",
                            "词条等级 = 工具/护甲上忆金部件的数量（多部件同词条等级相加），超过此值按此值计算",
                            "Trait level equals the count of Memory Gold parts on the item (levels add up), capped at this value",
                            "厚积（经验之击） 5 级时按完整系数结算，低于 5 级按 等级/最高等级 线性缩放",
                            "Experience Strike uses the full curve at level 5 and scales linearly by level/maxLevel below that")
                    .defineInRange("maxLevel", 5, 1, 20);

            builder.comment(
                            "厚积（经验之击）：按当前总经验值追加近战额外伤害，不消耗经验",
                            "Experience Strike: bonus melee damage based on current total experience, without consuming it")
                    .push("experience_strike");

            strikeEnabled = builder.comment(
                            "开关：是否启用厚积（经验之击）",
                            "Enable Experience Strike")
                    .define("enabled", true);

            strikeMaxBonus = builder.comment(
                            "额外伤害上限，默认 -1（无上限）",
                            "Maximum bonus damage, default -1 (unlimited)",
                            "填写 >= 0 的数值时，超出部分会被截断；按等级缩放前先截断曲线值",
                            "Values >= 0 clamp the bonus; the cap is applied before level scaling")
                    .defineInRange("maxBonus", -1.0D, -1.0D, 1000000.0D);

            strikeBracketRates = builder.comment(
                            "分段系数列表（字符串，按经验等级每 10 倍为一个区间累计）",
                            "Piecewise rates (strings), one bracket per 10x level step",
                            "第 1 段：0 ~ 10 级（160 经验），第 2 段：10 ~ 100 级（30970 经验），",
                            "第 3 段：100 ~ 1000 级（4339720 经验），以此类推（使用原版累计经验公式）",
                            "Bracket 1: 0 ~ level 10 (160 XP); bracket 2: level 10 ~ 100 (30970 XP);",
                            "bracket 3: level 100 ~ 1000 (4339720 XP); and so on using vanilla total XP formula",
                            "额外伤害 = 每段经验长度 × 该段系数，累加后再乘以 词条等级/最高等级",
                            "Bonus = sum of (bracket XP length x bracket rate), multiplied by level/maxLevel",
                            "默认值示例：10 级约 3.2、100 级约 34.0、1000 级约 55.5、10000 级约 66.6",
                            "Default examples: level 10 ~ 3.2, level 100 ~ 34.0, level 1000 ~ 55.5, level 10000 ~ 66.6",
                            "列表用尽后，超出部分继续按最后一个系数累加；格式错误会按 0 处理",
                            "After the list ends, the last rate keeps applying; invalid entries count as 0")
                    .defineList("bracketRates",
                            Arrays.asList("0.02", "0.001", "0.000005", "0.000000025", "0.000000000125"),
                            o -> o instanceof String);

            builder.pop();

            builder.comment(
                            "前鉴（经验护盾）：玩家穿戴带该词条的护甲受伤时，按伤害量扣除经验抵消伤害",
                            "Experience Shield: wearing armor with this trait lets players spend XP to absorb damage")
                    .push("experience_shield");

            shieldEnabled = builder.comment(
                            "开关：是否启用前鉴（经验护盾）",
                            "Enable Experience Shield")
                    .define("enabled", true);

            shieldBaseCostPerDamage = builder.comment(
                            "1 级词条抵消 1 点伤害需要扣除的经验点，默认 5.0",
                            "XP cost per point of damage absorbed at level 1, default 5.0",
                            "实际每点伤害所需经验 = max(shieldMinCostPerDamage, shieldBaseCostPerDamage - shieldCostReductionPerLevel x (等级 - 1))",
                            "Actual cost per damage = max(shieldMinCostPerDamage, shieldBaseCostPerDamage - shieldCostReductionPerLevel * (level - 1))")
                    .defineInRange("baseCostPerDamage", 5.0D, 0.0D, 1000.0D);

            shieldCostReductionPerLevel = builder.comment(
                            "每提升 1 级词条，每点伤害扣除的经验减少量，默认 0.75",
                            "XP cost reduction per extra trait level, default 0.75",
                            "1 ~ 5 级对应每点伤害 5.0 / 4.25 / 3.5 / 2.75 / 2.0 点经验",
                            "Levels 1 ~ 5 correspond to 5.0 / 4.25 / 3.5 / 2.75 / 2.0 XP per damage")
                    .defineInRange("costReductionPerLevel", 0.75D, 0.0D, 1000.0D);

            shieldMinCostPerDamage = builder.comment(
                            "每点伤害所需经验的下限，默认 0.5",
                            "Minimum XP cost per point of damage, default 0.5")
                    .defineInRange("minCostPerDamage", 0.5D, 0.0D, 1000.0D);

            builder.pop();

            builder.comment(
                            "经验修复：拾取经验时消耗经验修复带该词条的匠魂装备耐久",
                            "Experience Repair: repair Tinkers' gear durability with experience picked up")
                    .push("experience_repair");

            repairEnabled = builder.comment(
                            "开关：是否启用经验修复",
                            "Enable Experience Repair")
                    .define("enabled", true);

            repairDurabilityPerXp = builder.comment(
                            "每点经验修复的耐久值，默认 2.0（与原版经验修补一致）",
                            "Durability repaired per XP point, default 2.0 (same as vanilla Mending)",
                            "每件装备独立结算，经验不够修满时按剩余经验尽量修复",
                            "Each item is repaired individually; partial XP repairs as much as possible")
                    .defineInRange("durabilityPerXp", 2.0D, 0.0D, 1000.0D);

            builder.pop();

            builder.pop();
        }
    }
}
