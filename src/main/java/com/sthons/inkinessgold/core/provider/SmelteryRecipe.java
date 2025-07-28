package com.sthons.inkinessgold.core.provider;

import com.sthons.inkinessgold.InkinessGoldMod;
import com.sthons.inkinessgold.core.item.ModCommonItems;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.FinishedRecipe;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.material.Fluid;
import slimeknights.mantle.recipe.data.ICommonRecipeHelper;
import slimeknights.mantle.registration.object.FluidObject;
import slimeknights.tconstruct.library.data.recipe.ISmelteryRecipeHelper;
import slimeknights.tconstruct.library.data.recipe.SmelteryRecipeBuilder;
import slimeknights.tconstruct.smeltery.data.Byproduct;

import java.util.function.Consumer;

public class SmelteryRecipe extends RecipeProvider implements ISmelteryRecipeHelper, ICommonRecipeHelper{
    public SmelteryRecipe(PackOutput output) {
        super(output);
    }
    @Override
    public String getModId() {
        return InkinessGoldMod.MOD_ID;
    }
    @Override
    protected void buildRecipes(Consumer<FinishedRecipe> consumer) {
        this.addTagRecipes(consumer);
        this.addMaterialRecipes(consumer);
    }

    public SmelteryRecipeBuilder metal(Consumer<FinishedRecipe> consumer, String name, TagKey<Fluid> fluid) {
        return SmelteryRecipeBuilder.fluid(consumer, location(name), fluid).castingFolder("smeltery/casting/metal").meltingFolder("smeltery/melting/metal");
    }
    public SmelteryRecipeBuilder metal(Consumer<FinishedRecipe> consumer, FluidObject<?> fluid) {
        return molten(consumer, fluid).castingFolder("smeltery/casting/metal").meltingFolder("smeltery/melting/metal");
    }
    private void addMaterialRecipes(Consumer<FinishedRecipe> consumer) {
        String folder = "common/materials/";
        metalCrafting(consumer, ModCommonItems.INKINESS_GOLD, folder);
    }
    private void addTagRecipes(Consumer<FinishedRecipe> consumer) {
        metal(consumer, ModCommonItems.MOLTEN_INKINESS_GOLD).metal().ore(Byproduct.GOLD);
    }

}
