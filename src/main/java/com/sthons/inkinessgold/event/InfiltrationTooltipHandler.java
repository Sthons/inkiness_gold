package com.sthons.inkinessgold.event;

import com.sthons.inkinessgold.InkinessGoldMod;
import com.sthons.inkinessgold.infiltration.InfiltrationData;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.tools.item.IModifiable;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

import java.util.List;

/**
 * 在通过渗透槽方式加入过等级的对应词条后追加“（渗透+N）”后缀。
 */
@Mod.EventBusSubscriber(modid = InkinessGoldMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class InfiltrationTooltipHandler {

    @SubscribeEvent
    public static void onTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        if (!(stack.getItem() instanceof IModifiable)) {
            return;
        }
        ToolStack tool = ToolStack.from(stack);
        CompoundTag counts = tool.getPersistentData().getCompound(InfiltrationData.KEY_COUNTS);
        if (counts.isEmpty()) {
            return;
        }
        List<Component> lines = event.getToolTip();
        for (ModifierEntry entry : tool.getModifierList()) {
            int bonus = counts.getInt(entry.getId().toString());
            if (bonus <= 0) {
                continue;
            }
            String displayName = entry.getDisplayName().getString();
            for (int i = 0; i < lines.size(); i++) {
                if (lines.get(i).getString().equals(displayName)) {
                    lines.set(i, lines.get(i).copy().append(Component
                            .translatable("tooltip.inkinessgold.infiltration_suffix", bonus)
                            .withStyle(ChatFormatting.LIGHT_PURPLE)));
                    break;
                }
            }
        }
    }
}
