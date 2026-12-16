package com.sthons.inkinessgold.config;
import net.minecraftforge.common.ForgeConfigSpec;
import org.apache.commons.lang3.tuple.Pair;

import java.util.Arrays;
import java.util.List;

/**
 * 强化词条（modifier）通用配置（配置文件：config/inkinessgold-common.toml）。
 * <p>
 * 包含覆军传导钩子黑名单，以及制衡、王道护甲等词条的临时生命值上限。
 */
public class ModifierConfig {
    public static final ForgeConfigSpec CONFIG_SPEC;
    public static final Config CONFIG;

    static {
        final Pair<Config, ForgeConfigSpec> specPair = new ForgeConfigSpec.Builder().configure(Config::new);
        CONFIG_SPEC = specPair.getRight();
        CONFIG = specPair.getLeft();
    }

    public static class Config {
        public final ForgeConfigSpec.ConfigValue<List<? extends String>> transmissionMeleeHookBlacklist;
        
        // Modifier value limiter configuration
        public final ForgeConfigSpec.BooleanValue balanceHasMaxTempHealth;
        public final ForgeConfigSpec.IntValue balanceMaxTempHealth;
        public final ForgeConfigSpec.IntValue armorKinglyWayMaxTempHealth;

        public Config(ForgeConfigSpec.Builder builder) {
            builder.comment(
                            "词条钩子配置 / Modifier hook configuration",
                            "覆军（ArmyDestroyer）传导伤害时，会对其他被标记目标触发近战命中钩子；",
                            "此处配置不参与该次传导触发的词条类（防止重复触发或异常嵌套）。",
                            "When Army Destroyer transmits damage to other marked targets, it triggers melee hit hooks on them;",
                            "modifier classes listed here are skipped during that transmission to avoid duplicate or nested triggers.")
                    .push("hooks");

            transmissionMeleeHookBlacklist = builder
                .comment(
                        "覆军传导时排除的近战钩子词条类名列表（全限定类名）",
                        "Modifier classes excluded from melee hit hooks during Army Destroyer transmission (fully qualified names)",
                        "格式 / Format：包名.类名，例如 / e.g. \"com.sthons.inkinessgold.modifier.default_modifier.MarkModifier\"",
                        "默认包含制衡（BalanceModifier），避免传导时重复叠加临时生命值",
                        "Defaults to BalanceModifier to avoid stacking temporary health again during transmission",
                        "注意：MarkModifier 为硬编码黑名单，无需也不建议重复填写",
                        "Note: MarkModifier is hardcoded and does not need to be listed",
                        "该列表仅在游戏启动时加载一次，填写错误会在日志告警并忽略，修改后需要重启游戏",
                        "Loaded once at game startup; invalid entries are logged and ignored; restart the game after editing")
                .defineList("transmissionMeleeHookBlacklist",
                           Arrays.asList("com.sthons.inkinessgold.modifier.default_modifier.BalanceModifier"),
                           o -> o instanceof String);

            builder.pop();
            
            builder.comment(
                            "词条数值上限配置 / Modifier value limiter",
                            "用于限制制衡、王道护甲等词条单次触发可获得的临时生命值（伤害吸收）",
                            "Limits the temporary health (absorption) gained per trigger by Balance and Armor Kingly Way")
                    .push("value_limiter");
            
            balanceHasMaxTempHealth = builder
                .comment(
                        "制衡词条单次触发是否有临时生命值上限",
                        "Whether Balance has a maximum temporary health cap per trigger",
                        "开启：单次获得的临时生命值不超过 balanceMaxTempHealth",
                        "true: temporary health gained per trigger is capped at balanceMaxTempHealth",
                        "关闭：不设上限（仍保留每次至少 +1 的最低值）",
                        "false: no upper cap (still grants at least +1 per trigger)")
                .define("balanceHasMaxTempHealth", true);
                
            balanceMaxTempHealth = builder
                .comment(
                        "制衡词条单次触发最多可获得的临时生命值，范围 1 ~ 10000，默认 20",
                        "Maximum temporary health Balance can gain per trigger, range 1 ~ 10000, default 20",
                        "仅在 balanceHasMaxTempHealth=true 时生效；实际获得量 = clamp(造成伤害 × 2.5% × 词条等级, 1, 本值)",
                        "Only used when balanceHasMaxTempHealth=true;",
                        "actual gain = clamp(damage dealt × 2.5% × modifier level, 1, this value)")
                .defineInRange("balanceMaxTempHealth", 20, 1, 10000);
                
            armorKinglyWayMaxTempHealth = builder
                .comment(
                        "王道护甲（ArmorKinglyWay）词条单次触发最多可获得的临时生命值，范围 1 ~ 10000，默认 2",
                        "Maximum temporary health Armor Kingly Way can gain per trigger, range 1 ~ 10000, default 2",
                        "实际获得量 = clamp(受到伤害 × 2.5% × 词条等级, 1, 本值)",
                        "actual gain = clamp(damage taken × 2.5% × modifier level, 1, this value)")
                .defineInRange("armorKinglyWayMaxTempHealth", 2, 1, 10000);
            
            builder.pop();
        }
    }
}