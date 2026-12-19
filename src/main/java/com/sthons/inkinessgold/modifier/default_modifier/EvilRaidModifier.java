package com.sthons.inkinessgold.modifier.default_modifier;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import slimeknights.tconstruct.common.TinkerTags;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.interaction.UsingToolModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.helper.ToolAttackUtil;
import slimeknights.tconstruct.library.tools.item.IModifiable;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.nbt.StatsNBT;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;
import com.sthons.inkinessgold.mob.MobEquipmentEvents;
import com.sthons.inkinessgold.modifier.ModModifiers;
import slimeknights.tconstruct.library.tools.stat.IToolStat;
import slimeknights.tconstruct.library.tools.stat.ToolStats;

import javax.annotation.Nullable;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;
import java.util.Optional;

/**
 * 恶袭：远程类特殊生物主手弓的专属词条（消耗预装渗透槽，不进入随机词条池）。
 * <ul>
 *   <li>右键蓄力（由 {@code EvilRaidEvents} 拦截原版弓的使用流程并取消箭矢），松开后朝准星方向射出一道黑色粒子流；</li>
 *   <li>粒子命中方块或实体时在命中点触发一次小型爆炸（不破坏方块）；</li>
 *   <li>基础伤害为武器面板伤害的 50%，每蓄力 1 秒增加 100%，最多按 1.5 秒计算（最高 200%）；</li>
 *   <li>秒射控制：蓄力不足 0.3 秒时按秒射处理，伤害固定为 1，且不触发其他词条效果；</li>
 *   <li>至少蓄力 0.3 秒后，命中爆炸才会走完整匠魂攻击结算并触发武器其他词条效果。</li>
 * </ul>
 */
