package com.sthons.inkinessgold.enhancement;

import com.sthons.inkinessgold.infiltration.InfiltrationData;

import com.sthons.inkinessgold.InkinessGoldMod;
import com.sthons.inkinessgold.block.entity.EnhancementTableBlockEntity;
import com.sthons.inkinessgold.config.EnhancementConfig;
import com.sthons.inkinessgold.config.MobEnhancementConfig;
import com.sthons.inkinessgold.modifier.ModModifiers;
import com.sthons.inkinessgold.network.EnhancementNetwork;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import slimeknights.tconstruct.library.modifiers.ModifierId;
import slimeknights.tconstruct.library.tools.SlotType;
import slimeknights.tconstruct.library.tools.definition.module.material.ToolPartsHook;
import slimeknights.tconstruct.library.tools.item.IModifiable;
import slimeknights.tconstruct.library.tools.nbt.IToolContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;
import slimeknights.tconstruct.library.tools.part.IToolPart;

import java.util.ArrayList;
import java.util.List;

/**
 * 强化系统的核心数值与结算逻辑（全部在服务端执行）。
 */
public final class EnhancementHandler {
    /** 已获得属性在工具持久化数据中的键 */
    public static final ResourceLocation ATTRIBUTE_KEY = InkinessGoldMod.getResource("enhancement_attributes");
    /** 历史最高强化等级的键：掉级后重新升回不重复发放属性三选一与能力槽 */
    private static final ResourceLocation MAX_LEVEL_KEY = InkinessGoldMod.getResource("enhancement_max_level");
    /** 每次强化成功提供的属性条目数量 */
    public static final int OFFER_COUNT = 3;

    private EnhancementHandler() {
    }

    public static ModifierId modifierId() {
        return ModModifiers.ENHANCEMENT.getId();
    }

    /* 等级 */

    public static int getLevel(IToolStackView tool) {
        return tool.getModifierLevel(modifierId());
    }

    public static int getLevel(ItemStack stack) {
        if (!(stack.getItem() instanceof IModifiable)) {
            return 0;
        }
        return getLevel(ToolStack.from(stack));
    }

    /** 历史最高强化等级；旧存档没有记录时按当前等级处理 */
    private static int getMaxLevel(IToolStackView tool, int currentLevel) {
        return Math.max(tool.getPersistentData().getInt(MAX_LEVEL_KEY), currentLevel);
    }

    /* 成功率 */

    /** 等级衰减后的基础成功率 */
    public static float baseChance(int level) {
        EnhancementConfig.Config config = EnhancementConfig.CONFIG;
        double chance = config.baseChance.get() * Math.pow(config.chanceDecay.get(), level);
        return (float) Mth.clamp(chance, config.minChance.get(), config.maxChance.get());
    }

    /** 指定材料在当前等级下的成功率 */
    public static float successChance(EnhancementMaterial material, int level) {
        if (material == null) {
            return 0.0F;
        }
        EnhancementConfig.Config config = EnhancementConfig.CONFIG;
        double chance = switch (material.getChanceMode()) {
            case BASE -> baseChance(level);
            case FIXED -> material.getFixedChance();
            case HALF -> baseChance(level) * material.getChanceMultiplier();
            // 灵白金粒只提升上限内的成功率，不允许突破 maxChance
            case MULTIPLY -> Math.min(config.maxChance.get(), baseChance(level) * material.getChanceMultiplier());
        };
        return (float) Mth.clamp(chance, 0.0D, 1.0D);
    }

    /* 材料单位系数 */

    /** S = clamp(unitBase + unitCoefficient * 全部部件材料单位之和, unitMin, unitMax) */
    public static float scale(ServerLevel level, IToolStackView tool) {
        int units = 0;
        for (IToolPart part : ToolPartsHook.parts(tool.getDefinition())) {
            units += PartCosts.get(level, part.asItem());
        }
        EnhancementConfig.Config config = EnhancementConfig.CONFIG;
        double scale = config.unitBase.get() + config.unitCoefficient.get() * units;
        return (float) Mth.clamp(scale, config.unitMin.get(), config.unitMax.get());
    }

    /* 属性存取 */

    /** 读取工具已叠加的属性数值 */
    public static float getStoredValue(IToolContext context, EnhancementAttribute attribute) {
        CompoundTag attributes = context.getPersistentData().getCompound(ATTRIBUTE_KEY);
        return attributes.getFloat(attribute.getId());
    }

    private static void addStoredValue(ToolStack tool, EnhancementAttribute attribute, float value) {
        CompoundTag attributes = tool.getPersistentData().getCompound(ATTRIBUTE_KEY);
        attributes.putFloat(attribute.getId(), attributes.getFloat(attribute.getId()) + value);
        tool.getPersistentData().put(ATTRIBUTE_KEY, attributes);
    }

