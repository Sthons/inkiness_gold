package com.sthons.inkinessgold.infiltration;

import com.sthons.inkinessgold.InkinessGoldMod;
import com.sthons.inkinessgold.config.MobEnhancementConfig;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import slimeknights.tconstruct.library.modifiers.ModifierId;
import slimeknights.tconstruct.library.modifiers.ModifierManager;
import slimeknights.tconstruct.library.tools.SlotType;
import slimeknights.tconstruct.library.tools.item.IModifiable;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.nbt.ModDataNBT;
import slimeknights.tconstruct.library.tools.nbt.ToolDataNBT;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;
import slimeknights.tconstruct.common.TinkerTags;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * 渗透槽的持久化数据与赋予逻辑。
 * <p>
 * 一件装备最多三个渗透槽来源：怪物掉落装备按配置概率（默认 10%）获得的预装锁定槽、强化等级 9 级和 49 级各获得的空闲槽。
 * 骷髅类远程怪物主手的匠魂弓必定获得预装锁定槽且词条固定为 恶袭（evil_raid）。
 * 获得任意新槽位都会刷新随机附魔光效颜色，槽位消耗后光效仍保留。
 */
public final class InfiltrationData {
    /** 自定义槽位类型：渗透槽 */
    public static final SlotType SLOT = SlotType.getOrCreate("infiltration");

    private static final ResourceLocation KEY_HISTORY = InkinessGoldMod.getResource("infil_history");
    private static final ResourceLocation KEY_GLINT = InkinessGoldMod.getResource("infil_glint_color");
    /** 已授予过里程碑槽位的强化等级记录：等级 -> true */
    private static final ResourceLocation KEY_GRANTED_LEVELS = InkinessGoldMod.getResource("infil_granted_levels");
    /** 旧版固定 9 / 49 级里程碑标记，用于兼容已存档装备 */
    private static final ResourceLocation KEY_LEGACY_MILESTONE_9 = InkinessGoldMod.getResource("infil_milestone_9");
    private static final ResourceLocation KEY_LEGACY_MILESTONE_49 = InkinessGoldMod.getResource("infil_milestone_49");
    private static final ResourceLocation KEY_DROP_SLOT = InkinessGoldMod.getResource("infil_drop_slot");
    /** 通过渗透槽方式加入的词条等级计数（modifier id -> 层数），用于显示（渗透+N）后缀 */
    public static final ResourceLocation KEY_COUNTS = InkinessGoldMod.getResource("infil_counts");

    private InfiltrationData() {
    }

    /** 提前加载静态槽位类型，确保在配方/工具提示读取前完成注册 */
    public static void init() {
        // 触发静态初始化
    }

    /* 读取 */

    public static boolean hasHistory(IToolStackView tool) {
        return tool.getPersistentData().getBoolean(KEY_HISTORY);
    }

    public static boolean hasHistory(ItemStack stack) {
        if (!(stack.getItem() instanceof IModifiable)) {
            return false;
        }
        return hasHistory(ToolStack.from(stack));
    }

    /** 读取随机光效颜色，0xRRGGBB；无历史时返回白色 */
    public static int getGlintColor(IToolStackView tool) {
        if (!hasHistory(tool)) {
            return 0xFFFFFF;
        }
        int color = tool.getPersistentData().getInt(KEY_GLINT);
        return color == 0 ? 0xFFFFFF : color;
    }

    public static int getGlintColor(ItemStack stack) {
        if (!(stack.getItem() instanceof IModifiable)) {
            return 0xFFFFFF;
        }
        return getGlintColor(ToolStack.from(stack));
    }

    /** 是否为怪物掉落时自带预装锁定渗透槽的装备 */
    public static boolean hasDropSlot(IToolStackView tool) {
        return tool.getPersistentData().getBoolean(KEY_DROP_SLOT);
    }

    public static boolean hasDropSlot(ItemStack stack) {
        if (!(stack.getItem() instanceof IModifiable)) {
            return false;
        }
        return hasDropSlot(ToolStack.from(stack));
    }

    public static int getFreeSlots(IToolStackView tool) {
        return tool.getFreeSlots(SLOT);
    }

    public static int getInfiltratedCount(IToolStackView tool, ModifierId id) {
        CompoundTag counts = tool.getPersistentData().getCompound(KEY_COUNTS);
        return counts.getInt(id.toString());
    }

    /* 写入 */

    /** 获得一个空闲渗透槽（强化等级 9/49 里程碑） */
    private static void grantFreeSlot(ToolStack tool, RandomSource random) {
        ToolDataNBT data = tool.getPersistentData();
        data.addSlots(SLOT, 1);
        refreshHistoryAndGlint(data, random);
    }

