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

/** Modelo del Vigia: cabeza pequena, torso largo, brazos que llegan a las rodillas. */
public class VigiaModel<T extends Entity> extends EntityModel<T> {
    public static final ModelLayerLocation LAYER =
            new ModelLayerLocation(new ResourceLocation(HollowBeta.MODID, "vigia"), "main");

    private final ModelPart root;
    private final ModelPart head;
    private final ModelPart armL;
    private final ModelPart armR;

    public VigiaModel(ModelPart root) {
        this.root = root;
        this.head = root.getChild("head");
        this.armL = root.getChild("arm_l");
        this.armR = root.getChild("arm_r");
    }

    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition p = mesh.getRoot();
        p.addOrReplaceChild("head", CubeListBuilder.create().texOffs(0, 0)
                .addBox(-2.5F, -8.0F, -2.5F, 5.0F, 8.0F, 5.0F), PartPose.offset(0.0F, -14.0F, 0.0F));
        p.addOrReplaceChild("body", CubeListBuilder.create().texOffs(0, 16)
                .addBox(-3.0F, -18.0F, -1.5F, 6.0F, 18.0F, 3.0F), PartPose.offset(0.0F, 4.0F, 0.0F));
        p.addOrReplaceChild("arm_r", CubeListBuilder.create().texOffs(20, 16)
                .addBox(-1.0F, 0.0F, -1.0F, 2.0F, 26.0F, 2.0F), PartPose.offset(-4.0F, -12.0F, 0.0F));
        p.addOrReplaceChild("arm_l", CubeListBuilder.create().texOffs(30, 16)
                .addBox(-1.0F, 0.0F, -1.0F, 2.0F, 26.0F, 2.0F), PartPose.offset(4.0F, -12.0F, 0.0F));
        p.addOrReplaceChild("leg_r", CubeListBuilder.create().texOffs(40, 16)
                .addBox(-1.5F, 0.0F, -1.0F, 3.0F, 20.0F, 2.0F), PartPose.offset(-2.0F, 4.0F, 0.0F));
        p.addOrReplaceChild("leg_l", CubeListBuilder.create().texOffs(50, 16)
                .addBox(-1.5F, 0.0F, -1.0F, 3.0F, 20.0F, 2.0F), PartPose.offset(2.0F, 4.0F, 0.0F));
        return LayerDefinition.create(mesh, 64, 64);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        this.head.yRot = netHeadYaw * ((float) Math.PI / 180.0F);
        this.head.xRot = headPitch * ((float) Math.PI / 180.0F);
        float sway = (float) Math.sin(ageInTicks * 0.05F) * 0.04F;
        this.armR.zRot = 0.06F + sway;
        this.armL.zRot = -0.06F - sway;
        this.head.zRot = (float) Math.sin(ageInTicks * 0.03F) * 0.06F;
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay,
                               float red, float green, float blue, float alpha) {
        this.root.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
    }
}
