package com.hollowbeta.client;

import com.hollowbeta.HollowBeta;
import com.hollowbeta.entity.CrawlerEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

public class CrawlerRenderer extends MobRenderer<CrawlerEntity, CrawlerModel<CrawlerEntity>> {
    private static final ResourceLocation TEX = new ResourceLocation(HollowBeta.MODID, "textures/entity/crawler.png");

    public CrawlerRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new CrawlerModel<>(ctx.bakeLayer(CrawlerModel.LAYER)), 0.0F);
    }

    @Override
    public ResourceLocation getTextureLocation(CrawlerEntity entity) {
        return TEX;
    }

    @Override
    protected boolean shouldShowName(CrawlerEntity e) {
        return false;
    }
}
