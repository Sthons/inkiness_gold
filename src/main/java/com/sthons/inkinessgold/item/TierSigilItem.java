package com.sthons.inkinessgold.item;

import com.sthons.inkinessgold.config.MobEnhancementConfig;
import com.sthons.inkinessgold.network.EnhancementNetwork;
import com.sthons.inkinessgold.world.TierRegionData;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import javax.annotation.Nullable;
import java.util.List;

/**
 * 阶序铭印：右键使用后永久提升所在区块及周围共 9 个区块内特殊生物的最低等阶。
 */
public class TierSigilItem extends Item {
    public TierSigilItem(Properties properties) {
        super(properties);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!(level instanceof ServerLevel serverLevel)) {
            return InteractionResultHolder.sidedSuccess(stack, true);
        }
        MobEnhancementConfig.Config config = MobEnhancementConfig.CONFIG;
        int radius = config.tierSigilRadius.get();
        int step = config.tierSigilStep.get();
        int cap = config.tierCap.get();
        int newMin = TierRegionData.raise(serverLevel, player.blockPosition(), radius, step, cap);
        // 数值变化后同步给同维度玩家，手持铭印时能立即看到新区块等级
        EnhancementNetwork.broadcastTierRegions(serverLevel);
        int chunks = (radius * 2 + 1) * (radius * 2 + 1);
        player.displayClientMessage(Component.translatable("message.inkinessgold.tier_sigil", chunks, newMin), false);
        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
        }
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.inkinessgold.tier_sigil.tooltip").withStyle(ChatFormatting.GRAY));
        MobEnhancementConfig.Config config = MobEnhancementConfig.CONFIG;
        if (config != null) {
            int maxTier = config.tierCap.get();
            tooltip.add(Component.translatable("item.inkinessgold.tier_sigil.tooltip.max_tier", maxTier)
                    .withStyle(ChatFormatting.GRAY));
        }
    }
}
