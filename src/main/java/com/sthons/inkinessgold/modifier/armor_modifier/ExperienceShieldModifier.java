package com.sthons.inkinessgold.modifier.armor_modifier;

import slimeknights.tconstruct.library.modifiers.Modifier;

/**
 * 前鉴（经验护盾）：忆金材料词条，穿戴带该词条的护甲受伤时，按伤害量扣除玩家经验抵消伤害。
 * 实际结算逻辑在 ExperienceHandler 中通过 LivingHurtEvent 处理（多层护甲只结算一次）。
 */
public class ExperienceShieldModifier extends Modifier {
}
