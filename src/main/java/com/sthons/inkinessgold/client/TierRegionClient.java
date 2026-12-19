package com.sthons.inkinessgold.client;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.ChunkPos;

import java.util.HashMap;
import java.util.Map;

/**
 * 客户端缓存的区块最低等阶（由服务端同步），用于手持阶序铭印时的区块等级显示。
 */
public final class TierRegionClient {
    private static final Map<ResourceLocation, Map<Long, Integer>> REGIONS = new HashMap<>();

    private TierRegionClient() {
    }

    /** 整体替换某个维度的数据 */
    public static void setDimension(ResourceLocation dimension, Map<Long, Integer> tiers) {
        REGIONS.put(dimension, tiers);
    }

    /** 查询指定区块的最低等阶，未记录时返回 0 */
    public static int getTier(ResourceLocation dimension, int chunkX, int chunkZ) {
        Map<Long, Integer> tiers = REGIONS.get(dimension);
        if (tiers == null) {
            return 0;
        }
        return tiers.getOrDefault(ChunkPos.asLong(chunkX, chunkZ), 0);
    }

    /** 断开连接时清空，避免残留上一个存档的数据 */
    public static void clear() {
        REGIONS.clear();
    }
}
