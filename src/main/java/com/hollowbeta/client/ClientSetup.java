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
        event.registerLayerDefinition(EyesModel.LAYER, EyesModel::createBodyLayer);
        event.registerLayerDefinition(SpecRenderer.layerOf("watcher"), () -> SpecModel.layer(EntitySpecs.WATCHER));
        event.registerLayerDefinition(SpecRenderer.layerOf("shade"), () -> SpecModel.layer(EntitySpecs.SHADE));
        event.registerLayerDefinition(SpecRenderer.layerOf("crawler"), () -> SpecModel.layer(EntitySpecs.CRAWLER));
        event.registerLayerDefinition(SpecRenderer.layerOf("host"), () -> SpecModel.layer(EntitySpecs.HOST));
        event.registerLayerDefinition(SpecRenderer.layerOf("little"), () -> SpecModel.layer(EntitySpecs.LITTLE));
        event.registerLayerDefinition(SpecRenderer.layerOf("choir"), () -> SpecModel.layer(EntitySpecs.CHOIR));
        event.registerLayerDefinition(SpecRenderer.layerOf("bride"), () -> SpecModel.layer(EntitySpecs.BRIDE));
        event.registerLayerDefinition(SpecRenderer.layerOf("hands"), () -> SpecModel.layer(EntitySpecs.HANDS));
        event.registerLayerDefinition(SpecRenderer.layerOf("preacher"), () -> SpecModel.layer(EntitySpecs.PREACHER));
        event.registerLayerDefinition(SpecRenderer.layerOf("screen"), () -> SpecModel.layer(EntitySpecs.SCREEN));
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.THE_DOUBLE.get(), DoubleRenderer::new);
        event.registerEntityRenderer(ModEntities.EYES.get(), EyesRenderer::new);
        event.registerEntityRenderer(ModEntities.WATCHER.get(), ctx -> new SpecRenderer<>(ctx, "watcher", EntitySpecs.WATCHER, 1.0F, false));
        event.registerEntityRenderer(ModEntities.SHADE.get(), ctx -> new SpecRenderer<>(ctx, "shade", EntitySpecs.SHADE, 1.0F, false));
        event.registerEntityRenderer(ModEntities.CRAWLER.get(), ctx -> new SpecRenderer<>(ctx, "crawler", EntitySpecs.CRAWLER, 1.0F, false));
        event.registerEntityRenderer(ModEntities.HOST.get(), ctx -> new SpecRenderer<>(ctx, "host", EntitySpecs.HOST, 1.05F, false));
        event.registerEntityRenderer(ModEntities.LITTLE.get(), ctx -> new SpecRenderer<>(ctx, "little", EntitySpecs.LITTLE, 0.95F, false));
        event.registerEntityRenderer(ModEntities.CHOIR.get(), ctx -> new SpecRenderer<>(ctx, "choir", EntitySpecs.CHOIR, 1.0F, false));
        event.registerEntityRenderer(ModEntities.BRIDE.get(), ctx -> new SpecRenderer<>(ctx, "bride", EntitySpecs.BRIDE, 1.0F, false));
        event.registerEntityRenderer(ModEntities.HANDS.get(), ctx -> new SpecRenderer<>(ctx, "hands", EntitySpecs.HANDS, 1.0F, false));
        event.registerEntityRenderer(ModEntities.PREACHER.get(), ctx -> new SpecRenderer<>(ctx, "preacher", EntitySpecs.PREACHER, 1.05F, false));
        event.registerEntityRenderer(ModEntities.SCREEN.get(), ctx -> new SpecRenderer<>(ctx, "screen", EntitySpecs.SCREEN, 1.0F, true));
    }

    @SubscribeEvent
    public static void registerOverlays(RegisterGuiOverlaysEvent event) {
        event.registerAboveAll("haunt", HauntOverlay::render);
    }

    private ClientSetup() {}
}
