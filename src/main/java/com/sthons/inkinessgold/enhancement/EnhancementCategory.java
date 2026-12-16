package com.sthons.inkinessgold.enhancement;

import slimeknights.tconstruct.common.TinkerTags;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.stat.FloatToolStat;
import slimeknights.tconstruct.library.tools.stat.ToolStats;

/**
 * 强化属性分类，决定强化成功时可选的属性池。
 * <p>
 * 匠魂的 harvest / melee 标签高度重叠（镰刀、鹤嘴镐同时属于两类），
 * 因此分类以「实际属性」为主：采掘速度占优算工具，攻击伤害占优算武器。
 */
public enum EnhancementCategory {
    /** 工具：镐、斧、铲、锤等采掘类 */
    TOOL,
    /** 武器：剑、镰刀等近战类 */
    WEAPON,
    /** 护甲 */
    ARMOR,
    /** 其他：弓、弩、盾及其他 */
    OTHER;

    /** 依据工具属性与标签判断分类 */
    public static EnhancementCategory detect(IToolStackView tool) {
        if (tool.hasTag(TinkerTags.Items.ARMOR)) {
            return ARMOR;
        }
        float mining = stat(tool, ToolStats.MINING_SPEED);
        float attack = stat(tool, ToolStats.ATTACK_DAMAGE);
        // 仅具备远程能力、既不能采掘也没有近战伤害的物品归入其他
        if (tool.hasTag(TinkerTags.Items.RANGED) && mining <= 1.0F && attack <= 1.0F) {
            return OTHER;
        }
        if (mining > 1.0F && mining > attack) {
            return TOOL;
        }
        if (attack > 0.0F) {
            return WEAPON;
        }
        return OTHER;
    }

    private static float stat(IToolStackView tool, FloatToolStat stat) {
        Float value = tool.getStats().get(stat);
        return value == null ? 0.0F : value;
    }

    /** 该分类的成功属性池 */
    public EnhancementAttribute[] pool() {
        return switch (this) {
            case TOOL -> new EnhancementAttribute[]{
                    EnhancementAttribute.MINING_SPEED,
                    EnhancementAttribute.DURABILITY,
                    EnhancementAttribute.ATTACK_DAMAGE,
                    EnhancementAttribute.ATTACK_SPEED};
            case WEAPON -> new EnhancementAttribute[]{
                    EnhancementAttribute.ATTACK_DAMAGE,
                    EnhancementAttribute.ATTACK_SPEED,
                    EnhancementAttribute.DURABILITY,
                    EnhancementAttribute.CRIT_DAMAGE};
            case ARMOR -> new EnhancementAttribute[]{
                    EnhancementAttribute.ARMOR,
                    EnhancementAttribute.ARMOR_TOUGHNESS,
                    EnhancementAttribute.KNOCKBACK_RESISTANCE,
                    EnhancementAttribute.DURABILITY};
            case OTHER -> new EnhancementAttribute[]{
                    EnhancementAttribute.PROJECTILE_DAMAGE,
                    EnhancementAttribute.DRAW_SPEED,
                    EnhancementAttribute.VELOCITY,
                    EnhancementAttribute.DURABILITY};
        };
    }
}
