package com.sthons.inkinessgold.tool;

import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import com.sthons.inkinessgold.ModModule;;

public class ToolsRegistration extends ModModule {
    
    public static void init() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        bus.register(new ModToolItems());
        
        // 注册所有工具相关的注册器
        ITEMS.register(bus);
        CREATIVE_TABS.register(bus);
    }
    
    public static void registerToolDefinitions() {
        // 初始化工具定义
        // 这里可以添加额外的工具定义初始化逻辑
    }
}