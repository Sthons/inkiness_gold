package com.sthons.inkinessgold.modifier.default_modifier;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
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
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.build.ValidateModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.interaction.GeneralInteractionModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.interaction.InteractionSource;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.helper.ToolAttackUtil;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * 射玄：消耗能力槽，右键向准星方向射出一道穿透粒子流并造成近战攻击伤害的一部分。
 * <ul>
 *   <li>仅近战武器可用；</li>
 *   <li>赋予前校验武器右键是否已被其他词条占用；</li>
 *   <li>命中路径上的所有实体，直到命中方块或达到最大射程；</li>
 *   <li>1 级为玩家攻击伤害的 25%、2 秒冷却；每升 1 级伤害 +25%、冷却 -0.5 秒，最高 3 级。</li>
 * </ul>
 */
public class XuanShotModifier extends Modifier implements GeneralInteractionModifierHook, ValidateModifierHook {

    private static final double DAMAGE_RATIO_PER_LEVEL = 0.25D;
    private static final double BASE_COOLDOWN_SECONDS = 2.0D;
    private static final double COOLDOWN_REDUCTION_PER_LEVEL = 0.5D;
    private static final float PARTICLE_RED = 0.62F;
    private static final float PARTICLE_GREEN = 0.35F;
    private static final float PARTICLE_BLUE = 0.95F;

    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        super.registerHooks(hookBuilder);
        hookBuilder.addHook(this, ModifierHooks.GENERAL_INTERACT, ModifierHooks.VALIDATE);
    }

    @Override
    public InteractionResult onToolUse(IToolStackView tool, ModifierEntry modifier, Player player,
                                       InteractionHand hand, InteractionSource source) {
        if (source != InteractionSource.RIGHT_CLICK || tool.isBroken()) {
            return InteractionResult.PASS;
        }
        ItemStack stack = player.getItemInHand(hand);
        if (player.getCooldowns().isOnCooldown(stack.getItem())) {
            return InteractionResult.PASS;
        }
        if (!player.level().isClientSide) {
            EquipmentSlot slot = hand == InteractionHand.MAIN_HAND ? EquipmentSlot.MAINHAND : EquipmentSlot.OFFHAND;
            fireXuanShot(tool, modifier.getLevel(), player, slot);
            int cooldownTicks = getCooldownTicks(modifier.getLevel());
            if (cooldownTicks > 0) {
                player.getCooldowns().addCooldown(stack.getItem(), cooldownTicks);
            }
        }
        return InteractionResult.SUCCESS;
    }

    private static int getCooldownTicks(int level) {
        double seconds = BASE_COOLDOWN_SECONDS - COOLDOWN_REDUCTION_PER_LEVEL * (level - 1);
        return Math.max(0, (int) Math.round(seconds * 20.0D));
    }

    /** 射线最大射程：1 级 24 格、2 级 36 格、3 级 64 格 */
    private static double getRange(int level) {
        if (level <= 1) {
            return 24.0D;
        }
        if (level == 2) {
            return 36.0D;
        }
        return 64.0D;
    }

    private static void fireXuanShot(IToolStackView tool, int level, Player player, EquipmentSlot slot) {
        Level levelWorld = player.level();
        // 与匠魂近战一致，使用玩家当前攻击属性（含武器面板、力量、虚弱等增益/减益）
        float attackDamage = ToolAttackUtil.getAttributeAttackDamage(tool, player, slot);
        float damage = (float) (attackDamage * DAMAGE_RATIO_PER_LEVEL * level);

        Vec3 start = player.getEyePosition();
        Vec3 direction = player.getLookAngle();
        Vec3 end = start.add(direction.scale(getRange(level)));

        // 方块碰撞决定射线终点，最大距离按等级固定，不会无限延伸
        BlockHitResult blockHit = levelWorld.clip(new ClipContext(
                start, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, player));
        if (blockHit.getType() != HitResult.Type.MISS) {
            end = blockHit.getLocation();
        }

        List<EntityHitResult> entityHits = collectEntityHits(levelWorld, player, start, end);
        List<Vec3> hitPositions = new ArrayList<>(entityHits.size());
        for (EntityHitResult hit : entityHits) {
            Entity target = hit.getEntity();
            hitPositions.add(hit.getLocation());
            target.hurt(player.damageSources().playerAttack(player), damage);
        }

        if (levelWorld instanceof ServerLevel serverLevel) {
            // 粒子从武器持握手部出发，避免第一人称下遮挡准星视线
            spawnParticles(serverLevel, getHandOrigin(player), end, hitPositions, level);
            serverLevel.playSound(null, player.getX(), player.getY(), player.getZ(),
                    SoundEvents.BLAZE_SHOOT, SoundSource.PLAYERS, 0.6F, 1.4F);
        }
    }

    /** 武器持握手部世界坐标：眼睛前下方偏右，作为粒子流起点 */
    public static Vec3 getHandOrigin(LivingEntity entity) {
        Vec3 look = entity.getLookAngle();
        Vec3 right = look.cross(new Vec3(0.0D, 1.0D, 0.0D));
        if (right.lengthSqr() < 1.0E-4D) {
            right = new Vec3(1.0D, 0.0D, 0.0D);
        } else {
            right = right.normalize();
        }
        return entity.getEyePosition()
                .add(look.scale(0.55D))
                .add(right.scale(0.32D))
                .add(0.0D, -0.22D, 0.0D);
    }

    /** 收集射线路径 [start, end] 上的所有可攻击实体，按距离由近到远排序，实现穿透 */
    private static List<EntityHitResult> collectEntityHits(Level level, Player player, Vec3 start, Vec3 end) {
        Vec3 delta = end.subtract(start);
        AABB searchBox = player.getBoundingBox().expandTowards(delta).inflate(1.0D);
        List<EntityHitResult> hits = new ArrayList<>();
        for (Entity entity : level.getEntities(player, searchBox, e ->
                e != player && e.isAlive() && e.isAttackable() && !e.isSpectator())) {
            AABB entityBox = entity.getBoundingBox().inflate(entity.getPickRadius());
            Optional<Vec3> clip = entityBox.clip(start, end);
            if (clip.isPresent()) {
                hits.add(new EntityHitResult(entity, clip.get()));
            } else if (entityBox.contains(start)) {
                hits.add(new EntityHitResult(entity, start));
            }
        }
        hits.sort(Comparator.comparingDouble(hit -> hit.getLocation().distanceToSqr(start)));
        return hits;
    }

    /**
     * 按等级生成不同形态的粒子流：
     * 1 级：细直束；
     * 2 级：中空加粗（顶点在圆环上的空心管）；
     * 3 级：双股螺旋。
     */
    private static void spawnParticles(ServerLevel levelWorld, Vec3 start, Vec3 end,
                                       List<Vec3> hitPositions, int modifierLevel) {
        int level = Math.max(1, Math.min(modifierLevel, 3));
        // 粒子粒径整体缩小（约为原来的 65%）
        float scale = level == 1 ? 0.65F : (level == 2 ? 0.95F : 0.8F);
        DustParticleOptions particle = new DustParticleOptions(
                new Vector3f(PARTICLE_RED, PARTICLE_GREEN, PARTICLE_BLUE), scale);
        Vec3 delta = end.subtract(start);
        double length = Math.min(delta.length(), getRange(level));
        if (length < 1.0E-4D) {
            return;
        }
        Vec3 forward = delta.normalize();
        // 构建与射线方向垂直的两个基向量，用于环形/螺旋偏移
        Vec3 reference = Math.abs(forward.y) > 0.99D
                ? new Vec3(1.0D, 0.0D, 0.0D)
                : new Vec3(0.0D, 1.0D, 0.0D);
        Vec3 right = forward.cross(reference).normalize();
        Vec3 up = right.cross(forward).normalize();

        if (level == 1) {
            // 细直束
            for (double dist = 0.4D; dist <= length; dist += 0.4D) {
                sendParticle(levelWorld, particle, start.add(forward.scale(dist)));
            }
        } else if (level == 2) {
            // 中空加粗：沿射线等距生成 4 点圆环，中心留空
            double radius = 0.18D;
            for (double dist = 0.4D; dist <= length; dist += 0.9D) {
                Vec3 base = start.add(forward.scale(dist));
                for (int i = 0; i < 4; i++) {
                    double angle = i * (Math.PI / 2.0D);
                    Vec3 offset = right.scale(Math.cos(angle) * radius)
                            .add(up.scale(Math.sin(angle) * radius));
                    sendParticle(levelWorld, particle, base.add(offset));
                }
            }
        } else {
            // 双股螺旋
            double radius = 0.24D;
            double twist = 1.9D;
            for (double dist = 0.4D; dist <= length; dist += 0.5D) {
                Vec3 base = start.add(forward.scale(dist));
                for (int strand = 0; strand < 2; strand++) {
                    double angle = dist * twist + strand * Math.PI;
                    Vec3 offset = right.scale(Math.cos(angle) * radius)
                            .add(up.scale(Math.sin(angle) * radius));
                    sendParticle(levelWorld, particle, base.add(offset));
                }
            }
        }

        int burstCount = 6 + level * 4;
        for (Vec3 hitPos : hitPositions) {
            // 弹道/粒子速度在原先 -20% 基础上再 -50%（0.016 -> 0.008）
            levelWorld.sendParticles(particle, hitPos.x, hitPos.y, hitPos.z,
                    burstCount, 0.12D, 0.12D, 0.12D, 0.008D);
        }
    }

    private static void sendParticle(ServerLevel level, DustParticleOptions particle, Vec3 pos) {
        // 弹道粒子抖动速度同步再降低 50%（0.012 -> 0.006）
        level.sendParticles(particle, pos.x, pos.y, pos.z, 1, 0.006D, 0.006D, 0.006D, 0.0D);
    }

    @Nullable
    @Override
    public Component validate(IToolStackView tool, ModifierEntry modifier) {
        for (ModifierEntry entry : tool.getModifierList()) {
            if (entry.getId().equals(modifier.getId())) {
                continue;
            }
            if (entry.getModifier().getHooks().hasHook(ModifierHooks.GENERAL_INTERACT)
                    || entry.getModifier().getHooks().hasHook(ModifierHooks.BLOCK_INTERACT)
                    || entry.getModifier().getHooks().hasHook(ModifierHooks.ENTITY_INTERACT)
                    || entry.getModifier().getHooks().hasHook(ModifierHooks.TOOL_USING)) {
                return Component.translatable("modifier.inkinessgold.xuan_shot.conflict", entry.getDisplayName());
            }
        }
        return null;
    }
}
