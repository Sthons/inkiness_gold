package com.sthons.inkinessgold.item;

import com.sthons.inkinessgold.mob.MobEquipmentHandler;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

/**
 * GM 道具：右键生物，将其转变为带随机阶数与匠魂装备的强化生物。
 */
public class MobEnhancerItem extends Item {
    public MobEnhancerItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        if (!player.isCreative()) {
            return InteractionResult.PASS;
        }
        if (player.level().isClientSide) {
            return InteractionResult.SUCCESS;
        }
        if (!(target instanceof Mob mob)) {
            return InteractionResult.PASS;
        }
        MobEquipmentHandler.forceEquip(mob);
        return InteractionResult.CONSUME;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.inkinessgold.mob_enhancer.tooltip")
                .withStyle(ChatFormatting.GRAY));
    }
}