    /* 结算 */

    /** 点击「强化」按钮后的结算 */
    public static void roll(ServerPlayer player, EnhancementTableBlockEntity table) {
        ItemStack toolStack = table.getItem(EnhancementTableBlockEntity.TOOL_SLOT);
        if (!(toolStack.getItem() instanceof IModifiable)) {
            return;
        }
        EnhancementMaterial material = EnhancementMaterial.byStack(table.getItem(EnhancementTableBlockEntity.MATERIAL_SLOT));
        if (material == null) {
            return;
        }

        ToolStack tool = ToolStack.from(toolStack);
        int level = getLevel(tool);
        RandomSource random = player.getRandom();
        float chance = successChance(material, level);

        // 无论成败都消耗一份材料
        table.getItem(EnhancementTableBlockEntity.MATERIAL_SLOT).shrink(1);
        table.setChanged();

        if (random.nextFloat() < chance) {
            int gained = material.getLevels();
            if (material.isCritical()) {
                gained += pickWeighted(random, EnhancementConfig.readWeights(EnhancementConfig.CONFIG.zhenNuggetCritWeights)) + 1;
            }
            int newLevel = level + gained;
            boolean newRecord = applyLevels(tool, level, newLevel, random);
            if (newRecord) {
                float scale = scale(player.serverLevel(), tool);
                List<EnhancementOffer> offers = rollOffers(EnhancementCategory.detect(tool), scale, gained, random);
                table.setPending(player.getUUID(), offers);
                EnhancementNetwork.sendOffers(player, table.getBlockPos(), offers);
            } else {
                // 掉级后重新升回已到达过的等级：不再重复给属性三选一
                table.clearPending();
                EnhancementNetwork.sendOffers(player, table.getBlockPos(), List.of());
            }
            player.sendSystemMessage(Component.translatable("enhancement.inkinessgold.success", gained, newLevel));
        } else if (material.resetsOnFailure()) {
            if (level > 0) {
                tool.removeModifier(modifierId(), level);
            }
            table.clearPending();
            player.sendSystemMessage(Component.translatable("enhancement.inkinessgold.failure.reset"));
        } else {
            int loss = pickWeighted(random, EnhancementConfig.readWeights(EnhancementConfig.CONFIG.penaltyWeights)) + 1;
            int target = Math.max(0, level - loss);
            if (target < level) {
                tool.removeModifier(modifierId(), level - target);
            }
            table.clearPending();
            player.sendSystemMessage(Component.translatable("enhancement.inkinessgold.failure.penalty", level - target, target));
        }
        table.setChanged();
    }

    /** 玩家选定属性 */
    public static boolean choose(ServerPlayer player, EnhancementTableBlockEntity table, String attributeId) {
        if (!table.isPending(player.getUUID())) {
            return false;
        }
        EnhancementOffer offer = null;
        for (EnhancementOffer candidate : table.getPendingOffers()) {
            if (candidate.attributeId().equals(attributeId)) {
                offer = candidate;
                break;
            }
        }
        if (offer == null) {
            return false;
        }
        EnhancementAttribute attribute = offer.attribute();
        if (attribute == null) {
            return false;
        }
        ItemStack toolStack = table.getItem(EnhancementTableBlockEntity.TOOL_SLOT);
        if (!(toolStack.getItem() instanceof IModifiable)) {
            return false;
        }
        ToolStack tool = ToolStack.from(toolStack);
        addStoredValue(tool, attribute, offer.value());
        tool.rebuildStats();
        table.clearPending();
        table.setChanged();
        EnhancementNetwork.sendOffers(player, table.getBlockPos(), List.of());
        player.sendSystemMessage(Component.translatable("enhancement.inkinessgold.chosen", offer.display()));
        return true;
    }

    /* 强化槽位 */

    /** 达到指定强化等级时累计应获得的槽位数：max(0, floor((level - startLevel) / interval)) */
    public static int slotsForLevel(int level, int startLevel, int interval) {
        if (interval <= 0 || level < startLevel) {
            return 0;
        }
        return (level - startLevel) / interval;
    }

    public static int upgradeSlotsForLevel(int level) {
        EnhancementConfig.Config config = EnhancementConfig.CONFIG;
        return slotsForLevel(level, config.upgradeSlotStartLevel.get(), config.upgradeSlotInterval.get());
    }

    public static int defenseSlotsForLevel(int level) {
        EnhancementConfig.Config config = EnhancementConfig.CONFIG;
        return slotsForLevel(level, config.defenseSlotStartLevel.get(), config.defenseSlotInterval.get());
    }

    public static int abilitySlotsForLevel(int level) {
        EnhancementConfig.Config config = EnhancementConfig.CONFIG;
        return slotsForLevel(level, config.abilitySlotStartLevel.get(), config.abilitySlotInterval.get());
    }

