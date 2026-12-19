package com.sthons.inkinessgold.mob;

import com.sthons.inkinessgold.InkinessGoldMod;
import com.sthons.inkinessgold.config.MobEnhancementConfig;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.entity.monster.RangedAttackMob;
import slimeknights.tconstruct.library.tools.helper.ToolAttackUtil;
import slimeknights.tconstruct.library.tools.item.IModifiable;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;
import slimeknights.tconstruct.library.tools.stat.ToolStats;

/**
 * 强化生物相关事件：
 * 生成赋予装备、近战攻击走匠魂结算、独立掉落、击杀玩家播报。
 */
@Mod.EventBusSubscriber(modid = InkinessGoldMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class MobEquipmentEvents {
    /** 防止重定向后再次进入自身导致递归 */
    private static final ThreadLocal<Boolean> ATTACK_BRIDGING = ThreadLocal.withInitial(() -> Boolean.FALSE);
    /** 本次桥接攻击的最低伤害（怪物基础攻击力与工具基础攻击力取大值） */
    private static final ThreadLocal<Float> MIN_BASE_DAMAGE = new ThreadLocal<>();

    private MobEquipmentEvents() {
    }

    /**
     * 在已经由匠魂 {@link ToolAttackUtil#attackEntity} 主动发起的攻击期间屏蔽 LivingAttackEvent 的再次桥接，
     * 避免嵌套调用同一把匠魂武器导致属性修饰符重复添加（例如骷髅用恶袭弓爆炸伤害触发近战桥接）。
     */
    public static void runToolAttack(Runnable action) {
        boolean previous = ATTACK_BRIDGING.get();
        ATTACK_BRIDGING.set(Boolean.TRUE);
        try {
            action.run();
        } finally {
            ATTACK_BRIDGING.set(previous);
        }
    }

    /* 生成 */

    /**
     * 只在实体加入世界时赋予装备（此时原版 finalizeSpawn 及其默认装备已全部完成）。
     * 之前在 MobSpawnEvent.FinalizeSpawn 中赋予会被骷髅等原版远程怪物的 populateDefaultEquipmentSlots
     * 用原版弓覆盖主手，因此改到 EntityJoinLevelEvent。
     */
    @SubscribeEvent
    public static void onEntityJoin(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide()) {
            return;
        }
        if (event.getEntity() instanceof Mob mob) {
            MobEquipmentHandler.tryEquip(mob);
            ensureRangedBowGoal(mob);
        }
    }

    /** 骷髅类远程怪物手持匠魂弓时补充远程攻击 AI（原版弓 AI 只识别原版弓） */
    public static void ensureRangedBowGoal(Mob mob) {
        if (!mob.getType().is(EntityTypeTags.SKELETONS) || !(mob instanceof RangedAttackMob)) {
            return;
        }
        ItemStack mainHand = mob.getMainHandItem();
        if (!(mainHand.getItem() instanceof IModifiable)
                || !(mainHand.getItem() instanceof ProjectileWeaponItem)) {
            return;
        }
        boolean hasGoal = mob.goalSelector.getAvailableGoals().stream()
                .anyMatch(wrapped -> wrapped.getGoal() instanceof TinkersBowAttackGoal);
        if (!hasGoal) {
            mob.goalSelector.addGoal(2, new TinkersBowAttackGoal(mob, 1.0D, 20, 15.0F));
        }
    }

    /* 近战：让生物使用匠魂武器时走完整匠魂结算（伤害、命中钩子、强化属性） */

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onLivingAttack(LivingAttackEvent event) {
        if (event.getEntity().level().isClientSide()) {
            return;
        }
        DamageSource source = event.getSource();
        // 只处理直接的近战伤害，抛射物交给原版
        if (source.getDirectEntity() != source.getEntity()) {
            return;
        }
        if (!(source.getEntity() instanceof Mob mob) || mob == event.getEntity()) {
            return;
        }
        ItemStack weapon = mob.getMainHandItem();
        if (!(weapon.getItem() instanceof IModifiable) || ATTACK_BRIDGING.get()) {
            return;
        }
        // 非本模组赋予的匠魂武器是否桥接由配置控制
        if (!MobEnhancementConfig.CONFIG.bridgeThirdPartyWeapons.get()
                && !mob.getPersistentData().getBoolean(MobEquipmentHandler.EQUIPPED_KEY)) {
            return;
        }
        ToolStack tool = ToolStack.from(weapon);
        if (tool.isBroken()) {
            return;
        }
        // 基础伤害取「怪物攻击力」与「工具攻击力」的较大值，附加效果仍由匠魂结算
        float mobBase = (float) mob.getAttributeValue(Attributes.ATTACK_DAMAGE);
        Float toolBase = tool.getStats().get(ToolStats.ATTACK_DAMAGE);
        float minimum = Math.max(mobBase, toolBase == null ? 0.0F : toolBase);

        event.setCanceled(true);
        ATTACK_BRIDGING.set(Boolean.TRUE);
        MIN_BASE_DAMAGE.set(minimum);
        try {
            ToolAttackUtil.attackEntity(tool, mob, InteractionHand.MAIN_HAND, event.getEntity(),
                    ToolAttackUtil.NO_COOLDOWN, false);
        } finally {
            MIN_BASE_DAMAGE.remove();
            ATTACK_BRIDGING.set(Boolean.FALSE);
        }
    }

    /** 匠魂附加效果结算后，保证最终伤害不低于基础伤害的较大值 */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onLivingHurt(LivingHurtEvent event) {
        if (event.getEntity().level().isClientSide()) {
            return;
        }
        Float minimum = MIN_BASE_DAMAGE.get();
        if (minimum != null && event.getAmount() < minimum) {
            event.setAmount(minimum);
        }
    }

    /* 掉落：每件装备独立判定 */

    @SubscribeEvent
    public static void onLivingDrops(LivingDropsEvent event) {
        MobEnhancementConfig.Config config = MobEnhancementConfig.CONFIG;
        if (!config.enabled.get() || !(event.getEntity() instanceof Mob mob)) {
            return;
        }
        CompoundTag data = mob.getPersistentData();
        if (!data.getBoolean(MobEquipmentHandler.EQUIPPED_KEY)) {
            return;
        }
        int tier = data.getInt(MobEquipmentHandler.TIER_KEY);
        float chance = (float) Mth.clamp(config.dropChance.get() + tier * config.dropChancePerTier.get(),
                0.0D, 1.0D);
        if (chance <= 0.0F) {
            return;
        }
        RandomSource random = mob.getRandom();
        for (EquipmentSlot slot : MobEquipmentHandler.EQUIPMENT_SLOTS) {
            ItemStack stack = mob.getItemBySlot(slot);
            if (stack.isEmpty() || !(stack.getItem() instanceof IModifiable)) {
                continue;
            }
            if (random.nextFloat() < chance) {
                event.getDrops().add(new ItemEntity(mob.level(), mob.getX(), mob.getY(0.5D), mob.getZ(),
                        stack.copy()));
            }
        }
    }

    /* 播报：强化生物击杀玩家 */

    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        MobEnhancementConfig.Config config = MobEnhancementConfig.CONFIG;
        if (!config.enabled.get() || !config.broadcastEnabled.get()) {
            return;
        }
        if (!(event.getEntity() instanceof ServerPlayer player)) {
            return;
        }
        Entity killer = event.getSource().getEntity();
        if (!(killer instanceof Mob mob)) {
            return;
        }
        int tier = mob.getPersistentData().getInt(MobEquipmentHandler.TIER_KEY);
        if (tier <= 0) {
            return;
        }
        ItemStack weaponStack = mob.getMainHandItem();
        Component message;
        if (weaponStack.isEmpty()) {
            message = Component.translatable("death.inkinessgold.enhanced_mob_fist",
                    mob.getDisplayName(), player.getDisplayName());
        } else {
            message = Component.translatable("death.inkinessgold.enhanced_mob",
                    mob.getDisplayName(), weaponStack.getHoverName(), tier, player.getDisplayName());
        }
        MinecraftServer server = player.getServer();
        if (server == null) {
            return;
        }
        int radius = config.broadcastRadius.get();
        if (radius <= 0) {
            server.getPlayerList().broadcastSystemMessage(message, false);
        } else {
            double limit = (double) radius * radius;
            for (ServerPlayer nearby : player.serverLevel().players()) {
                if (nearby.distanceToSqr(player) <= limit) {
                    nearby.sendSystemMessage(message);
                }
            }
        }
    }
}
