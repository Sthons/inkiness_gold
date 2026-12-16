package com.sthons.inkinessgold.client;

import com.sthons.inkinessgold.InkinessGoldMod;
import com.sthons.inkinessgold.block.ModEnhancement;
import com.sthons.inkinessgold.client.material.AnimatedPartTransformer;
import com.sthons.inkinessgold.client.screen.EnhancementTableScreen;
import com.sthons.inkinessgold.tool.ModToolItems;

import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import slimeknights.tconstruct.library.client.data.spritetransformer.ISpriteTransformer;
import slimeknights.tconstruct.library.client.model.TinkerItemProperties;

@SuppressWarnings("unused")
@Mod.EventBusSubscriber(modid = InkinessGoldMod.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.MOD)
public class ClientEvents {
    
    @SubscribeEvent
    static void clientSetup(final FMLClientSetupEvent event) {
        // 注册材质贴图转换器，必须在材质资源加载前完成
        ISpriteTransformer.SERIALIZER.registerDeserializer(AnimatedPartTransformer.NAME, AnimatedPartTransformer.DESERIALIZER);
        event.enqueueWork(() -> {
            TinkerItemProperties.registerToolProperties(ModToolItems.war_scythe.asItem());
            MenuScreens.register(ModEnhancement.ENHANCEMENT_TABLE_MENU.get(), EnhancementTableScreen::new);
        });
    }
}