public class EvilRaidModifier extends Modifier implements UsingToolModifierHook {
    private static final int MAX_CHARGE_TICKS = 30;
    /** 触发词条效果所需的最低蓄力时间：0.3 秒 */
    private static final int MIN_EFFECT_CHARGE_TICKS = 6;
    /** 秒射（蓄力不足 0.3 秒）时的固定伤害 */
    private static final float INSTANT_SHOT_DAMAGE = 1.0F;
    private static final double RANGE = 128.0D;
    private static final double EXPLOSION_RADIUS = 2.5D;
    private static final float BASE_DAMAGE_RATIO = 0.5F;
    private static final float CHARGE_DAMAGE_PER_SECOND = 1.0F;
    private static final float PARTICLE_RED = 0.02F;
    private static final float PARTICLE_GREEN = 0.02F;
    private static final float PARTICLE_BLUE = 0.03F;
    private static final float PARTICLE_SCALE = 0.9F;

    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        super.registerHooks(hookBuilder);
        hookBuilder.addHook(this, ModifierHooks.TOOL_USING);
    }

    /** 弓类物品松开右键时会调用该钩子（在消耗箭矢之前），在此释放恶袭；玩家与骷髅等生物通用 */
    @Override
    public void beforeReleaseUsing(IToolStackView tool, ModifierEntry modifier, LivingEntity entity,
                                   int useDuration, int timeLeft, ModifierEntry activeModifier) {
        if (entity.level().isClientSide) {
            return;
        }
        int usedTicks = Math.max(0, useDuration - timeLeft);
        fireEvilRaid(tool, entity, entity.getUsedItemHand(), usedTicks);
    }

    /** 物品是否带有恶袭词条 */
    public static boolean hasEvilRaid(ItemStack stack) {
        if (stack.isEmpty() || !(stack.getItem() instanceof IModifiable)) {
            return false;
        }
        return ToolStack.from(stack).getModifiers().getLevel(ModModifiers.EVIL_RAID.getId()) > 0;
    }

    /**
     * 供生物 AI 直接触发恶袭（不经过弓的 releaseUsing，避免 TConstruct 为非玩家生物额外生成一支箭矢）。
     */
    public static void triggerEvilRaid(ItemStack stack, LivingEntity attacker, InteractionHand hand, int usedTicks) {
        if (attacker.level().isClientSide || stack.isEmpty() || !(stack.getItem() instanceof IModifiable)) {
            return;
        }
        fireEvilRaid(ToolStack.from(stack), attacker, hand, usedTicks);
    }

    private static void fireEvilRaid(IToolStackView tool, LivingEntity attacker, InteractionHand hand, int usedTicks) {
        Level level = attacker.level();
        EquipmentSlot slot = hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND;
        boolean triggerModifiers = usedTicks >= MIN_EFFECT_CHARGE_TICKS;
        float chargeSeconds = Math.min(MAX_CHARGE_TICKS, usedTicks) / 20.0F;
        float damageRatio = BASE_DAMAGE_RATIO + CHARGE_DAMAGE_PER_SECOND * chargeSeconds;

        Vec3 eye = attacker.getEyePosition();
        Vec3 direction = attacker.getLookAngle();
        Vec3 end = eye.add(direction.scale(RANGE));
        BlockHitResult blockHit = level.clip(new ClipContext(
                eye, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, attacker));
        if (blockHit.getType() != HitResult.Type.MISS) {
            end = blockHit.getLocation();
        }
        EntityHitResult entityHit = findFirstEntityHit(level, attacker, eye, end);
        boolean hitSomething = blockHit.getType() != HitResult.Type.MISS || entityHit != null;
        Vec3 impact = entityHit != null ? entityHit.getLocation() : end;

        if (level instanceof ServerLevel serverLevel) {
            Vec3 particleStart = XuanShotModifier.getHandOrigin(attacker);
            spawnBlackStream(serverLevel, particleStart, impact);
            serverLevel.playSound(null, attacker.getX(), attacker.getY(), attacker.getZ(),
                    SoundEvents.WITHER_SHOOT, SoundSource.PLAYERS, 0.8F, 1.2F);
            if (hitSomething) {
                explode(serverLevel, attacker, hand, slot, tool, impact, damageRatio, triggerModifiers);
            }
        }
    }

    @Nullable
    private static EntityHitResult findFirstEntityHit(Level level, LivingEntity attacker, Vec3 start, Vec3 end) {
        Vec3 delta = end.subtract(start);
        AABB searchBox = attacker.getBoundingBox().expandTowards(delta).inflate(1.0D);
        EntityHitResult closest = null;
        double bestDistance = Double.MAX_VALUE;
        for (Entity entity : level.getEntities(attacker, searchBox, e ->
                e != attacker && e.isAlive() && e.isAttackable() && !e.isSpectator())) {
            AABB entityBox = entity.getBoundingBox().inflate(entity.getPickRadius());
            Optional<Vec3> clip = entityBox.clip(start, end);
            if (clip.isPresent()) {
                double distance = clip.get().distanceToSqr(start);
                if (distance < bestDistance) {
                    bestDistance = distance;
                    closest = new EntityHitResult(entity, clip.get());
                }
            }
        }
        return closest;
    }

    private static void spawnBlackStream(ServerLevel level, Vec3 start, Vec3 end) {
        DustParticleOptions particle = new DustParticleOptions(
                new Vector3f(PARTICLE_RED, PARTICLE_GREEN, PARTICLE_BLUE), PARTICLE_SCALE);
        Vec3 delta = end.subtract(start);
        double length = delta.length();
        if (length < 1.0E-4D) {
            return;
        }
        Vec3 forward = delta.normalize();
        for (double dist = 0.3D; dist <= length; dist += 0.35D) {
            Vec3 pos = start.add(forward.scale(dist));
            level.sendParticles(particle, pos.x, pos.y, pos.z, 1, 0.02D, 0.02D, 0.02D, 0.0D);
        }
    }

    private static void explode(ServerLevel level, LivingEntity attacker, InteractionHand hand, EquipmentSlot slot,
                                IToolStackView tool, Vec3 impact, float damageRatio, boolean triggerModifiers) {
        AABB area = new AABB(impact, impact).inflate(EXPLOSION_RADIUS);
        double radiusSqr = EXPLOSION_RADIUS * EXPLOSION_RADIUS;
        if (triggerModifiers) {
            IToolStackView scaledTool = createScaledToolView(tool, damageRatio);
            for (Entity entity : level.getEntities(attacker, area, e ->
                    e != attacker && e instanceof LivingEntity && e.isAlive() && e.isAttackable() && !e.isSpectator())) {
                if (entity.distanceToSqr(impact) <= radiusSqr) {
                    // 走匠魂完整攻击结算，触发武器上其他词条的命中/伤害效果；
                    // 屏蔽 MobEquipmentEvents 的近战桥接，避免对同一把武器重复进入 ToolAttackUtil 导致属性修饰符冲突
                    MobEquipmentEvents.runToolAttack(() ->
                            ToolAttackUtil.attackEntity(scaledTool, attacker, hand, entity,
                                    ToolAttackUtil.NO_COOLDOWN, false, slot));
                }
            }
        } else {
            // 秒射（蓄力不足 0.3 秒）：不触发任何词条效果，固定造成 1 点伤害
            DamageSource instantSource = attacker instanceof Player player
                    ? attacker.damageSources().playerAttack(player)
                    : attacker.damageSources().mobAttack(attacker);
            for (Entity entity : level.getEntities(attacker, area, e ->
                    e != attacker && e instanceof LivingEntity && e.isAlive() && e.isAttackable() && !e.isSpectator())) {
                if (entity.distanceToSqr(impact) <= radiusSqr) {
                    ((LivingEntity) entity).hurt(instantSource, INSTANT_SHOT_DAMAGE);
                }
            }
        }
        level.sendParticles(ParticleTypes.EXPLOSION, impact.x, impact.y, impact.z,
                2, 0.2D, 0.2D, 0.2D, 0.0D);
        level.sendParticles(ParticleTypes.SMOKE, impact.x, impact.y, impact.z,
                18, 0.6D, 0.5D, 0.6D, 0.03D);
        level.sendParticles(new DustParticleOptions(
                        new Vector3f(PARTICLE_RED, PARTICLE_GREEN, PARTICLE_BLUE), 1.1F),
                impact.x, impact.y, impact.z, 12, 0.4D, 0.4D, 0.4D, 0.02D);
        level.playSound(null, impact.x, impact.y, impact.z,
                SoundEvents.GENERIC_EXPLODE, SoundSource.PLAYERS, 1.0F, 1.2F);
    }

    /**
     * 构造按蓄力倍率缩放攻击力的工具视图：除攻击力与近战标签外全部委托原工具，
     * 使 {@link ToolAttackUtil#attackEntity} 能以恶袭蓄力伤害触发其他词条的完整命中结算。
     */
    private static IToolStackView createScaledToolView(IToolStackView tool, float damageRatio) {
        StatsNBT original = tool.getStats();
        StatsNBT.Builder builder = StatsNBT.builder();
        for (IToolStat<?> stat : original.getContainedStats()) {
            if (stat != ToolStats.ATTACK_DAMAGE) {
                copyStat(builder, stat, original);
            }
        }
        Float attackDamage = original.get(ToolStats.ATTACK_DAMAGE);
        if (attackDamage != null) {
            builder.set(ToolStats.ATTACK_DAMAGE, attackDamage * damageRatio);
        }
        StatsNBT scaled = builder.build();
        return (IToolStackView) Proxy.newProxyInstance(
                IToolStackView.class.getClassLoader(),
                new Class<?>[]{IToolStackView.class},
                (proxy, method, args) -> {
                    if (method.getParameterCount() == 0 && "getStats".equals(method.getName())) {
                        return scaled;
                    }
                    if ("hasTag".equals(method.getName()) && args != null && args.length == 1
                            && args[0] == TinkerTags.Items.MELEE) {
                        return true;
                    }
                    try {
                        return method.invoke(tool, args);
                    } catch (InvocationTargetException e) {
                        throw e.getCause();
                    }
                });
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    private static void copyStat(StatsNBT.Builder builder, IToolStat<?> stat, StatsNBT source) {
        builder.set((IToolStat) stat, source.get(stat));
    }
}
