package com.sthons.inkinessgold.modifier.default_modifier;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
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

public class SplendorModifier extends Modifier implements MeleeHitModifierHook, ProjectileHitModifierHook {

    @Override
    protected void registerHooks(Builder hookBuilder) {
        super.registerHooks(hookBuilder);
        hookBuilder.addHook(this, ModifierHooks.PROJECTILE_HIT, ModifierHooks.MELEE_HIT);
    }

    public float applyHurt(Player player, LivingEntity target, ModifierEntry modifier, float damageDealt) {

        // 获取当前临时生命值
        float absorption = player.getAbsorptionAmount();

        // 获取特性等级
        int level = modifier.getLevel();
        float extraDamage = (float) (absorption * (1 + (level - 1) * 0.05));

        // 创建伤害源
        DamageSource damageSource = new DamageSource(
                player.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE)
                        .getHolderOrThrow(DamageTypes.MAGIC)
        );

        // 应用魔法伤害
        target.hurt(damageSource, extraDamage);

        return extraDamage;
    }

    @Override
    public void afterMeleeHit(IToolStackView tool, ModifierEntry modifier, ToolAttackContext context, float damageDealt) {
        if (context.isFullyCharged() && damageDealt > 0) {
            LivingEntity attacker = context.getAttacker();
            LivingEntity target = context.getLivingTarget();

            if (attacker instanceof Player player && target != null && target.isAlive()) {
                applyHurt(player, target, modifier, damageDealt);
            }
        }
    }

    @Override
    public boolean onProjectileHitEntity(
            ModifierNBT modifiers, ModDataNBT persistentData, ModifierEntry modifier,
            Projectile projectile, EntityHitResult hit, @Nullable LivingEntity attacker, @Nullable LivingEntity target) {
        if (attacker instanceof Player player && target != null && target.isAlive()) {
            float damage = projectile instanceof AbstractArrow arrow ? (float) arrow.getBaseDamage() : 1.0f;
            applyHurt(player, target, modifier, damage);
        }
        return false;
    }
}