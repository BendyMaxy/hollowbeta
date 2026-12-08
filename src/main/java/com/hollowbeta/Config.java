package com.hollowbeta;

import net.minecraftforge.common.ForgeConfigSpec;

public final class Config {
    private static final ForgeConfigSpec.Builder B = new ForgeConfigSpec.Builder();

    public static final ForgeConfigSpec.BooleanValue ENABLE_HAUNTINGS = B
            .comment("Activa los eventos de terror psicologico originales.")
            .define("enableHauntings", true);

    public static final ForgeConfigSpec.IntValue GRACE_SECONDS = B
            .comment("Segundos de juego antes de que empiecen los eventos originales.")
            .defineInRange("graceSeconds", 600, 0, 1_000_000);

    public static final ForgeConfigSpec.DoubleValue INTENSITY = B
            .comment("Multiplicador de intensidad de los eventos originales.")
            .defineInRange("intensityMultiplier", 1.0D, 0.1D, 10.0D);

    public static final ForgeConfigSpec.BooleanValue USE_SYSTEM_INFO = B
            .comment("Si se activa, algunos susurros pueden usar localmente el nombre del usuario del sistema.",
                    "No se lee ningun archivo personal ni se envia informacion a internet.",
                    "Por privacidad, esta opcion viene desactivada.")
            .define("useSystemInfo", false);

    public static final ForgeConfigSpec.BooleanValue DOUBLE_CAN_ABDUCT = B
            .comment("Si es true, cuando El Doble te toca te arrastra a la dimension liminal.")
            .define("doubleCanAbduct", true);

    public static final ForgeConfigSpec.BooleanValue DOUBLE_IS_LETHAL = B
            .comment("Si es true, El Doble puede matar al jugador al tocarlo.")
            .define("doubleIsLethal", false);

    public static final ForgeConfigSpec.IntValue SLEEP_THRESHOLD = B
            .comment("Nivel de miedo a partir del cual dormir puede llevarte a la dimension liminal.")
            .defineInRange("sleepThreshold", 45, 0, 100);

    public static final ForgeConfigSpec SPEC = B.build();
    private Config() {}
}
