package com.sthons.inkinessgold.recipe;

import com.sthons.inkinessgold.infiltration.InfiltrationData;
import com.sthons.inkinessgold.item.ModSpecialItems;
import net.minecraft.core.RegistryAccess;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.level.Level;
import slimeknights.tconstruct.library.materials.MaterialRegistry;
import slimeknights.tconstruct.library.materials.definition.MaterialVariantId;
import slimeknights.tconstruct.library.materials.stats.MaterialStatsId;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierId;
import slimeknights.tconstruct.library.recipe.RecipeResult;
import slimeknights.tconstruct.library.recipe.tinkerstation.ITinkerStationContainer;
import slimeknights.tconstruct.library.recipe.tinkerstation.ITinkerStationRecipe;
import slimeknights.tconstruct.library.tools.item.IModifiable;
import slimeknights.tconstruct.library.tools.nbt.LazyToolStack;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;
import slimeknights.tconstruct.library.tools.part.IMaterialItem;
import slimeknights.tconstruct.library.tools.part.IToolPart;

import javax.annotation.Nullable;
import java.util.List;

/**
 * 渗透槽部件转移配方：
 * 在工匠砧中放入拥有空闲渗透槽的工具/护甲、任意一个带材料词条的部件，以及 1 个阶序铭印，
 * 消耗 1 个渗透槽、1 个部件与 1 个阶序铭印，把部件第一个词条（按 1 级处理）转移到装备上；
 * 若装备已有该词条则等级 +1，并记录“渗透+N”后缀计数。
 * <p>要求额外放置阶序铭印，是为了与匠魂的部件替换（只放部件）区分开，避免两个配方同时匹配。</p>
 */
public class InfusionRecipe implements ITinkerStationRecipe {

    private final ResourceLocation id;

    public InfusionRecipe(ResourceLocation id) {
        this.id = id;
    }

    @Override
    public ResourceLocation getId() {
        return id;
    }

    private record PartMatch(int slot, ModifierId trait) {
    }

    @Override
    public boolean matches(ITinkerStationContainer inv, Level level) {
        // 仅工匠砧及以上（5 个输入槽），普通工匠站只有 3 个输入槽
        if (inv.getInputCount() < 5) {
            return false;
        }
        ItemStack tinkerable = inv.getTinkerableStack();
        if (!(tinkerable.getItem() instanceof IModifiable)) {
            return false;
        }
        if (findPart(inv) == null) {
            return false;
        }
        ToolStack tool = ToolStack.from(tinkerable);
        return InfiltrationData.getFreeSlots(tool) > 0;
    }

    @Override
    public RecipeResult<LazyToolStack> getValidatedResult(ITinkerStationContainer inv, RegistryAccess access) {
        if (inv.getInputCount() < 5) {
            return RecipeResult.pass();
        }
        ItemStack tinkerable = inv.getTinkerableStack();
        if (!(tinkerable.getItem() instanceof IModifiable)) {
            return RecipeResult.pass();
        }
        PartMatch part = findPart(inv);
        if (part == null) {
            return RecipeResult.pass();
        }
        ToolStack tool = ToolStack.copyFrom(tinkerable);
        if (InfiltrationData.getFreeSlots(tool) <= 0) {
            return RecipeResult.failure("recipe.inkinessgold.infusion.no_slots");
        }
        InfiltrationData.consumeSlot(tool);
        InfiltrationData.addInfiltratedModifier(tool, part.trait());
        tool.rebuildStats();
        return ITinkerStationRecipe.success(tool, inv);
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return com.sthons.inkinessgold.modifier.ModModifiers.INFUSION_SERIALIZER.get();
    }

    @Nullable
    private static PartMatch findPart(ITinkerStationContainer inv) {
        PartMatch found = null;
        boolean hasSigil = false;
        for (int i = 0; i < inv.getInputCount(); i++) {
            ItemStack input = inv.getInput(i);
            if (input.isEmpty()) {
                continue;
            }
            // 阶序铭印作为配方凭证，只允许 1 个槽位放置
            if (input.is(ModSpecialItems.TIER_SIGIL.get())) {
                if (hasSigil) {
                    return null;
                }
                hasSigil = true;
                continue;
            }
            // 只允许一个输入槽放部件，避免与其他物品混用
            if (found != null) {
                return null;
            }
            if (!(input.getItem() instanceof IToolPart part)) {
                return null;
            }
            ModifierEntry trait = firstTrait(input, part);
            if (trait == null) {
                return null;
            }
            found = new PartMatch(i, trait.getId());
        }
        // 没有铭印视为普通的部件替换语义，不匹配本配方
        return hasSigil ? found : null;
    }

    @Nullable
    public static ModifierEntry firstTrait(ItemStack stack, IToolPart part) {
        if (!MaterialRegistry.isFullyLoaded()) {
            return null;
        }
        MaterialVariantId variant = IMaterialItem.getMaterialFromStack(stack);
        MaterialStatsId statType = part.getStatType();
        List<ModifierEntry> traits = MaterialRegistry.getInstance().getTraits(variant.getId(), statType);
        if (traits.isEmpty()) {
            return null;
        }
        return traits.get(0);
    }
}
