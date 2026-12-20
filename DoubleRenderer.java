package com.hollowbeta.client;

import com.hollowbeta.entity.DoubleEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

/** Renderiza a El Doble con TU skin, un poco mas alto de lo normal (valle inquietante). */
public class DoubleRenderer extends MobRenderer<DoubleEntity, PlayerModel<DoubleEntity>> {
    private static final ResourceLocation STEVE = new ResourceLocation("textures/entity/player/wide/steve.png");

    public DoubleRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new PlayerModel<>(ctx.bakeLayer(ModelLayers.PLAYER), false), 0.5F);
    }

    @Override
    public ResourceLocation getTextureLocation(DoubleEntity entity) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null) {
            return mc.player.getSkinTextureLocation();
        }
        return STEVE;
    }

    @Override
    protected void scale(DoubleEntity entity, PoseStack poseStack, float partialTick) {
        poseStack.scale(0.95F, 1.12F, 0.95F);
    }
}
