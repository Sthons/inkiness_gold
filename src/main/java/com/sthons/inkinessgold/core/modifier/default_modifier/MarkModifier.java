package com.sthons.inkinessgold.core.modifier.default_modifier;

import com.sthons.inkinessgold.core.effect.ModEffects;
import com.sthons.inkinessgold.core.util.EntityQueryUtils;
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
import java.util.List;

public class MarkModifier extends Modifier implements MeleeHitModifierHook, ProjectileHitModifierHook {

    private static final int TICKS = 20; // 20 tik = 1s


    @Override
    protected void registerHooks(Builder hookBuilder) {
        super.registerHooks(hookBuilder);
        hookBuilder.addHook(this, ModifierHooks.MELEE_HIT, ModifierHooks.PROJECTILE_HIT);
    }

    public void markAllies(LivingEntity target,LivingEntity attacker, ModifierEntry modifier) {
        int level = modifier.getLevel();

        MobEffectInstance effectInstance = new MobEffectInstance(
//                ModEffects.CUSTOM_GLOW.get(),
                ModEffects.CUSTOM_GLOW.get(),
                30 * TICKS,
                1,
                false,
                false,
                false
        );
        target.addEffect(effectInstance);

        if (level > 1) {
            List<LivingEntity> allies = EntityQueryUtils.findNearestAllies(
                    target,
                    15.0 + 5.0 * level,
                    level * 2 - 1,
                    entity -> entity.isAlive() && !entity.hasEffect(ModEffects.CUSTOM_GLOW.get())
            );

            attacker.sendSystemMessage(Component.literal("连锁数量"+ allies.size()));
            for (LivingEntity ally : allies) {
                ally.addEffect(effectInstance);
            }
        }
    }

    @Override
    public void afterMeleeHit(IToolStackView tool, ModifierEntry modifier, ToolAttackContext context, float damageDealt) {
        if (context.isFullyCharged() && damageDealt > 0) {

            LivingEntity target = context.getLivingTarget();
            LivingEntity attacker = context.getAttacker();
            markAllies(target, attacker, modifier);
        }
    }

    @Override
    public boolean onProjectileHitEntity(
            ModifierNBT modifiers, ModDataNBT persistentData, ModifierEntry modifier,
            Projectile projectile, EntityHitResult hit, @Nullable LivingEntity attacker, @Nullable LivingEntity target) {
        markAllies(target, attacker, modifier);
        return false;
    }

}