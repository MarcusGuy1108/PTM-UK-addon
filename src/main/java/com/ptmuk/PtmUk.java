package com.ptmuk;

import com.mojang.logging.LogUtils;
import com.ptmuk.network.PtmUkNetwork;
import com.ptmuk.registry.ModBlockEntities;
import com.ptmuk.registry.ModBlocks;
import com.ptmuk.registry.ModCreativeTabs;
import com.ptmuk.registry.ModItems;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;

@Mod(PtmUk.MOD_ID)
public class PtmUk {
    public static final String MOD_ID = "ptmuk";
    public static final Logger LOGGER = LogUtils.getLogger();

    public PtmUk() {
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(this::stopped);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(com.ptmuk.road.RoadBuilder::finishRestores);
        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        com.ptmuk.home.HomeBlocks.init();
        com.ptmuk.shop.ShopRegistry.init();
        com.ptmuk.darts.DartsRegistry.init();
        ModBlocks.BLOCKS.register(modBus);
        ModItems.ITEMS.register(modBus);
        ModBlockEntities.BLOCK_ENTITIES.register(modBus);
        ModCreativeTabs.TABS.register(modBus);
        com.ptmuk.bus.UkBuses.ENTITIES.register(modBus);
        com.ptmuk.home.HomeBlocks.ENTITIES.register(modBus);
        modBus.addListener(PtmUk::attributes);
        PtmUkNetwork.register();
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(com.ptmuk.road.RoadBuilder::onServerTick);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(com.ptmuk.building.Sections::onServerTick);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(com.ptmuk.shop.ShopEvents::onChunkLoad);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(com.ptmuk.shop.ShopEvents::onServerTick);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.addListener(com.ptmuk.shop.ShopEvents::onPlayerTick);
    }

    private void stopped(net.minecraftforge.event.server.ServerStoppedEvent event) {
        com.ptmuk.road.RoadBuilder.clearServerState();
        com.ptmuk.road.MapBuildings.clearServerState();
        com.ptmuk.road.RoadMapTiles.clearServerState();
        com.ptmuk.building.Sections.clearServerState();
        com.ptmuk.shop.ShopEvents.clearServerState();
        com.ptmuk.map.RouteFinder.clearServerState();
        com.ptmuk.building.PrefabPlacer.clearServerState();
        com.ptmuk.home.RoomDesigner.clearServerState();
        com.ptmuk.town.TownBuilder.clearServerState();
        com.ptmuk.road.BlockSwap.clearServerState();
    }

    private static void attributes(net.minecraftforge.event.entity.EntityAttributeCreationEvent event) {
        com.ptmuk.bus.UkBuses.TYPES.values().forEach(type ->
                event.put(type.get(), com.rinventor.ptm2.objects.entities.vehicle.Vehicle.attributes()));
        event.put(com.ptmuk.shop.ShopRegistry.SHOP_KEEPER.get(), com.ptmuk.shop.ShopKeeperEntity.attributes().build());
    }

    public static ResourceLocation id(String path) {
        return new ResourceLocation(MOD_ID, path);
    }
}
