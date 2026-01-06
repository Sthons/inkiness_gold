package com.sthons.inkinessgold.core.modifier.armor_modifier;

import net.minecraft.world.damagesource.DamageSource;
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
import com.sthons.inkinessgold.core.config.ModifierConfig;

public class ArmorKinglyWayModifier extends Modifier implements ModifyDamageModifierHook {
    private static final float MIN_HEALTH_GAIN = 1.0f;
    private static final float HEALTH_MULTIPLIER = 0.025f; // 2.5%伤害转换

    @Override
    protected void registerHooks(Builder hookBuilder) {
        super.registerHooks(hookBuilder);
        hookBuilder.addHook(this, ModifierHooks.MODIFY_DAMAGE);
    }

    @Override
    public float modifyDamageTaken(@NotNull IToolStackView tool, ModifierEntry modifier, EquipmentContext context, @NotNull EquipmentSlot slotType, DamageSource source, float amount, boolean isDirectDamage) {

        if (context.getEntity() instanceof Player player && amount > 0) {
            int level = modifier.getLevel();
            float healthGain = amount * HEALTH_MULTIPLIER * level;
            int MaxTempHealth = ModifierConfig.CONFIG.armorKinglyWayMaxTempHealth.get();

            healthGain = Math.min(Math.max(healthGain, MIN_HEALTH_GAIN), MaxTempHealth);

            // 应用临时生命值
            float newAbsorption = player.getAbsorptionAmount() + healthGain;
            player.setAbsorptionAmount(newAbsorption);
        }
        return amount;
    }

}