    /** 获得预装锁定渗透槽：立即随机赋予一条 1 级词条，槽位锁定不可用于工匠砧 */
    private static void grantDropSlot(ToolStack tool, RandomSource random, MobEnhancementConfig.Config config) {
        ItemStack stack = tool.createStack();
        grantDropSlot(tool, random, pickRandomModifier(stack, random, config));
    }

    /** 获得预装锁定渗透槽并赋予指定词条（远程怪物主手弓固定赋予 恶袭） */
    private static void grantDropSlot(ToolStack tool, RandomSource random, @Nullable ModifierId forcedModifier) {
        ToolDataNBT data = tool.getPersistentData();
        data.putBoolean(KEY_DROP_SLOT, true);
        refreshHistoryAndGlint(data, random);
        if (forcedModifier != null) {
            addInfiltratedModifier(tool, forcedModifier);
        }
    }

    /** 获得新槽位时刷新随机附魔光效颜色（覆盖原有颜色） */
    private static void refreshHistoryAndGlint(ModDataNBT data, RandomSource random) {
        data.putBoolean(KEY_HISTORY, true);
        int color = Mth.hsvToRgb(random.nextFloat(), 0.65F + random.nextFloat() * 0.35F, 1.0F);
        data.putInt(KEY_GLINT, color & 0xFFFFFF);
    }

    /** 通过渗透槽方式加入词条：等级 +1 并记录渗透计数（部件词条等级按 1 级处理） */
    public static void addInfiltratedModifier(ToolStack tool, ModifierId id) {
        tool.addModifier(id, 1);
        ModDataNBT data = tool.getPersistentData();
        CompoundTag counts = data.getCompound(KEY_COUNTS);
        String key = id.toString();
        counts.putInt(key, counts.getInt(key) + 1);
        data.put(KEY_COUNTS, counts);
    }

    /** 消耗一个空闲渗透槽 */
    public static void consumeSlot(ToolStack tool) {
        ToolDataNBT data = tool.getPersistentData();
        if (data.getSlots(SLOT) > 0) {
            data.addSlots(SLOT, -1);
        }
    }

    /**
     * 强化等级变化时按配置的里程碑等级列表授予空闲渗透槽：
     * 每跨过一个配置等级（且该等级此前未授予过）获得 1 个空闲槽；
     * 例如 [9, 49] 表示 9 级和 49 级各 1 个，[1,2,3,4,5] 表示 1~5 级每级 1 个（满级共 5 个）。
     * 只在等级上升时首次授予，之后失败掉级不回收槽位与光效。
     */
    public static void onEnhancementLevelChanged(ToolStack tool, int oldLevel, int newLevel, RandomSource random,
                                                 MobEnhancementConfig.Config config) {
        if (newLevel <= oldLevel) {
            return;
        }
        List<?> configuredLevels = config.infiltrationSlotLevels.get();
        if (configuredLevels == null || configuredLevels.isEmpty()) {
            return;
        }
        ModDataNBT data = tool.getPersistentData();
        CompoundTag granted = data.getCompound(KEY_GRANTED_LEVELS);
        for (Object element : configuredLevels) {
            if (!(element instanceof Number number)) {
                continue;
            }
            int level = number.intValue();
            if (level < 1 || oldLevel >= level || newLevel < level) {
                continue;
            }
            String key = Integer.toString(level);
            if (granted.getBoolean(key)) {
                continue;
            }
            // 兼容旧版固定 9 / 49 级里程碑标记：已授予过的旧装备不再重复发放
            boolean legacyGranted = (level == 9 && data.getBoolean(KEY_LEGACY_MILESTONE_9))
                    || (level == 49 && data.getBoolean(KEY_LEGACY_MILESTONE_49));
            granted.putBoolean(key, true);
            if (!legacyGranted) {
                grantFreeSlot(tool, random);
            }
        }
        data.put(KEY_GRANTED_LEVELS, granted);
    }

    /** 怪物生成装备时：先按强化等级授予里程碑槽位，再按概率授予预装锁定槽 */
    public static void applyMobGeneration(ToolStack tool, int tier, RandomSource random,
                                          MobEnhancementConfig.Config config) {
        applyMobGeneration(tool, tier, random, config, null);
    }

    /**
     * 怪物生成装备时：先按强化等级授予里程碑槽位，再处理预装锁定槽。
     * forcedDropModifier 非空时无视 dropChance 必定预装，并固定赋予该词条（远程怪物主手弓使用 恶袭）。
     */
    public static void applyMobGeneration(ToolStack tool, int tier, RandomSource random,
                                          MobEnhancementConfig.Config config,
                                          @Nullable ModifierId forcedDropModifier) {
        onEnhancementLevelChanged(tool, 0, tier, random, config);
        ModDataNBT data = tool.getPersistentData();
        if (data.getBoolean(KEY_DROP_SLOT)) {
            return;
        }
        if (forcedDropModifier != null) {
            grantDropSlot(tool, random, forcedDropModifier);
        } else if (random.nextDouble() < config.infiltrationDropChance.get()) {
            grantDropSlot(tool, random, config);
        }
    }

