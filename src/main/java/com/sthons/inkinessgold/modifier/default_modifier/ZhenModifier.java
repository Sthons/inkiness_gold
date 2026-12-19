package com.sthons.inkinessgold.modifier.default_modifier;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.combat.MeleeHitModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap.Builder;
import slimeknights.tconstruct.library.tools.context.ToolAttackContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

public class ZhenModifier extends Modifier implements MeleeHitModifierHook {

    @Override
    protected void registerHooks(Builder hookBuilder) {
        super.registerHooks(hookBuilder);
        hookBuilder.addHook(this, ModifierHooks.MELEE_HIT);
    }

    @Override
    public void afterMeleeHit(IToolStackView tool, ModifierEntry modifier, ToolAttackContext context, float damageDealt) {
        LivingEntity attacker = context.getAttacker();
        LivingEntity target = context.getLivingTarget();

        if (attacker instanceof Player player && target != null && target.isAlive()) {
            int poisonLevel = getPoisonLevel(player);
            if (poisonLevel > 0) {
                int level = modifier.getLevel();
                DamageSource damageSource = magicDamage(player);
                // 中毒 I 对应等级 1，伤害 = 中毒效果等级 × 词条等级
                target.hurt(damageSource, poisonLevel * level);
            }
        }
    }

    @Override
    public void failedMeleeHit(IToolStackView tool, ModifierEntry modifier, ToolAttackContext context, float damageAttempted) {
        LivingEntity attacker = context.getAttacker();
        if (!(attacker instanceof Player player)) {
            return;
        }
        int poisonLevel = getPoisonLevel(player);
        if (poisonLevel <= 0) {
            return;
        }
        // 目标处于受击无敌帧或已经死亡时，本次未造成伤害属于正常战斗情况，不视为“攻击失败”消耗自身中毒
        LivingEntity target = context.getLivingTarget();
        if (target != null && (!target.isAlive() || target.isDeadOrDying() || target.invulnerableTime > 10)) {
            return;
        }
        DamageSource damageSource = magicDamage(player);
        player.removeEffect(MobEffects.POISON);
        player.hurt(damageSource, poisonLevel);
    }

    /** 当前中毒效果等级（中毒 I = 1），无中毒返回 0 */
    private static int getPoisonLevel(LivingEntity entity) {
        if (!entity.hasEffect(MobEffects.POISON)) {
            return 0;
        }
        return entity.getEffect(MobEffects.POISON).getAmplifier() + 1;
    }

    private static DamageSource magicDamage(LivingEntity entity) {
        return new DamageSource(
                entity.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE)
                        .getHolderOrThrow(DamageTypes.MAGIC));
    }
}