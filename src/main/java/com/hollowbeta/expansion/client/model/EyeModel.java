package com.hollowbeta.expansion.client.model;

import net.minecraft.client.model.HierarchicalModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.*;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;

public class EyeModel<T extends Mob> extends HierarchicalModel<T> {
    private final ModelPart root, eye, pupil, tendrilA, tendrilB;
    public EyeModel(ModelPart root){this.root=root;eye=root.getChild("eye");pupil=eye.getChild("pupil");tendrilA=root.getChild("tendril_a");tendrilB=root.getChild("tendril_b");}
    public static LayerDefinition createBodyLayer(){
        MeshDefinition mesh=new MeshDefinition();PartDefinition root=mesh.getRoot();
        PartDefinition eye=root.addOrReplaceChild("eye",CubeListBuilder.create().texOffs(0,0).addBox(-5,-5,-3,10,10,6),PartPose.ZERO);
        eye.addOrReplaceChild("pupil",CubeListBuilder.create().texOffs(32,0).addBox(-2,-2.5F,-3.7F,4,5,1),PartPose.ZERO);
        root.addOrReplaceChild("tendril_a",CubeListBuilder.create().texOffs(0,20).addBox(-1,-1,-1,2,8,2),PartPose.offset(-3,4,0));
        root.addOrReplaceChild("tendril_b",CubeListBuilder.create().texOffs(8,20).addBox(-1,-1,-1,2,8,2),PartPose.offset(3,4,0));
        root.addOrReplaceChild("tendril_c",CubeListBuilder.create().texOffs(16,20).addBox(-1,-1,-1,2,7,2),PartPose.offset(-5,-1,0));
        root.addOrReplaceChild("tendril_d",CubeListBuilder.create().texOffs(24,20).addBox(-1,-1,-1,2,7,2),PartPose.offset(5,-1,0));
        return LayerDefinition.create(mesh,64,64);
    }
    @Override public ModelPart root(){return root;}
    @Override public void setupAnim(T entity,float limbSwing,float limbSwingAmount,float ageInTicks,float netHeadYaw,float headPitch){
        eye.yRot=netHeadYaw*((float)Math.PI/180F)*.4F;eye.xRot=headPitch*((float)Math.PI/180F)*.35F;
        pupil.y=Mth.sin(ageInTicks*.12F)*.45F;
        tendrilA.zRot=Mth.sin(ageInTicks*.10F)*.12F;
        tendrilB.zRot=-Mth.sin(ageInTicks*.10F+1.2F)*.12F;
    }
}