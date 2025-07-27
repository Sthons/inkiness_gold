package com.sthons.inkinessgold.core.util;


import net.minecraft.resources.ResourceLocation;
import com.sthons.inkinessgold.InkinessGoldMod;

public class InkinessGoldUtils {
    // 创建资源定位符的辅助方法
    public static ResourceLocation resource(String path) {
        return new ResourceLocation(InkinessGoldMod.MOD_ID, path);
    }
}