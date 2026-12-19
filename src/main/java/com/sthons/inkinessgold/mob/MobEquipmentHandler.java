package com.sthons.inkinessgold.mob;

import com.sthons.inkinessgold.InkinessGoldMod;
import com.sthons.inkinessgold.config.MobEnhancementConfig;
import com.sthons.inkinessgold.infiltration.InfiltrationData;
import com.sthons.inkinessgold.world.TierRegionData;
import net.minecraft.core.BlockPos;
import com.sthons.inkinessgold.enhancement.EnhancementAttribute;
import com.sthons.inkinessgold.enhancement.EnhancementCategory;
import com.sthons.inkinessgold.enhancement.EnhancementHandler;
import com.sthons.inkinessgold.modifier.ModModifiers;
import com.sthons.inkinessgold.tool.ModToolItems;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.registries.ForgeRegistries;
import slimeknights.tconstruct.library.modifiers.ModifierId;
import slimeknights.tconstruct.library.tools.helper.ToolBuildHandler;
import slimeknights.tconstruct.library.tools.item.IModifiable;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;
import slimeknights.tconstruct.library.tools.stat.ToolStats;
import slimeknights.tconstruct.tools.TinkerTools;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.function.Supplier;

/**
 * 强化生物装备的生成逻辑。
 * <p>
 * 生成时按概率给敌对生物穿上随机材料、随机强化等级的匠魂装备，
 * 名称后缀记录等阶，击杀后每件装备独立按概率掉落。
 */
public final class MobEquipmentHandler {
    /** 已赋予装备标记，避免区块重载 / 重复生成事件 */
    public static final String EQUIPPED_KEY = "inkinessgold:mob_equipped";
    /** 实体等阶 */
    public static final String TIER_KEY = "inkinessgold:enhancement_tier";
    /** 实体原始名称（JSON），用于 GM 道具刷新时避免等阶后缀叠加 */
    public static final String BASE_NAME_KEY = "inkinessgold:mob_base_name";

    /** 等阶生命值加成的固定修饰符 ID，避免 GM 刷新 / 区块重载时重复叠加 */
    private static final UUID TIER_HEALTH_ID = UUID.fromString("c5dd2d0e-6a3f-4b7e-9c2a-5f1b8e0d7a41");
    private static final String TIER_HEALTH_NAME = "inkinessgold:mob_tier_health";

    /** 共五件装备：四件护甲 + 主手武器（不再生成副手） */
    public static final List<EquipmentSlot> EQUIPMENT_SLOTS = List.of(
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET,
            EquipmentSlot.MAINHAND);
    private static final List<EquipmentSlot> ARMOR_SLOTS = List.of(
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET);
    private static final Map<EquipmentSlot, Supplier<? extends IModifiable>> ARMOR = Map.of(
            EquipmentSlot.HEAD, () -> TinkerTools.plateArmor.get(ArmorItem.Type.HELMET),
            EquipmentSlot.CHEST, () -> TinkerTools.plateArmor.get(ArmorItem.Type.CHESTPLATE),
            EquipmentSlot.LEGS, () -> TinkerTools.plateArmor.get(ArmorItem.Type.LEGGINGS),
            EquipmentSlot.FEET, () -> TinkerTools.plateArmor.get(ArmorItem.Type.BOOTS));
    private static final List<Supplier<? extends IModifiable>> WEAPONS = List.of(
            () -> TinkerTools.sword.get(),
            () -> ModToolItems.war_scythe.get());
    /** 骷髅类远程怪物主手使用的匠魂弓 */
    private static final List<Supplier<? extends IModifiable>> RANGED_WEAPONS = List.of(
            () -> TinkerTools.longbow.get(),
            () -> TinkerTools.crossbow.get());

    private MobEquipmentHandler() {
    }

