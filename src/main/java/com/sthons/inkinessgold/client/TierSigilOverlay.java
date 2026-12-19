package com.sthons.inkinessgold.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.sthons.inkinessgold.InkinessGoldMod;
import com.sthons.inkinessgold.item.ModSpecialItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RenderGuiEvent;
import net.minecraftforge.client.event.RenderLevelStageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.joml.Matrix4f;
import org.joml.Vector4f;

import java.util.ArrayList;
import java.util.List;

/**
 * 手持阶序铭印时显示区块最低等阶：
 * 在世界渲染阶段把已生效区块中心投影到屏幕坐标，再在 HUD 阶段用 GUI 矩阵绘制文字
 * （直接在 RenderLevelStageEvent 里用 GuiGraphics 绘制会套用 3D 投影矩阵，导致文字不可见）。
 */
@Mod.EventBusSubscriber(modid = InkinessGoldMod.MOD_ID, value = Dist.CLIENT,
        bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class TierSigilOverlay {
    /** 显示范围内最多扫描的区块半径 */
    private static final int VIEW_RADIUS = 5;
    private static final int LABEL_COLOR = 0xFF7FE7FF;
    private static final List<ChunkLabel> LABELS = new ArrayList<>();

    private record ChunkLabel(int screenX, int screenY, int tier) {
    }

    private TierSigilOverlay() {
    }

    @SubscribeEvent
    public static void onRenderLevel(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES) {
            return;
        }
        LABELS.clear();
        Minecraft minecraft = Minecraft.getInstance();
        Player player = minecraft.player;
        if (player == null || minecraft.level == null || !isHoldingSigil(player)) {
            return;
        }
        ResourceLocation dimension = minecraft.level.dimension().location();
        ChunkPos center = player.chunkPosition();
        Vec3 cameraPos = event.getCamera().getPosition();
        for (int dx = -VIEW_RADIUS; dx <= VIEW_RADIUS; dx++) {
            for (int dz = -VIEW_RADIUS; dz <= VIEW_RADIUS; dz++) {
                int tier = TierRegionClient.getTier(dimension, center.x + dx, center.z + dz);
                // 周围区块只显示已生效的；当前所在区块始终显示（0 表示尚未被提升）
                if (tier <= 0 && (dx != 0 || dz != 0)) {
                    continue;
                }
                Vec3 world = new Vec3((center.x + dx) * 16 + 8, player.getY() + 2.0D, (center.z + dz) * 16 + 8);
                float[] screen = project(event, cameraPos, world);
                if (screen == null) {
                    continue;
                }
                LABELS.add(new ChunkLabel((int) screen[0], (int) screen[1], tier));
            }
        }
    }

    @SubscribeEvent
    public static void onRenderGui(RenderGuiEvent.Post event) {
        Minecraft minecraft = Minecraft.getInstance();
        Player player = minecraft.player;
        if (player == null || minecraft.level == null || minecraft.screen != null || !isHoldingSigil(player)) {
            LABELS.clear();
            return;
        }
        GuiGraphics graphics = event.getGuiGraphics();
        for (ChunkLabel label : LABELS) {
            Component text = Component.translatable("overlay.inkinessgold.chunk_tier", label.tier());
            graphics.drawString(minecraft.font, text,
                    label.screenX() - minecraft.font.width(text) / 2, label.screenY(), LABEL_COLOR, true);
        }
        LABELS.clear();

        // 屏幕顶部固定显示当前所在区块的最低等阶，保证无论朝向都能看到
        ChunkPos chunk = player.chunkPosition();
        int currentTier = TierRegionClient.getTier(minecraft.level.dimension().location(), chunk.x, chunk.z);
        Component current = currentTier > 0
                ? Component.translatable("overlay.inkinessgold.current_chunk_tier", currentTier)
                : Component.translatable("overlay.inkinessgold.current_chunk_tier_none");
        int x = (minecraft.getWindow().getGuiScaledWidth() - minecraft.font.width(current)) / 2;
        graphics.drawString(minecraft.font, current, x, 6, LABEL_COLOR, true);
    }

    private static boolean isHoldingSigil(Player player) {
        return player.getMainHandItem().is(ModSpecialItems.TIER_SIGIL.get())
                || player.getOffhandItem().is(ModSpecialItems.TIER_SIGIL.get());
    }

    /** 世界坐标 -> 屏幕坐标，返回 null 表示在相机背后或画面外 */
    private static float[] project(RenderLevelStageEvent event, Vec3 cameraPos, Vec3 world) {
        PoseStack pose = event.getPoseStack();
        pose.pushPose();
        pose.translate(world.x - cameraPos.x, world.y - cameraPos.y, world.z - cameraPos.z);
        Matrix4f modelView = new Matrix4f(pose.last().pose());
        pose.popPose();
        Vector4f vec = new Vector4f(0.0F, 0.0F, 0.0F, 1.0F);
        vec.mul(modelView);
        vec.mul(event.getProjectionMatrix());
        if (vec.w() <= 0.0F) {
            return null;
        }
        float ndcX = vec.x() / vec.w();
        float ndcY = vec.y() / vec.w();
        if (ndcX < -1.05F || ndcX > 1.05F || ndcY < -1.05F || ndcY > 1.05F) {
            return null;
        }
        Minecraft minecraft = Minecraft.getInstance();
        return new float[]{
                (ndcX * 0.5F + 0.5F) * minecraft.getWindow().getGuiScaledWidth(),
                (0.5F - ndcY * 0.5F) * minecraft.getWindow().getGuiScaledHeight()
        };
    }

    @SubscribeEvent
    public static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        TierRegionClient.clear();
        LABELS.clear();
    }
}
