package com.sthons.inkinessgold.core;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import slimeknights.tconstruct.library.tools.part.ToolPartItem;
import slimeknights.tconstruct.tools.TinkerToolParts;
import com.sthons.inkinessgold.InkinessGoldMod;

import java.util.function.Supplier;

public class InkinessGoldRegistries {
    // 核心注册器
    public static final DeferredRegister<Block> BLOCKS =
        DeferredRegister.create(ForgeRegistries.BLOCKS, InkinessGoldMod.MOD_ID);
    public static final DeferredRegister<Item> ITEMS =
        DeferredRegister.create(ForgeRegistries.ITEMS, InkinessGoldMod.MOD_ID);

    // 玄金锭
    public static final RegistryObject<Item> INKINESS_GOLD_INGOT =
        ITEMS.register("inkiness_gold_ingot", () -> new Item(new Properties()));

    // 玄金块
    public static final RegistryObject<Block> INKINESS_GOLD_BLOCK = BLOCKS.register(
        "inkiness_gold_block",
        () -> new Block(Block.Properties.of()
            .strength(5.0F, 6.0F)
    ));

    // 工具部件注册
    public static final RegistryObject<ToolPartItem> INKINESS_GOLD_PICKAXE_HEAD =
        registerToolPart("inkiness_gold_pickaxe_head", TinkerToolParts.pickHead);
    public static final RegistryObject<ToolPartItem> INKINESS_GOLD_AXE_HEAD =
        registerToolPart("inkiness_gold_axe_head", TinkerToolParts.smallAxeHead);
    public static final RegistryObject<ToolPartItem> INKINESS_GOLD_SWORD_BLADE =
        registerToolPart("inkiness_gold_sword_blade", TinkerToolParts.smallBlade);
    public static final RegistryObject<ToolPartItem> INKINESS_GOLD_TOOL_HANDLE =
        registerToolPart("inkiness_gold_tool_handle", TinkerToolParts.toolHandle);
    public static final RegistryObject<ToolPartItem> INKINESS_GOLD_BINDING =
        registerToolPart("inkiness_gold_binding", TinkerToolParts.toolBinding);

    // 安全注册工具部件方法
    private static RegistryObject<ToolPartItem> registerToolPart(String name, Supplier<ToolPartItem> referencePart) {
        return ITEMS.register(name, () -> {
            // 延迟获取参考部件
            ToolPartItem refPart = referencePart.get();
            if (refPart == null) {
                throw new IllegalStateException("参考部件未注册: " + name);
            }
            return new ToolPartItem(new Properties().stacksTo(1), refPart.getStatType());
        });
    }

    // 初始化方法
    public static void init(IEventBus bus) {
        BLOCKS.register(bus);
        ITEMS.register(bus);

        // 添加安全初始化检查
        bus.addListener(InkinessGoldRegistries::onCommonSetup);
    }

    // 公共设置事件
    private static void onCommonSetup(FMLCommonSetupEvent event) {
        // 检查部件是否成功注册
        if (INKINESS_GOLD_PICKAXE_HEAD.get() == null) {
            InkinessGoldMod.LOGGER.error("玄金工具部件注册失败!");
        }
    }
}