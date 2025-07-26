package com.sthons.inkinessgold.core;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import com.sthons.inkinessgold.InkinessGoldMod;

@Mod.EventBusSubscriber(modid = InkinessGoldMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class InkinessGoldItems {
    public static final DeferredRegister<Item> ITEMS =
        DeferredRegister.create(ForgeRegistries.ITEMS, InkinessGoldMod.MOD_ID);

    // 定义创造标签页的ResourceKey
    private static final ResourceKey<CreativeModeTab> INGREDIENTS_TAB =
        ResourceKey.create(Registries.CREATIVE_MODE_TAB, new ResourceLocation("ingredients"));

    // 注册附魔玄金锭
    public static final RegistryObject<Item> INKINESS_GOLD_INGOT = ITEMS.register(
        "inkiness_gold_ingot",
        () -> new Item(new Item.Properties())
    );

    // 将物品添加到创造模式标签页（使用ResourceKey）
    @SubscribeEvent
    public static void addItemsToTabs(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == INGREDIENTS_TAB) {
            event.accept(INKINESS_GOLD_INGOT.get());
        }
    }
}