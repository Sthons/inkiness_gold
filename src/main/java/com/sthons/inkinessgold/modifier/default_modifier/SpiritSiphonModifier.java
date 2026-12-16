package com.sthons.inkinessgold.modifier.default_modifier;

import net.minecraft.world.entity.LivingEntity;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.combat.MeleeHitModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.context.ToolAttackContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

/**
 * 噬灵：消耗能力槽，近战命中时按造成伤害的一定比例回复攻击者生命值。
 */
public class SpiritSiphonModifier extends Modifier implements MeleeHitModifierHook {

    private static final float HEAL_RATIO_PER_LEVEL = 0.10F;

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
        LivingEntity attacker = context.getAttacker();
        LivingEntity target = context.getLivingTarget();
        if (attacker == null || attacker == target || !attacker.isAlive()) {
            return;
        }
        float heal = damageDealt * HEAL_RATIO_PER_LEVEL * modifier.getLevel();
        if (heal > 0.0F) {
            attacker.heal(heal);
        }
    }
}
