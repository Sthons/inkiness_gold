package com.sthons.inkinessgold.compat.jei;

import com.sthons.inkinessgold.InkinessGoldMod;
import com.sthons.inkinessgold.infiltration.InfiltrationData;
import com.sthons.inkinessgold.item.ModSpecialItems;
import com.sthons.inkinessgold.recipe.InfusionRecipe;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.ingredients.ITypedIngredient;
import mezz.jei.api.recipe.advanced.ISimpleRecipeManagerPlugin;
import mezz.jei.api.registration.IAdvancedRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import net.minecraft.client.Minecraft;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierId;
import slimeknights.tconstruct.library.recipe.TinkerRecipeTypes;
import slimeknights.tconstruct.library.recipe.tinkerstation.ITinkerStationRecipe;
import slimeknights.tconstruct.library.recipe.tinkerstation.building.ToolBuildingRecipe;
import slimeknights.tconstruct.library.tools.item.IModifiable;
import slimeknights.tconstruct.library.tools.item.IModifiableDisplay;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;
import slimeknights.tconstruct.library.tools.part.IToolPart;

import javax.annotation.Nullable;
import java.util.ArrayList;
import java.util.List;

/**
 * JEI 插件：注册“渗透转移”分类，使对着阶序铭印 / 带词条部件按查询用途、对着工具按查询配方时能看到该配方。
 * <p>匠魂为工具与部件注册了带材料 NBT 的子类型解释器，静态样例列表无法匹配玩家手里的任意工具/部件，
 * 因此通过 {@link ISimpleRecipeManagerPlugin} 按聚焦物品动态生成配方。</p>
 * <p>注意：不要注册工匠砧作为催化剂——匠魂默认把砧类物品从 JEI 隐藏，
 * JEI 会把“催化剂全部不可见”的分类整个隐藏掉。</p>
 */
@JeiPlugin
public class InfusionJeiPlugin implements IModPlugin {
    private static final int MAX_TOOLS = 12;
    private static final int MAX_PARTS = 48;

    @Override
    public ResourceLocation getPluginUid() {
        return InkinessGoldMod.getResource("jei_plugin");
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        registration.addRecipeCategories(
                new InfusionRecipeCategory(registration.getJeiHelpers().getGuiHelper()));
    }

    @Override
    public void registerAdvanced(IAdvancedRegistration registration) {
        registration.addTypedRecipeManagerPlugin(InfusionRecipeCategory.TYPE, new InfusionRecipeManagerPlugin());
    }

    /** 按聚焦物品动态提供渗透转移配方的插件 */
    private static final class InfusionRecipeManagerPlugin implements ISimpleRecipeManagerPlugin<InfusionJeiRecipe> {
        @Override
        public boolean isHandledInput(ITypedIngredient<?> ingredient) {
            ItemStack stack = getItemStack(ingredient);
            if (stack == null) {
                return false;
            }
            if (stack.is(ModSpecialItems.TIER_SIGIL.get())) {
                return true;
            }
            if (stack.getItem() instanceof IToolPart part) {
                return InfusionRecipe.firstTrait(stack, part) != null;
            }
            return stack.getItem() instanceof IModifiable;
        }

        @Override
        public List<InfusionJeiRecipe> getRecipesForInput(ITypedIngredient<?> ingredient) {
            ItemStack stack = getItemStack(ingredient);
            if (stack == null) {
                return List.of();
            }
            if (stack.is(ModSpecialItems.TIER_SIGIL.get())) {
                return List.of(sampleRecipe(stack));
            }
            if (stack.getItem() instanceof IToolPart part) {
                ModifierEntry trait = InfusionRecipe.firstTrait(stack, part);
                if (trait != null) {
                    List<ItemStack> tools = sampleTools();
                    return List.of(new InfusionJeiRecipe(tools, List.of(stack), sigil(),
                            infiltratedTools(tools, trait.getId())));
                }
            }
            if (stack.getItem() instanceof IModifiable) {
                return List.of(toolRecipe(stack));
            }
            return List.of();
        }

        @Override
        public boolean isHandledOutput(ITypedIngredient<?> ingredient) {
            ItemStack stack = getItemStack(ingredient);
            return stack != null && stack.getItem() instanceof IModifiable;
        }

        @Override
        public List<InfusionJeiRecipe> getRecipesForOutput(ITypedIngredient<?> ingredient) {
            ItemStack stack = getItemStack(ingredient);
            if (stack == null || !(stack.getItem() instanceof IModifiable)) {
                return List.of();
            }
            return List.of(toolRecipe(stack));
        }

        @Override
        public List<InfusionJeiRecipe> getAllRecipes() {
            return List.of(sampleRecipe(sigil()));
        }
    }

    @Nullable
    private static ItemStack getItemStack(ITypedIngredient<?> ingredient) {
        if (!VanillaTypes.ITEM_STACK.equals(ingredient.getType())) {
            return null;
        }
        return ingredient.getIngredient() instanceof ItemStack stack ? stack : null;
    }

