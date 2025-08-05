package com.sthons.inkinessgold.core.modifier.default_modifier;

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
        int level = modifier.getLevel();

        if (attacker.hasEffect(MobEffects.POISON)) {

            int poison_amplifier = attacker.getEffect(MobEffects.POISON).getAmplifier();

            int amplifier = Math.min(poison_amplifier + 1, level * 10);

            attacker.addEffect(
                    new MobEffectInstance(
                            MobEffects.POISON,
                            (9 + level) * TICKS,
                            amplifier,
                            false,
                            true,
                            true
                    ));

            target.addEffect(
                    new MobEffectInstance(
                            MobEffects.WEAKNESS,
                            (9 + level) * TICKS,
                            amplifier,
                            false,
                            true,
                            true
                    ));
        } else {
            attacker.addEffect(new MobEffectInstance(
                    MobEffects.POISON,
                    (9 + level) * TICKS,
                    0,
                    false,
                    true,
                    true
            ));
            target.addEffect(new MobEffectInstance(
                    MobEffects.WEAKNESS,
                    (9 + level) * TICKS,
                    0,
                    false,
                    true,
                    true
            ));
        }
    }

    @Override
    public void afterMeleeHit(IToolStackView tool, ModifierEntry modifier, ToolAttackContext context, float damageDealt) {
        if (context.isFullyCharged() && damageDealt > 0) {

            LivingEntity target = context.getLivingTarget();
            LivingEntity attacker = context.getAttacker();
            give_effect_instance(attacker, target, modifier);
        }
    }

    @Override
    public boolean onProjectileHitEntity(
            ModifierNBT modifiers, ModDataNBT persistentData, ModifierEntry modifier,
            Projectile projectile, EntityHitResult hit, @Nullable LivingEntity attacker, @Nullable LivingEntity target) {
        give_effect_instance(attacker, target, modifier);
        return false;
    }

}