package com.sthons.inkinessgold.core;


import net.minecraft.world.item.Item;
import net.minecraft.world.item.Item.Properties;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;
import slimeknights.tconstruct.library.tools.part.ToolPartItem;

import java.util.function.Function;

public class InkinessGoldItemRegistry {
    private final DeferredRegister<Item> registry;

    public InkinessGoldItemRegistry(DeferredRegister<Item> registry) {
        this.registry = registry;
    }

    // 工具部件注册方法 (关键修复)
    public RegistryObject<ToolPartItem> registerToolPart(
            String name,
            Function<Properties, ToolPartItem> factory
    ) {
        // 使用原版 Properties 并提供默认配置
        return registry.register(name, () -> factory.apply(
                new Properties().stacksTo(1) // 工具部件默认堆叠数为1
        ));
    }
}