package com.hollowbeta.client;

import com.hollowbeta.HollowBeta;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;

/** Cuerpo humano a cuatro patas, cabeza boca abajo y extremidades dobladas al reves. */
public class CrawlerModel<T extends Entity> extends EntityModel<T> {
    public static final ModelLayerLocation LAYER =
            new ModelLayerLocation(new ResourceLocation(HollowBeta.MODID, "crawler"), "main");

    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart armL;
    private final ModelPart armR;
    private final ModelPart legL;
    private final ModelPart legR;

    public CrawlerModel(ModelPart root) {
        this.root = root;
        this.head = root.getChild("head");
        this.armL = root.getChild("arm_l");
        this.armR = root.getChild("arm_r");
        this.legL = root.getChild("leg_l");
        this.legR = root.getChild("leg_r");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition p = mesh.getRoot();
        p.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 16)
                .addBox(-3.0F, -2.0F, -7.0F, 6.0F, 4.0F, 14.0F), PartPose.offset(0.0F, 15.0F, 0.0F));
        p.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0)
                .addBox(-3.0F, -3.0F, -6.0F, 6.0F, 6.0F, 6.0F), PartPose.offset(0.0F, 14.0F, -7.0F));
        p.addOrReplaceChild("arm_r", CubeListBuilder.create().texOffs(0, 40)
                .addBox(-1.0F, 0.0F, -1.0F, 2.0F, 14.0F, 2.0F), PartPose.offset(-4.0F, 12.0F, -5.0F));
        p.addOrReplaceChild("arm_l", CubeListBuilder.create().texOffs(10, 40)
                .addBox(-1.0F, 0.0F, -1.0F, 2.0F, 14.0F, 2.0F), PartPose.offset(4.0F, 12.0F, -5.0F));
        p.addOrReplaceChild("leg_r", CubeListBuilder.create().texOffs(20, 40)
                .addBox(-1.0F, 0.0F, -1.0F, 2.0F, 14.0F, 2.0F), PartPose.offset(-3.0F, 12.0F, 6.0F));
        p.addOrReplaceChild("leg_l", CubeListBuilder.create().texOffs(30, 40)
                .addBox(-1.0F, 0.0F, -1.0F, 2.0F, 14.0F, 2.0F), PartPose.offset(3.0F, 12.0F, 6.0F));
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        float t = ageInTicks;
        // tics: la cabeza da tirones bruscos, nunca se mueve con suavidad
        float snap = (float) Math.floor(t * 0.35F);
        float rnd = (float) Math.sin(snap * 12.9898F) * 43758.5453F;
        rnd -= (float) Math.floor(rnd);
        this.head.zRot = (float) Math.PI + (rnd - 0.5F) * 0.9F;      // boca arriba, torcida
        this.head.yRot = (rnd - 0.5F) * 1.6F;
        this.head.xRot = 0.5F + rnd * 0.5F;
        float sw = (float) Math.sin(t * 0.9F);
        this.armR.xRot = sw * 1.1F - 0.6F;
        this.armL.xRot = -sw * 1.1F - 0.6F;
        this.legR.xRot = -sw * 1.0F + 0.5F;
        this.legL.xRot = sw * 1.0F + 0.5F;
        this.armR.zRot = 0.9F;
        this.armL.zRot = -0.9F;
        this.legR.zRot = 0.9F;
        this.legL.zRot = -0.9F;
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay,
                               float red, float green, float blue, float alpha) {
        this.root.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
        // el cuerpo no es un hijo con nombre propio en setupAnim: se dibuja junto con la raiz
    }
}
