package com.sthons.inkinessgold.core.config;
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

        public Config(ForgeConfigSpec.Builder builder) {
            builder.comment("Modifier Hook Configuration").push("hooks");

            transmissionMeleeHookBlacklist = builder
                .comment("List of 'transmission' modifier classes excluded from melee hit hooks",
                         "Format: full.class.path.of.Modifier",
                         "Format: com.sthons.inkinessgold.core.modifier.default_modifier.MarkModifier"
                        )
                .defineList("transmissionMeleeHookBlacklist",
                           Arrays.asList(),
                           o -> o instanceof String);

            builder.pop();
        }
    }
}
