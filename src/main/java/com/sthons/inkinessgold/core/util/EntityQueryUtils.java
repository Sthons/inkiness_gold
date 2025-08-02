package com.sthons.inkinessgold.core.util;

import net.minecraft.world.entity.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.AABB;
import java.util.*;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public class EntityQueryUtils {

    /**
     * 查找最近的同阵营生物（支持非玩家实体）
     * @param source 源实体
     * @param range 搜索范围(方块)
     * @param maxResults 最大结果数
     * @param filter 额外过滤器
     * @return 排序后的实体列表
     */
    public static List<LivingEntity> findNearestAllies(
        LivingEntity source,
        double range,
        int maxResults,
        Predicate<LivingEntity> filter
    ) {
        if (!(source.level() instanceof ServerLevel level)) {
            return List.of();
        }

        // 组合过滤器：同阵营+自定义条件
        Predicate<LivingEntity> combinedFilter = entity ->
            EntityFactionSystem.isAllied(source, entity) &&
            !entity.equals(source) &&
            filter.test(entity);

        // 获取并排序实体
        return level.getEntitiesOfClass(
            LivingEntity.class,
            createSearchBox(source, range),
            combinedFilter
        ).stream()
            .sorted(Comparator.comparingDouble(e -> e.distanceToSqr(source)))
            .limit(maxResults)
            .collect(Collectors.toList());
    }

    private static AABB createSearchBox(Entity source, double range) {
        return new AABB(
            source.getX() - range, source.getY() - range/2, source.getZ() - range,
            source.getX() + range, source.getY() + range/2, source.getZ() + range
        );
    }

    // 简化版方法（无额外过滤）
    public static List<LivingEntity> findNearestAllies(LivingEntity source, double range, int maxResults) {
        return findNearestAllies(source, range, maxResults, e -> true);
    }
}