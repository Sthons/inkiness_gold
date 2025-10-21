package com.sthons.inkinessgold.core.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeMap;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public class CustomGlowEffect extends MobEffect {
    public CustomGlowEffect() {
        super(MobEffectCategory.BENEFICIAL, 0xFF0000); // 红色，自定义发光效果 TODO 修改未生效
    }
    
    @Override
    public void applyEffectTick(LivingEntity entity, int amplifier) {
        // 每tick持续设置发光状态，确保效果持续
        if (entity != null) {
            try {
                entity.setGlowingTag(true);
            } catch (Exception e) {
                // 忽略异常，避免崩溃
            }
        }
    }
    
    @Override
    public boolean isDurationEffectTick(int duration, int amplifier) {
        // 每tick都触发效果
        return true;
    }
    
    @Override
    public void removeAttributeModifiers(LivingEntity entity, AttributeMap attributeMap, int amplifier) {
        // 移除效果时的逻辑
        super.removeAttributeModifiers(entity, attributeMap, amplifier);
        // 取消实体发光
        entity.setGlowingTag(false);
    }
    
    @Override
    public void addAttributeModifiers(LivingEntity entity, AttributeMap attributeMap, int amplifier) {
        // 添加效果时的逻辑
        super.addAttributeModifiers(entity, attributeMap, amplifier);
        // 设置实体发光
        entity.setGlowingTag(true);
    }
    
    public void onEffectAdded(LivingEntity entity, int amplifier) {
        // 添加效果时设置发光，避免任何可能导致LinkageError的操作
        if (entity != null) {
            entity.setGlowingTag(true);
        }
    }

    public void onEffectRemoved(LivingEntity entity) {
        // 移除效果时取消发光，避免任何可能导致LinkageError的操作
        if (entity != null) {
            entity.setGlowingTag(false);
        }
    }

    @Override
    public boolean isInstantenous() {
        return false;
    }
    
    @Override
    public boolean isBeneficial() {
        return true;
    }
    
    @Override
    public String getDescriptionId() {
        return "effect.inkinessgold.custom_glow";
    }

}