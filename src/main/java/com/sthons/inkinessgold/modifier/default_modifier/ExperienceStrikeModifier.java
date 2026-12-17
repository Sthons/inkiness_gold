package com.sthons.inkinessgold.modifier.default_modifier;

import com.sthons.inkinessgold.util.ExperienceUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.TooltipFlag;
import slimeknights.mantle.client.TooltipKey;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.combat.MeleeDamageModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.display.TooltipModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.context.ToolAttackContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

import javax.annotation.Nullable;
import java.util.List;
import java.util.Locale;

/**
 * 厚积（经验之击）：忆金材料词条，近战攻击时按玩家当前总经验值追加额外伤害，不消耗经验。
 * 额外伤害由 ExperienceUtils.strikeBonus 按分段系数曲线计算，等级取忆金部件累加等级。
 */
public class ExperienceStrikeModifier extends Modifier implements MeleeDamageModifierHook, TooltipModifierHook {

    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        super.registerHooks(hookBuilder);
        hookBuilder.addHook(this, ModifierHooks.MELEE_DAMAGE, ModifierHooks.TOOLTIP);
    }

    @Override
    public float getMeleeDamage(IToolStackView tool, ModifierEntry modifier, ToolAttackContext context,
                                float baseDamage, float damage) {
        LivingEntity attacker = context.getAttacker();
        if (!(attacker instanceof Player player)) {
            return damage;
        }
        float bonus = ExperienceUtils.strikeBonus(player.totalExperience, modifier.getLevel());
        return bonus > 0.0F ? damage + bonus : damage;
    }

    @Override
    public void addTooltip(IToolStackView tool, ModifierEntry modifier, @Nullable Player player,
                           List<Component> tooltip, TooltipKey tooltipKey, TooltipFlag tooltipFlag) {
        if (player == null) {
            return;
        }
        float bonus = ExperienceUtils.strikeBonus(player.totalExperience, modifier.getLevel());
        tooltip.add(applyStyle(Component.translatable("modifier.inkinessgold.experience_strike.tooltip",
                String.format(Locale.ROOT, "%.2f", bonus))));
    }
}
