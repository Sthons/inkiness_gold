package com.sthons.inkinessgold.core.modifier;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.combat.MeleeHitModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap.Builder;
import slimeknights.tconstruct.library.tools.context.ToolAttackContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

public class SplendorModifier extends Modifier implements MeleeHitModifierHook {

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

            if (attacker instanceof Player player && target.isAlive()) {
                // 获取当前临时生命值
                float absorption = player.getAbsorptionAmount();

                if (absorption > 0) {
                    // 获取特性等级
                    int level = modifier.getLevel();
                    float extraDamage = (float) (absorption * (1 + level * 0.05));

                    // 创建伤害源
                    DamageSource damageSource = new DamageSource(
                        attacker.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE)
                            .getHolderOrThrow(DamageTypes.DRAGON_BREATH)
                    );

                    // 应用魔法伤害
                    target.hurt(damageSource, extraDamage);
                }
            }
        }
    }
}