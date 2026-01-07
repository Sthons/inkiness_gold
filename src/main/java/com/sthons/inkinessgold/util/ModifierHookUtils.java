package com.sthons.inkinessgold.util;

import com.sthons.inkinessgold.InkinessGoldMod;
import com.sthons.inkinessgold.config.ModifierConfig;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.combat.MeleeHitModifierHook;
import slimeknights.tconstruct.library.module.ModuleHook;
import slimeknights.tconstruct.library.tools.context.ToolAttackContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

import java.util.HashSet;
import java.util.Set;

public class ModifierHookUtils {
    private static final Set<Class<?>> MELEE_HOOK_BLACKLIST = new HashSet<>();

    // 初始化配置
    public static void init() {
        // 加载硬编码黑名单
        try {
            MELEE_HOOK_BLACKLIST.add(Class.forName("com.sthons.inkinessgold.modifier.default_modifier.MarkModifier"));
        } catch (ClassNotFoundException e) {
            InkinessGoldMod.LOGGER.warn("Failed to load hardcoded blacklisted modifier class: com.sthons.inkinessgold.modifier.default_modifier.MarkModifier", e);
        }

        // 加载配置文件的动态黑名单
        ModifierConfig.CONFIG.transmissionMeleeHookBlacklist.get().forEach(className -> {
            try {
                MELEE_HOOK_BLACKLIST.add(Class.forName(className));
            } catch (ClassNotFoundException e) {
                InkinessGoldMod.LOGGER.warn("Failed to load blacklisted modifier class from config: {}", className, e);
            }
        });
    }

    public static <T> void triggerMeleeHitHooks(IToolStackView tool, T currentHook, ModuleHook<T> hookType,
                                              ToolAttackContext context, float damageDealt) {
        tool.getModifiers().forEach(entry -> {
            T hook = entry.getHook(hookType);
            if (shouldTriggerHook(hook, currentHook)) {
                if (hookType == ModifierHooks.MELEE_HIT && hook instanceof MeleeHitModifierHook meleeHook) {
                    meleeHook.afterMeleeHit(tool, entry, context, damageDealt);
                }
            }
        });
    }

    private static <T> boolean shouldTriggerHook(T hook, T currentHook) {
        return hook != null &&
               hook != currentHook &&
               !MELEE_HOOK_BLACKLIST.contains(hook.getClass());
    }

    public static void addToBlacklist(Class<?> hookClass) {
        MELEE_HOOK_BLACKLIST.add(hookClass);
    }
}

