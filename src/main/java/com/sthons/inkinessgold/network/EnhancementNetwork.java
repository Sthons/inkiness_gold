package com.sthons.inkinessgold.network;

import com.sthons.inkinessgold.InkinessGoldMod;
import com.sthons.inkinessgold.client.ClientPayloadHandler;
import com.sthons.inkinessgold.enhancement.EnhancementOffer;
import com.sthons.inkinessgold.menu.EnhancementTableMenu;
import com.sthons.inkinessgold.world.TierRegionData;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Supplier;

/**
 * 强化台相关的网络包。
 */
public final class EnhancementNetwork {
    private static final String PROTOCOL = "1";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            InkinessGoldMod.getResource("main"), () -> PROTOCOL, PROTOCOL::equals, PROTOCOL::equals);

    private EnhancementNetwork() {
    }

    public static void register() {
        int index = 0;
        CHANNEL.registerMessage(index++, RollEnhancementPacket.class,
                RollEnhancementPacket::encode, RollEnhancementPacket::decode,
                EnhancementNetwork::handleRoll, Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(index++, ChooseAttributePacket.class,
                ChooseAttributePacket::encode, ChooseAttributePacket::decode,
                EnhancementNetwork::handleChoose, Optional.of(NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(index++, EnhancementOffersPacket.class,
                EnhancementOffersPacket::encode, EnhancementOffersPacket::decode,
                EnhancementNetwork::handleOffers, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(index, TierRegionsPacket.class,
                TierRegionsPacket::encode, TierRegionsPacket::decode,
                EnhancementNetwork::handleTierRegions, Optional.of(NetworkDirection.PLAY_TO_CLIENT));
    }

    /** 服务端把玩家所在维度的区块等阶同步给该玩家（登录 / 切换维度时） */
    public static void sendTierRegions(ServerPlayer player) {
        if (player.level() instanceof ServerLevel level) {
            CHANNEL.send(PacketDistributor.PLAYER.with(() -> player),
                    new TierRegionsPacket(level.dimension().location(), TierRegionData.snapshot(level)));
        }
    }

    /** 铭印生效后向同维度所有玩家广播最新等阶数据 */
    public static void broadcastTierRegions(ServerLevel level) {
        CHANNEL.send(PacketDistributor.DIMENSION.with(level::dimension),
                new TierRegionsPacket(level.dimension().location(), TierRegionData.snapshot(level)));
    }

    /** 服务端把三选一结果发给玩家 */
    public static void sendOffers(ServerPlayer player, BlockPos pos, List<EnhancementOffer> offers) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new EnhancementOffersPacket(pos, offers));
    }

    private static void handleRoll(RollEnhancementPacket packet, Supplier<NetworkEvent.Context> context) {
        NetworkEvent.Context ctx = context.get();
        ctx.enqueueWork(() -> {
            ServerPlayer player = ctx.getSender();
            if (player != null && player.containerMenu instanceof EnhancementTableMenu menu
                    && menu.getPos().equals(packet.pos())) {
                menu.roll(player);
            }
        });
        ctx.setPacketHandled(true);
    }

    private static void handleChoose(ChooseAttributePacket packet, Supplier<NetworkEvent.Context> context) {
        NetworkEvent.Context ctx = context.get();
        ctx.enqueueWork(() -> {
            ServerPlayer player = ctx.getSender();
            if (player != null && player.containerMenu instanceof EnhancementTableMenu menu
                    && menu.getPos().equals(packet.pos())) {
                menu.choose(player, packet.attributeId());
            }
        });
        ctx.setPacketHandled(true);
    }

    private static void handleOffers(EnhancementOffersPacket packet, Supplier<NetworkEvent.Context> context) {
        NetworkEvent.Context ctx = context.get();
        ctx.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> ClientPayloadHandler.showOffers(packet)));
        ctx.setPacketHandled(true);
    }

    private static void handleTierRegions(TierRegionsPacket packet, Supplier<NetworkEvent.Context> context) {
        NetworkEvent.Context ctx = context.get();
        ctx.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                () -> () -> ClientPayloadHandler.applyTierRegions(packet)));
        ctx.setPacketHandled(true);
    }

    /* 数据包 */

    public record RollEnhancementPacket(BlockPos pos) {
        public static void encode(RollEnhancementPacket packet, FriendlyByteBuf buffer) {
            buffer.writeBlockPos(packet.pos());
        }

        public static RollEnhancementPacket decode(FriendlyByteBuf buffer) {
            return new RollEnhancementPacket(buffer.readBlockPos());
        }
    }

    public record ChooseAttributePacket(BlockPos pos, String attributeId) {
        public static void encode(ChooseAttributePacket packet, FriendlyByteBuf buffer) {
            buffer.writeBlockPos(packet.pos());
            buffer.writeUtf(packet.attributeId());
        }

        public static ChooseAttributePacket decode(FriendlyByteBuf buffer) {
            return new ChooseAttributePacket(buffer.readBlockPos(), buffer.readUtf());
        }
    }

    public record EnhancementOffersPacket(BlockPos pos, List<EnhancementOffer> offers) {
        public static void encode(EnhancementOffersPacket packet, FriendlyByteBuf buffer) {
            buffer.writeBlockPos(packet.pos());
            buffer.writeVarInt(packet.offers().size());
            for (EnhancementOffer offer : packet.offers()) {
                buffer.writeUtf(offer.attributeId());
                buffer.writeFloat(offer.value());
            }
        }

        public static EnhancementOffersPacket decode(FriendlyByteBuf buffer) {
            BlockPos pos = buffer.readBlockPos();
            int size = buffer.readVarInt();
            List<EnhancementOffer> offers = new ArrayList<>(size);
            for (int i = 0; i < size; i++) {
                offers.add(new EnhancementOffer(buffer.readUtf(), buffer.readFloat()));
            }
            return new EnhancementOffersPacket(pos, offers);
        }
    }

    /** 区块最低等阶快照（按维度整体替换客户端缓存） */
    public record TierRegionsPacket(ResourceLocation dimension, Map<Long, Integer> tiers) {
        public static void encode(TierRegionsPacket packet, FriendlyByteBuf buffer) {
            buffer.writeResourceLocation(packet.dimension());
            buffer.writeVarInt(packet.tiers().size());
            for (Map.Entry<Long, Integer> entry : packet.tiers().entrySet()) {
                buffer.writeLong(entry.getKey());
                buffer.writeVarInt(entry.getValue());
            }
        }

        public static TierRegionsPacket decode(FriendlyByteBuf buffer) {
            ResourceLocation dimension = buffer.readResourceLocation();
            int size = buffer.readVarInt();
            Map<Long, Integer> tiers = new HashMap<>(size);
            for (int i = 0; i < size; i++) {
                tiers.put(buffer.readLong(), buffer.readVarInt());
            }
            return new TierRegionsPacket(dimension, tiers);
        }
    }
}
