package com.sthons.inkinessgold.client;

import com.sthons.inkinessgold.InkinessGoldMod;
import com.sthons.inkinessgold.modifier.default_modifier.EvilRaidModifier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 恶袭弓蓄力指示器：在准星右侧绘制竖向蓄力进度条，由下至上填充；
 * 每达成一个蓄力阶段调整一次颜色，满蓄力时播放一次“叮”提示音。
 */
@Mod.EventBusSubscriber(modid = InkinessGoldMod.MOD_ID, value = Dist.CLIENT,
        bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class EvilRaidChargeOverlay {
    /** 与 EvilRaidModifier 中保持一致：最多按 1.5 秒（30 tick）计算 */
    private static final int MAX_CHARGE_TICKS = 30;
    /** 各蓄力阶段阈值（tick）：0.3s 脱离秒射、0.6s、1s、1.5s 满蓄力 */
    private static final int[] STAGE_TICKS = {6, 12, 20, 30};
    /** 对应各阶段的颜色（ARGB）：秒射暗红 -> 紫红 -> 品红 -> 亮紫 -> 满蓄力亮粉 */
    private static final int[] STAGE_COLORS = {
            0xFF9A3B3B,
            0xFFB84BC8,
            0xFFD24BFF,
            0xFFB56BFF,
            0xFFFF8BE8
    };
    /** 进度条尺寸为原先 6x46 的 1/10 左右 */
    private static final int BAR_WIDTH = 1;
    private static final int BAR_HEIGHT = 5;
    private static final int BAR_OFFSET_X = 12;

    /** 本次蓄力是否已经播放过满蓄力提示音 */
    private static boolean fullChargeSoundPlayed;

    private EvilRaidChargeOverlay() {
    }

    @SubscribeEvent
    public static void onRenderGui(RenderGuiEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        Player player = minecraft.player;
        if (player == null || minecraft.level == null || minecraft.screen != null
                || !player.isUsingItem() || !EvilRaidModifier.hasEvilRaid(player.getUseItem())) {
            fullChargeSoundPlayed = false;
            return;
        }

        int usedTicks = Math.max(0, player.getTicksUsingItem());
        int clamped = Math.min(MAX_CHARGE_TICKS, usedTicks);
        float progress = clamped / (float) MAX_CHARGE_TICKS;
        boolean full = usedTicks >= MAX_CHARGE_TICKS;

        if (!full) {
            fullChargeSoundPlayed = false;
        } else if (!fullChargeSoundPlayed) {
            fullChargeSoundPlayed = true;
            minecraft.getSoundManager().play(SimpleSoundInstance.forUI(
                    SoundEvents.NOTE_BLOCK_CHIME.value(), 1.8F, 0.7F));
        }

        GuiGraphics graphics = event.getGuiGraphics();
        int guiWidth = minecraft.getWindow().getGuiScaledWidth();
        int guiHeight = minecraft.getWindow().getGuiScaledHeight();
        int barX = guiWidth / 2 + BAR_OFFSET_X;
        int barBottom = guiHeight / 2 + BAR_HEIGHT / 2;
        int barTop = barBottom - BAR_HEIGHT;

        // 背景
        graphics.fill(barX, barTop, barX + BAR_WIDTH, barBottom, 0xFF2A2030);

        // 由下至上填充，颜色随蓄力阶段切换；满蓄力时呼吸闪烁
        int color = getStageColor(usedTicks);
        if (full) {
            float pulse = 0.5F + 0.5F * Mth.sin((System.currentTimeMillis() % 100000L) / 1000.0F * 8.0F);
            int alpha = Mth.lerpInt(pulse, 160, 255);
            color = (alpha << 24) | (color & 0x00FFFFFF);
        }
        int fillHeight = Math.round(BAR_HEIGHT * progress);
        if (fillHeight > 0) {
            graphics.fill(barX, barBottom - fillHeight, barX + BAR_WIDTH, barBottom, color);
        }
    }

    /** 按当前蓄力所处的阶段返回对应颜色 */
    private static int getStageColor(int usedTicks) {
        for (int i = 0; i < STAGE_TICKS.length; i++) {
            if (usedTicks < STAGE_TICKS[i]) {
                return STAGE_COLORS[i];
            }
        }
        return STAGE_COLORS[STAGE_COLORS.length - 1];
    }
}
