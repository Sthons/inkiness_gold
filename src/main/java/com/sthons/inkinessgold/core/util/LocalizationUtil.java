package com.sthons.inkinessgold.core.util;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

public class LocalizationUtil {
    public static MutableComponent getTooltip(String key) {
        return Component.translatable("modifier." + key);
    }
}