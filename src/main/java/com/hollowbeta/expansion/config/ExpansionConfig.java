package com.hollowbeta.expansion.config;

import net.minecraftforge.common.ForgeConfigSpec;

public final class ExpansionConfig {
    private static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();

    public static final ForgeConfigSpec.BooleanValue ENABLE_EVENTS;
    public static final ForgeConfigSpec.BooleanValue ENABLE_FIELD_ENTITIES;
    public static final ForgeConfigSpec.BooleanValue GENERATE_LANDMARKS;
    public static final ForgeConfigSpec.BooleanValue SIMULATED_SYSTEM_NOTICES;
    public static final ForgeConfigSpec.BooleanValue CAMERA_DISTORTIONS;
    public static final ForgeConfigSpec.DoubleValue INTENSITY;
    public static final ForgeConfigSpec.IntValue MIN_INTERVAL_SECONDS;
    public static final ForgeConfigSpec.IntValue MAX_INTERVAL_SECONDS;
    public static final ForgeConfigSpec SPEC;

    static {
        BUILDER.push("general");
        ENABLE_EVENTS = BUILDER.comment("Activa los nuevos sucesos psicologicos dentro de Minecraft.")
                .define("enableEvents", true);
        ENABLE_FIELD_ENTITIES = BUILDER.comment("Permite que El Vigia, Los Ojos y Legion aparezcan en El Campo.")
                .define("enableFieldEntities", true);
        GENERATE_LANDMARKS = BUILDER.comment("Construye los seis lugares anómalos de El Campo al entrar por primera vez.")
                .define("generateLandmarks", true);
        SIMULATED_SYSTEM_NOTICES = BUILDER.comment("Activa avisos falsos dibujados dentro de Minecraft. Nunca muestra avisos reales de Windows.")
                .define("simulatedSystemNotices", true);
        CAMERA_DISTORTIONS = BUILDER.comment("Activa cambios visuales suaves de camara, FOV y niebla durante algunos eventos.")
                .define("cameraDistortions", true);
        INTENSITY = BUILDER.comment("Multiplicador de frecuencia de eventos, entre 0.1 y 2.0.")
                .defineInRange("intensity", 1.0D, 0.1D, 2.0D);
        MIN_INTERVAL_SECONDS = BUILDER.comment("Intervalo minimo entre eventos nuevos, en segundos.")
                .defineInRange("minIntervalSeconds", 240, 60, 1800);
        MAX_INTERVAL_SECONDS = BUILDER.comment("Intervalo maximo entre eventos nuevos, en segundos.")
                .defineInRange("maxIntervalSeconds", 600, 120, 3600);
        BUILDER.pop();
        SPEC = BUILDER.build();
    }

    private ExpansionConfig() {}
}