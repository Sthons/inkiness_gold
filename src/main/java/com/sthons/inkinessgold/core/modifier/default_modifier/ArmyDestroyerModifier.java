package com.sthons.inkinessgold.core.modifier.default_modifier;

import com.sthons.inkinessgold.core.util.EntityQueryUtils;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.EntityHitResult;
import org.jetbrains.annotations.NotNull;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.armor.ModifyDamageModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.combat.MeleeHitModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.ranged.ProjectileHitModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap.Builder;
import slimeknights.tconstruct.library.tools.context.EquipmentContext;
import slimeknights.tconstruct.library.tools.context.ToolAttackContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.nbt.ModDataNBT;
import slimeknights.tconstruct.library.tools.nbt.ModifierNBT;

import javax.annotation.Nullable;
import java.util.List;

public class ArmyDestroyerModifier extends Modifier implements MeleeHitModifierHook, ProjectileHitModifierHook, ModifyDamageModifierHook {

    private static final int TICKS = 20; // 20 tik = 1s


    @Override
    protected void registerHooks(Builder hookBuilder) {
        super.registerHooks(hookBuilder);
        hookBuilder.addHook(this, ModifierHooks.PROJECTILE_HIT, ModifierHooks.MELEE_HIT);
    }


    public void damage_transmission(Player player, LivingEntity target, ModifierEntry modifier, float damage) {
        int level = modifier.getLevel();

        DamageSource damageSource = new DamageSource(
                player.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE)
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
                ally.hurt(damageSource, (float) (damage * (0.75 + (0.05 * level))));
            }
        }
    }

    @Override
    public void afterMeleeHit(IToolStackView tool, ModifierEntry modifier, ToolAttackContext context, float damageDealt) {
        if (context.isFullyCharged() && damageDealt > 0) {

            LivingEntity attacker = context.getAttacker();
            LivingEntity target = context.getLivingTarget();
            damage_transmission((Player) attacker, target, modifier, damageDealt);
        }
    }

    @Override
    public boolean onProjectileHitEntity(
            ModifierNBT modifiers, ModDataNBT persistentData, ModifierEntry modifier,
            Projectile projectile, EntityHitResult hit, @Nullable LivingEntity attacker, @Nullable LivingEntity target) {
        AbstractArrow arrow = (AbstractArrow) projectile;
        damage_transmission((Player) attacker, target, modifier, (float) arrow.getBaseDamage());
        return false;
    }

    @Override
    public float modifyDamageTaken(@NotNull IToolStackView tool, ModifierEntry modifier, EquipmentContext context, @NotNull EquipmentSlot slotType, DamageSource source, float amount, boolean isDirectDamage) {
        /*
        根据周围被标记单位数量获得减伤， num * level
         */

        Player player = (Player) context.getEntity();
        int level = modifier.getLevel();

        List<LivingEntity> allies = EntityQueryUtils.findNearestAllies(
                player,
                15.0 + 5.0 * level,
                3 + level * 2,
                entity -> entity.isAlive() && entity.hasEffect(MobEffects.GLOWING)
        );

        double reduce_injuries = Math.min(allies.size() * level / 100.00, 0.30);
        return (float) (amount * (1 - reduce_injuries));
    }
}