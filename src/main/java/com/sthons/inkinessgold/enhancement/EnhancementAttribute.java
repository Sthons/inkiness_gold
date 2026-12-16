package com.sthons.inkinessgold.enhancement;

import com.sthons.inkinessgold.config.EnhancementConfig;
import net.minecraft.network.chat.Component;
import net.minecraftforge.common.ForgeConfigSpec;
import slimeknights.tconstruct.library.tools.stat.INumericToolStat;
import slimeknights.tconstruct.library.tools.stat.ToolStats;

import javax.annotation.Nullable;
import java.util.function.Function;

/**
 * 强化属性。
 * <p>
 * 每次强化成功会从对应分类的属性池中随机抽取 3 条供玩家选择，
 * 数值 = 每级数值 * S * 本次提升的等级数。
 */
public enum EnhancementAttribute {
    MINING_SPEED("mining_speed", ToolStats.MINING_SPEED, true, config -> config.miningSpeed),
    DURABILITY("durability", ToolStats.DURABILITY, true, config -> config.durability),
    ATTACK_DAMAGE("attack_damage", ToolStats.ATTACK_DAMAGE, false, config -> config.attackDamage),
    ATTACK_SPEED("attack_speed", ToolStats.ATTACK_SPEED, true, config -> config.attackSpeed),
    /** 暴击伤害没有对应的工具属性，由强化 modifier 的近战钩子在暴击时结算 */
    CRIT_DAMAGE("crit_damage", null, false, config -> config.critDamage),
    ARMOR("armor", ToolStats.ARMOR, false, config -> config.armor),
    ARMOR_TOUGHNESS("armor_toughness", ToolStats.ARMOR_TOUGHNESS, false, config -> config.armorToughness),
    KNOCKBACK_RESISTANCE("knockback_resistance", ToolStats.KNOCKBACK_RESISTANCE, true, config -> config.knockbackResistance),
    PROJECTILE_DAMAGE("projectile_damage", ToolStats.PROJECTILE_DAMAGE, false, config -> config.projectileDamage),
    DRAW_SPEED("draw_speed", ToolStats.DRAW_SPEED, true, config -> config.drawSpeed),
    VELOCITY("velocity", ToolStats.VELOCITY, true, config -> config.velocity);

    private final String id;
    @Nullable
    private final INumericToolStat<?> stat;
    private final boolean percent;
    private final Function<EnhancementConfig.Config, ForgeConfigSpec.DoubleValue> configValue;

    EnhancementAttribute(String id, @Nullable INumericToolStat<?> stat, boolean percent,
                         Function<EnhancementConfig.Config, ForgeConfigSpec.DoubleValue> configValue) {
        this.id = id;
        this.stat = stat;
        this.percent = percent;
        this.configValue = configValue;
    }

    public String getId() {
        return id;
    }

    /** 对应的工具属性，暴击伤害返回 null */
    @Nullable
    public INumericToolStat<?> getStat() {
        return stat;
    }

    /** 是否按百分比应用 */
    public boolean isPercent() {
        return percent;
    }

    /** 每级基础数值（配置项） */
    public double getPerLevel() {
        return configValue.apply(EnhancementConfig.CONFIG).get();
    }

    /** 本次强化获得的数值 */
    public float getValue(double scale, int gainedLevels) {
        return (float) (getPerLevel() * scale * gainedLevels);
    }

    /** 属性名称 */
    public Component getDisplayName() {
        return Component.translatable("enhancement.inkinessgold.attribute." + id);
    }

    /** 数值文本，如 +3.2% / +1.25 */
    public String formatValue(float value) {
        if (percent) {
            return String.format("+%.1f%%", value * 100.0F);
        }
        return String.format("+%.2f", value);
    }

    @Nullable
    public static EnhancementAttribute byId(String id) {
        for (EnhancementAttribute attribute : values()) {
            if (attribute.id.equals(id)) {
                return attribute;
            }
        }
        return null;
    }
}
