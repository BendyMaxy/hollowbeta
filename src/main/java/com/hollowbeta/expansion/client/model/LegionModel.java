package com.hollowbeta.expansion.client.model;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;

public class LegionModel<T extends Mob> extends HierarchicalModel<T> {
    private final ModelPart root,body,head,leftHead,rightHead,leftArm,rightArm,leftLeg,rightLeg;
    public LegionModel(ModelPart root){this.root=root;body=root.getChild("body");head=root.getChild("head");leftHead=root.getChild("left_head");rightHead=root.getChild("right_head");leftArm=root.getChild("left_arm");rightArm=root.getChild("right_arm");leftLeg=root.getChild("left_leg");rightLeg=root.getChild("right_leg");}
    public static LayerDefinition createBodyLayer(){
        MeshDefinition mesh=new MeshDefinition();PartDefinition root=mesh.getRoot();
        root.addOrReplaceChild("body",CubeListBuilder.create().texOffs(0,20).addBox(-4,-11,-2.5F,8,17,5),PartPose.offset(0,13,0));
        root.addOrReplaceChild("head",CubeListBuilder.create().texOffs(0,0).addBox(-3.5F,-8,-3,7,8,6),PartPose.offset(0,1,0));
        root.addOrReplaceChild("left_head",CubeListBuilder.create().texOffs(28,0).addBox(-2,-4.5F,-2,4,5,4),PartPose.offset(4,2,0));
        root.addOrReplaceChild("right_head",CubeListBuilder.create().texOffs(44,0).addBox(-2,-4.5F,-2,4,5,4),PartPose.offset(-4,2.5F,0));
        root.addOrReplaceChild("left_arm",CubeListBuilder.create().texOffs(28,20).addBox(-1.5F,-1,-1.5F,3,18,3),PartPose.offset(5,5,0));
        root.addOrReplaceChild("right_arm",CubeListBuilder.create().texOffs(40,20).addBox(-1.5F,-1,-1.5F,3,18,3),PartPose.offset(-5,5,0));
        root.addOrReplaceChild("left_leg",CubeListBuilder.create().texOffs(52,20).addBox(-1.5F,0,-1.5F,3,14,3),PartPose.offset(2,16,0));
        root.addOrReplaceChild("right_leg",CubeListBuilder.create().texOffs(52,38).addBox(-1.5F,0,-1.5F,3,14,3),PartPose.offset(-2,16,0));
        return LayerDefinition.create(mesh,64,64);
    }
    @Override public ModelPart root(){return root;}
    @Override public void setupAnim(T entity,float limbSwing,float limbSwingAmount,float ageInTicks,float netHeadYaw,float headPitch){
        head.yRot=netHeadYaw*((float)Math.PI/180F);head.xRot=headPitch*((float)Math.PI/180F);
        leftHead.yRot=-.25F+Mth.sin(ageInTicks*.055F)*.10F;rightHead.yRot=.25F-Mth.sin(ageInTicks*.06F)*.10F;
        float sway=Mth.cos(limbSwing*.58F)*limbSwingAmount*.25F;
        leftArm.xRot=sway;rightArm.xRot=-sway;leftLeg.xRot=sway;rightLeg.xRot=-sway;
        body.y=13+Mth.sin(ageInTicks*.035F)*.25F;
    }
}