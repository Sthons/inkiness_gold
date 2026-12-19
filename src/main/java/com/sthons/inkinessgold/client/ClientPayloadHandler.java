package com.sthons.inkinessgold.client;

import com.sthons.inkinessgold.InkinessGoldMod;
import com.sthons.inkinessgold.menu.EnhancementTableMenu;
import com.sthons.inkinessgold.network.EnhancementNetwork;
import net.minecraft.client.Minecraft;

/**
 * 客户端网络包处理（仅在客户端加载）。
 */
public final class ClientPayloadHandler {
    private ClientPayloadHandler() {
    }

    /** 更新手持阶序铭印时显示的区块等阶缓存 */
    public static void applyTierRegions(EnhancementNetwork.TierRegionsPacket packet) {
        TierRegionClient.setDimension(packet.dimension(), packet.tiers());
    }

    /** 显示三选一属性按钮 */
    public static void showOffers(EnhancementNetwork.EnhancementOffersPacket packet) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player != null
                && minecraft.player.containerMenu instanceof EnhancementTableMenu menu
                && menu.getPos().equals(packet.pos())) {
            menu.setOffers(packet.offers());
        } else {
            InkinessGoldMod.LOGGER.debug("收到强化属性包，但当前未打开对应强化台：{}", packet.pos());
        }
    }
}
