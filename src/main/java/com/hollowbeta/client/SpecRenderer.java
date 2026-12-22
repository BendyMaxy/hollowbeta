package com.hollowbeta.client;

import com.hollowbeta.HollowBeta;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Mob;

/** Renderer generico: textura propia + capa emisiva (ojos y pantallas que brillan en la oscuridad). */
public class SpecRenderer<T extends Mob> extends MobRenderer<T, SpecModel<T>> {
    private final ResourceLocation tex;
    private final float scale;

    public static ModelLayerLocation layerOf(String name) {
        return new ModelLayerLocation(new ResourceLocation(HollowBeta.MODID, name), "main");
    }

    public SpecRenderer(EntityRendererProvider.Context ctx, String name, float[][] spec, float scale, boolean flicker) {
        super(ctx, new SpecModel<>(spec, ctx.bakeLayer(layerOf(name))), 0.0F);
        this.tex = path(name);
        this.scale = scale;
        final ResourceLocation glow = path(name + "_glow");
        final ResourceLocation glow2 = flicker ? path(name + "_glow2") : glow;
        this.addLayer(new RenderLayer<T, SpecModel<T>>(this) {
            @Override
            public void render(PoseStack pose, MultiBufferSource buffers, int light, T e, float limbSwing,
                               float limbSwingAmount, float partial, float age, float yaw, float pitch) {
                ResourceLocation g = ((e.tickCount / 23) % 3 == 0) ? glow2 : glow;
                getParentModel().renderToBuffer(pose, buffers.getBuffer(RenderType.eyes(g)), 15728640,
                        OverlayTexture.NO_OVERLAY, 1.0F, 1.0F, 1.0F, 1.0F);
            }
        });
    }

    private static ResourceLocation path(String n) {
        return new ResourceLocation(HollowBeta.MODID, "textures/entity/" + n + ".png");
    }

    @Override
    public ResourceLocation getTextureLocation(T entity) {
        return tex;
    }

    @Override
    protected void scale(T entity, PoseStack poseStack, float partialTick) {
        poseStack.scale(scale, scale, scale);
    }

    @Override
    protected boolean shouldShowName(T e) {
        return false;
    }
}
