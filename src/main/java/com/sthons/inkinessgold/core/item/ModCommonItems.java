package com.sthons.inkinessgold.core.item;

import com.sthons.inkinessgold.InkinessGoldMod;
import com.sthons.inkinessgold.core.ModModule;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.pathfinder.BlockPathTypes;
import net.minecraftforge.common.SoundActions;
import net.minecraftforge.fluids.FluidType;
import net.minecraftforge.fluids.ForgeFlowingFluid;
import net.minecraftforge.registries.RegistryObject;
import slimeknights.mantle.registration.object.FlowingFluidObject;
import slimeknights.mantle.registration.object.MetalItemObject;
import slimeknights.tconstruct.world.TinkerWorld;

import static slimeknights.tconstruct.fluids.block.BurningLiquidBlock.createBurning;

public class ModCommonItems extends ModModule {

    // 锭
    public static final RegistryObject<Item> INKINESS_GOLD_INGOT =
            GENERAL_ITEMS.register("inkiness_gold_ingot", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> WHITE_GOLD_INGOT =
            GENERAL_ITEMS.register("white_gold_ingot", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> BROKEN_GOLD_INGOT =
            GENERAL_ITEMS.register("broken_gold_ingot", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> ZHEN_INGOT =
            GENERAL_ITEMS.register("zhen_ingot", () -> new Item(new Item.Properties()));

    // 块
    public static final RegistryObject<Block> INKINESS_GOLD_BLOCK = GENERAL_BLOCKS.register(
            "inkiness_gold_block",
            () -> new Block(Block.Properties.of()
                    .strength(8.0F, 1200.0F)
            )
    );
    public static final RegistryObject<Block> WHITE_GOLD_BLOCK = GENERAL_BLOCKS.register(
            "white_gold_block",
            () -> new Block(Block.Properties.of()
                    .strength(6.0F, 600.0F)
            )
    );
    public static final RegistryObject<Block> BROKEN_GOLD_BLOCK = GENERAL_BLOCKS.register(
            "broken_gold_block",
            () -> new Block(Block.Properties.of()
                    .strength(6.0F, 600.0F)
            )
    );
    public static final RegistryObject<Block> ZHEN_BLOCK = GENERAL_BLOCKS.register(
            "zhen_block",
            () -> new Block(Block.Properties.of()
                    .strength(6.0F, 600.0F)
            )
    );

    //金属材料
    public static final MetalItemObject INKINESS_GOLD =
            BLOCKS.registerMetal("inkiness_gold", builder(MapColor.COLOR_PURPLE, SoundType.ANCIENT_DEBRIS)
                    .requiresCorrectToolForDrops().strength(30.0f).explosionResistance(1200), FIRE_TOOLTIP_BLOCK_ITEM, FIRE_PROPS);
    public static final MetalItemObject WHITE_GOLD =
            BLOCKS.registerMetal("white_gold", builder(MapColor.COLOR_GRAY, SoundType.METAL)
                    .requiresCorrectToolForDrops().strength(24.0f).explosionResistance(1200), FIRE_TOOLTIP_BLOCK_ITEM, FIRE_PROPS);
    public static final MetalItemObject BROKEN_GOLD =
            BLOCKS.registerMetal("broken_gold", builder(MapColor.COLOR_GRAY, SoundType.METAL)
                    .requiresCorrectToolForDrops().strength(24.0f).explosionResistance(1200), FIRE_TOOLTIP_BLOCK_ITEM, FIRE_PROPS);
    public static final MetalItemObject ZHEN =
            BLOCKS.registerMetal("zhen", builder(MapColor.COLOR_GRAY, SoundType.METAL)
                    .requiresCorrectToolForDrops().strength(24.0f).explosionResistance(1200), FIRE_TOOLTIP_BLOCK_ITEM, FIRE_PROPS);

    //流体
    public static final FlowingFluidObject<ForgeFlowingFluid> MOLTEN_INKINESS_GOLD =
            FLUIDS.register("molten_inkiness_gold")
                    .type(hot().temperature(1200).lightLevel(15))
                    .block(createBurning(MapColor.COLOR_ORANGE, 15, 10, 9f))
                    .bucket().flowing();
    public static final FlowingFluidObject<ForgeFlowingFluid> MOLTEN_WHITE_GOLD =
            FLUIDS.register("molten_white_gold")
                    .type(hot().temperature(900).lightLevel(15))
                    .block(createBurning(MapColor.COLOR_GRAY, 8, 10, 9f))
                    .bucket().flowing();
    public static final FlowingFluidObject<ForgeFlowingFluid> MOLTEN_BROKEN_GOLD =
            FLUIDS.register("molten_broken_gold")
                    .type(hot().temperature(900).lightLevel(15))
                    .block(createBurning(MapColor.COLOR_GRAY, 8, 10, 9f))
                    .bucket().flowing();
    public static final FlowingFluidObject<ForgeFlowingFluid> MOLTEN_ZHEN =
            FLUIDS.register("molten_zhen")
                    .type(common().temperature(900).lightLevel(15))
                    .block(createBurning(MapColor.COLOR_GREEN, 8, 10, 9f))
                    .bucket().flowing();

    private static FluidType.Properties common() {
        return FluidType.Properties.create().density(2000).viscosity(10000).temperature(1200)
                .sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL)
                .sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY)
                .motionScale(0.0023333333333333335D)
                .canExtinguish(true);
    }

    private static FluidType.Properties hot() {
        return FluidType.Properties.create().density(2000).viscosity(10000).temperature(1200)
                .sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL_LAVA)
                .sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY_LAVA)
                .motionScale(0.0023333333333333335D)
                .canSwim(false).canDrown(false)
                .pathType(BlockPathTypes.LAVA).adjacentPathType(null);

    }

    public static final RegistryObject<CreativeModeTab> tab = CREATIVE_TABS.register(
            "", () -> CreativeModeTab.builder().title(InkinessGoldMod.makeTranslation("itemGroup", "common"))
                    .displayItems(ModCommonItems::addTabItems)
                    .withTabsBefore(TinkerWorld.tabWorld.getId())
                    .icon(() -> new ItemStack(INKINESS_GOLD_INGOT.get()))
                    .build());

    private static void addTabItems(CreativeModeTab.ItemDisplayParameters itemDisplayParameters, CreativeModeTab.Output output) {
        accept(output, INKINESS_GOLD);
        accept(output, WHITE_GOLD);
        accept(output, BROKEN_GOLD);
        accept(output, ZHEN);
        output.accept(MOLTEN_INKINESS_GOLD);
        output.accept(MOLTEN_WHITE_GOLD);
        output.accept(MOLTEN_BROKEN_GOLD);
        output.accept(MOLTEN_ZHEN);
    }

    private static void accept(CreativeModeTab.Output output, MetalItemObject metal) {
        output.accept(metal.getIngot());
        output.accept(metal.getNugget());
        output.accept(metal.get());
    }
}
