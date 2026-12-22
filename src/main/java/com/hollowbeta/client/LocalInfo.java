package com.hollowbeta.client;

import net.minecraft.client.Minecraft;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.fml.loading.FMLPaths;

import java.awt.GraphicsEnvironment;
import java.awt.Toolkit;
import java.io.File;
import java.lang.management.ManagementFactory;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Datos que el juego ya puede ver en TU propia computadora. Se muestran solo en tu pantalla:
 * no se guardan ni se envian a ningun lado.
 */
public final class LocalInfo {

    public static List<String> lines(Minecraft mc) {
        List<String> out = new ArrayList<>();
        out.add("usuario: " + System.getProperty("user.name", "?"));
        String pc = System.getenv("COMPUTERNAME");
        if (pc != null && !pc.isBlank()) out.add("equipo: " + pc);
        out.add("sistema: " + System.getProperty("os.name", "?") + " " + System.getProperty("os.arch", ""));
        out.add("procesador: " + Runtime.getRuntime().availableProcessors() + " nucleos");
        try {
            if (!GraphicsEnvironment.isHeadless()) {
                var d = Toolkit.getDefaultToolkit().getScreenSize();
                out.add("pantalla: " + d.width + "x" + d.height);
            }
        } catch (Throwable ignored) {
            // sin pantalla AWT
        }
        out.add("memoria del juego: " + (Runtime.getRuntime().maxMemory() / (1024L * 1024L)) + " MB");
        try {
            File saves = FMLPaths.GAMEDIR.get().resolve("saves").toFile();
            String[] names = saves.list();
            if (names != null && names.length > 0) {
                StringBuilder sb = new StringBuilder("tus mundos: ");
                for (int i = 0; i < Math.min(4, names.length); i++) {
                    if (i > 0) sb.append(", ");
                    sb.append(names[i]);
                }
                out.add(sb.toString());
            }
        } catch (Throwable ignored) {
            // sin carpeta de mundos
        }
        out.add("mods cargados: " + ModList.get().size());
        try {
            long min = ManagementFactory.getRuntimeMXBean().getUptime() / 60000L;
            out.add("llevas jugando: " + min + " min");
        } catch (Throwable ignored) {
            // sin datos
        }
        LocalDateTime now = LocalDateTime.now();
        out.add(String.format("hora local: %02d:%02d", now.getHour(), now.getMinute()));
        if (mc.player != null) {
            out.add("vida: " + (int) mc.player.getHealth() + "/20   coordenadas: "
                    + mc.player.blockPosition().getX() + " " + mc.player.blockPosition().getY() + " "
                    + mc.player.blockPosition().getZ());
        }
        return out;
    }

    private LocalInfo() {}
}
