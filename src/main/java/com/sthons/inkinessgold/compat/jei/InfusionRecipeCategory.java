package com.sthons.inkinessgold.compat.jei;

import com.sthons.inkinessgold.InkinessGoldMod;
import com.sthons.inkinessgold.item.ModSpecialItems;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.IRecipeSlotBuilder;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

/**
 * JEI 分类：渗透转移（工匠砧上把部件词条转入装备的渗透槽）。
 */
public class InfusionRecipeCategory extends AbstractRecipeCategory<InfusionJeiRecipe> {
    public static final RecipeType<InfusionJeiRecipe> TYPE =
            RecipeType.create(InkinessGoldMod.MOD_ID, "infusion", InfusionJeiRecipe.class);

    private static final int WIDTH = 120;
    private static final int HEIGHT = 26;

    public InfusionRecipeCategory(IGuiHelper guiHelper) {
        super(TYPE,
                Component.translatable("jei.inkinessgold.infusion.title"),
                guiHelper.createDrawableItemStack(new ItemStack(ModSpecialItems.TIER_SIGIL.get())),
                WIDTH, HEIGHT);
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, InfusionJeiRecipe recipe, IFocusGroup focuses) {
        IRecipeSlotBuilder toolsSlot = builder.addInputSlot(2, 4).addItemStacks(recipe.tools());
        IRecipeSlotBuilder partsSlot = builder.addInputSlot(24, 4).addItemStacks(recipe.parts());
        builder.addInputSlot(46, 4).addItemStack(recipe.sigil());
        IRecipeSlotBuilder outputSlot = builder.addOutputSlot(96, 4).addItemStacks(recipe.outputs());
        // 联动对应槽位，使左侧部件/工具轮播时右侧输出同步显示该词条转移后的装备
        if (!recipe.outputs().isEmpty()) {
            if (recipe.parts().size() == recipe.outputs().size()) {
                builder.createFocusLink(partsSlot, outputSlot);
            } else if (recipe.tools().size() == recipe.outputs().size()) {
                builder.createFocusLink(toolsSlot, outputSlot);
            }
        }
    }
}
