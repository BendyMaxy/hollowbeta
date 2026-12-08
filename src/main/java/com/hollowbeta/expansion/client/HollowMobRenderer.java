package com.hollowbeta.expansion.client;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;

public class HollowMobRenderer<T extends Mob> extends MobRenderer<T, EntityModel<T>> {
    private final ResourceLocation texture;
    public HollowMobRenderer(EntityRendererProvider.Context context, EntityModel<T> model, float shadowRadius, ResourceLocation texture) {
        super(context, model, shadowRadius);
        this.texture = texture;
    }
    @Override public ResourceLocation getTextureLocation(T entity) { return texture; }
}