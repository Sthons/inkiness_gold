package com.sthons.inkinessgold.recipe;

import com.google.gson.JsonObject;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeSerializer;

import javax.annotation.Nullable;

/**
 * 渗透槽部件转移配方序列化器（无参数，JSON 中只需 type）。
 */
public class InfusionRecipeSerializer implements RecipeSerializer<InfusionRecipe> {

    @Override
    public InfusionRecipe fromJson(ResourceLocation recipeId, JsonObject json) {
        return new InfusionRecipe(recipeId);
    }

    @Nullable
    @Override
    public InfusionRecipe fromNetwork(ResourceLocation recipeId, FriendlyByteBuf buffer) {
        return new InfusionRecipe(recipeId);
    }

    @Override
    public void toNetwork(FriendlyByteBuf buffer, InfusionRecipe recipe) {
        // 无字段
    }
}