    /** 尝试为生物赋予强化装备（只会执行一次） */
    public static void tryEquip(Mob mob) {
        MobEnhancementConfig.Config config = MobEnhancementConfig.CONFIG;
        if (!config.enabled.get() || mob.level().isClientSide()) {
            return;
        }
        if (!(mob.level() instanceof ServerLevel level)) {
            return;
        }
        MinecraftServer server = level.getServer();
        if (server != null && !server.isSameThread()) {
            // 区块生成线程等非主线程触发时，延迟到服务端主线程再赋予装备
            server.execute(() -> {
                if (!mob.isRemoved()) {
                    tryEquip(mob);
                }
            });
            return;
        }
        CompoundTag data = mob.getPersistentData();
        if (data.getBoolean(EQUIPPED_KEY)) {
            // 已赋予过装备的生物（含旧存档）：补齐等阶生命值加成
            applyStoredTierHealth(mob, config);
            return;
        }
        // 先打标记，避免同一生物被多个事件重复 roll
        data.putBoolean(EQUIPPED_KEY, true);

        if (config.onlyMonsters.get() && !(mob instanceof Monster)) {
            return;
        }
        if (!matchesEntityFilter(mob, config)) {
            return;
        }
        RandomSource random = mob.getRandom();
        if (random.nextFloat() >= config.spawnChance.get()) {
            return;
        }
        equip(mob, level, rollTier(level, mob.blockPosition(), random, config), config, random, false);
    }

    /** 判断生物类型是否命中实体过滤配置：支持实体类型 ID、实体类型标签 #、通配符 * 与 ! 排除 */
    private static boolean matchesEntityFilter(Mob mob, MobEnhancementConfig.Config config) {
        List<? extends String> entries = config.entityFilter.get();
        if (entries.isEmpty()) {
            return true;
        }
        boolean hasInclude = false;
        boolean matched = false;
        for (String raw : entries) {
            if (raw == null || raw.isBlank()) {
                continue;
            }
            String entry = raw.trim();
            boolean negate = entry.startsWith("!");
            String token = negate ? entry.substring(1).trim() : entry;
            if (token.isEmpty()) {
                continue;
            }
            boolean hit = matchesEntityToken(mob, token);
            if (negate) {
                if (hit) {
                    return false;
                }
            } else {
                hasInclude = true;
                if (hit) {
                    matched = true;
                }
            }
        }
        return !hasInclude || matched;
    }

    private static boolean matchesEntityToken(Mob mob, String token) {
        if ("*".equals(token)) {
            return true;
        }
        if (token.startsWith("#")) {
            ResourceLocation tagId = ResourceLocation.tryParse(token.substring(1).trim());
            return tagId != null && mob.getType().is(TagKey.create(Registries.ENTITY_TYPE, tagId));
        }
        ResourceLocation id = ResourceLocation.tryParse(token);
        return id != null && id.equals(ForgeRegistries.ENTITY_TYPES.getKey(mob.getType()));
    }

    /** GM 道具：强制转变为强化生物，忽略生成概率与敌对生物限制，并补满全部装备槽 */
    public static void forceEquip(Mob mob) {
        if (mob.level().isClientSide() || !(mob.level() instanceof ServerLevel level)) {
            return;
        }
        MinecraftServer server = level.getServer();
        if (server != null && !server.isSameThread()) {
            server.execute(() -> {
                if (!mob.isRemoved()) {
                    forceEquip(mob);
                }
            });
            return;
        }
        MobEnhancementConfig.Config config = MobEnhancementConfig.CONFIG;
        mob.getPersistentData().putBoolean(EQUIPPED_KEY, true);
        RandomSource random = mob.getRandom();
        equip(mob, level, rollTier(level, mob.blockPosition(), random, config), config, random, true);
        // setItemSlot 会触发骷髅的 reassessWeaponGoal 并切回近战，这里补回匠魂弓远程 AI
        MobEquipmentEvents.ensureRangedBowGoal(mob);
    }

    /** 是否为骷髅类远程怪物（使用 #minecraft:skeletons 标签） */
    public static boolean isRangedMob(Mob mob) {
        return mob.getType().is(EntityTypeTags.SKELETONS);
    }

    private static void equip(Mob mob, ServerLevel level, int entityTier, MobEnhancementConfig.Config config,
                              RandomSource random, boolean fullSet) {
        List<Integer> tiers = new ArrayList<>(5);

        for (EquipmentSlot slot : ARMOR_SLOTS) {
            if (!fullSet && random.nextFloat() > config.armorSlotChance.get()) {
                continue;
            }
            int tier = varyTier(entityTier, random, config);
            ItemStack stack = buildTool(ARMOR.get(slot).get(), tier, level, random, config, null);
            if (!stack.isEmpty()) {
                mob.setItemSlot(slot, stack);
                mob.setDropChance(slot, 0.0F);
                tiers.add(tier);
            }
        }

        int mainTier = varyTier(entityTier, random, config);
        boolean rangedMob = isRangedMob(mob);
        ItemStack weapon;
        if (rangedMob) {
            // 骷髅类远程怪物主手生成匠魂弓，并必定携带固定词条为 恶袭 的预装渗透槽
            weapon = buildTool(RANGED_WEAPONS.get(random.nextInt(RANGED_WEAPONS.size())).get(),
                    mainTier, level, random, config, ModModifiers.EVIL_RAID.getId());
        } else {
            weapon = buildTool(WEAPONS.get(random.nextInt(WEAPONS.size())).get(),
                    mainTier, level, random, config, null);
        }
        if (!weapon.isEmpty()) {
            mob.setItemSlot(EquipmentSlot.MAINHAND, weapon);
            mob.setDropChance(EquipmentSlot.MAINHAND, 0.0F);
            tiers.add(mainTier);
        }

        if (tiers.isEmpty()) {
            return;
        }
        applyName(mob, tiers, config);
        if (config.persistenceRequired.get()) {
            mob.setPersistenceRequired();
        }
        mob.setCanPickUpLoot(false);
    }

