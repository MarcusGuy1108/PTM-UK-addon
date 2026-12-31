package com.ptmuk.network;

import com.ptmuk.PtmUk;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;

public final class PtmUkNetwork {
    private static final String VERSION = "11";
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(PtmUk.id("main"), () -> VERSION,
            VERSION::equals, VERSION::equals);

    private PtmUkNetwork() {
    }

    public static void register() {
        int id = 0;
        CHANNEL.messageBuilder(ConstructionMessage.class, id++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(ConstructionMessage::encode).decoder(ConstructionMessage::decode)
                .consumerMainThread(ConstructionMessage::handle).add();
        CHANNEL.messageBuilder(EditBlockDataMessage.class, id++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(EditBlockDataMessage::encode)
                .decoder(EditBlockDataMessage::decode)
                .consumerMainThread(EditBlockDataMessage::handle)
                .add();
        CHANNEL.messageBuilder(SyncPowerLinesMessage.class, id++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(SyncPowerLinesMessage::encode)
                .decoder(SyncPowerLinesMessage::decode)
                .consumerMainThread(SyncPowerLinesMessage::handle)
                .add();
        CHANNEL.messageBuilder(PrefabToolMessage.class, id++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(PrefabToolMessage::encode)
                .decoder(PrefabToolMessage::decode)
                .consumerMainThread(PrefabToolMessage::handle)
                .add();
        CHANNEL.messageBuilder(RoadPlannerMessage.class, id++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(RoadPlannerMessage::encode)
                .decoder(RoadPlannerMessage::decode)
                .consumerMainThread(RoadPlannerMessage::handle)
                .add();
        CHANNEL.messageBuilder(SchematicUploadMessage.class, id++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(SchematicUploadMessage::encode)
                .decoder(SchematicUploadMessage::decode)
                .consumerMainThread(SchematicUploadMessage::handle)
                .add();
        CHANNEL.messageBuilder(RoadMapRequestMessage.class, id++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(RoadMapRequestMessage::encode)
                .decoder(RoadMapRequestMessage::decode)
                .consumerMainThread(RoadMapRequestMessage::handle)
                .add();
        CHANNEL.messageBuilder(RoadMapTileMessage.class, id++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(RoadMapTileMessage::encode)
                .decoder(RoadMapTileMessage::decode)
                .consumerMainThread(RoadMapTileMessage::handle)
                .add();
        CHANNEL.messageBuilder(BlockSwapMessage.class, id++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(BlockSwapMessage::encode)
                .decoder(BlockSwapMessage::decode)
                .consumerMainThread(BlockSwapMessage::handle)
                .add();
        CHANNEL.messageBuilder(BlockSwapListMessage.class, id++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(BlockSwapListMessage::encode)
                .decoder(BlockSwapListMessage::decode)
                .consumerMainThread(BlockSwapListMessage::handle)
                .add();
        CHANNEL.messageBuilder(TraceRoadMessage.class, id++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(TraceRoadMessage::encode)
                .decoder(TraceRoadMessage::decode)
                .consumerMainThread(TraceRoadMessage::handle)
                .add();
        CHANNEL.messageBuilder(TraceResultMessage.class, id++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(TraceResultMessage::encode)
                .decoder(TraceResultMessage::decode)
                .consumerMainThread(TraceResultMessage::handle)
                .add();
        CHANNEL.messageBuilder(DesignRoomMessage.class, id++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(DesignRoomMessage::encode)
                .decoder(DesignRoomMessage::decode)
                .consumerMainThread(DesignRoomMessage::handle)
                .add();
        CHANNEL.messageBuilder(TownBuilderMessage.class, id++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(TownBuilderMessage::encode)
                .decoder(TownBuilderMessage::decode)
                .consumerMainThread(TownBuilderMessage::handle)
                .add();
        CHANNEL.messageBuilder(MapDataRequestMessage.class, id++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(MapDataRequestMessage::encode)
                .decoder(MapDataRequestMessage::decode)
                .consumerMainThread(MapDataRequestMessage::handle)
                .add();
        CHANNEL.messageBuilder(MapDataMessage.class, id++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(MapDataMessage::encode)
                .decoder(MapDataMessage::decode)
                .consumerMainThread(MapDataMessage::handle)
                .add();
        CHANNEL.messageBuilder(NameRoadMessage.class, id++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(NameRoadMessage::encode)
                .decoder(NameRoadMessage::decode)
                .consumerMainThread(NameRoadMessage::handle)
                .add();
        CHANNEL.messageBuilder(RouteRequestMessage.class, id++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(RouteRequestMessage::encode)
                .decoder(RouteRequestMessage::decode)
                .consumerMainThread(RouteRequestMessage::handle)
                .add();
        CHANNEL.messageBuilder(RouteMessage.class, id++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(RouteMessage::encode)
                .decoder(RouteMessage::decode)
                .consumerMainThread(RouteMessage::handle)
                .add();
        CHANNEL.messageBuilder(SectionMessage.class, id++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(SectionMessage::encode)
                .decoder(SectionMessage::decode)
                .consumerMainThread(SectionMessage::handle)
                .add();
        CHANNEL.messageBuilder(SectionMapMessage.class, id++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(SectionMapMessage::encode)
                .decoder(SectionMapMessage::decode)
                .consumerMainThread(SectionMapMessage::handle)
                .add();
        CHANNEL.messageBuilder(SectionListMessage.class, id++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(SectionListMessage::encode)
                .decoder(SectionListMessage::decode)
                .consumerMainThread(SectionListMessage::handle)
                .add();
        CHANNEL.messageBuilder(AtmMessage.class, id++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(AtmMessage::encode)
                .decoder(AtmMessage::decode)
                .consumerMainThread(AtmMessage::handle)
                .add();
        CHANNEL.messageBuilder(AtmReplyMessage.class, id++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(AtmReplyMessage::encode)
                .decoder(AtmReplyMessage::decode)
                .consumerMainThread(AtmReplyMessage::handle)
                .add();
        CHANNEL.messageBuilder(ShopMenuMessage.class, id++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(ShopMenuMessage::encode)
                .decoder(ShopMenuMessage::decode)
                .consumerMainThread(ShopMenuMessage::handle)
                .add();
        CHANNEL.messageBuilder(ShopOrderMessage.class, id++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(ShopOrderMessage::encode)
                .decoder(ShopOrderMessage::decode)
                .consumerMainThread(ShopOrderMessage::handle)
                .add();
        CHANNEL.messageBuilder(ShopSetupMessage.class, id++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(ShopSetupMessage::encode)
                .decoder(ShopSetupMessage::decode)
                .consumerMainThread(ShopSetupMessage::handle)
                .add();
        CHANNEL.messageBuilder(SelfCheckoutMessage.class, id++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(SelfCheckoutMessage::encode)
                .decoder(SelfCheckoutMessage::decode)
                .consumerMainThread(SelfCheckoutMessage::handle)
                .add();
        CHANNEL.messageBuilder(SelfCheckoutReplyMessage.class, id++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(SelfCheckoutReplyMessage::encode)
                .decoder(SelfCheckoutReplyMessage::decode)
                .consumerMainThread(SelfCheckoutReplyMessage::handle)
                .add();
    }
}
