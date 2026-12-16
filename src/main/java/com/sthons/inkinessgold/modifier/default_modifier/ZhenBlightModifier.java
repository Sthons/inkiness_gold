package com.sthons.inkinessgold.modifier.default_modifier;

import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.combat.MeleeHitModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.context.ToolAttackContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

/**
 * 鸩蚀：消耗升级槽，近战命中时使目标中毒。
 */
public class ZhenBlightModifier extends Modifier implements MeleeHitModifierHook {

    private static final int DURATION_TICKS_PER_LEVEL = 80; // 每级 4 秒

    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        super.registerHooks(hookBuilder);
        hookBuilder.addHook(this, ModifierHooks.MELEE_HIT);
    }

    @Override
    public void afterMeleeHit(IToolStackView tool, ModifierEntry modifier, ToolAttackContext context,
                              float damageDealt) {
        if (!context.isFullyCharged() || damageDealt <= 0.0F) {
            return;
        }
        LivingEntity target = context.getLivingTarget();
        if (target == null || !target.isAlive()) {
            return;
        }
        int level = modifier.getLevel();
        target.addEffect(new MobEffectInstance(
                MobEffects.POISON,
                DURATION_TICKS_PER_LEVEL * level,
                level - 1,
                false,
                true,
                true));
    }
}
