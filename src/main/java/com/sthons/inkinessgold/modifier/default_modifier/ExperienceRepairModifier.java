package com.sthons.inkinessgold.modifier.default_modifier;

import slimeknights.tconstruct.library.modifiers.Modifier;

/**
 * 经验修复：忆金材料词条，拾取经验时消耗经验修复带该词条的匠魂装备耐久。
 * 实际修复逻辑在 ExperienceHandler 中通过 PlayerXpEvent.XpChange 处理。
 */
public class ExperienceRepairModifier extends Modifier {
}
