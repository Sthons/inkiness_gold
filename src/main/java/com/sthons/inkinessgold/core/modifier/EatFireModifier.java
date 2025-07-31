package com.sthons.inkinessgold.core.modifier;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.NotNull;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.armor.ModifyDamageModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap.Builder;
import slimeknights.tconstruct.library.tools.context.EquipmentContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

public class EatFireModifier extends Modifier implements ModifyDamageModifierHook {
    private static final float MIN_HEALTH_GAIN = 1.0f;
    private static final float HEALTH_MULTIPLIER = 0.025f; // 2.5%伤害转换
    private static final int TICKS = 20; // 20 tik = 1s
    private static final int MAX_FOOD_LEVEL = 20;

    @Override
    protected void registerHooks(Builder hookBuilder) {
        super.registerHooks(hookBuilder);
        hookBuilder.addHook(this, ModifierHooks.MODIFY_DAMAGE);
    }

    @Override
    public float modifyDamageTaken(@NotNull IToolStackView tool, ModifierEntry modifier, EquipmentContext context, @NotNull EquipmentSlot slotType, DamageSource source, float amount, boolean isDirectDamage) {

        if (context.getEntity() instanceof Player player) {
            int level = modifier.getLevel();
            int foodLevel = player.getFoodData().getFoodLevel();
            int food_level_added = level;
            int amplifier = level;

            if (player.isOnFire()) {

                if (player.isInLava()) {
                    food_level_added = level * 2;
                    amplifier = level * 2;
                }

                MobEffectInstance effectInstance = new MobEffectInstance(
                        MobEffects.REGENERATION,
                        level * TICKS,
                        amplifier,
                        false,
                        false,
                        false
                );

                if (foodLevel < 20) {
                    player.getFoodData().setFoodLevel(Math.min(foodLevel + food_level_added, MAX_FOOD_LEVEL));
                }
                // 应用效果
                player.addEffect(effectInstance);
            }
        }
        return amount;
    }

}