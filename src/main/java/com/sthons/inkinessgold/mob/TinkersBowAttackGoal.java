package com.sthons.inkinessgold.mob;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.RangedAttackMob;
import net.minecraft.world.entity.ai.goal.Goal;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileWeaponItem;
import com.sthons.inkinessgold.modifier.default_modifier.EvilRaidModifier;
import slimeknights.tconstruct.library.tools.item.IModifiable;

import java.util.EnumSet;

/**
 * 让骷髅类远程怪物在手持匠魂弓时继续使用远程攻击 AI。
 * <p>
 * 原版 {@code RangedBowAttackGoal} 只认 {@code BowItem}，换成匠魂弓后会失效，
 * 这里提供等价的射击行为（走 {@link RangedAttackMob#performRangedAttack}）。
 */
public class TinkersBowAttackGoal extends Goal {
    /** 持弓生物的最小蓄力时间：1 秒（20 tick） */
    private static final int MIN_CHARGE_TICKS = 20;
    private final Mob mob;
    private final RangedAttackMob rangedAttackMob;
    private final double speedModifier;
    private final int attackInterval;
    private final float attackRadiusSqr;
    private int attackTime = -1;
    private int seeTime;

    public TinkersBowAttackGoal(Mob mob, double speedModifier, int attackInterval, float attackRadius) {
        this.mob = mob;
        this.rangedAttackMob = (RangedAttackMob) mob;
        this.speedModifier = speedModifier;
        this.attackInterval = attackInterval;
        this.attackRadiusSqr = attackRadius * attackRadius;
        this.setFlags(EnumSet.of(Goal.Flag.MOVE, Goal.Flag.LOOK));
    }

    private boolean isHoldingTinkersBow() {
        return this.mob.isHolding(stack -> stack.getItem() instanceof IModifiable
                && stack.getItem() instanceof ProjectileWeaponItem);
    }

    @Override
    public boolean canUse() {
        return this.mob.getTarget() != null && this.isHoldingTinkersBow();
    }

    @Override
    public boolean canContinueToUse() {
        return this.canUse() || !this.mob.getNavigation().isDone();
    }

    @Override
    public void start() {
        this.mob.setAggressive(true);
    }

    @Override
    public void stop() {
        this.mob.setAggressive(false);
        this.mob.stopUsingItem();
    }

    @Override
    public boolean requiresUpdateEveryTick() {
        return true;
    }

    @Override
    public void tick() {
        LivingEntity target = this.mob.getTarget();
        if (target == null) {
            return;
        }
        double distanceSqr = this.mob.distanceToSqr(target.getX(), target.getY(), target.getZ());
        boolean visible = this.mob.getSensing().hasLineOfSight(target);
        boolean wasVisible = this.seeTime > 0;
        if (visible != wasVisible) {
            this.seeTime = 0;
        }
        if (visible) {
            ++this.seeTime;
        } else {
            --this.seeTime;
        }
        if (distanceSqr <= (double) this.attackRadiusSqr && this.seeTime >= 20) {
            this.mob.getNavigation().stop();
            ++this.attackTime;
        } else {
            this.mob.getNavigation().moveTo(target, this.speedModifier);
            this.attackTime = -1;
        }
        if (this.attackTime >= 0) {
            if (this.attackTime == 0) {
                this.mob.lookAt(target, 30.0F, 30.0F);
            }
            if (!this.mob.isUsingItem()) {
                if (this.attackTime > 0) {
                    --this.attackTime;
                }
                this.mob.startUsingItem(InteractionHand.MAIN_HAND);
            }
            int usingTicks = this.mob.getTicksUsingItem();
            if (usingTicks >= MIN_CHARGE_TICKS) {
                // 释放前重新对准目标，保证恶袭粒子流朝目标方向发射
                this.mob.lookAt(target, 30.0F, 30.0F);
                ItemStack bow = this.mob.getMainHandItem();
                boolean evilRaid = EvilRaidModifier.hasEvilRaid(bow);
                // 先停止使用状态（不走 releaseUsing，避免 TConstruct 为非玩家生物额外生成箭矢）
                this.mob.stopUsingItem();
                if (evilRaid) {
                    // 直接触发恶袭，替代原版射箭
                    EvilRaidModifier.triggerEvilRaid(bow, this.mob, InteractionHand.MAIN_HAND, usingTicks);
                } else {
                    this.rangedAttackMob.performRangedAttack(target, BowItem.getPowerForTime(usingTicks));
                }
                this.attackTime = this.attackInterval;
            }
        } else if (this.seeTime < -60) {
            this.mob.stopUsingItem();
        }
    }
}
