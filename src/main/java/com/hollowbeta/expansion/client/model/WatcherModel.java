package com.hollowbeta.expansion.client.model;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;

public class WatcherModel<T extends Mob> extends HierarchicalModel<T> {
    private final ModelPart root, head, body, leftArm, rightArm, leftLeg, rightLeg;
    public WatcherModel(ModelPart root) {
        this.root=root; head=root.getChild("head"); body=root.getChild("body");
        leftArm=root.getChild("left_arm"); rightArm=root.getChild("right_arm");
        leftLeg=root.getChild("left_leg"); rightLeg=root.getChild("right_leg");
    }
    public static LayerDefinition createBodyLayer() {
        MeshDefinition mesh=new MeshDefinition(); PartDefinition root=mesh.getRoot();
        root.addOrReplaceChild("head",CubeListBuilder.create().texOffs(0,0).addBox(-3,-10,-2.5F,6,10,5),PartPose.offset(0,1,0));
        root.addOrReplaceChild("body",CubeListBuilder.create().texOffs(22,0).addBox(-3,-10,-2,6,18,4),PartPose.offset(0,13,0));
        root.addOrReplaceChild("left_arm",CubeListBuilder.create().texOffs(0,18).addBox(-1.5F,-1,-1.5F,3,19,3),PartPose.offset(4.5F,5,0));
        root.addOrReplaceChild("right_arm",CubeListBuilder.create().texOffs(12,18).addBox(-1.5F,-1,-1.5F,3,19,3),PartPose.offset(-4.5F,5,0));
        root.addOrReplaceChild("left_leg",CubeListBuilder.create().texOffs(32,24).addBox(-1.5F,0,-1.5F,3,15,3),PartPose.offset(1.8F,16,0));
        root.addOrReplaceChild("right_leg",CubeListBuilder.create().texOffs(44,24).addBox(-1.5F,0,-1.5F,3,15,3),PartPose.offset(-1.8F,16,0));
        return LayerDefinition.create(mesh,64,64);
    }
    @Override public ModelPart root(){return root;}
    @Override public void setupAnim(T entity,float limbSwing,float limbSwingAmount,float ageInTicks,float netHeadYaw,float headPitch){
        head.yRot=netHeadYaw*((float)Math.PI/180F); head.xRot=headPitch*((float)Math.PI/180F);
        float walk=Mth.cos(limbSwing*.55F)*limbSwingAmount*.35F;
        leftArm.xRot=-.06F+walk*.25F; rightArm.xRot=.06F-walk*.25F;
        leftLeg.xRot=walk; rightLeg.xRot=-walk;
        body.y=13+Mth.sin(ageInTicks*.045F)*.35F; body.zRot=Mth.sin(ageInTicks*.025F)*.018F;
    }
}