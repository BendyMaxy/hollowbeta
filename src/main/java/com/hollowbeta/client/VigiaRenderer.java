package com.hollowbeta.client;

import com.hollowbeta.HollowBeta;
import com.hollowbeta.entity.WatcherEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class VigiaRenderer extends MobRenderer<WatcherEntity, VigiaModel<WatcherEntity>> {
    private static final ResourceLocation TEX = new ResourceLocation(HollowBeta.MODID, "textures/entity/vigia.png");

    public VigiaRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new VigiaModel<>(ctx.bakeLayer(VigiaModel.LAYER)), 0.0F);
    }

    @Override
    public ResourceLocation getTextureLocation(WatcherEntity entity) {
        return TEX;
    }
}
