package com.sthons.inkinessgold.item;

import com.sthons.inkinessgold.ModModule;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import slimeknights.mantle.registration.object.ItemObject;

/** 四种金属的矿石、深层矿石与粗矿。 */
public class ModOres extends ModModule {

    private static BlockBehaviour.Properties oreProps(float strength) {
        return Block.Properties.of()
                .sound(SoundType.STONE)
                .requiresCorrectToolForDrops()
                .strength(strength, 3.0F);
    }

    public static final ItemObject<Block> INKINESS_GOLD_ORE =
            BLOCKS.register("inkiness_gold_ore", oreProps(3.0F), GENERAL_BLOCK_ITEM);
    public static final ItemObject<Block> DEEPSLATE_INKINESS_GOLD_ORE =
            BLOCKS.register("deepslate_inkiness_gold_ore", oreProps(4.5F), GENERAL_BLOCK_ITEM);
    public static final ItemObject<Block> WHITE_GOLD_ORE =
            BLOCKS.register("white_gold_ore", oreProps(3.0F), GENERAL_BLOCK_ITEM);
    public static final ItemObject<Block> DEEPSLATE_WHITE_GOLD_ORE =
            BLOCKS.register("deepslate_white_gold_ore", oreProps(4.5F), GENERAL_BLOCK_ITEM);
    public static final ItemObject<Block> BROKEN_GOLD_ORE =
            BLOCKS.register("broken_gold_ore", oreProps(3.0F), GENERAL_BLOCK_ITEM);
    public static final ItemObject<Block> DEEPSLATE_BROKEN_GOLD_ORE =
            BLOCKS.register("deepslate_broken_gold_ore", oreProps(4.5F), GENERAL_BLOCK_ITEM);
    public static final ItemObject<Block> ZHEN_ORE =
            BLOCKS.register("zhen_ore", oreProps(3.0F), GENERAL_BLOCK_ITEM);
    public static final ItemObject<Block> DEEPSLATE_ZHEN_ORE =
            BLOCKS.register("deepslate_zhen_ore", oreProps(4.5F), GENERAL_BLOCK_ITEM);

    public static final ItemObject<Item> RAW_INKINESS_GOLD =
            ITEMS.register("raw_inkiness_gold", () -> new Item(new Item.Properties()));
    public static final ItemObject<Item> RAW_WHITE_GOLD =
            ITEMS.register("raw_white_gold", () -> new Item(new Item.Properties()));
    public static final ItemObject<Item> RAW_BROKEN_GOLD =
            ITEMS.register("raw_broken_gold", () -> new Item(new Item.Properties()));
    public static final ItemObject<Item> RAW_ZHEN =
            ITEMS.register("raw_zhen", () -> new Item(new Item.Properties()));
}
