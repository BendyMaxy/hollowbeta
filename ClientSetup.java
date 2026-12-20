package com.hollowbeta.client;

import com.hollowbeta.HollowBeta;
import com.hollowbeta.entity.ModEntities;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = HollowBeta.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientSetup {

    @SubscribeEvent
    public static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(VigiaModel.LAYER, VigiaModel::createBodyLayer);
        event.registerLayerDefinition(EyesModel.LAYER, EyesModel::createBodyLayer);
        event.registerLayerDefinition(CrawlerModel.LAYER, CrawlerModel::createBodyLayer);
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.THE_DOUBLE.get(), DoubleRenderer::new);
        event.registerEntityRenderer(ModEntities.WATCHER.get(), VigiaRenderer::new);
        event.registerEntityRenderer(ModEntities.EYES.get(), EyesRenderer::new);
        event.registerEntityRenderer(ModEntities.SHADE.get(), ShadeRenderer::new);
        event.registerEntityRenderer(ModEntities.CRAWLER.get(), CrawlerRenderer::new);
    }

    @SubscribeEvent
    public static void registerOverlays(RegisterGuiOverlaysEvent event) {
        event.registerAboveAll("haunt", HauntOverlay::render);
    }

    private ClientSetup() {}
}
