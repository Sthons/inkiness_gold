package com.sthons.inkinessgold;

import com.sthons.inkinessgold.core.InkinessGoldRegistries;
import com.sthons.inkinessgold.core.ModModule;
import com.sthons.inkinessgold.core.item.ModCommonItems;
import com.sthons.inkinessgold.core.modifier.ModModifiers;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import slimeknights.tconstruct.library.utils.Util;

@Mod(InkinessGoldMod.MOD_ID)
public class InkinessGoldMod {
    public static final String MOD_ID = "inkinessgold";
    public static final Logger LOGGER = LogManager.getLogger();


    public InkinessGoldMod() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        bus.register(new ModModifiers());
        MinecraftForge.EVENT_BUS.register(this);
        ModModifiers.initRegisters();

        bus.register(new ModCommonItems());
        bus.register(new InkinessGoldRegistries());
        ModModule.initRegisters();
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
}