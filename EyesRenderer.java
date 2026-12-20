package com.hollowbeta.client;

import com.hollowbeta.HollowBeta;
import com.hollowbeta.entity.EyesEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.resources.ResourceLocation;

/** Ojos brillantes (siempre a pleno brillo) que parpadean. */
public class EyesRenderer extends MobRenderer<EyesEntity, EyesModel<EyesEntity>> {
    private static final ResourceLocation TEX = new ResourceLocation(HollowBeta.MODID, "textures/entity/eyes.png");

    public EyesRenderer(EntityRendererProvider.Context ctx) {
        super(ctx, new EyesModel<>(ctx.bakeLayer(EyesModel.LAYER)), 0.0F);
    }

    @Override
    public ResourceLocation getTextureLocation(EyesEntity entity) {
        return TEX;
    }

    @Override
    protected RenderType getRenderType(EyesEntity e, boolean bodyVisible, boolean translucent, boolean glowing) {
        return RenderType.eyes(TEX);
    }

    @Override
    public void render(EyesEntity e, float yaw, float partialTick, PoseStack pose, MultiBufferSource buf, int light) {
        // parpadeo ocasional
        if ((e.tickCount + e.getId() * 7) % 90 < 5) return;
        super.render(e, yaw, partialTick, pose, buf, 15728880);
    }

    @Override
    protected boolean shouldShowName(EyesEntity e) {
        return false;
    }
}
