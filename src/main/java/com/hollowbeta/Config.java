package com.hollowbeta;

import net.minecraftforge.common.ForgeConfigSpec;

public final class Config {
    private static final ForgeConfigSpec.Builder B = new ForgeConfigSpec.Builder();

    public static final ForgeConfigSpec.BooleanValue ENABLE_HAUNTINGS = B
            .comment("Activa los eventos de terror psicologico (mensajes falsos, sonidos, carteles, etc.).")
            .define("enableHauntings", true);

    public static final ForgeConfigSpec.IntValue GRACE_SECONDS = B
            .comment("Segundos de juego en un mundo antes de que empiece a pasar algo raro.")
            .defineInRange("graceSecondsV3", 90, 0, 1_000_000);

    public static final ForgeConfigSpec.DoubleValue INTENSITY = B
            .comment("Multiplicador de intensidad: sube el miedo mas rapido y los eventos son mas frecuentes.")
            .defineInRange("intensityMultiplier", 1.0D, 0.1D, 10.0D);

    public static final ForgeConfigSpec.BooleanValue USE_SYSTEM_INFO = B
            .comment("Si es true, el CLIENTE usa datos locales de tu PC (nombre de usuario del sistema,",
                    "hora real, sistema operativo) en mensajes de miedo. Todo queda en tu pantalla:",
                    "no se envia nada por red. Ponlo en false si no quieres que use esos datos.")
            .define("useSystemInfo", true);

    public static final ForgeConfigSpec.BooleanValue DOUBLE_CAN_ABDUCT = B
            .comment("Si es true, cuando El Doble te toca te arrastra a la dimension liminal.")
            .define("doubleCanAbduct", true);

    public static final ForgeConfigSpec.BooleanValue DOUBLE_IS_LETHAL = B
            .comment("Si es true, El Doble te MATA al tocarte (modo dificil / hardcore).")
            .define("doubleIsLethal", false);

    public static final ForgeConfigSpec.IntValue SLEEP_THRESHOLD = B
            .comment("Nivel de miedo (0-100) a partir del cual dormir puede despertarte en la dimension liminal.")
            .defineInRange("sleepThreshold", 45, 0, 100);

    public static final ForgeConfigSpec.IntValue EXTERNAL_MODE = B
            .comment("Efectos 'fuera del juego' (0 = preguntar la primera vez, 1 = activados, 2 = desactivados).",
                    "Si estan activados, el mod SOLO puede: (a) crear archivos de texto dentro de la carpeta",
                    "del juego (.minecraft/hollowbeta/) y (b) mostrar una notificacion pequena del sistema.",
                    "NO toca el fondo de pantalla, programas, archivos tuyos ni nada fuera de esa carpeta.")
            .defineInRange("externalEffectsV2", 0, 0, 2);

    public static final ForgeConfigSpec SPEC = B.build();

    private Config() {}
}
