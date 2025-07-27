package com.sthons.inkinessgold;

import net.minecraft.world.item.Item;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegisterEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import com.sthons.inkinessgold.core.InkinessGoldRegistries;

@Mod(InkinessGoldMod.MOD_ID)
public class InkinessGoldMod {
    public static final String MOD_ID = "inkinessgold";
    public static final Logger LOGGER = LogManager.getLogger();


    public InkinessGoldMod() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();

        // 初始化主注册
        InkinessGoldRegistries.init(bus);

        // 先注册其他模组可能依赖的内容
//        registerEarlyItems(bus);

//        MinecraftForge.EVENT_BUS.register(this);

        bus.addListener(this::commonSetup);
//        MinecraftForge.EVENT_BUS.register(this);
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        // 初始化逻辑
    }

    private void registerEarlyItems(IEventBus bus) {
        // 注册基础物品（玄金锭/块）
        DeferredRegister<Item> earlyItems = DeferredRegister.create(ForgeRegistries.ITEMS, MOD_ID);
//        earlyItems.register("inkiness_gold_ingot", () -> new Item(new Item.Properties()));
//        earlyItems.register("inkiness_gold_block", () -> new Item(new Item.Properties()));
        earlyItems.register(bus);
    }
}