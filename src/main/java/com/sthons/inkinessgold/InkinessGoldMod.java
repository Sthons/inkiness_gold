package com.sthons.inkinessgold;

import com.sthons.inkinessgold.config.EnhancementConfig;
import com.sthons.inkinessgold.config.ExperienceConfig;
import com.sthons.inkinessgold.config.MobEnhancementConfig;
import com.sthons.inkinessgold.config.ModifierConfig;
import com.sthons.inkinessgold.block.ModEnhancement;
import com.sthons.inkinessgold.effect.ModEffects;
import com.sthons.inkinessgold.command.GlowCommand;
import com.sthons.inkinessgold.network.EnhancementNetwork;
import net.minecraftforge.event.RegisterCommandsEvent;

import com.sthons.inkinessgold.infiltration.InfiltrationData;
import com.sthons.inkinessgold.item.ModCommonItems;
import com.sthons.inkinessgold.item.ModGmItems;
import com.sthons.inkinessgold.item.ModOres;
import com.sthons.inkinessgold.item.ModSpecialItems;
import com.sthons.inkinessgold.modifier.ModModifiers;
import com.sthons.inkinessgold.tool.ModToolItems;
import com.sthons.inkinessgold.util.ModifierHookUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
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
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, EnhancementConfig.CONFIG_SPEC,
                "inkinessgold-enhancement.toml");
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, MobEnhancementConfig.CONFIG_SPEC,
                "inkinessgold-mob-enhancement.toml");
        ModLoadingContext.get().registerConfig(ModConfig.Type.COMMON, ExperienceConfig.CONFIG_SPEC,
                "inkinessgold-experience.toml");

        FMLJavaModLoadingContext.get().getModEventBus().addListener(this::setup);
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        bus.register(new ModModifiers());
        MinecraftForge.EVENT_BUS.register(this);
        ModModifiers.initRegisters();

        bus.register(new ModCommonItems());
        bus.register(new ModToolItems());
        bus.register(new ModOres());
        bus.register(new ModGmItems());
        bus.register(new ModSpecialItems());
        bus.register(new ModEnhancement());

        // 提前初始化自定义渗透槽类型
        InfiltrationData.init();

        EnhancementNetwork.register();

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