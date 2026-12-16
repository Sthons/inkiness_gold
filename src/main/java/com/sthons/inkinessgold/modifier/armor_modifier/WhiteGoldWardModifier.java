package com.sthons.inkinessgold.modifier.armor_modifier;

import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import org.jetbrains.annotations.NotNull;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.armor.ModifyDamageModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap.Builder;
import slimeknights.tconstruct.library.tools.context.EquipmentContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

/**
 * 灵佑：消耗防御槽，穿戴者受到的所有伤害降低一定百分比。
 */
public class WhiteGoldWardModifier extends Modifier implements ModifyDamageModifierHook {

    private static final float REDUCTION_PER_LEVEL = 0.08F;
    private static final float MAX_REDUCTION = 0.40F;

    @Override
    protected void registerHooks(Builder hookBuilder) {
        super.registerHooks(hookBuilder);
        hookBuilder.addHook(this, ModifierHooks.MODIFY_DAMAGE);
    }

    @Override
    public float modifyDamageTaken(@NotNull IToolStackView tool, ModifierEntry modifier, EquipmentContext context,
                                   @NotNull EquipmentSlot slotType, DamageSource source, float amount,
                                   boolean isDirectDamage) {
        float reduction = Math.min(REDUCTION_PER_LEVEL * modifier.getLevel(), MAX_REDUCTION);
        return amount * (1.0F - reduction);
    }
}
