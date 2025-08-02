package com.sthons.inkinessgold.core.util;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.scores.Team;

import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;
import java.util.stream.Collectors;

public class AdvancedEntityUtils {

    /**
     * 获取范围内同阵营实体（带过滤和排序）
     *
     * @param source      源实体
     * @param searchRange 搜索范围
     * @param maxResults  最大结果数
     * @param filter      自定义过滤器
     * @return 排序后的实体列表
     */
    public static List<LivingEntity> findTeamEntities(
            LivingEntity source,
            double searchRange,
            int maxResults,
            Predicate<LivingEntity> filter
    ) {
        if (source.level().isClientSide || !(source.level() instanceof ServerLevel level)) {
            return List.of();
        }

        Team sourceTeam = source.getTeam();
        if (sourceTeam == null) return List.of();

        // 组合过滤器：同队伍+自定义条件
        Predicate<LivingEntity> combinedFilter = entity ->
                isSameTeam(entity, source) &&
                        !entity.equals(source) &&
                        filter.test(entity);

        // 获取并排序实体
        return level.getEntitiesOfClass(
                        LivingEntity.class,
                        createSearchBox(source, searchRange),
                        combinedFilter
                ).stream()
                .sorted(Comparator.comparingDouble(e -> e.distanceToSqr(source)))
                .limit(maxResults)
                .collect(Collectors.toList());
    }

    // 创建搜索边界框（考虑Y轴）
    private static AABB createSearchBox(Entity source, double range) {
        return new AABB(
                source.getX() - range, source.getY() - range / 2, source.getZ() - range,
                source.getX() + range, source.getY() + range / 2, source.getZ() + range
        );
    }

    // 判断是否同队伍（支持队伍联盟）
    public static boolean isSameTeam(LivingEntity a, LivingEntity b) {
        if (a == b) return true;
        if (a == null || b == null) return false;

        Team teamA = a.getTeam();
        Team teamB = b.getTeam();

        if (teamA == null || teamB == null) return false;
        return teamA.isAlliedTo(teamB) || teamA == teamB;
    }
}