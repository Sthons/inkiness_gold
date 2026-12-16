package com.sthons.inkinessgold.modifier.default_modifier;

import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.build.ToolStatsModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.nbt.IToolContext;
import slimeknights.tconstruct.library.tools.stat.ModifierStatsBuilder;
import slimeknights.tconstruct.library.tools.stat.ToolStats;

/**
 * 淬炼：消耗升级槽，提升攻击伤害与采掘速度。
 */
public class InkinessTemperingModifier extends Modifier implements ToolStatsModifierHook {

    private static final float ATTACK_DAMAGE_PER_LEVEL = 1.5F;
    private static final float MINING_SPEED_PER_LEVEL = 0.10F;

    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        super.registerHooks(hookBuilder);
        hookBuilder.addHook(this, ModifierHooks.TOOL_STATS);
    }

    @Override
    public void addToolStats(IToolContext context, ModifierEntry modifier, ModifierStatsBuilder builder) {
        int level = modifier.getLevel();
        ToolStats.ATTACK_DAMAGE.add(builder, ATTACK_DAMAGE_PER_LEVEL * level);
        ToolStats.MINING_SPEED.percent(builder, MINING_SPEED_PER_LEVEL * level);
    }
}
