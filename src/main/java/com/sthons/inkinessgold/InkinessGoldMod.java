package com.sthons.inkinessgold;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import com.sthons.inkinessgold.core.InkinessGoldRegistries;

@Mod(InkinessGoldMod.MOD_ID)
public class InkinessGoldMod {
    public static final String MOD_ID = "inkinessgold";

    public InkinessGoldMod() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        InkinessGoldRegistries.init(bus);

        // 添加安全检查
        MinecraftForge.EVENT_BUS.register(this);
    }
}