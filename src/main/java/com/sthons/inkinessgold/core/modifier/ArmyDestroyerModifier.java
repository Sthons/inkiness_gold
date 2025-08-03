package com.sthons.inkinessgold.core.modifier;

import com.sthons.inkinessgold.core.util.EntityQueryUtils;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.combat.MeleeHitModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap.Builder;
import slimeknights.tconstruct.library.tools.context.ToolAttackContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

import java.util.List;

public class ArmyDestroyerModifier extends Modifier implements MeleeHitModifierHook {

    private static final int TICKS = 20; // 20 tik = 1s


    @Override
    protected void registerHooks(Builder hookBuilder) {
        super.registerHooks(hookBuilder);
        hookBuilder.addHook(this, ModifierHooks.MELEE_HIT);
    }

    @Override
    public void afterMeleeHit(IToolStackView tool, ModifierEntry modifier, ToolAttackContext context, float damageDealt) {
        if (context.isFullyCharged() && damageDealt > 0) {

            LivingEntity attacker = context.getAttacker();
            LivingEntity target = context.getLivingTarget();
            int level = modifier.getLevel();

            DamageSource damageSource = new DamageSource(
                        attacker.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE)
                            .getHolderOrThrow(DamageTypes.MAGIC)
                    );

            if (target.hasEffect(MobEffects.GLOWING)) {
                List<LivingEntity> allies = EntityQueryUtils.findNearestAllies(
                        target,
                        15.0 + 5.0 * level,
                        3 + level * 2,
                        entity -> entity.isAlive() && entity.hasEffect(MobEffects.GLOWING)
                );

                for (LivingEntity ally : allies) {
                    ally.hurt(damageSource, (float) (damageDealt * (0.75 + (0.05 * level))));
                }
            }
        }
    }
}