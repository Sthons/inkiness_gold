package com.sthons.inkinessgold.core;

import com.sthons.inkinessgold.InkinessGoldMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import slimeknights.mantle.registration.deferred.SynchronizedDeferredRegister;

public class InkinessGoldRegistries extends ModModule {
    // 核心注册器
    public static final DeferredRegister<Block> GENERAL_BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, InkinessGoldMod.MOD_ID);
    public static final DeferredRegister<Item> GENERAL_ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, InkinessGoldMod.MOD_ID);
    public static final SynchronizedDeferredRegister<CreativeModeTab> CREATIVE_TABS =
            SynchronizedDeferredRegister.create(Registries.CREATIVE_MODE_TAB, InkinessGoldMod.MOD_ID);
    // 玄金锭
    public static final RegistryObject<Item> INKINESS_GOLD_INGOT =
            GENERAL_ITEMS.register("inkiness_gold_ingot", () -> new Item(new Properties()));

    // 玄金块
    public static final RegistryObject<Block> INKINESS_GOLD_BLOCK = GENERAL_BLOCKS.register(
            "inkiness_gold_block",
            () -> new Block(Block.Properties.of()
                    .strength(5.0F, 6.0F)
            ));

}