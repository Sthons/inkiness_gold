package com.sthons.inkinessgold.enhancement;

import com.sthons.inkinessgold.InkinessGoldMod;
import net.minecraft.core.RegistryAccess;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.Item;
import slimeknights.tconstruct.library.recipe.TinkerRecipeTypes;
import slimeknights.tconstruct.library.recipe.partbuilder.IPartBuilderRecipe;

import java.util.HashMap;
import java.util.Map;

/**
 * 查询工具部件的材料单位消耗。
 * <p>
 * TConstruct 的材料单位（cost）定义在部件制造配方中，这里按产出物品查找，
 * 因此其他模组的自定义部件也能正确取得数值；查不到时回退为 1。
 */
public final class PartCosts {
    private static final Map<Item, Integer> CACHE = new HashMap<>();

    private PartCosts() {
    }

    public static int get(ServerLevel level, Item item) {
        return CACHE.computeIfAbsent(item, key -> lookup(level, key));
    }

    private static int lookup(ServerLevel level, Item item) {
        try {
            for (IPartBuilderRecipe recipe : level.getRecipeManager().getAllRecipesFor(TinkerRecipeTypes.PART_BUILDER.get())) {
                if (recipe.getResultItem(RegistryAccess.EMPTY).getItem() == item) {
                    return Math.max(1, recipe.getCost());
                }
            }
        } catch (Exception exception) {
            InkinessGoldMod.LOGGER.debug("无法读取部件材料消耗：{}", item, exception);
        }
        return 1;
    }
}
