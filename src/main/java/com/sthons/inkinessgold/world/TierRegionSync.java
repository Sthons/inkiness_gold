package com.sthons.inkinessgold.world;

import com.sthons.inkinessgold.InkinessGoldMod;
import com.sthons.inkinessgold.network.EnhancementNetwork;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 把区块最低等阶同步给客户端：登录与切换维度时下发当前维度快照。
 */
@Mod.EventBusSubscriber(modid = InkinessGoldMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class TierRegionSync {
    private TierRegionSync() {
    }

    @SubscribeEvent
    public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            EnhancementNetwork.sendTierRegions(player);
        }
    }

    @SubscribeEvent
    public static void onChangeDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            EnhancementNetwork.sendTierRegions(player);
        }
    }
}