    /* 随机词条池 */

    @Nullable
    private static ModifierId pickRandomModifier(ItemStack stack, RandomSource random,
                                                 MobEnhancementConfig.Config config) {
        List<? extends String> raw = selectPool(stack, config);
        List<ModifierId> valid = collectCandidates(raw, config.infiltrationBlacklist.get());
        if (valid.isEmpty()) {
            return null;
        }
        return valid.get(random.nextInt(valid.size()));
    }

    /**
     * 把词条池条目解析为合法词条 ID 列表，并排除黑名单中的词条：
     * - 精确 ID：如 {@code inkinessgold:mark}，仅当词条已注册时保留；
     * - {@code *}：收录当前所有已注册词条（含其他匠魂附属模组注册的词条）；
     * - {@code 命名空间:*}：收录该命名空间下的所有已注册词条，如 {@code tconstruct:*}；
     * - 黑名单条目支持同样的写法（精确 ID、命名空间:*、*），命中即排除。
     */
    private static List<ModifierId> collectCandidates(List<? extends String> raw,
                                                      List<? extends String> blacklistRaw) {
        Set<ModifierId> blocked = new LinkedHashSet<>();
        Set<String> blockedNamespaces = new LinkedHashSet<>();
        boolean blockAll = false;
        for (String entry : blacklistRaw) {
            if (entry == null) {
                continue;
            }
            String trimmed = entry.trim();
            if (trimmed.isEmpty()) {
                continue;
            }
            if ("*".equals(trimmed)) {
                blockAll = true;
                continue;
            }
            if (trimmed.endsWith(":*")) {
                String namespace = trimmed.substring(0, trimmed.length() - 2).trim();
                if (!namespace.isEmpty()) {
                    blockedNamespaces.add(namespace);
                }
                continue;
            }
            ModifierId id = ModifierId.tryParse(trimmed);
            if (id != null) {
                blocked.add(id);
            }
        }
        if (blockAll) {
            return new ArrayList<>();
        }

        Set<ModifierId> valid = new LinkedHashSet<>();
        boolean wildcardAll = false;
        Set<String> wildcardNamespaces = new LinkedHashSet<>();
        for (String entry : raw) {
            if (entry == null) {
                continue;
            }
            String trimmed = entry.trim();
            if (trimmed.isEmpty()) {
                continue;
            }
            if ("*".equals(trimmed)) {
                wildcardAll = true;
                continue;
            }
            if (trimmed.endsWith(":*")) {
                String namespace = trimmed.substring(0, trimmed.length() - 2).trim();
                if (!namespace.isEmpty()) {
                    wildcardNamespaces.add(namespace);
                }
                continue;
            }
            ModifierId id = ModifierId.tryParse(trimmed);
            if (id != null && ModifierManager.INSTANCE.contains(id)
                    && !blocked.contains(id) && !blockedNamespaces.contains(id.getNamespace())) {
                valid.add(id);
            }
        }
        if (wildcardAll || !wildcardNamespaces.isEmpty()) {
            final boolean includeAll = wildcardAll;
            final Set<String> namespaces = wildcardNamespaces;
            ModifierManager.INSTANCE.getAllLocations().forEach(location -> {
                if (!includeAll && !namespaces.contains(location.getNamespace())) {
                    return;
                }
                if (blockedNamespaces.contains(location.getNamespace())) {
                    return;
                }
                ModifierId id = new ModifierId(location);
                if (blocked.contains(id)) {
                    return;
                }
                if (ModifierManager.INSTANCE.contains(id)) {
                    valid.add(id);
                }
            });
        }
        // 恶袭仅通过远程怪物主手弓的固定预装槽位出现，永不进入随机词条池
        valid.remove(com.sthons.inkinessgold.modifier.ModModifiers.EVIL_RAID.getId());
        return new ArrayList<>(valid);
    }

    private static List<? extends String> selectPool(ItemStack stack, MobEnhancementConfig.Config config) {
        if (stack.is(TinkerTags.Items.ARMOR)) {
            return config.infiltrationArmorPool.get();
        }
        if (stack.is(TinkerTags.Items.RANGED)) {
            return config.infiltrationRangedPool.get();
        }
        if (stack.is(TinkerTags.Items.MELEE_WEAPON)) {
            return config.infiltrationMeleePool.get();
        }
        if (stack.is(TinkerTags.Items.HARVEST)) {
            return config.infiltrationHarvestPool.get();
        }
        return config.infiltrationMeleePool.get();
    }
}