    private static ItemStack sigil() {
        return new ItemStack(ModSpecialItems.TIER_SIGIL.get());
    }

    /**
     * 无聚焦物品时的展示配方：单个样例工具 + 一组样例部件 + 阶序铭印 → 与部件一一对应的带词条工具。
     * 部件列表与输出列表等长且顺序对应，由分类通过 createFocusLink 联动轮播。
     */
    private static InfusionJeiRecipe sampleRecipe(ItemStack sigilStack) {
        List<ItemStack> tools = sampleTools();
        ItemStack tool = tools.isEmpty() ? ItemStack.EMPTY : tools.get(0);
        List<ItemStack> parts = new ArrayList<>();
        List<ItemStack> outputs = new ArrayList<>();
        collectPartOutputs(partStack -> {
            parts.add(partStack);
            outputs.add(infiltratedTool(tool, partStack));
        });
        if (parts.isEmpty()) {
            return new InfusionJeiRecipe(List.of(tool), List.of(), sigilStack, List.of(tool));
        }
        return new InfusionJeiRecipe(List.of(tool), parts, sigilStack, outputs);
    }

    /** 聚焦工具时的展示配方：该工具 + 一组样例部件 + 阶序铭印 → 与部件一一对应的该工具结果 */
    private static InfusionJeiRecipe toolRecipe(ItemStack tool) {
        List<ItemStack> parts = new ArrayList<>();
        List<ItemStack> outputs = new ArrayList<>();
        collectPartOutputs(partStack -> {
            parts.add(partStack);
            outputs.add(infiltratedTool(tool, partStack));
        });
        if (parts.isEmpty()) {
            return new InfusionJeiRecipe(List.of(tool), List.of(), sigil(), List.of(tool));
        }
        return new InfusionJeiRecipe(List.of(tool), parts, sigil(), outputs);
    }

    /** 遍历带词条的样例部件，回调给每个部件生成对应输出装备 */
    private static void collectPartOutputs(java.util.function.Consumer<ItemStack> consumer) {
        List<ItemStack> uniqueParts = new ArrayList<>();
        for (ItemStack partStack : sampleParts()) {
            if (!(partStack.getItem() instanceof IToolPart part)) {
                continue;
            }
            if (InfusionRecipe.firstTrait(partStack, part) == null) {
                continue;
            }
            boolean duplicate = false;
            for (ItemStack existing : uniqueParts) {
                if (ItemStack.isSameItemSameTags(existing, partStack)) {
                    duplicate = true;
                    break;
                }
            }
            if (duplicate) {
                continue;
            }
            uniqueParts.add(partStack);
            consumer.accept(partStack);
        }
    }

    /** 按渗透转移配方规则为装备副本加入该部件的第一个词条与渗透计数，使提示显示词条及（渗透+1）后缀 */
    private static ItemStack infiltratedTool(ItemStack base, ItemStack partStack) {
        if (!(base.getItem() instanceof IModifiable) || !(partStack.getItem() instanceof IToolPart part)) {
            return base;
        }
        ModifierEntry trait = InfusionRecipe.firstTrait(partStack, part);
        if (trait == null) {
            return base;
        }
        ToolStack tool = ToolStack.copyFrom(base);
        InfiltrationData.addInfiltratedModifier(tool, trait.getId());
        return tool.createStack();
    }

    /** 为一组工具分别加入指定词条，返回与输入顺序一一对应的结果列表 */
    private static List<ItemStack> infiltratedTools(List<ItemStack> bases, ModifierId trait) {
        List<ItemStack> outputs = new ArrayList<>(bases.size());
        for (ItemStack base : bases) {
            if (!(base.getItem() instanceof IModifiable)) {
                outputs.add(base);
                continue;
            }
            ToolStack tool = ToolStack.copyFrom(base);
            InfiltrationData.addInfiltratedModifier(tool, trait);
            outputs.add(tool.createStack());
        }
        return outputs;
    }

    /** 工具槽展示：所有可改造装备的渲染模型栈 */
    private static List<ItemStack> sampleTools() {
        List<ItemStack> stacks = new ArrayList<>();
        for (Item item : BuiltInRegistries.ITEM) {
            if (item instanceof IModifiableDisplay display) {
                stacks.add(display.getRenderTool());
                if (stacks.size() >= MAX_TOOLS) {
                    break;
                }
            }
        }
        return stacks;
    }

    /** 部件槽展示：从匠魂的工具组装配方里取已带材料的部件，保证图标与词条真实可见 */
    private static List<ItemStack> sampleParts() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null) {
            return List.of();
        }
        List<ItemStack> stacks = new ArrayList<>();
        for (ITinkerStationRecipe recipe : minecraft.level.getRecipeManager()
                .getAllRecipesFor(TinkerRecipeTypes.TINKER_STATION.get())) {
            if (recipe instanceof ToolBuildingRecipe building) {
                for (List<ItemStack> parts : building.getAllToolParts()) {
                    stacks.addAll(parts);
                }
            }
            if (stacks.size() >= MAX_PARTS) {
                break;
            }
        }
        return stacks;
    }
}
