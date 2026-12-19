package com.sthons.inkinessgold.world;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.saveddata.SavedData;

import java.util.HashMap;
import java.util.Map;

/**
 * 世界存档级的区块最低等阶数据（阶序铭印使用）。
 * <p>
 * 以「维度 + 区块坐标」为键记录该区块特殊怪物（强化生物）的最低等阶，永久保存。
 */
public class TierRegionData extends SavedData {
    private static final String DATA_NAME = "inkinessgold_tier_regions";
    private static final String TAG_REGIONS = "Regions";

    private final Map<String, Integer> minTiers = new HashMap<>();

    public TierRegionData() {
    }

    public static TierRegionData get(MinecraftServer server) {
        return server.overworld().getDataStorage()
                .computeIfAbsent(TierRegionData::load, TierRegionData::new, DATA_NAME);
    }

    public static TierRegionData load(CompoundTag tag) {
        TierRegionData data = new TierRegionData();
        ListTag list = tag.getList(TAG_REGIONS, Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag entry = list.getCompound(i);
            String dim = entry.getString("dim");
            int x = entry.getInt("x");
            int z = entry.getInt("z");
            int tier = entry.getInt("tier");
            if (!dim.isEmpty() && tier > 0) {
                data.minTiers.put(key(dim, x, z), tier);
            }
        }
        return data;
    }

    @Override
    public CompoundTag save(CompoundTag tag) {
        ListTag list = new ListTag();
        for (Map.Entry<String, Integer> entry : minTiers.entrySet()) {
            String[] parts = entry.getKey().split("\\|");
            if (parts.length != 3) {
                continue;
            }
            try {
                CompoundTag item = new CompoundTag();
                item.putString("dim", parts[0]);
                item.putInt("x", Integer.parseInt(parts[1]));
                item.putInt("z", Integer.parseInt(parts[2]));
                item.putInt("tier", entry.getValue());
                list.add(item);
            } catch (NumberFormatException ignored) {
            }
        }
        tag.put(TAG_REGIONS, list);
        return tag;
    }

    private static String key(String dimension, int chunkX, int chunkZ) {
        return dimension + "|" + chunkX + "|" + chunkZ;
    }

    private static String key(ResourceLocation dimension, int chunkX, int chunkZ) {
        return key(dimension.toString(), chunkX, chunkZ);
    }

    /** 读取指定位置所在区块的最低等阶，未设置时返回 0 */
    public static int getMinTier(ServerLevel level, BlockPos pos) {
        MinecraftServer server = level.getServer();
        if (server == null || !server.isSameThread()) {
            // 非服务端主线程（例如区块生成线程）不访问 SavedData，避免线程安全问题
            return 0;
        }
        ChunkPos chunk = new ChunkPos(pos);
        return get(server).minTiers.getOrDefault(key(level.dimension().location(), chunk.x, chunk.z), 0);
    }

    /**
     * 导出指定维度的全部区块等阶（区块坐标打包为 long），用于同步给客户端做手持铭印时的区块等级显示。
     */
    public static Map<Long, Integer> snapshot(ServerLevel level) {
        MinecraftServer server = level.getServer();
        if (server == null) {
            return Map.of();
        }
        String dim = level.dimension().location().toString();
        Map<Long, Integer> result = new HashMap<>();
        for (Map.Entry<String, Integer> entry : get(server).minTiers.entrySet()) {
            String[] parts = entry.getKey().split("\\|");
            if (parts.length != 3 || !parts[0].equals(dim)) {
                continue;
            }
            try {
                result.put(ChunkPos.asLong(Integer.parseInt(parts[1]), Integer.parseInt(parts[2])), entry.getValue());
            } catch (NumberFormatException ignored) {
            }
        }
        return result;
    }

    /**
     * 提升指定区块为中心、方形半径内所有区块的最低等阶。
     *
     * @return 中心区块提升后的最低等阶
     */
    public static int raise(ServerLevel level, BlockPos center, int radiusChunks, int amount, int cap) {
        MinecraftServer server = level.getServer();
        if (server == null) {
            return 0;
        }
        TierRegionData data = get(server);
        ChunkPos centerChunk = new ChunkPos(center);
        ResourceLocation dim = level.dimension().location();
        int centerResult = 0;
        for (int dx = -radiusChunks; dx <= radiusChunks; dx++) {
            for (int dz = -radiusChunks; dz <= radiusChunks; dz++) {
                int cx = centerChunk.x + dx;
                int cz = centerChunk.z + dz;
                String key = key(dim, cx, cz);
                int next = Math.min(cap, data.minTiers.getOrDefault(key, 0) + amount);
                data.minTiers.put(key, next);
                if (dx == 0 && dz == 0) {
                    centerResult = next;
                }
            }
        }
        data.setDirty();
        return centerResult;
    }
}
