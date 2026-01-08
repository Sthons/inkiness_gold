package com.sthons.inkinessgold.config;
import net.minecraftforge.common.ForgeConfigSpec;
import org.apache.commons.lang3.tuple.Pair;

import java.util.Arrays;
import java.util.List;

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
            builder.comment("Modifier Hook Configuration").push("hooks");

            transmissionMeleeHookBlacklist = builder
                .comment("List of 'transmission' modifier classes excluded from melee hit hooks",
                         "Format: full.class.path.of.Modifier",
                         "Format: com.sthons.inkinessgold.modifier.default_modifier.MarkModifier"
                        )
                .defineList("transmissionMeleeHookBlacklist",
                           Arrays.asList("com.sthons.inkinessgold.modifier.default_modifier.BalanceModifier"),
                           o -> o instanceof String);

            builder.pop();
            
            // Modifier value limiter configuration
            builder.comment("Modifier value limiter Configuration").push("value_limiter");
            
            balanceHasMaxTempHealth = builder
                .comment("Whether balance modifier has a maximum temporary health limit per activation")
                .define("balanceHasMaxTempHealth", true);
                
            balanceMaxTempHealth = builder
                .comment("Maximum temporary health that balance modifier can gain per activation")
                .defineInRange("balanceMaxTempHealth", 20, 1, 10000);
                
            armorKinglyWayMaxTempHealth = builder
                .comment("Maximum temporary health that armorKingly modifier can gain per activation")
                .defineInRange("armorKinglyWayMaxTempHealth", 2, 1, 10000);
            
            builder.pop();
        }
    }
}