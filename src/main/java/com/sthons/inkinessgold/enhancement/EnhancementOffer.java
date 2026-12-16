package com.sthons.inkinessgold.enhancement;

import net.minecraft.network.chat.Component;

/**
 * 强化成功后提供给玩家选择的属性条目。
 */
public record EnhancementOffer(String attributeId, float value) {
    /** 属性对象，未知 ID 返回 null */
    public EnhancementAttribute attribute() {
        return EnhancementAttribute.byId(attributeId);
    }

    /** 显示文本，如「采掘速度 +3.2%」 */
    public Component display() {
        EnhancementAttribute attribute = attribute();
        if (attribute == null) {
            return Component.literal(attributeId);
        }
        return Component.empty()
                .append(attribute.getDisplayName())
                .append(Component.literal(" " + attribute.formatValue(value)));
    }
}
