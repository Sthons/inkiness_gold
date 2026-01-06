package com.sthons.inkinessgold.core.modifier.default_modifier;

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
import com.sthons.inkinessgold.core.config.ModifierConfig;

import javax.annotation.Nullable;

public class BalanceModifier extends Modifier implements MeleeHitModifierHook, ProjectileHitModifierHook {
    private static final float MIN_HEALTH_GAIN = 1.0f;
    private static final float HEALTH_MULTIPLIER = 0.025f; // 2.5%伤害转换

    @Override
    protected void registerHooks(Builder hookBuilder) {
        super.registerHooks(hookBuilder);
        hookBuilder.addHook(this, ModifierHooks.PROJECTILE_HIT, ModifierHooks.MELEE_HIT);
    }

    public void addAbsorption(Player player, ModifierEntry modifier, float damage) {
        int level = modifier.getLevel();
        boolean MaxTempHealthFlag = ModifierConfig.CONFIG.balanceHasMaxTempHealth.get();
        float healthGain = damage * HEALTH_MULTIPLIER * level;


        if (MaxTempHealthFlag) {
            float MaxTempHealth = ModifierConfig.CONFIG.balanceMaxTempHealth.get();
            healthGain = Math.min(Math.max(healthGain, MIN_HEALTH_GAIN),MaxTempHealth);
        } else {
            healthGain = Math.max(healthGain, MIN_HEALTH_GAIN);
        };
        // 计算应获得的临时生命值
        

        // 应用临时生命值
        float newAbsorption = player.getAbsorptionAmount() + healthGain;

        player.setAbsorptionAmount(newAbsorption);
    }

    @Override
    public void afterMeleeHit(IToolStackView tool, ModifierEntry modifier, ToolAttackContext context, float damageDealt) {
        if (context.isFullyCharged() && damageDealt > 0) {
            LivingEntity attacker = context.getAttacker();
            if (attacker instanceof Player player) {
                // 获取特性等级
                addAbsorption(player, modifier, damageDealt + player.getAbsorptionAmount());
            }
        }
    }

    @Override
    public boolean onProjectileHitEntity(
            ModifierNBT modifiers, ModDataNBT persistentData, ModifierEntry modifier,
            Projectile projectile, EntityHitResult hit, @Nullable LivingEntity attacker, @Nullable LivingEntity target) {
        float damage = projectile instanceof AbstractArrow arrow ?
                (float) arrow.getBaseDamage() : 1.0f; // 默认值
        Player player = (Player) attacker;
        addAbsorption(player, modifier, damage + player.getAbsorptionAmount());
        return false;
    }
}