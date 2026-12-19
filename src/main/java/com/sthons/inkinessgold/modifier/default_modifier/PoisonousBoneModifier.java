package com.sthons.inkinessgold.modifier.default_modifier;

import net.minecraft.network.chat.Component;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.EntityHitResult;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.combat.MeleeHitModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.ranged.ProjectileHitModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap.Builder;
import slimeknights.tconstruct.library.tools.context.ToolAttackContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.nbt.ModDataNBT;
import slimeknights.tconstruct.library.tools.nbt.ModifierNBT;

import javax.annotation.Nullable;

public class PoisonousBoneModifier extends Modifier implements MeleeHitModifierHook, ProjectileHitModifierHook {

    private static final int TICKS = 20; // 20 tik = 1s

    @Override
    protected void registerHooks(Builder hookBuilder) {
        super.registerHooks(hookBuilder);
        hookBuilder.addHook(this, ModifierHooks.MELEE_HIT, ModifierHooks.PROJECTILE_HIT);
    }

    public void give_effect_instance(LivingEntity attacker, LivingEntity target, ModifierEntry modifier) {
        if (attacker == null || target == null) {
            return;
        }
        int level = modifier.getLevel();
        int duration = (9 + level) * TICKS;
        // 每级最大药水等级 = level × 10（如 1 级最高中毒 X，amplifier = 9）
        int maxAmplifier = level * 10 - 1;

        // 确定最终的 amplifier 值：达到上限后保持当前等级并刷新持续时间，不降级
        int amplifier;
        if (attacker.hasEffect(MobEffects.POISON)) {
            int currentAmplifier = attacker.getEffect(MobEffects.POISON).getAmplifier();
            amplifier = currentAmplifier >= maxAmplifier
                    ? currentAmplifier
                    : Math.min(currentAmplifier + 1, maxAmplifier);
        } else {
            amplifier = 0;
        }
        
        // 创建并添加效果
        MobEffectInstance poisonEffect = new MobEffectInstance(
                MobEffects.POISON, duration, amplifier, false, true, true);
        MobEffectInstance weaknessEffect = new MobEffectInstance(
                MobEffects.WEAKNESS, duration, amplifier, false, true, true);
        
        attacker.addEffect(poisonEffect);
        target.addEffect(weaknessEffect);
    }

    @Override
    public void afterMeleeHit(IToolStackView tool, ModifierEntry modifier, ToolAttackContext context,
            float damageDealt) {
        if (context.isFullyCharged() && damageDealt > 0) {

            LivingEntity target = context.getLivingTarget();
            LivingEntity attacker = context.getAttacker();
            give_effect_instance(attacker, target, modifier);
        }
    }

    @Override
    public boolean onProjectileHitEntity(
            ModifierNBT modifiers, ModDataNBT persistentData, ModifierEntry modifier,
            Projectile projectile, EntityHitResult hit, @Nullable LivingEntity attacker,
            @Nullable LivingEntity target) {
        give_effect_instance(attacker, target, modifier);
        return false;
    }

}