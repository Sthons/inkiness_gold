package com.sthons.inkinessgold.compat.jei;

import net.minecraft.world.item.ItemStack;

import java.util.List;

/**
 * 渗透转移配方在 JEI 中的展示数据：工具 + 带词条部件 + 阶序铭印 → 已获得渗透词条的工具。
 */
public record InfusionJeiRecipe(List<ItemStack> tools, List<ItemStack> parts, ItemStack sigil, List<ItemStack> outputs) {
}
