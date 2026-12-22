package com.hollowbeta.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.world.entity.Entity;

/** Modelo generico construido desde EntitySpecs, con tics, cabeza que sigue y miembros que se mecen. */
public class SpecModel<T extends Entity> extends EntityModel<T> {
    private final float[][] spec;
    private final ModelPart root;
    private final ModelPart[] parts;

    public SpecModel(float[][] spec, ModelPart root) {
        this.spec = spec;
        this.root = root;
        this.parts = new ModelPart[spec.length];
        for (int i = 0; i < spec.length; i++) parts[i] = root.getChild("p" + i);
    }

    public static LayerDefinition layer(float[][] spec) {
        MeshDefinition mesh = new MeshDefinition();
        for (int i = 0; i < spec.length; i++) {
            float[] s = spec[i];
            mesh.getRoot().addOrReplaceChild("p" + i,
                    CubeListBuilder.create().texOffs((int) s[0], (int) s[1]).addBox(s[2], s[3], s[4], s[5], s[6], s[7]),
                    PartPose.offsetAndRotation(s[8], s[9], s[10], s[12], s[13], s[14]));
        }
        return LayerDefinition.create(mesh, 128, 128);
    }

    @Override
    public void setupAnim(T entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        float snap = (float) Math.floor(ageInTicks * 0.24F) + entity.getId() * 7;
        float rnd = (float) Math.sin(snap * 78.233F) * 43758.5453F;
        rnd -= (float) Math.floor(rnd);
        boolean twitch = rnd > 0.74F;
        float breath = (float) Math.sin(ageInTicks * 0.06F);
        float walk = (float) Math.cos(limbSwing * 0.9F) * limbSwingAmount;
        for (int i = 0; i < parts.length; i++) {
            float[] s = spec[i];
            ModelPart p = parts[i];
            float xr = s[12];
            float yr = s[13];
            float zr = s[14];
            switch ((int) s[11]) {
                case 1 -> { // cabeza
                    yr += netHeadYaw * 0.01745F + (twitch ? (rnd - 0.87F) * 3.5F : 0.0F);
                    xr += headPitch * 0.01745F + (twitch ? 0.35F : 0.0F);
                    zr += breath * 0.12F + (twitch ? (rnd - 0.82F) * 3.0F : 0.0F);
                }
                case 2 -> { // brazo izquierdo
                    xr += -walk * 0.9F - (rnd > 0.93F ? 1.4F : 0.0F);
                    zr += -breath * 0.05F;
                }
                case 3 -> { // brazo derecho
                    xr += walk * 0.9F + (twitch ? -0.4F : 0.0F);
                    zr += breath * 0.05F + (twitch ? 0.3F : 0.0F);
                }
                case 4 -> xr += walk * 1.1F;
                case 5 -> xr += -walk * 1.1F;
                case 6 -> zr += twitch ? (rnd - 0.87F) * 0.4F : 0.0F;
                case 7 -> zr += (float) Math.sin(ageInTicks * 0.09F) * 0.08F;
                default -> { }
            }
            p.xRot = xr;
            p.yRot = yr;
            p.zRot = zr;
        }
    }

    @Override
    public void renderToBuffer(PoseStack poseStack, VertexConsumer buffer, int packedLight, int packedOverlay,
                               float red, float green, float blue, float alpha) {
        root.render(poseStack, buffer, packedLight, packedOverlay, red, green, blue, alpha);
    }
}
