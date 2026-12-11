package com.sthons.inkinessgold.tool;

import com.sthons.inkinessgold.client.WarScytheClientExtensions;
import net.minecraft.world.item.Item;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import slimeknights.tconstruct.library.tools.definition.ToolDefinition;
import slimeknights.tconstruct.library.tools.item.ModifiableItem;

import java.util.function.Consumer;

/** 战争镰刀：注册客户端的手持变换，让挥砍呈现斜切的感觉。 */
public class WarScytheItem extends ModifiableItem {
    public WarScytheItem(Item.Properties properties, ToolDefinition definition) {
        super(properties, definition);
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(WarScytheClientExtensions.INSTANCE);
    }
}
