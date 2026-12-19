package com.sthons.inkinessgold.event;

import com.sthons.inkinessgold.InkinessGoldMod;
import com.sthons.inkinessgold.modifier.ModModifiers;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.player.ArrowLooseEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import slimeknights.tconstruct.library.tools.item.IModifiable;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

/**
 * 恶袭在弓上的右键蓄力拦截：
 * <ul>
 *   <li>右键按下时接管弓的使用流程并开始蓄力（不要求背包内有箭矢）；</li>
 *   <li>松开时取消原版/TConstruct 弓的射箭逻辑，改由 {@code EvilRaidModifier.beforeReleaseUsing} 发射黑色粒子流。</li>
 * </ul>
 */
@Mod.EventBusSubscriber(modid = InkinessGoldMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class EvilRaidEvents {

    private EvilRaidEvents() {
    }

    @SubscribeEvent
    public static void onRightClickItem(PlayerInteractEvent.RightClickItem event) {
        ItemStack stack = event.getItemStack();
        if (!hasEvilRaid(stack)) {
            return;
        }
        Player player = event.getEntity();
        if (player.isUsingItem()) {
            return;
        }
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.CONSUME);
        player.startUsingItem(event.getHand());
    }

    @SubscribeEvent
    public static void onArrowLoose(ArrowLooseEvent event) {
        if (hasEvilRaid(event.getBow())) {
            event.setCanceled(true);
        }
    }

    private static boolean hasEvilRaid(ItemStack stack) {
        if (stack.isEmpty() || !(stack.getItem() instanceof IModifiable)) {
            return false;
        }
        return ToolStack.from(stack).getModifiers().getLevel(ModModifiers.EVIL_RAID.getId()) > 0;
    }
}
