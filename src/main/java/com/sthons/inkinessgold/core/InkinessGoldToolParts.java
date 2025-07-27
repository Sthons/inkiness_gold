package com.sthons.inkinessgold.core;

import com.sthons.inkinessgold.core.material.InkinessGoldMaterials;
import slimeknights.tconstruct.library.materials.definition.MaterialId;
import slimeknights.tconstruct.library.tools.part.ToolPartItem;
import slimeknights.tconstruct.tools.TinkerToolParts;

public class InkinessGoldToolParts {
    // 材料ID
    public static final MaterialId INKINESS_GOLD = InkinessGoldMaterials.INKINESS_GOLD;

    // 工具部件注册方法
    public static void registerParts() {
        registerToolPart("inkiness_gold_pickaxe_head", TinkerToolParts.pickHead.get());
        registerToolPart("inkiness_gold_axe_head", TinkerToolParts.smallAxeHead.get());
        registerToolPart("inkiness_gold_sword_blade", TinkerToolParts.smallBlade.get());
        registerToolPart("inkiness_gold_tool_handle", TinkerToolParts.toolHandle.get());
        registerToolPart("inkiness_gold_binding", TinkerToolParts.toolBinding.get());
    }

    private static void registerToolPart(String name, ToolPartItem partType) {
        InkinessGoldRegistries.registerItem(name,
                props -> new ToolPartItem(props, partType.getStatType()) // 两个参数：Properties和IToolPartStatProvider
        );
    }
}