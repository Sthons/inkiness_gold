package com.sthons.inkinessgold.experience;

import com.sthons.inkinessgold.InkinessGoldMod;
import com.sthons.inkinessgold.config.ExperienceConfig;
import com.sthons.inkinessgold.util.ExperienceUtils;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerXpEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import slimeknights.tconstruct.common.TinkerTags;
import slimeknights.tconstruct.library.modifiers.ModifierId;
import slimeknights.tconstruct.library.tools.helper.ModifierUtil;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

import java.util.List;

/**
 * 经验体系事件处理：
 * 1. 经验修复：PlayerXpEvent.XpChange 获得经验时，修复背包/护甲/副手中带 experience_repair 词条的匠魂装备；
 * 2. 经验护盾：LivingHurtEvent 玩家受伤时，汇总护甲与副手上 experience_shield 词条等级，
 *    按伤害量扣除玩家总经验抵消伤害，经验不足的部分正常承受。
 */
@Mod.EventBusSubscriber(modid = InkinessGoldMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ExperienceHandler {
    private static final ModifierId EXPERIENCE_REPAIR = new ModifierId(InkinessGoldMod.MOD_ID, "experience_repair");
    private static final ModifierId EXPERIENCE_SHIELD = new ModifierId(InkinessGoldMod.MOD_ID, "experience_shield");
    private static final EquipmentSlot[] SHIELD_SLOTS = {
            EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET, EquipmentSlot.OFFHAND
    };

    private ExperienceHandler() {
    }

    /**
     * 经验修复：获得正经验时，按 durabilityPerXp 修复带词条的装备耐久，并扣减本次获得的经验。
     * 负经验（经验护盾扣除等）直接忽略。
     */
    @SubscribeEvent
    public static void onXpChange(PlayerXpEvent.XpChange event) {
        if (!ExperienceConfig.CONFIG.repairEnabled.get()) {
            return;
        }
        int amount = event.getAmount();
        if (amount <= 0) {
            return;
        }
        Player player = event.getEntity();
        if (player.level().isClientSide) {
            return;
        }
        double durabilityPerXp = ExperienceConfig.CONFIG.repairDurabilityPerXp.get();
        if (durabilityPerXp <= 0.0D) {
            return;
        }
        int remaining = amount;
        remaining = repairFromStacks(player.getInventory().items, remaining, durabilityPerXp);
        remaining = repairFromStacks(player.getInventory().armor, remaining, durabilityPerXp);
        remaining = repairFromStacks(player.getInventory().offhand, remaining, durabilityPerXp);
        if (remaining != amount) {
            event.setAmount(remaining);
        }
    }

    private static int repairFromStacks(List<ItemStack> stacks, int remainingXp, double durabilityPerXp) {
        int remaining = remainingXp;
        for (ItemStack stack : stacks) {
            if (remaining <= 0) {
                break;
            }
            if (stack.isEmpty() || !stack.is(TinkerTags.Items.MODIFIABLE)) {
                continue;
            }
            if (ModifierUtil.getModifierLevel(stack, EXPERIENCE_REPAIR) <= 0) {
                continue;
            }
            ToolStack tool = ToolStack.from(stack);
            if (tool.isBroken() || tool.isUnbreakable()) {
                continue;
            }
            int damage = tool.getDamage();
            if (damage <= 0) {
                continue;
            }
            int xpToFull = (int) Math.ceil(damage / durabilityPerXp);
            int xpUse = Math.min(remaining, xpToFull);
            int repaired = (int) Math.floor(xpUse * durabilityPerXp);
            if (repaired <= 0) {
                continue;
            }
            repaired = Math.min(repaired, damage);
            tool.setDamage(damage - repaired);
            remaining -= xpUse;
        }
        return remaining;
    }

    /**
     * 经验护盾：在最高优先级处理，确保在护甲与其他减伤计算之后再结算经验抵消。
     */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onLivingHurt(LivingHurtEvent event) {
        if (!ExperienceConfig.CONFIG.shieldEnabled.get()) {
            return;
        }
        if (!(event.getEntity() instanceof Player player)) {
            return;
        }
        if (player.level().isClientSide) {
            return;
        }
        // 无视无敌/虚空类伤害（如 /kill、掉出世界）不触发护盾
        if (event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)) {
            return;
        }
        float amount = event.getAmount();
        if (amount <= 0.0F) {
            return;
        }
        int level = getShieldLevel(player);
        if (level <= 0) {
            return;
        }
        double costPerDamage = ExperienceUtils.shieldCostPerDamage(level);
        if (costPerDamage <= 0.0D) {
            return;
        }
        int available = player.totalExperience;
        if (available <= 0) {
            return;
        }
        double neededXp = amount * costPerDamage;
        if (available >= neededXp) {
            int spent = Math.min((int) Math.ceil(neededXp), available);
            if (spent > 0) {
                player.giveExperiencePoints(-spent);
            }
            event.setAmount(0.0F);
        } else {
            double absorbed = available / costPerDamage;
            player.giveExperiencePoints(-available);
            float remaining = (float) Math.max(0.0D, amount - absorbed);
            event.setAmount(remaining);
        }
    }

    /**
     * 汇总护甲四件与副手上 experience_shield 的词条等级，按最高等级截断。
     */
    private static int getShieldLevel(Player player) {
        int total = 0;
        for (EquipmentSlot slot : SHIELD_SLOTS) {
            ItemStack stack = player.getItemBySlot(slot);
            if (stack.isEmpty() || !stack.is(TinkerTags.Items.MODIFIABLE)) {
                continue;
            }
            int level = ModifierUtil.getModifierLevel(stack, EXPERIENCE_SHIELD);
            if (level <= 0) {
                continue;
            }
            if (ToolStack.from(stack).isBroken()) {
                continue;
            }
            total += level;
        }
        int maxLevel = Math.max(1, ExperienceConfig.CONFIG.maxLevel.get());
        return Math.min(total, maxLevel);
    }
}
