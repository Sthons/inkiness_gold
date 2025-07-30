package com.sthons.inkinessgold.core.modifier;

import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.combat.MeleeHitModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap.Builder;
import slimeknights.tconstruct.library.tools.context.ToolAttackContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

public class BalanceModifier extends Modifier implements MeleeHitModifierHook {
    private static final float MIN_HEALTH_GAIN = 1.0f;
    private static final float HEALTH_MULTIPLIER = 0.025f; // 2.5%伤害转换

    @Override
    protected void registerHooks(Builder hookBuilder) {
        super.registerHooks(hookBuilder);
        hookBuilder.addHook(this, ModifierHooks.MELEE_HIT);
    }

    @Override
    public void afterMeleeHit(IToolStackView tool, ModifierEntry modifier, ToolAttackContext context, float damageDealt) {
        if (context.isFullyCharged() && damageDealt > 0) {
            LivingEntity attacker = context.getAttacker();
            if (attacker instanceof Player player) {
                // 获取特性等级
                int level = modifier.getLevel();

                // 计算应获得的临时生命值
                float healthGain = damageDealt * HEALTH_MULTIPLIER * level;
                healthGain = Math.max(healthGain, MIN_HEALTH_GAIN);

                // 应用临时生命值
                float newAbsorption = player.getAbsorptionAmount() + healthGain;
                player.setAbsorptionAmount(newAbsorption);
            }
        }
    }
}