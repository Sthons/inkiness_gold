package com.sthons.inkinessgold.core.event;

import com.sthons.inkinessgold.core.effect.ModEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(value = Dist.CLIENT)
public class SimpleGlowTest {
    
    @SubscribeEvent
    public static void onRenderLiving(RenderLivingEvent.Post<LivingEntity, ?> event) {
        LivingEntity entity = event.getEntity();
        if (entity.hasEffect(ModEffects.CUSTOM_GLOW.get())) {
            // 直接设置实体发光
            entity.setGlowingTag(true);
        }
    }
}