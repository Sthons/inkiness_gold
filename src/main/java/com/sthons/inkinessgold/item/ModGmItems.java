package com.sthons.inkinessgold.item;

import com.sthons.inkinessgold.ModModule;
import net.minecraft.world.item.Item;
import slimeknights.mantle.registration.object.ItemObject;

/**
 * GM 调试道具。
 */
public class ModGmItems extends ModModule {
    /** 强化生物法杖：右键生物赋予随机阶数的匠魂装备 */
    public static final ItemObject<Item> MOB_ENHANCER = ITEMS.register("mob_enhancer",
            () -> new MobEnhancerItem(new Item.Properties().stacksTo(1)));
}