    private static void grantSlotDifference(ToolStack tool, SlotType type, int oldCount, int newCount) {
        if (newCount > oldCount) {
            tool.getPersistentData().addSlots(type, newCount - oldCount);
        }
    }

    /** 怪物生成装备时按等阶一次性发放对应的升级 / 防御 / 能力槽位（与玩家强化同规则） */
    public static void grantMobTierSlots(ToolStack tool, int tier) {
        if (tier <= 0) {
            return;
        }
        tool.getPersistentData().putInt(MAX_LEVEL_KEY, Math.max(tool.getPersistentData().getInt(MAX_LEVEL_KEY), tier));
        grantSlotDifference(tool, SlotType.UPGRADE, 0, upgradeSlotsForLevel(tier));
        grantSlotDifference(tool, SlotType.DEFENSE, 0, defenseSlotsForLevel(tier));
        grantSlotDifference(tool, SlotType.ABILITY, 0, abilitySlotsForLevel(tier));
    }

    /**
     * 提升强化等级，并按配置补充升级 / 防御 / 能力槽；达到配置的渗透槽里程碑时授予空闲渗透槽。
     * <p>
     * 槽位与属性三选一都按「历史最高等级」结算：失败掉级后重新升回旧等级不会重复获得，
     * 只有超过历史最高等级的那一次才会继续发放。
     *
     * @return 本次提升是否创造了新的历史最高等级（决定是否发放属性三选一）
     */
    private static boolean applyLevels(ToolStack tool, int oldLevel, int newLevel, RandomSource random) {
        if (newLevel <= oldLevel) {
            return false;
        }
        tool.addModifier(modifierId(), newLevel - oldLevel);
        int storedMax = getMaxLevel(tool, oldLevel);
        int maxAfter = Math.max(storedMax, newLevel);
        if (maxAfter > storedMax) {
            tool.getPersistentData().putInt(MAX_LEVEL_KEY, maxAfter);
        }
        grantSlotDifference(tool, SlotType.UPGRADE, upgradeSlotsForLevel(storedMax), upgradeSlotsForLevel(maxAfter));
        grantSlotDifference(tool, SlotType.DEFENSE, defenseSlotsForLevel(storedMax), defenseSlotsForLevel(maxAfter));
        grantSlotDifference(tool, SlotType.ABILITY, abilitySlotsForLevel(storedMax), abilitySlotsForLevel(maxAfter));
        InfiltrationData.onEnhancementLevelChanged(tool, oldLevel, newLevel, random, MobEnhancementConfig.CONFIG);
        return newLevel > storedMax;
    }

    /** 随机抽取 3 条不重复属性 */
    private static List<EnhancementOffer> rollOffers(EnhancementCategory category, float scale, int gainedLevels, RandomSource random) {
        List<EnhancementAttribute> candidates = new ArrayList<>(List.of(category.pool()));
        List<EnhancementOffer> offers = new ArrayList<>(OFFER_COUNT);
        for (int i = 0; i < OFFER_COUNT && !candidates.isEmpty(); i++) {
            EnhancementAttribute attribute = candidates.remove(random.nextInt(candidates.size()));
            offers.add(new EnhancementOffer(attribute.getId(), attribute.getValue(scale, gainedLevels)));
        }
        return offers;
    }

    /** 按权重抽取下标 */
    private static int pickWeighted(RandomSource random, int[] weights) {
        int total = 0;
        for (int weight : weights) {
            total += weight;
        }
        if (total <= 0) {
            return 0;
        }
        int roll = random.nextInt(total);
        int accumulated = 0;
        for (int i = 0; i < weights.length; i++) {
            accumulated += weights[i];
            if (roll < accumulated) {
                return i;
            }
        }
        return weights.length - 1;
    }

    /** 当前强化等级的显示文本 */
    public static Component getLevelText(int level) {
        return Component.translatable("enhancement.inkinessgold.level", level);
    }

    private static final int[] ROMAN_VALUES = {1000, 900, 500, 400, 100, 90, 50, 40, 10, 9, 5, 4, 1};
    private static final String[] ROMAN_SYMBOLS = {"M", "CM", "D", "CD", "C", "XC", "L", "XL", "X", "IX", "V", "IV", "I"};

    /** 整数转罗马数字（如 38 -> XXXVIII），用于装备名称的强化等阶后缀 */
    public static String toRoman(int value) {
        if (value <= 0) {
            return String.valueOf(value);
        }
        StringBuilder builder = new StringBuilder();
        int remaining = value;
        for (int i = 0; i < ROMAN_VALUES.length; i++) {
            while (remaining >= ROMAN_VALUES[i]) {
                builder.append(ROMAN_SYMBOLS[i]);
                remaining -= ROMAN_VALUES[i];
            }
        }
        return builder.toString();
    }
}
