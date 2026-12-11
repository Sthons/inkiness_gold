package com.sthons.inkinessgold.modifier.default_modifier;

import com.sthons.inkinessgold.effect.ModEffects;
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
import slimeknights.tconstruct.library.tools.stat.ToolStats;
import slimeknights.tconstruct.tools.TinkerModifiers;
import slimeknights.tconstruct.tools.modifiers.slotless.OverslimeModifier;

public class BrokenModifier extends Modifier implements MeleeHitModifierHook {

    @Override
    protected void registerHooks(Builder hookBuilder) {
        super.registerHooks(hookBuilder);
        hookBuilder.addHook(this, ModifierHooks.MELEE_HIT);
    }

    public float applyHurt(Player player, LivingEntity target, ModifierEntry modifier, float damageDealt) {
        int level = modifier.getLevel();
        float extraDamage = (float) (damageDealt * (0.5 * level));

        DamageSource damageSource = new DamageSource(
                player.level().registryAccess().registryOrThrow(Registries.DAMAGE_TYPE)
                        .getHolderOrThrow(DamageTypes.MAGIC)
        );

        target.hurt(damageSource, extraDamage);
        return extraDamage;
    }


    @Override
    public void afterMeleeHit(IToolStackView tool, ModifierEntry modifier, ToolAttackContext context, float damageDealt) {
        LivingEntity attacker = context.getAttacker();
        LivingEntity target = context.getLivingTarget();
        if (attacker instanceof Player player && target != null && target.isAlive()) {
            if (target.hasEffect(ModEffects.GLOW_MARK.get())) {
                applyHurt(player, target, modifier, damageDealt);

                int currentDurability = tool.getCurrentDurability();
                int maxDurability = tool.getStats().getInt(ToolStats.DURABILITY);

                int consume = (int) (maxDurability * 0.05 * modifier.getLevel());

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
}