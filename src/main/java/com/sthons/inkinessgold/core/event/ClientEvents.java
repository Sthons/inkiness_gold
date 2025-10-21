package com.sthons.inkinessgold.core.event;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.sthons.inkinessgold.core.effect.ModEffects;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.OutlineBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

import java.util.Optional;

public class ClientEvents {
    
    @SubscribeEvent
    public static void onRenderLivingPre(RenderLivingEvent.Pre<LivingEntity, ?> event) {
        LivingEntity entity = event.getEntity();
        if (entity.hasEffect(ModEffects.CUSTOM_GLOW.get())) {
            // 使用简单的发光标签方法，避免Log4j冲突
            try {
                entity.setGlowingTag(true);
            } catch (Exception e) {
                // 忽略错误，避免崩溃
            }
        }
    }
}