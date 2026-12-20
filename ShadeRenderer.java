package com.hollowbeta.client;

import com.hollowbeta.HollowBeta;
import com.hollowbeta.entity.ShadeEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

/** Silueta negra con ojos blancos, un poco demasiado alta. */
public class ShadeRenderer extends MobRenderer<ShadeEntity, PlayerModel<ShadeEntity>> {
    private static final ResourceLocation TEX = new ResourceLocation(HollowBeta.MODID, "textures/entity/shade.png");

    public ShadeRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new PlayerModel<>(ctx.bakeLayer(ModelLayers.PLAYER), false), 0.0F);
    }

    @Override
    public ResourceLocation getTextureLocation(ShadeEntity entity) {
        return TEX;
    }

    @Override
    protected void scale(ShadeEntity entity, PoseStack poseStack, float partialTick) {
        poseStack.scale(0.95F, 1.22F, 0.95F);
    }

    @Override
    protected boolean shouldShowName(ShadeEntity e) {
        return false;
    }
}
