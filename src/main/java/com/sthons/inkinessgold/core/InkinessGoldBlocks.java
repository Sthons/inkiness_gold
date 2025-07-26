package com.sthons.inkinessgold.core;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import com.sthons.inkinessgold.InkinessGoldMod;

import java.util.function.Supplier;

@Mod.EventBusSubscriber(modid = InkinessGoldMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class InkinessGoldBlocks {
    public static final DeferredRegister<Block> BLOCKS =
        DeferredRegister.create(ForgeRegistries.BLOCKS, InkinessGoldMod.MOD_ID);

    // 修复：使用 ResourceKey 代替直接使用 CreativeModeTabs
    private static final ResourceKey<CreativeModeTab> BUILDING_BLOCKS_TAB =
        ResourceKey.create(Registries.CREATIVE_MODE_TAB, new ResourceLocation("building_blocks"));

    // 注册附魔玄金块（修正后）
    public static final RegistryObject<Block> INKINESS_GOLD_BLOCK = registerBlock(
        "inkiness_gold_block",
        () -> new Block(BlockBehaviour.Properties.of()
            .mapColor(MapColor.COLOR_PURPLE)
            .strength(5.0F, 6.0F)
            .sound(SoundType.METAL)
            .requiresCorrectToolForDrops()
        )
    );

    // 修改后的注册辅助方法（移除了tab参数）
    private static <T extends Block> RegistryObject<T> registerBlock(String name, Supplier<T> block) {
        RegistryObject<T> toReturn = BLOCKS.register(name, block);
        registerBlockItem(name, toReturn);
        return toReturn;
    }

    // 修改后的物品注册方法
    private static <T extends Block> void registerBlockItem(String name, RegistryObject<T> block) {
        InkinessGoldItems.ITEMS.register(name,
            () -> new BlockItem(block.get(), new Item.Properties()));
    }

    // 将方块添加到创造模式标签页（使用事件驱动方式）
    @SubscribeEvent
    public static void addBlocksToTabs(BuildCreativeModeTabContentsEvent event) {
        // 检查是否是建筑方块标签页
        if (event.getTabKey() == BUILDING_BLOCKS_TAB) {
            event.accept(INKINESS_GOLD_BLOCK.get());
        }
    }
}