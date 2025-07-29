package com.sthons.inkinessgold.core;

import com.sthons.inkinessgold.InkinessGoldMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import slimeknights.mantle.item.BlockTooltipItem;
import slimeknights.mantle.item.TooltipItem;
import slimeknights.mantle.registration.deferred.BlockEntityTypeDeferredRegister;
import slimeknights.mantle.registration.deferred.FluidDeferredRegister;
import slimeknights.mantle.registration.deferred.SynchronizedDeferredRegister;
import slimeknights.tconstruct.common.registration.BlockDeferredRegisterExtension;
import slimeknights.tconstruct.common.registration.EnumDeferredRegister;
import slimeknights.tconstruct.common.registration.ItemDeferredRegisterExtension;

import java.util.function.Function;
import java.util.function.Supplier;

public abstract class ModModule {


    public static final SynchronizedDeferredRegister<CreativeModeTab> CREATIVE_TABS =
            SynchronizedDeferredRegister.create(Registries.CREATIVE_MODE_TAB, InkinessGoldMod.MOD_ID);
    // 核心注册器
    public static final DeferredRegister<Block> GENERAL_BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, InkinessGoldMod.MOD_ID);
    public static final DeferredRegister<Item> GENERAL_ITEMS = DeferredRegister.create(ForgeRegistries.ITEMS, InkinessGoldMod.MOD_ID);
    protected static final BlockDeferredRegisterExtension BLOCKS = new BlockDeferredRegisterExtension(InkinessGoldMod.MOD_ID);
    protected static final ItemDeferredRegisterExtension ITEMS = new ItemDeferredRegisterExtension(InkinessGoldMod.MOD_ID);
    protected static final FluidDeferredRegister FLUIDS = new FluidDeferredRegister(InkinessGoldMod.MOD_ID);
    protected static final EnumDeferredRegister<MobEffect> MOB_EFFECTS = new EnumDeferredRegister<>(Registries.MOB_EFFECT, InkinessGoldMod.MOD_ID);
    protected static final BlockEntityTypeDeferredRegister BLOCK_ENTITIES = new BlockEntityTypeDeferredRegister(InkinessGoldMod.MOD_ID);
    protected static final Item.Properties GENERAL_PROPS = new Item.Properties();
    protected static final Item.Properties FIRE_PROPS = new Item.Properties().fireResistant();

    protected static final Supplier<Item> TOOLTIP_ITEM = () -> new TooltipItem(GENERAL_PROPS);
    protected static final Function<Block,? extends BlockItem> GENERAL_BLOCK_ITEM = (b) -> new BlockItem(b, GENERAL_PROPS);
    protected static final Function<Block,? extends BlockItem> FIRE_BLOCK_ITEM = (b) -> new BlockItem(b,FIRE_PROPS);
    protected static final Item.Properties Stack1Item = new Item.Properties().stacksTo(1);
    protected static final Function<Block,? extends BlockItem> GENERAL_TOOLTIP_BLOCK_ITEM = (b) -> new BlockTooltipItem(b, GENERAL_PROPS);
    protected static final Function<Block,? extends BlockItem> FIRE_TOOLTIP_BLOCK_ITEM = (b) -> new BlockTooltipItem(b, FIRE_PROPS);

    protected static BlockBehaviour.Properties builder(SoundType soundType) {
        return Block.Properties.of().sound(soundType);
    }

    protected static BlockBehaviour.Properties builder(MapColor color, SoundType soundType) {
        return builder(soundType).mapColor(color);
    }

    protected static BlockBehaviour.Properties metalBuilder(MapColor color) {
        return builder(color, SoundType.METAL).instrument(NoteBlockInstrument.IRON_XYLOPHONE).requiresCorrectToolForDrops().strength(5.0f);
    }


    public static void initRegisters() {
        IEventBus bus = FMLJavaModLoadingContext.get().getModEventBus();
        BLOCKS.register(bus);
        ITEMS.register(bus);
        FLUIDS.register(bus);
        CREATIVE_TABS.register(bus);
        MOB_EFFECTS.register(bus);
        BLOCK_ENTITIES.register(bus);
    }
}