    /** 根据游戏时间与难度抽取实体等阶，并应用阶序铭印设定的区块最低等阶 */
    public static int rollTier(ServerLevel level, BlockPos pos, RandomSource random, MobEnhancementConfig.Config config) {
        int cap = config.tierCap.get();
        int tier = 1;
        double max = getCurrentMaxTier(level, config);
        if (max > 0.0D) {
            tier = (int) Math.ceil(max * Math.pow(random.nextDouble(), config.tierCurve.get()));
            tier = Mth.clamp(tier, 1, cap);
        }
        int minTier = TierRegionData.getMinTier(level, pos);
        if (minTier > 0) {
            tier = Math.max(tier, Math.min(minTier, cap));
        }
        return Mth.clamp(tier, 1, cap);
    }

    /**
     * 当前世界时间与难度下可能出现的最大等阶上限（未取整）。
     * 基础上限 = min(baseMax + growthPerDay × 天数, cap)，再乘以难度系数。
     */
    public static double getCurrentMaxTier(Level level, MobEnhancementConfig.Config config) {
        long days = Math.max(0L, level.getDayTime() / 24000L);
        double max = config.baseTierMax.get() + config.tierGrowthPerDay.get() * days;
        max = Math.min(max, config.tierCap.get());
        return max * difficultyFactor(level.getDifficulty(), config);
    }

    /** 供界面显示：当前世界可能出现的最大等阶（向上取整，与抽取公式一致） */
    public static int getCurrentMaxTierDisplay(Level level, MobEnhancementConfig.Config config) {
        double max = getCurrentMaxTier(level, config);
        if (max <= 0.0D) {
            return 0;
        }
        return Mth.clamp((int) Math.ceil(max), 0, config.tierCap.get());
    }

    private static double difficultyFactor(Difficulty difficulty, MobEnhancementConfig.Config config) {
        return switch (difficulty) {
            case PEACEFUL -> 0.0D;
            case EASY -> config.easyFactor.get();
            case NORMAL -> config.normalFactor.get();
            case HARD -> config.hardFactor.get();
        };
    }

    private static int varyTier(int entityTier, RandomSource random, MobEnhancementConfig.Config config) {
        int variance = config.tierVariance.get();
        int delta = variance > 0 ? random.nextInt(variance * 2 + 1) - variance : 0;
        return Mth.clamp(entityTier + delta, 1, config.tierCap.get());
    }

    /**
     * 构建一件带强化等级、随机属性与随机耐久的匠魂装备。
     *
     * @param forcedDropModifier 非空时无视 dropChance 必定预装渗透槽并固定赋予该词条（远程怪物主手弓使用 恶袭）
     */
    private static ItemStack buildTool(IModifiable item, int tier, ServerLevel level, RandomSource random,
                                       MobEnhancementConfig.Config config, @Nullable ModifierId forcedDropModifier) {
        ItemStack stack = ToolBuildHandler.buildItemRandomMaterials(item, random);
        if (stack.isEmpty()) {
            return ItemStack.EMPTY;
        }
        ToolStack tool = ToolStack.from(stack);
        if (tier > 0) {
            tool.addModifier(EnhancementHandler.modifierId(), tier);
            // 强化槽位：按强化配置的起始等级与间隔发放对应数量的升级 / 防御 / 能力槽
            EnhancementHandler.grantMobTierSlots(tool, tier);
            applyAttributes(tool, tier, level, random, config);
            // 渗透槽：里程碑空闲槽 + 配置概率预装锁定槽（默认 10%；远程怪物主手弓必定预装恶袭）
            InfiltrationData.applyMobGeneration(tool, tier, random, config, forcedDropModifier);
            tool.rebuildStats();
        }
        applyDurability(tool, random, config);
        return stack;
    }

