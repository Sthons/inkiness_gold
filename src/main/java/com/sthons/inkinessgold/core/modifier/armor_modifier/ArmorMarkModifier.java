package com.sthons.inkinessgold.core.modifier.armor_modifier;

import com.sthons.inkinessgold.core.effect.ModEffects;
import com.sthons.inkinessgold.core.util.EntityQueryUtils;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import org.jetbrains.annotations.NotNull;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.armor.ModifyDamageModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap.Builder;
import slimeknights.tconstruct.library.tools.context.EquipmentContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

import java.util.List;

public class ArmorMarkModifier extends Modifier implements ModifyDamageModifierHook {

    private static final int TICKS = 20; // 20 tik = 1s


    @Override
    protected void registerHooks(Builder hookBuilder) {
        super.registerHooks(hookBuilder);
        hookBuilder.addHook(this, ModifierHooks.MODIFY_DAMAGE);
    }

    public void markAllies(LivingEntity target, ModifierEntry modifier) {
        int level = modifier.getLevel();

        MobEffectInstance effectInstance = new MobEffectInstance(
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


            for (LivingEntity ally : allies) {
                ally.addEffect(effectInstance);
            }
        }
    }

    @Override
    public float modifyDamageTaken(@NotNull IToolStackView tool, ModifierEntry modifier, EquipmentContext context, @NotNull EquipmentSlot slotType, DamageSource source, float amount, boolean isDirectDamage) {
        MobEffectInstance effectInstance = new MobEffectInstance(
                ModEffects.CUSTOM_GLOW.get(),
                30 * TICKS,
                1,
                false,
                false,
                false
        );
        if (source.getEntity() instanceof LivingEntity livingAttacker) {
            livingAttacker.addEffect(effectInstance);
        }
        return amount;
    }
}