package com.sthons.inkinessgold.item;

import com.sthons.inkinessgold.InkinessGoldMod;
import com.sthons.inkinessgold.ModModule;
import com.sthons.inkinessgold.block.ModEnhancement;

import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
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

    // 金属材料（锭/粒/块由 MetalItemObject 统一注册）
    public static final MetalItemObject INKINESS_GOLD = BLOCKS.registerMetal("inkiness_gold",
            builder(MapColor.COLOR_PURPLE, SoundType.ANCIENT_DEBRIS)
                    .requiresCorrectToolForDrops().strength(30.0f).explosionResistance(1200),
            FIRE_TOOLTIP_BLOCK_ITEM, FIRE_PROPS);
    public static final MetalItemObject WHITE_GOLD = BLOCKS.registerMetal("white_gold",
            builder(MapColor.COLOR_GRAY, SoundType.METAL)
                    .requiresCorrectToolForDrops().strength(24.0f).explosionResistance(1200),
            FIRE_TOOLTIP_BLOCK_ITEM, FIRE_PROPS);
    public static final MetalItemObject BROKEN_GOLD = BLOCKS.registerMetal("broken_gold",
            builder(MapColor.COLOR_GRAY, SoundType.METAL)
                    .requiresCorrectToolForDrops().strength(24.0f).explosionResistance(1200),
            FIRE_TOOLTIP_BLOCK_ITEM, FIRE_PROPS);
    public static final MetalItemObject ZHEN = BLOCKS.registerMetal("zhen",
            builder(MapColor.COLOR_GRAY, SoundType.METAL)
                    .requiresCorrectToolForDrops().strength(24.0f).explosionResistance(1200),
            FIRE_TOOLTIP_BLOCK_ITEM, FIRE_PROPS);
    public static final MetalItemObject MEMORY_GOLD = BLOCKS.registerMetal("memory_gold",
            builder(MapColor.COLOR_GREEN, SoundType.METAL)
                    .requiresCorrectToolForDrops().strength(24.0f).explosionResistance(1200),
            FIRE_TOOLTIP_BLOCK_ITEM, FIRE_PROPS);

    // 流体
    public static final FlowingFluidObject<ForgeFlowingFluid> MOLTEN_INKINESS_GOLD = FLUIDS
            .register("molten_inkiness_gold")
            .type(hot().temperature(1200).lightLevel(15))
            .block(createBurning(MapColor.COLOR_ORANGE, 15, 10, 9f))
            .bucket().flowing();
    public static final FlowingFluidObject<ForgeFlowingFluid> MOLTEN_WHITE_GOLD = FLUIDS.register("molten_white_gold")
            .type(hot().temperature(900).lightLevel(15))
            .block(createBurning(MapColor.COLOR_GRAY, 8, 10, 9f))
            .bucket().flowing();
    public static final FlowingFluidObject<ForgeFlowingFluid> MOLTEN_BROKEN_GOLD = FLUIDS.register("molten_broken_gold")
            .type(hot().temperature(900).lightLevel(15))
            .block(createBurning(MapColor.COLOR_GRAY, 8, 10, 9f))
            .bucket().flowing();
    public static final FlowingFluidObject<ForgeFlowingFluid> MOLTEN_ZHEN = FLUIDS.register("molten_zhen")
            .type(hot().temperature(900).lightLevel(15))
            .block(createBurning(MapColor.COLOR_GREEN, 8, 10, 9f))
            .bucket().flowing();
    public static final FlowingFluidObject<ForgeFlowingFluid> MOLTEN_MEMORY_GOLD = FLUIDS.register("molten_memory_gold")
            .type(hot().temperature(900).lightLevel(15))
            .block(createBurning(MapColor.COLOR_GREEN, 8, 10, 9f))
            .bucket().flowing();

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
                    .icon(() -> new ItemStack(INKINESS_GOLD.getIngot()))
                    .build());

    private static void addTabItems(CreativeModeTab.ItemDisplayParameters itemDisplayParameters,
            CreativeModeTab.Output output) {
        accept(output, INKINESS_GOLD);
        accept(output, WHITE_GOLD);
        accept(output, BROKEN_GOLD);
        accept(output, ZHEN);
        accept(output, MEMORY_GOLD);
        output.accept(ModOres.INKINESS_GOLD_ORE.get());
        output.accept(ModOres.DEEPSLATE_INKINESS_GOLD_ORE.get());
        output.accept(ModOres.WHITE_GOLD_ORE.get());
        output.accept(ModOres.DEEPSLATE_WHITE_GOLD_ORE.get());
        output.accept(ModOres.BROKEN_GOLD_ORE.get());
        output.accept(ModOres.DEEPSLATE_BROKEN_GOLD_ORE.get());
        output.accept(ModOres.ZHEN_ORE.get());
        output.accept(ModOres.DEEPSLATE_ZHEN_ORE.get());
        output.accept(ModOres.RAW_INKINESS_GOLD.get());
        output.accept(ModOres.RAW_WHITE_GOLD.get());
        output.accept(ModOres.RAW_BROKEN_GOLD.get());
        output.accept(ModOres.RAW_ZHEN.get());
        output.accept(MOLTEN_INKINESS_GOLD);
        output.accept(MOLTEN_WHITE_GOLD);
        output.accept(MOLTEN_BROKEN_GOLD);
        output.accept(MOLTEN_ZHEN);
        output.accept(MOLTEN_MEMORY_GOLD);
        output.accept(ModEnhancement.ENHANCEMENT_TABLE.get());
        output.accept(ModGmItems.MOB_ENHANCER.get());
        output.accept(ModSpecialItems.TIER_SIGIL.get());
    }

    private static void accept(CreativeModeTab.Output output, MetalItemObject metal) {
        output.accept(metal.getIngot());
        output.accept(metal.getNugget());
        output.accept(metal.get());
    }
}
