package com.sthons.inkinessgold.core.util;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class EntityFactionSystem {

    // 定义生物阵营枚举
    public enum Faction {
        PLAYER,         // 玩家
        MONSTER,        // 敌对生物
        ANIMAL,         // 被动生物
        NEUTRAL,        // 中立生物
        CUSTOM_1,       // 自定义派系1
        CUSTOM_2        // 自定义派系2
    }

    private static final Map<EntityType<?>, Faction> FACTION_MAPPING = new HashMap<>();
    private static final Map<UUID, Faction> CUSTOM_FACTIONS = new HashMap<>();

    static {
        registerDefaultMappings();
    }

    private static void registerDefaultMappings() {
        EntityType<?>[] monsters = {
                EntityType.ZOMBIE, EntityType.SKELETON, EntityType.CREEPER,
                EntityType.SPIDER, EntityType.ENDERMAN, EntityType.WITCH
        };

        EntityType<?>[] animals = {
                EntityType.COW, EntityType.PIG, EntityType.SHEEP,
                EntityType.CHICKEN, EntityType.WOLF, EntityType.CAT
        };

        for (EntityType<?> type : monsters) {
            FACTION_MAPPING.put(type, Faction.MONSTER);
        }

        for (EntityType<?> type : animals) {
            FACTION_MAPPING.put(type, Faction.ANIMAL);
        }
    }

    /**
     * 获取实体的阵营
     */
    public static Faction getFaction(Entity entity) {
        // 优先检查自定义阵营
        if (CUSTOM_FACTIONS.containsKey(entity.getUUID())) {
            return CUSTOM_FACTIONS.get(entity.getUUID());
        }

        // 玩家特殊处理
        if (entity instanceof Player) {
            return Faction.PLAYER;
        }


        // 默认从映射表获取
        return FACTION_MAPPING.getOrDefault(entity.getType(), Faction.NEUTRAL);
    }

    /**
     * 设置自定义阵营
     */
    public static void setCustomFaction(Entity entity, Faction faction) {
        CUSTOM_FACTIONS.put(entity.getUUID(), faction);
    }

    /**
     * 判断两个实体是否同阵营
     */
    public static boolean isAllied(Entity a, Entity b) {
        if (a == b) return true;

        Faction factionA = getFaction(a);
        Faction factionB = getFaction(b);

        return factionA == factionB;
        // 特殊阵营关系（可扩展）
//        return switch (factionA) {
//            case PLAYER -> factionB == Faction.ANIMAL || factionB == Faction.NEUTRAL;
//            default -> false;
//        };

    }
}