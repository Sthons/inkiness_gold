package com.sthons.inkinessgold.core.modifier.default_modifier;

import net.minecraft.core.registries.Registries;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.combat.MeleeHitModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap.Builder;
import slimeknights.tconstruct.library.tools.context.ToolAttackContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.stat.ToolStats;
import slimeknights.tconstruct.tools.TinkerModifiers;
import slimeknights.tconstruct.tools.modifiers.slotless.OverslimeModifier;

public class BrokenAxeModifier extends Modifier implements MeleeHitModifierHook {

    @Override
    protected void registerHooks(Builder hookBuilder) {
        super.registerHooks(hookBuilder);
        hookBuilder.addHook(this, ModifierHooks.MELEE_HIT);
    }

    @Override
    public void afterMeleeHit(IToolStackView tool, ModifierEntry modifier, ToolAttackContext context, float damageDealt) {
        LivingEntity attacker = context.getAttacker();
        LivingEntity target = context.getLivingTarget();

        if (target.hasEffect(MobEffects.GLOWING)) {

            int level = modifier.getLevel();

            DamageSource damageSource = new DamageSource(
                    attacker.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE)
                            .getHolderOrThrow(DamageTypes.MAGIC)
            );

            if (target.isAlive()) {
                target.hurt(damageSource, (float) (damageDealt * (0.5 * level)));
            }
            int maxDurability = tool.getStats().getInt(ToolStats.DURABILITY);
            int currentDurability = tool.getCurrentDurability();

            int consume = (int) (maxDurability * 0.05 * level);

            if (tool.getModifierLevel(TinkerModifiers.overslime.getId()) > 0) {
                OverslimeModifier overslime = TinkerModifiers.overslime.get();
                int overslime_durability = overslime.getShield(tool);

                if (overslime_durability < consume) {
                    consume = consume - overslime_durability;
                    overslime.addOverslime(tool, modifier, -overslime_durability);
                } else {
                    overslime.addOverslime(tool, modifier, -consume);
                    return;
                }
            }
            tool.setDamage(maxDurability - currentDurability + consume);
        }
    }
}