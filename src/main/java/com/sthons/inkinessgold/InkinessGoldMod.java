package com.sthons.inkinessgold;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import com.sthons.inkinessgold.core.InkinessGoldBlocks;
import com.sthons.inkinessgold.core.InkinessGoldItems;

@Mod(InkinessGoldMod.MOD_ID)
public class InkinessGoldMod {
    public static final String MOD_ID = "inkinessgold";

    public InkinessGoldMod() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();

        InkinessGoldItems.ITEMS.register(modEventBus);
        InkinessGoldBlocks.BLOCKS.register(modEventBus);

        modEventBus.addListener(this::commonSetup);
        MinecraftForge.EVENT_BUS.register(this);
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        // 初始化逻辑
    }
}