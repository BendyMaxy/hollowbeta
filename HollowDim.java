package com.hollowbeta.world;

import com.hollowbeta.HollowBeta;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;

public final class HollowDim {
    public static final ResourceLocation ID = new ResourceLocation(HollowBeta.MODID, "hollow");
    public static final ResourceKey<Level> LEVEL = ResourceKey.create(Registries.DIMENSION, ID);

    public static final ResourceLocation FIELD_ID = new ResourceLocation(HollowBeta.MODID, "field");
    public static final ResourceKey<Level> FIELD = ResourceKey.create(Registries.DIMENSION, FIELD_ID);

    /** true si la dimension es una de las dos dimensiones del mod. */
    public static boolean isOurs(ResourceKey<Level> key) {
        return key == LEVEL || key == FIELD;
    }

    /** Posicion de aparicion: centro de la "Habitacion 0" (chunk 0,0). */
    public static final double SPAWN_X = 8.5D;
    public static final double SPAWN_Y = 61.0D;
    public static final double SPAWN_Z = 8.5D;

    /** El Campo: aparicion frente a la puerta de hierro (el muro esta al norte). */
    public static final double FIELD_X = 8.5D;
    public static final double FIELD_Y = 61.0D;
    public static final double FIELD_Z = 12.5D;

    private HollowDim() {}
}
