package com.hollowbeta.client;

import net.minecraftforge.fml.loading.FMLPaths;

import java.awt.GraphicsEnvironment;
import java.awt.Image;
import java.awt.SystemTray;
import java.awt.TrayIcon;
import java.awt.image.BufferedImage;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalTime;

/**
 * Los UNICOS dos efectos "fuera del juego" del mod, y solo si el jugador los acepto:
 * escribir un txt dentro de la carpeta del juego y mostrar una notificacion del sistema.
 */
public final class ExternalEffects {

    private static String clean(String s) {
        String c = s.replaceAll("[^A-Za-z0-9_-]", "_");
        if (c.length() > 24) c = c.substring(0, 24);
        return c.isEmpty() ? "tu" : c;
    }

    /** Devuelve la ruta relativa creada (para avisar al jugador) o null si no se pudo. */
    public static String writeFile(int variant, String user) {
        try {
            Path dir = FMLPaths.GAMEDIR.get().resolve("hollowbeta");
            Files.createDirectories(dir);
            LocalTime t = LocalTime.now();
            String hm = String.format("%02d:%02d", t.getHour(), t.getMinute());
            String name;
            String body;
            switch (Math.floorMod(variant, 4)) {
                case 0 -> {
                    name = "leeme.txt";
                    body = "Hola, " + user + ".\nSon las " + hm + ".\nSigo aquí.\n";
                }
                case 1 -> {
                    name = clean(user) + ".txt";
                    body = "Este archivo no lo creaste tú.\nPero lo estás leyendo.\n\nNo cierres el juego.\n";
                }
                case 2 -> {
                    name = "no_abras_esto.txt";
                    body = "Ya lo abriste.\n\nLa casa está barrida y adornada.\nTe esperamos, " + user + ".\n";
                }
                default -> {
                    name = "Genesis_1_2.txt";
                    body = "Y la tierra estaba desordenada y vacía,\ny las tinieblas estaban sobre la faz del abismo.\n\n¿Dónde estás?\n";
                }
            }
            Files.writeString(dir.resolve(name), body, StandardCharsets.UTF_8);
            return "hollowbeta/" + name;
        } catch (Throwable ex) {
            return null;
        }
    }

    public static void notifyTray(int variant, String user) {
        final String[] msgs = {
                "No cierres el juego.",
                "Hay alguien en tu partida, " + user + ".",
                "Ya sé dónde estás.",
                "Mira detrás de ti."
        };
        final String msg = msgs[Math.floorMod(variant, msgs.length)];
        Thread th = new Thread(() -> {
            try {
                if (GraphicsEnvironment.isHeadless() || !SystemTray.isSupported()) return;
                String os = System.getProperty("os.name", "").toLowerCase();
                if (os.contains("mac")) return; // en mac AWT choca con el juego: no se intenta
                SystemTray tray = SystemTray.getSystemTray();
                BufferedImage img = new BufferedImage(16, 16, BufferedImage.TYPE_INT_ARGB);
                for (int x = 0; x < 16; x++) {
                    for (int y = 0; y < 16; y++) img.setRGB(x, y, 0xFF200808);
                }
                TrayIcon icon = new TrayIcon((Image) img, "Hollow Beta");
                icon.setImageAutoSize(true);
                tray.add(icon);
                icon.displayMessage("Minecraft", msg, TrayIcon.MessageType.NONE);
                Thread.sleep(7000L);
                tray.remove(icon);
            } catch (Throwable ignored) {
                // sin bandeja del sistema: no pasa nada
            }
        }, "hollowbeta-notify");
        th.setDaemon(true);
        th.start();
    }

    private ExternalEffects() {}
}
