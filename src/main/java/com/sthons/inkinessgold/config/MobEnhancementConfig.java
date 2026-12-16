package com.sthons.inkinessgold.config;

import net.minecraftforge.common.ForgeConfigSpec;
import org.apache.commons.lang3.tuple.Pair;

import java.util.List;

/**
 * 生物装备赋予配置（配置文件：config/inkinessgold-mob-enhancement.toml）。
 * <p>
 * 敌对生物生成时按概率穿上带强化等级、随机属性与随机耐久的匠魂装备，
 * 名称追加“·N阶”，击杀玩家时播报，死亡时每件装备独立判定掉落。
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
        public final ForgeConfigSpec.ConfigValue<List<? extends String>> entityFilter;
        public final ForgeConfigSpec.BooleanValue bridgeThirdPartyWeapons;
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
            builder.comment(
                            "生物装备赋予（强化生物） / Enhanced mob equipment",
                            "敌对生物生成时按概率穿上带强化等级、随机属性与随机耐久的匠魂装备，名称追加“·N阶”，",
                            "击杀玩家时播报，死亡时每件装备独立判定掉落。",
                            "Hostile mobs may spawn with Tinkers' armor and weapons carrying a random enhancement tier,",
                            "random attributes and random durability. Names gain a tier suffix, kills on players are broadcast,",
                            "and each gear piece rolls an independent drop chance on death.")
                    .push("mob_equipment");

            enabled = builder.comment(
                            "总开关：是否启用生物装备赋予",
                            "Master switch: enable enhanced mob equipment",
                            "关闭后不再为新生成的生物赋予强化装备，已存在的强化生物保留原状",
                            "When disabled, newly spawned mobs keep vanilla equipment; existing enhanced mobs remain unchanged")
                    .define("enabled", true);
            spawnChance = builder.comment(
                            "生成时获得强化装备的概率，范围 0.0 ~ 1.0，默认 0.10（10%）",
                            "Chance for a mob to receive enhanced equipment on spawn, range 0.0 ~ 1.0, default 0.10",
                            "仅在 enabled=true 且通过 onlyMonsters 与 entityFilter 过滤后才会抽取",
                            "Only rolled when enabled=true and the mob passes the onlyMonsters and entityFilter checks",
                            "每只生物只判定一次，结果保存在实体持久化数据中，区块重载不会重抽",
                            "Rolled once per mob; the result is stored in entity persistent data, so chunk reloads do not reroll")
                    .defineInRange("spawnChance", 0.10D, 0.0D, 1.0D);
            onlyMonsters = builder.comment(
                            "是否只对敌对生物（net.minecraft.world.entity.monster.Monster）生效",
                            "Restrict automatic equipment to hostile mobs (net.minecraft.world.entity.monster.Monster)",
                            "开启时村民、动物、铁傀儡等非 Monster 生物不会被自动赋予装备",
                            "When enabled, villagers, animals, iron golems and other non-Monster mobs are skipped",
                            "GM 法杖（mob_enhancer）不受此项限制",
                            "The GM item (mob_enhancer) ignores this option")
                    .define("onlyMonsters", true);
            entityFilter = builder.comment(
                            "允许出现强化生物变化的生物实体过滤列表，留空 [] 表示不限制（仅受 onlyMonsters 约束）",
                            "Entity type filter for enhanced mobs. Empty [] means no extra restriction (only onlyMonsters applies)",
                            "条目格式 / Entry formats:",
                            "  实体类型 ID / Entity type ID，例如 / e.g. \"minecraft:zombie\"",
                            "  实体类型标签 / Entity type tag，例如 / e.g. \"#minecraft:raiders\"（可使用其他模组添加的标签 / tags from other mods work）",
                            "  通配符 / Wildcard \"*\"，匹配所有实体类型 / matches every entity type",
                            "  以 ! 开头表示排除 / Prefix ! to exclude，例如 / e.g. \"!minecraft:creeper\"",
                            "匹配规则：列表非空时，生物必须命中至少一条正向条目，且不能命中任意排除条目",
                            "Matching: when non-empty, the mob must match at least one include entry and no exclude entry",
                            "只写排除条目（如 [\"!minecraft:creeper\"]）时，表示除被排除者外全部允许",
                            "If only exclude entries are given, everything except the excluded types is allowed",
                            "示例 / Example：[\"minecraft:villager\", \"!minecraft:creeper\"]",
                            "不影响 GM 法杖 forceEquip（仍可强制作用于任意生物）",
                            "Does not affect the GM item forceEquip, which can still target any mob")
                    .defineListAllowEmpty(List.of("entityFilter"), List.of(),
                            o -> o instanceof String s && !s.isBlank());
            bridgeThirdPartyWeapons = builder.comment(
                            "是否桥接第三方赋予的匠魂武器",
                            "Whether to bridge Tinkers' weapons granted by other mods",
                            "开启：任意生物（例如随从 mod 控制、手持匠魂武器的村民）进行直接近战攻击时，也会取消原版结算并改走匠魂 ToolAttackUtil，触发武器附加效果与强化属性",
                            "true: direct melee attacks from any mob holding a Tinkers' weapon are redirected to Tinkers' ToolAttackUtil,",
                            "      triggering weapon modifier effects and enhancement attributes (e.g. villagers armed by follower mods)",
                            "关闭：只有带本模组强化生物标记（inkinessgold:mob_equipped）的生物才会被桥接，第三方 mod 或玩家手动给生物的匠魂武器仅按原版方式结算",
                            "false: only mobs marked by this mod (inkinessgold:mob_equipped) are bridged; weapons granted by other mods or players use vanilla combat",
                            "GM 法杖点过的生物带有该标记，不受关闭影响",
                            "Mobs targeted by the GM item carry that marker, so they are still bridged when false")
                    .define("bridgeThirdPartyWeapons", true);
            armorSlotChance = builder.comment(
                            "每个护甲槽（头/胸/腿/鞋）独立装备强化护甲的概率，范围 0.0 ~ 1.0，默认 1.0",
                            "Chance for each armor slot (head/chest/legs/feet) to receive enhanced armor, range 0.0 ~ 1.0, default 1.0",
                            "默认四件护甲全部装备；GM 法杖强制赋予时忽略此概率并补满全部槽位",
                            "Default 1.0 equips all four pieces; the GM item ignores this chance and fills every slot")
                    .defineInRange("armorSlotChance", 1.0D, 0.0D, 1.0D);
            offhandChance = builder.comment(
                            "副手额外装备一把匠魂武器的概率，范围 0.0 ~ 1.0，默认 0.25",
                            "Chance for a mob to receive an extra Tinkers' weapon in its offhand, range 0.0 ~ 1.0, default 0.25",
                            "主手必定装备一把随机匠魂武器，不受此概率影响；GM 法杖强制赋予时副手必定装备",
                            "The main hand always gets a random Tinkers' weapon regardless of this chance;",
                            "the GM item always equips the offhand as well")
                    .defineInRange("offhandChance", 0.25D, 0.0D, 1.0D);

            builder.comment(
                            "装备耐久：生成时耐久比例 = min + 随机数 × (max - min)",
                            "Equipment durability: durability ratio = min + random × (max - min)",
                            "例如 min=0.25、max=1.0 时，装备耐久在最大耐久的 25% ~ 100% 之间随机",
                            "For example, min=0.25 and max=1.0 gives 25% ~ 100% of max durability")
                    .push("durability");
            durabilityMin = builder.comment(
                            "生成装备的最低耐久比例，范围 0.01 ~ 1.0，默认 0.25",
                            "Minimum durability ratio of generated gear, range 0.01 ~ 1.0, default 0.25")
                    .defineInRange("min", 0.25D, 0.01D, 1.0D);
            durabilityMax = builder.comment(
                            "生成装备的最高耐久比例，范围 0.01 ~ 1.0，默认 1.0（应不小于 min）",
                            "Maximum durability ratio of generated gear, range 0.01 ~ 1.0, default 1.0 (should be >= min)")
                    .defineInRange("max", 1.0D, 0.01D, 1.0D);
            builder.pop();

            builder.comment(
                            "随机属性：每件强化装备会从对应分类（工具/武器/护甲/远程）的属性池中不重复抽取若干条属性，",
                            "属性数值受强化系统配置的每级数值、材料系数 S 与强化等级影响",
                            "Random attributes: each enhanced item picks distinct attributes from its category pool",
                            "(tool / weapon / armor / ranged). Values depend on per-level values, material scale S and tier")
                    .push("attributes");
            attributeCountMin = builder.comment(
                            "每件装备随机属性数量下限，范围 0 ~ 4，默认 1",
                            "Minimum random attribute count per item, range 0 ~ 4, default 1")
                    .defineInRange("min", 1, 0, 4);
            attributeCountMax = builder.comment(
                            "每件装备随机属性数量上限，范围 0 ~ 4，默认 2（实际数量受属性池大小限制）",
                            "Maximum random attribute count per item, range 0 ~ 4, default 2 (capped by pool size)")
                    .defineInRange("max", 2, 0, 4);
            builder.pop();

            builder.comment(
                            "强化等级（实体等阶） / Enhancement tier",
                            "基础上限 = min(baseMax + growthPerDay × 天数, cap)，天数 = 世界时间 / 24000",
                            "实际上限 = 基础上限 × 难度系数（和平难度为 0，即不生成）",
                            "等阶 = ceil(实际上限 × random^curve)，random 为 0 ~ 1 的随机数",
                            "curve 越大越偏向低阶；单件装备等级 = 实体等阶 ± variance，限制在 1 ~ cap",
                            "Base cap = min(baseMax + growthPerDay × days, cap), days = world time / 24000",
                            "Effective cap = base cap × difficulty factor (0 on Peaceful)",
                            "Tier = ceil(effective cap × random^curve), random in [0, 1)",
                            "Higher curve favors lower tiers; per-item tier = mob tier ± variance, clamped to 1 ~ cap")
                    .push("tier");
            baseTierMax = builder.comment(
                            "第 0 天（开服初期）的强化等级上限，默认 10",
                            "Enhancement tier cap on day 0, default 10")
                    .defineInRange("baseMax", 10, 0, 10000);
            tierGrowthPerDay = builder.comment(
                            "每经过 1 个游戏日（24000 刻）提升的强化等级上限，默认 0.15",
                            "Tier cap increase per in-game day (24000 ticks), default 0.15")
                    .defineInRange("growthPerDay", 0.15D, 0.0D, 100.0D);
            tierCap = builder.comment(
                            "强化等级硬上限，同时限制实体等阶与单件装备等级，默认 100",
                            "Hard cap for both mob tier and per-item tier, default 100")
                    .defineInRange("cap", 100, 1, 100000);
            tierCurve = builder.comment(
                            "等阶抽取曲线指数，范围 1.0 ~ 10.0，默认 2.0（1 为线性，越大越偏向低阶）",
                            "Tier roll curve exponent, range 1.0 ~ 10.0, default 2.0 (1 is linear, higher favors low tiers)")
                    .defineInRange("curve", 2.0D, 1.0D, 10.0D);
            easyFactor = builder.comment(
                            "简单难度系数，默认 0.4（难度越高等阶上限越高）",
                            "Easy difficulty factor, default 0.4 (higher difficulty allows higher tier caps)")
                    .defineInRange("easyFactor", 0.4D, 0.0D, 10.0D);
            normalFactor = builder.comment(
                            "普通难度系数，默认 0.7",
                            "Normal difficulty factor, default 0.7")
                    .defineInRange("normalFactor", 0.7D, 0.0D, 10.0D);
            hardFactor = builder.comment(
                            "困难难度系数，默认 1.0",
                            "Hard difficulty factor, default 1.0")
                    .defineInRange("hardFactor", 1.0D, 0.0D, 10.0D);
            tierVariance = builder.comment(
                            "单件装备相对实体等阶的上下浮动范围，范围 0 ~ 100，默认 2（0 表示不浮动）",
                            "Per-item tier variation around the mob tier, range 0 ~ 100, default 2 (0 disables variation)")
                    .defineInRange("variance", 2, 0, 100);
            builder.pop();

            builder.comment(
                            "击杀掉落：强化生物死亡时，六个装备槽中的每件匠魂装备独立判定是否掉落",
                            "掉落概率 = clamp(chance + 实体等阶 × chancePerTier, 0, 1)",
                            "本模组赋予的装备已把原版 dropChance 设为 0，不会与原版掉落重复",
                            "Drops on death: each of the six Tinkers' gear slots rolls independently",
                            "Drop chance = clamp(chance + mob tier × chancePerTier, 0, 1)",
                            "Gear granted by this mod has vanilla dropChance set to 0, so it never drops twice")
                    .push("drops");
            dropChance = builder.comment(
                            "每件装备独立的掉落基础概率，范围 0.0 ~ 1.0，默认 0.20（20%）",
                            "Base drop chance per gear piece, range 0.0 ~ 1.0, default 0.20")
                    .defineInRange("chance", 0.20D, 0.0D, 1.0D);
            dropChancePerTier = builder.comment(
                            "实体每 1 阶额外增加的掉落概率，范围 0.0 ~ 1.0，默认 0.0（不增加）",
                            "Extra drop chance per mob tier, range 0.0 ~ 1.0, default 0.0 (no bonus)")
                    .defineInRange("chancePerTier", 0.0D, 0.0D, 1.0D);
            builder.pop();

            builder.comment(
                            "击杀玩家播报：强化生物击杀玩家时在聊天栏播报",
                            "示例：僵尸·11阶使用 玄金战争镰刀+11 击杀了 玩家",
                            "等阶取自实体名称记录的等阶；空手击杀时武器名显示为“空手”",
                            "Player kill broadcast: announces when an enhanced mob kills a player",
                            "Example: Zombie · Tier 11 used Inkiness Gold War Scythe+11 to kill Steve",
                            "Tier comes from the mob's name; empty main hand is shown as bare hands")
                    .push("broadcast");
            broadcastEnabled = builder.comment(
                            "是否启用强化生物击杀玩家播报",
                            "Enable the enhanced mob player-kill broadcast")
                    .define("enabled", true);
            broadcastRadius = builder.comment(
                            "播报半径（方块），范围 0 ~ 1024，默认 0（0 表示全服播报）",
                            "Broadcast radius in blocks, range 0 ~ 1024, default 0 (0 = whole server)")
                    .defineInRange("radius", 0, 0, 1024);
            nameVisible = builder.comment(
                            "实体名称（含等阶，如“僵尸·11阶”）是否始终显示在头顶",
                            "Whether the mob name (including tier, e.g. \"Zombie · Tier 11\") is always visible")
                    .define("nameVisible", true);
            builder.pop();

            persistenceRequired = builder.comment(
                            "强化生物是否禁止自然消失（setPersistenceRequired）",
                            "Whether enhanced mobs should never despawn naturally (setPersistenceRequired)",
                            "开启后远离玩家也不会被刷怪机制清除，默认 true",
                            "When enabled, they will not be removed by despawning even when far from players, default true")
                    .define("persistenceRequired", true);

            builder.pop();
        }
    }
}
