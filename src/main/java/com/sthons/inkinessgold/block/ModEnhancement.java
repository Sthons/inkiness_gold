package com.sthons.inkinessgold.block;

import com.sthons.inkinessgold.ModModule;
import com.sthons.inkinessgold.block.entity.EnhancementTableBlockEntity;
import com.sthons.inkinessgold.menu.EnhancementTableMenu;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraftforge.registries.RegistryObject;
import slimeknights.mantle.registration.object.ItemObject;

/**
 * 强化台的方块、方块实体与容器注册。
 */
public class ModEnhancement extends ModModule {
    public static final ItemObject<Block> ENHANCEMENT_TABLE = BLOCKS.register("enhancement_table",
            () -> new EnhancementTableBlock(BlockBehaviour.Properties.of()
                    .mapColor(MapColor.COLOR_GRAY)
                    .sound(SoundType.ANVIL)
                    .requiresCorrectToolForDrops()
                    .strength(5.0F, 1200.0F)),
            GENERAL_BLOCK_ITEM);

    public static final RegistryObject<BlockEntityType<EnhancementTableBlockEntity>> ENHANCEMENT_TABLE_BE =
            BLOCK_ENTITIES.register("enhancement_table", EnhancementTableBlockEntity::new, ENHANCEMENT_TABLE);

    public static final RegistryObject<MenuType<EnhancementTableMenu>> ENHANCEMENT_TABLE_MENU =
            MENUS.register("enhancement_table",
                    (id, inventory, buffer) -> new EnhancementTableMenu(id, inventory, buffer.readBlockPos()));
}
