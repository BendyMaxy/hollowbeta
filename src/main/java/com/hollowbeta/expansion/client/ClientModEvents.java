package com.hollowbeta.expansion.client;

import com.hollowbeta.HollowBeta;
import com.hollowbeta.expansion.client.model.*;
import com.hollowbeta.expansion.entity.ExpansionEntities;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterGuiOverlaysEvent;
import net.minecraftforge.client.event.EntityRenderersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = HollowBeta.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ClientModEvents {
    @SubscribeEvent
    public static void registerLayers(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(HollowLayers.WATCHER, WatcherModel::createBodyLayer);
        event.registerLayerDefinition(HollowLayers.EYE, EyeModel::createBodyLayer);
        event.registerLayerDefinition(HollowLayers.LEGION, LegionModel::createBodyLayer);
    }

    @SubscribeEvent
    public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ExpansionEntities.WATCHER.get(), context -> new HollowMobRenderer<>(
                context, new WatcherModel<>(context.bakeLayer(HollowLayers.WATCHER)), 0.28F, texture("watcher")));
        event.registerEntityRenderer(ExpansionEntities.EYE.get(), context -> new HollowMobRenderer<>(
                context, new EyeModel<>(context.bakeLayer(HollowLayers.EYE)), 0.12F, texture("eye")));
        event.registerEntityRenderer(ExpansionEntities.LEGION.get(), context -> new HollowMobRenderer<>(
                context, new LegionModel<>(context.bakeLayer(HollowLayers.LEGION)), 0.35F, texture("legion")));
    }

    @SubscribeEvent
    public static void registerOverlays(RegisterGuiOverlaysEvent event) {
        event.registerAboveAll("hollowbeta_expansion_haunt", ClientExpansion::render);
    }

    private static ResourceLocation texture(String name) {
        return new ResourceLocation(HollowBeta.MODID, "textures/entity/" + name + ".png");
    }

    private ClientModEvents() {}
}