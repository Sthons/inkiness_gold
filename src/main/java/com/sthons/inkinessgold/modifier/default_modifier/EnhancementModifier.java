package com.sthons.inkinessgold.modifier.default_modifier;

import com.sthons.inkinessgold.enhancement.EnhancementAttribute;
import com.sthons.inkinessgold.enhancement.EnhancementHandler;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.TooltipFlag;
import slimeknights.mantle.client.TooltipKey;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.build.ToolStatsModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.combat.MeleeDamageModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.display.TooltipModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.context.ToolAttackContext;
import slimeknights.tconstruct.library.tools.nbt.IToolContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.stat.INumericToolStat;
import slimeknights.tconstruct.library.tools.stat.ModifierStatsBuilder;

import javax.annotation.Nullable;
import java.util.List;

/**
 * 强化 modifier：等级即强化等级，属性加成由持久化 NBT 中的数值提供。
 * <p>
 * 词条提示显示“强化 XXXVIII (38级)”；装备名称的罗马数字等阶后缀由 {@code EnhancementTooltipHandler} 追加。
 */
public class EnhancementModifier extends Modifier
        implements ToolStatsModifierHook, TooltipModifierHook, MeleeDamageModifierHook {

    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        super.registerHooks(hookBuilder);
        hookBuilder.addHook(this, ModifierHooks.TOOL_STATS);
        hookBuilder.addHook(this, ModifierHooks.TOOLTIP);
        hookBuilder.addHook(this, ModifierHooks.MELEE_DAMAGE);
    }

    @Override
    public Component getDisplayName(int level) {
        return super.getDisplayName(level).copy()
                .append(Component.translatable("tooltip.inkinessgold.enhancement_level", level));
    }

    @Override
    public void addToolStats(IToolContext context, ModifierEntry modifier, ModifierStatsBuilder builder) {
        for (EnhancementAttribute attribute : EnhancementAttribute.values()) {
            INumericToolStat<?> stat = attribute.getStat();
            if (stat == null) {
                continue;
            }
            float value = EnhancementHandler.getStoredValue(context, attribute);
            if (value == 0.0F) {
                continue;
            }
            if (attribute.isPercent()) {
                stat.percent(builder, value);
            } else {
                stat.add(builder, value);
            }
        }
    }

    @Override
    public void addTooltip(IToolStackView tool, ModifierEntry modifier, @Nullable Player player, List<Component> tooltip,
                           TooltipKey tooltipKey, TooltipFlag tooltipFlag) {
        for (EnhancementAttribute attribute : EnhancementAttribute.values()) {
            float value = EnhancementHandler.getStoredValue(tool, attribute);
            if (value == 0.0F) {
                continue;
            }
            tooltip.add(applyStyle(Component.literal(attribute.formatValue(value) + " ")
                    .append(attribute.getDisplayName())));
        }
    }

    @Override
    public float getMeleeDamage(IToolStackView tool, ModifierEntry modifier, ToolAttackContext context,
                                float baseDamage, float damage) {
        if (!context.isCritical()) {
            return damage;
        }
        return damage + EnhancementHandler.getStoredValue(tool, EnhancementAttribute.CRIT_DAMAGE);
    }
}
