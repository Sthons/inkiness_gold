package com.sthons.inkinessgold.item;

import com.sthons.inkinessgold.ModModule;
import net.minecraft.world.item.Item;
import slimeknights.mantle.registration.object.ItemObject;

/**
 * 特殊玩法道具。
 */
public class ModSpecialItems extends ModModule {
    /** 阶序铭印：提升区域内特殊生物的最低等阶 */
    public static final ItemObject<Item> TIER_SIGIL = ITEMS.register("tier_sigil",
            () -> new TierSigilItem(new Item.Properties().stacksTo(16).fireResistant()));
}
