package com.sthons.inkinessgold;

import com.sthons.inkinessgold.config.ModifierConfig;
import com.sthons.inkinessgold.effect.ModEffects;
import com.sthons.inkinessgold.command.GlowCommand;
import com.sthons.inkinessgold.event.ClientEvents;
import net.minecraftforge.event.RegisterCommandsEvent;

import com.sthons.inkinessgold.item.ModCommonItems;
import com.sthons.inkinessgold.modifier.ModModifiers;
import com.sthons.inkinessgold.tool.ModToolItems;
import com.sthons.inkinessgold.util.ModifierHookUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import slimeknights.tconstruct.library.utils.Util;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;

@Mod(InkinessGoldMod.MOD_ID)
public class InkinessGoldMod {
    public static final String MOD_ID = "inkinessgold";
    public static final Logger LOGGER = LogManager.getLogger();


    public InkinessGoldMod() {
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, ModifierConfig.CONFIG_SPEC);

        FMLJavaModLoadingContext.get().getModEventBus().addListener(this::setup);
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        bus.register(new ModModifiers());
        MinecraftForge.EVENT_BUS.register(this);
        ModModifiers.initRegisters();

        bus.register(new ModCommonItems());
        bus.register(new ModToolItems());

        ModEffects.EFFECTS.register(bus);
        
        // 注册命令事件处理器
        MinecraftForge.EVENT_BUS.addListener(this::onRegisterCommands);
        
        ModModule.initRegisters();
        
        // 注册客户端事件
        registerClientEvents();
    }

    public static String makeTranslationKey(String base, String name) {
        return Util.makeTranslationKey(base, getResource(name));
    }

    public static MutableComponent makeTranslation(String base, String name) {
        return Component.translatable(makeTranslationKey(base, name));
    }

    public static MutableComponent makeTranslation(String base, String name, Object... arguments) {
        return Component.translatable(makeTranslationKey(base, name), arguments);
    }

    public static ResourceLocation getResource(String name) {
        return new ResourceLocation(MOD_ID, name);
    }

    private void registerEarlyItems(IEventBus bus) {
        // 注册基础物品（玄金锭/块）
        DeferredRegister<Item> earlyItems = DeferredRegister.create(ForgeRegistries.ITEMS, MOD_ID);
        earlyItems.register(bus);
    }

    private void setup(final FMLCommonSetupEvent event) {
        // 初始化黑
        ModifierHookUtils.init();
    }
    
    private void onRegisterCommands(RegisterCommandsEvent event) {
        // 注册命令
        GlowCommand.register(event.getDispatcher());
    }
    
    private void registerClientEvents() {
        // 暂时注释掉所有客户端事件注册，避免Log4j MessageSupplier冲突
        // ClientEvents clientEvents = new ClientEvents();
        // FMLJavaModLoadingContext.get().getModEventBus().register(clientEvents);
        // 注释掉其他发光效果处理器，避免冲突
        // MinecraftForge.EVENT_BUS.register(GlowRenderHandler.class);
        // MinecraftForge.EVENT_BUS.register(SimpleGlowHandler.class);
        // MinecraftForge.EVENT_BUS.register(DirectGlowRenderer.class);
        // MinecraftForge.EVENT_BUS.register(SimpleGlowTest.class);
    }

}