    /** 从对应分类的属性池中随机写入若干条属性 */
    private static void applyAttributes(ToolStack tool, int tier, ServerLevel level, RandomSource random,
                                        MobEnhancementConfig.Config config) {
        int min = config.attributeCountMin.get();
        int max = config.attributeCountMax.get();
        if (max <= 0) {
            return;
        }
        int count = min + random.nextInt(Math.max(1, max - min + 1));
        List<EnhancementAttribute> pool = new ArrayList<>(List.of(EnhancementCategory.detect(tool).pool()));
        float scale = EnhancementHandler.scale(level, tool);
        CompoundTag attributes = new CompoundTag();
        for (int i = 0; i < count && !pool.isEmpty(); i++) {
            EnhancementAttribute attribute = pool.remove(random.nextInt(pool.size()));
            attributes.putFloat(attribute.getId(), attribute.getValue(scale, tier));
        }
        if (!attributes.isEmpty()) {
            tool.getPersistentData().put(EnhancementHandler.ATTRIBUTE_KEY, attributes);
        }
    }

    private static void applyDurability(ToolStack tool, RandomSource random, MobEnhancementConfig.Config config) {
        int maxDurability = tool.getStats().getInt(ToolStats.DURABILITY);
        if (maxDurability <= 0) {
            return;
        }
        double min = config.durabilityMin.get();
        double max = config.durabilityMax.get();
        float factor = (float) (min + random.nextDouble() * Math.max(0.0D, max - min));
        tool.setDamage((int) (maxDurability * (1.0F - Math.min(1.0F, factor))));
    }

    /** 名称后缀等阶：僵尸·11阶 */
    private static void applyName(Mob mob, List<Integer> tiers, MobEnhancementConfig.Config config) {
        int average = (int) Math.ceil(tiers.stream().mapToInt(Integer::intValue).average().orElse(0.0D));
        mob.getPersistentData().putInt(TIER_KEY, average);
        mob.setCustomName(Component.translatable("mob.inkinessgold.tier", baseName(mob), average));
        mob.setCustomNameVisible(config.nameVisible.get());
        applyTierHealth(mob, average, config);
    }

    /** 已标记生物按存档等阶补齐生命值（旧存档兼容 / 配置变更后在下次加载时生效） */
    private static void applyStoredTierHealth(Mob mob, MobEnhancementConfig.Config config) {
        int tier = mob.getPersistentData().getInt(TIER_KEY);
        if (tier > 0) {
            applyTierHealth(mob, tier, config);
        }
    }

    /** 每一阶提供固定最大生命值加成；固定 UUID 的永久修饰符随实体保存，不会随区块重载叠加 */
    private static void applyTierHealth(Mob mob, int tier, MobEnhancementConfig.Config config) {
        AttributeInstance attribute = mob.getAttribute(Attributes.MAX_HEALTH);
        if (attribute == null) {
            return;
        }
        double amount = tier * (double) config.tierHealthPerTier.get();
        AttributeModifier existing = attribute.getModifier(TIER_HEALTH_ID);
        if (existing != null && existing.getAmount() == amount) {
            return;
        }
        attribute.removeModifier(TIER_HEALTH_ID);
        if (amount <= 0.0D) {
            return;
        }
        attribute.addPermanentModifier(new AttributeModifier(TIER_HEALTH_ID, TIER_HEALTH_NAME, amount,
                AttributeModifier.Operation.ADDITION));
        // 首次获得加成时补满血量，避免生成瞬间仍是原版血量
        if (existing == null) {
            mob.setHealth(mob.getMaxHealth());
        }
    }

    /** 读取/记录实体原始名称，避免 GM 道具多次刷新时等阶后缀叠加 */
    private static Component baseName(Mob mob) {
        CompoundTag data = mob.getPersistentData();
        String json = data.getString(BASE_NAME_KEY);
        if (!json.isEmpty()) {
            try {
                return Component.Serializer.fromJson(json);
            } catch (Exception exception) {
                InkinessGoldMod.LOGGER.debug("无法解析生物基础名称：{}", json, exception);
            }
        }
        Component base = mob.hasCustomName() && mob.getCustomName() != null
                ? mob.getCustomName()
                : Component.translatable(mob.getType().getDescriptionId());
        data.putString(BASE_NAME_KEY, Component.Serializer.toJson(base));
        return base;
    }
}
