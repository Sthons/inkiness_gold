package com.sthons.inkinessgold.core.event;

import com.sthons.inkinessgold.core.effect.ModEffects;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(value = Dist.CLIENT)
public class SimpleGlowHandler {
    
    @SubscribeEvent
    public static void onRenderLivingPre(RenderLivingEvent.Pre<LivingEntity, ?> event) {
        LivingEntity entity = event.getEntity();
        if (entity.hasEffect(ModEffects.CUSTOM_GLOW.get())) {
            // 设置实体发光标签
            entity.setGlowingTag(true);
        }
    }
    
    @SubscribeEvent
    public static void onRenderLivingPost(RenderLivingEvent.Post<LivingEntity, ?> event) {
        LivingEntity entity = event.getEntity();
        if (entity.hasEffect(ModEffects.CUSTOM_GLOW.get())) {
            // 渲染完成后关闭发光效果
            entity.setGlowingTag(false);
        }
    }
}