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

            if (player.hasEffect(MobEffects.POISON)) {
                int poison_amplifier = attacker.getEffect(MobEffects.POISON).getAmplifier();
                int level = modifier.getLevel();

                DamageSource damageSource = new DamageSource(
                        player.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE)
                                .getHolderOrThrow(DamageTypes.MAGIC));

                target.hurt(damageSource, poison_amplifier * level);
            }
        }
    }

    @Override
    public void failedMeleeHit(IToolStackView tool, ModifierEntry modifier, ToolAttackContext context, float damageAttempted) {
        LivingEntity attacker = context.getAttacker();
        if (attacker instanceof Player player) {

            if (player.hasEffect(MobEffects.POISON)) {
                int poison_amplifier = player.getEffect(MobEffects.POISON).getAmplifier();
                DamageSource damageSource = new DamageSource(
                        player.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE)
                                .getHolderOrThrow(DamageTypes.MAGIC));
                player.removeEffect(MobEffects.POISON);
                player.hurt(damageSource, poison_amplifier);
            }
        }
    }
}