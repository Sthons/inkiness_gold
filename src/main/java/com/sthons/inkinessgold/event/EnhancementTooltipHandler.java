package com.sthons.inkinessgold.event;

import com.sthons.inkinessgold.InkinessGoldMod;
import com.sthons.inkinessgold.enhancement.EnhancementHandler;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import slimeknights.tconstruct.library.tools.item.IModifiable;

import java.util.List;

/**
 * 在带强化等阶的匠魂工具 / 护甲名称后追加罗马数字后缀（如“钻石剑·XXXVIII”）。
 */
@Mod.EventBusSubscriber(modid = InkinessGoldMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class EnhancementTooltipHandler {

    @SubscribeEvent
    public static void onTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        if (!(stack.getItem() instanceof IModifiable)) {
            return;
        }
        int level = EnhancementHandler.getLevel(stack);
        if (level <= 0) {
            return;
        }
        List<Component> lines = event.getToolTip();
        if (lines.isEmpty()) {
            return;
        }
        lines.set(0, lines.get(0).copy().append(Component.literal("·" + EnhancementHandler.toRoman(level))));
    }
}
