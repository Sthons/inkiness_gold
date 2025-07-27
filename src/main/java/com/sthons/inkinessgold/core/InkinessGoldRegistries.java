package com.sthons.inkinessgold.core;

import com.sthons.inkinessgold.InkinessGoldMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraftforge.common.SoundActions;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fluids.FluidType;
import net.minecraftforge.fluids.ForgeFlowingFluid;
import slimeknights.mantle.registration.deferred.FluidDeferredRegister;
import slimeknights.mantle.registration.deferred.SynchronizedDeferredRegister;
import slimeknights.mantle.registration.object.FlowingFluidObject;
import slimeknights.mantle.registration.object.ItemObject;
import slimeknights.tconstruct.common.registration.BlockDeferredRegisterExtension;
import slimeknights.tconstruct.common.registration.ItemDeferredRegisterExtension;
import slimeknights.tconstruct.library.tools.part.ToolPartItem;
import slimeknights.tconstruct.tools.stats.GripMaterialStats;
import slimeknights.tconstruct.tools.stats.HandleMaterialStats;
import slimeknights.tconstruct.tools.stats.HeadMaterialStats;

import java.util.function.Function;

import static slimeknights.tconstruct.fluids.block.BurningLiquidBlock.createBurning;

public class InkinessGoldRegistries {

    protected static final Item.Properties FIRE_RESISTANT = new Item.Properties().fireResistant();

    // 核心注册器
    public static final BlockDeferredRegisterExtension BLOCKS =
            new BlockDeferredRegisterExtension(InkinessGoldMod.MOD_ID);
    public static final ItemDeferredRegisterExtension ITEMS =
            new ItemDeferredRegisterExtension(InkinessGoldMod.MOD_ID);
    public static final FluidDeferredRegister FLUIDS =
            new FluidDeferredRegister(InkinessGoldMod.MOD_ID);
    public static final SynchronizedDeferredRegister<CreativeModeTab> CREATIVE_TABS =
            SynchronizedDeferredRegister.create(Registries.CREATIVE_MODE_TAB, InkinessGoldMod.MOD_ID);

    public static final ItemObject<ToolPartItem> INKINESS_GOLD_PICKAXE_HEAD = ITEMS.register("inkiness_gold_pickaxe_head", () -> new ToolPartItem(FIRE_RESISTANT, HeadMaterialStats.ID));
    public static final ItemObject<ToolPartItem> INKINESS_GOLD_AXE_HEAD = ITEMS.register("inkiness_gold_axe_head", () -> new ToolPartItem(FIRE_RESISTANT, HeadMaterialStats.ID));
    public static final ItemObject<ToolPartItem> INKINESS_GOLD_SWORD_BLADE = ITEMS.register("inkiness_gold_sword_blade", () -> new ToolPartItem(FIRE_RESISTANT, HeadMaterialStats.ID));

    public static final ItemObject<ToolPartItem> INKINESS_GOLD_TOOL_HANDLE = ITEMS.register("inkiness_gold_tool_handle", () -> new ToolPartItem(FIRE_RESISTANT, GripMaterialStats.ID));

    public static final ItemObject<ToolPartItem> INKINESS_GOLD_BINDING = ITEMS.register("inkiness_gold_binding", () -> new ToolPartItem(FIRE_RESISTANT, HandleMaterialStats.ID));


    public static void registerItem(String name, Function<Item.Properties, ? extends Item> factory) {
        ITEMS.register(name, (Item.Properties) factory); // 在类内部访问protected方法
    }

    // 通用属性
    private static final BlockBehaviour.Properties METAL_BLOCK_PROPERTIES =
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_PURPLE)
                    .sound(SoundType.METAL)
                    .requiresCorrectToolForDrops()
                    .strength(5.0F, 6.0F);

    protected static BlockBehaviour.Properties builder(SoundType soundType) {
        return Block.Properties.of().sound(soundType);
    }

    protected static BlockBehaviour.Properties builder(MapColor color, SoundType soundType) {
        return builder(soundType).mapColor(color);
    }

    private static final Item.Properties INGOT_PROPERTIES =
            new Item.Properties();

    // 注册玄金锭
    public static final ItemObject<Item> INKINESS_GOLD_INGOT =
            ITEMS.register("inkiness_gold_ingot", INGOT_PROPERTIES);

    // 注册玄金块
    public static final ItemObject<Block> INKINESS_GOLD_BLOCK =
            BLOCKS.register("inkiness_gold_block",
                    () -> new Block(
                            builder(MapColor.COLOR_ORANGE, SoundType.ANCIENT_DEBRIS)
                                    .requiresCorrectToolForDrops()
                                    .strength(30f)
                                    .explosionResistance(1200)
                    ),
                    (b) -> new BlockItem(b, FIRE_RESISTANT)
            );

    // 注册熔融玄金流体
    public static final FlowingFluidObject<ForgeFlowingFluid> MOLTEN_INKINESS_GOLD = FLUIDS.register("molten_inkiness_gold").type(hot().temperature(1400).lightLevel(12)).block(createBurning(MapColor.COLOR_PURPLE, 12, 10, 9f)).bucket().flowing();


    private static FluidType.Properties hot() {
        return FluidType.Properties.create().density(2000).viscosity(10000).temperature(1400)
                .sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL_LAVA)
                .sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY_LAVA)
                .motionScale(0.0023333333333333335D)
                .canSwim(false).canDrown(false)
                .pathType(BlockPathTypes.LAVA).adjacentPathType(null);

    }

    private static void registerParts() {
        InkinessGoldToolParts.registerParts();
    }

    // 初始化注册
    public static void init(IEventBus bus) {
        BLOCKS.register(bus);
        ITEMS.register(bus);
        FLUIDS.register(bus);
        CREATIVE_TABS.register(bus);
        registerParts();
    }
}