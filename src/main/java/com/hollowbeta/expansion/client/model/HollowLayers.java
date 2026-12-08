package com.hollowbeta.expansion.client.model;

import com.hollowbeta.HollowBeta;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.resources.ResourceLocation;

public final class HollowLayers {
    public static final ModelLayerLocation WATCHER = new ModelLayerLocation(new ResourceLocation(HollowBeta.MODID, "watcher"), "main");
    public static final ModelLayerLocation EYE = new ModelLayerLocation(new ResourceLocation(HollowBeta.MODID, "eye"), "main");
    public static final ModelLayerLocation LEGION = new ModelLayerLocation(new ResourceLocation(HollowBeta.MODID, "legion"), "main");
    private HollowLayers() {}
}