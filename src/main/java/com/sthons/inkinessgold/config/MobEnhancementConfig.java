package com.sthons.inkinessgold.config;

import net.minecraftforge.common.ForgeConfigSpec;
import org.apache.commons.lang3.tuple.Pair;

/**
 * 生物装备赋予配置。
 * <p>
 * 强化等级上限随游戏时间增长、并按难度缩放，默认困难模式约 300 天后可刷出 50 阶以上的怪物。
 */
public class MobEnhancementConfig {
    public static final ForgeConfigSpec CONFIG_SPEC;
    public static final Config CONFIG;

    static {
        final Pair<Config, ForgeConfigSpec> specPair = new ForgeConfigSpec.Builder().configure(Config::new);
        CONFIG_SPEC = specPair.getRight();
        CONFIG = specPair.getLeft();
    }

    public static class Config {
        public final ForgeConfigSpec.BooleanValue enabled;
        public final ForgeConfigSpec.DoubleValue spawnChance;
        public final ForgeConfigSpec.BooleanValue onlyMonsters;
        public final ForgeConfigSpec.DoubleValue armorSlotChance;
        public final ForgeConfigSpec.DoubleValue offhandChance;

        public final ForgeConfigSpec.DoubleValue durabilityMin;
        public final ForgeConfigSpec.DoubleValue durabilityMax;
        public final ForgeConfigSpec.IntValue attributeCountMin;
        public final ForgeConfigSpec.IntValue attributeCountMax;

        public final ForgeConfigSpec.IntValue baseTierMax;
        public final ForgeConfigSpec.DoubleValue tierGrowthPerDay;
        public final ForgeConfigSpec.IntValue tierCap;
        public final ForgeConfigSpec.DoubleValue tierCurve;
        public final ForgeConfigSpec.DoubleValue easyFactor;
        public final ForgeConfigSpec.DoubleValue normalFactor;
        public final ForgeConfigSpec.DoubleValue hardFactor;
        public final ForgeConfigSpec.IntValue tierVariance;

        public final ForgeConfigSpec.DoubleValue dropChance;
        public final ForgeConfigSpec.DoubleValue dropChancePerTier;

        public final ForgeConfigSpec.BooleanValue broadcastEnabled;
        public final ForgeConfigSpec.IntValue broadcastRadius;
        public final ForgeConfigSpec.BooleanValue nameVisible;
        public final ForgeConfigSpec.BooleanValue persistenceRequired;

        public Config(ForgeConfigSpec.Builder builder) {
            builder.comment("生物装备赋予", "Enhanced mob equipment").push("mob_equipment");

            enabled = builder.comment("是否启用生物装备赋予")
                    .define("enabled", true);
            spawnChance = builder.comment("敌对生物生成时获得强化装备的概率")
                    .defineInRange("spawnChance", 0.10D, 0.0D, 1.0D);
            onlyMonsters = builder.comment("是否只对敌对生物（Monster）生效")
                    .define("onlyMonsters", true);
            armorSlotChance = builder.comment("每件护甲槽独立装备概率")
                    .defineInRange("armorSlotChance", 1.0D, 0.0D, 1.0D);
            offhandChance = builder.comment("副手额外装备武器的概率")
                    .defineInRange("offhandChance", 0.25D, 0.0D, 1.0D);

            builder.comment("装备耐久").push("durability");
            durabilityMin = builder.comment("最低耐久比例")
                    .defineInRange("min", 0.25D, 0.01D, 1.0D);
            durabilityMax = builder.comment("最高耐久比例")
                    .defineInRange("max", 1.0D, 0.01D, 1.0D);
            builder.pop();

            builder.comment("随机属性").push("attributes");
            attributeCountMin = builder.comment("每件装备随机属性数量下限")
                    .defineInRange("min", 1, 0, 4);
            attributeCountMax = builder.comment("每件装备随机属性数量上限")
                    .defineInRange("max", 2, 0, 4);
            builder.pop();

            builder.comment("强化等级：上限 = min(baseMax + growthPerDay * 天数, cap) * 难度系数")
                    .push("tier");
            baseTierMax = builder.comment("第 0 天的强化等级上限")
                    .defineInRange("baseMax", 10, 0, 10000);
            tierGrowthPerDay = builder.comment("每过一天提升的强化等级上限")
                    .defineInRange("growthPerDay", 0.15D, 0.0D, 100.0D);
            tierCap = builder.comment("强化等级上限上限（硬上限）")
                    .defineInRange("cap", 100, 1, 100000);
            tierCurve = builder.comment("抽取曲线指数：越大越偏向低阶（1 为线性）")
                    .defineInRange("curve", 2.0D, 1.0D, 10.0D);
            easyFactor = builder.comment("简单难度系数")
                    .defineInRange("easyFactor", 0.4D, 0.0D, 10.0D);
            normalFactor = builder.comment("普通难度系数")
                    .defineInRange("normalFactor", 0.7D, 0.0D, 10.0D);
            hardFactor = builder.comment("困难难度系数")
                    .defineInRange("hardFactor", 1.0D, 0.0D, 10.0D);
            tierVariance = builder.comment("单件装备相对实体等阶的上下浮动")
                    .defineInRange("variance", 2, 0, 100);
            builder.pop();

            builder.comment("击杀掉落").push("drops");
            dropChance = builder.comment("每件装备独立掉落基础概率")
                    .defineInRange("chance", 0.20D, 0.0D, 1.0D);
            dropChancePerTier = builder.comment("每 1 阶额外增加的掉落概率（0 为不增加）")
                    .defineInRange("chancePerTier", 0.0D, 0.0D, 1.0D);
            builder.pop();

            builder.comment("击杀玩家播报").push("broadcast");
            broadcastEnabled = builder.comment("是否播报强化生物击杀玩家")
                    .define("enabled", true);
            broadcastRadius = builder.comment("播报半径，0 表示全服播报")
                    .defineInRange("radius", 0, 0, 1024);
            nameVisible = builder.comment("实体名称（含等阶）是否始终显示在头顶")
                    .define("nameVisible", true);
            builder.pop();

            persistenceRequired = builder.comment("强化生物是否禁止自然消失")
                    .define("persistenceRequired", true);

            builder.pop();
        }
    }
}
