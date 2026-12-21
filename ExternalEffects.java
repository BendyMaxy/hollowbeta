package com.hollowbeta.client;

import net.minecraftforge.fml.loading.FMLPaths;

import javax.imageio.ImageIO;
import javax.swing.JPanel;
import javax.swing.JWindow;
import javax.swing.SwingUtilities;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Toolkit;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.InputStream;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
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

    // ------------------------------------------------------------------ ventanas "corruptas"

    private static final Random RND = new Random();

    private static BufferedImage loadScare(int i) {
        try (InputStream in = ExternalEffects.class.getResourceAsStream(
                "/assets/hollowbeta/textures/gui/scare_" + Math.floorMod(i, 8) + ".png")) {
            return in == null ? null : ImageIO.read(in);
        } catch (Throwable ex) {
            return null;
        }
    }

    /**
     * Varias ventanas pequenas que aparecen encima de todo con imagenes y mensajes corruptos.
     * Reglas: nunca imitan a Windows ni a ningun programa real; se cierran con un clic;
     * se cierran solas a los pocos segundos. Solo viven dentro del proceso del juego.
     */
    public static void swarm(int variant, String user) {
        Thread th = new Thread(() -> {
            try {
                if (GraphicsEnvironment.isHeadless()) return;
                String os = System.getProperty("os.name", "").toLowerCase();
                if (os.contains("mac")) return;
                Dimension scr = Toolkit.getDefaultToolkit().getScreenSize();
                int count = 3 + Math.floorMod(variant, 4);
                String[] titles = {"ERROR 0x00000666", "NO ESTÁS SOLO", "ARCHIVO CORRUPTO", "Hola, " + user,
                        "LA CASA ESTÁ ABIERTA", "MIRA ATRÁS", "03:00", "ABADÓN",
                        "TROYANO DETECTADO", "ALERTA: " + user + " INFECTADO", "NO CIERRES ESTA VENTANA"};
                for (int i = 0; i < count; i++) {
                    final int idx = i;
                    final String title = titles[RND.nextInt(titles.length)];
                    final BufferedImage img = loadScare(RND.nextInt(8));
                    SwingUtilities.invokeLater(() -> popup(scr, title, img, idx));
                    Thread.sleep(260L + RND.nextInt(380));
                }
            } catch (Throwable ignored) {
                // sin pantalla: nada que hacer
            }
        }, "hollowbeta-swarm");
        th.setDaemon(true);
        th.start();
    }

    /** Ventana de "escaneo": escribe, linea a linea, lo que el juego sabe de tu equipo. */
    public static void scan(String user, List<String> info) {
        Thread th = new Thread(() -> {
            try {
                if (GraphicsEnvironment.isHeadless()) return;
                if (System.getProperty("os.name", "").toLowerCase().contains("mac")) return;
                Dimension scr = Toolkit.getDefaultToolkit().getScreenSize();
                final List<String> lines = new ArrayList<>();
                lines.add("> ESCANEANDO...");
                lines.addAll(info);
                lines.add("");
                lines.add("> te estoy viendo, " + user + ".");
                SwingUtilities.invokeLater(() -> scanWindow(scr, lines));
            } catch (Throwable ignored) {
                // nada
            }
        }, "hollowbeta-scan");
        th.setDaemon(true);
        th.start();
    }

    private static void scanWindow(Dimension scr, List<String> lines) {
        try {
            final JWindow w = new JWindow();
            w.setAlwaysOnTop(true);
            final int pw = 560;
            final int ph = 60 + lines.size() * 20;
            w.setSize(pw, ph);
            w.setLocation(Math.max(0, (scr.width - pw) / 2 + RND.nextInt(120) - 60),
                    Math.max(0, (scr.height - ph) / 2 + RND.nextInt(120) - 60));
            final int[] shown = {0};
            final long born = System.currentTimeMillis();
            final JPanel panel = new JPanel() {
                @Override
                protected void paintComponent(Graphics g0) {
                    Graphics2D g = (Graphics2D) g0;
                    g.setColor(new Color(4, 0, 0));
                    g.fillRect(0, 0, getWidth(), getHeight());
                    g.setFont(new Font(Font.MONOSPACED, Font.BOLD, 14));
                    for (int i = 0; i < shown[0] && i < lines.size(); i++) {
                        boolean last = i == lines.size() - 1;
                        g.setColor(last ? new Color(255, 40, 30) : new Color(210, 40, 40));
                        int jx = last ? RND.nextInt(5) - 2 : 0;
                        g.drawString(lines.get(i), 16 + jx, 30 + i * 20);
                    }
                    g.setColor(new Color(0, 0, 0, 80));
                    for (int y = 0; y < getHeight(); y += 3) g.drawLine(0, y, getWidth(), y);
                    g.setColor(new Color(170, 0, 0));
                    g.drawRect(0, 0, getWidth() - 1, getHeight() - 1);
                    if (System.currentTimeMillis() - born > 5000) {
                        g.setColor(Color.GRAY);
                        g.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 11));
                        g.drawString("clic para cerrar", getWidth() - 120, getHeight() - 8);
                    }
                }
            };
            panel.addMouseListener(new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                    w.dispose();
                }
            });
            w.setContentPane(panel);
            w.setVisible(true);
            final javax.swing.Timer type = new javax.swing.Timer(420, e -> {
                if (shown[0] < lines.size()) shown[0]++;
                panel.repaint();
            });
            type.start();
            final javax.swing.Timer close = new javax.swing.Timer(16000, e -> {
                type.stop();
                w.dispose();
            });
            close.setRepeats(false);
            close.start();
        } catch (Throwable ignored) {
            // ignorar
        }
    }

    /**
     * Pantalla completa durante ~5 segundos que tapa el escritorio con una imagen.
     * NO cambia el fondo real ni ninguna configuracion: es una ventana mas, que se cierra con un clic.
     */
    public static void takeover(int image, String user) {
        Thread th = new Thread(() -> {
            try {
                if (GraphicsEnvironment.isHeadless()) return;
                if (System.getProperty("os.name", "").toLowerCase().contains("mac")) return;
                final Dimension scr = Toolkit.getDefaultToolkit().getScreenSize();
                final BufferedImage img = loadScare(image);
                SwingUtilities.invokeLater(() -> takeoverWindow(scr, img, user));
            } catch (Throwable ignored) {
                // nada
            }
        }, "hollowbeta-takeover");
        th.setDaemon(true);
        th.start();
    }

    private static void takeoverWindow(Dimension scr, BufferedImage img, String user) {
        try {
            final JWindow w = new JWindow();
            w.setAlwaysOnTop(true);
            w.setBounds(0, 0, scr.width, scr.height);
            final JPanel panel = new JPanel() {
                @Override
                protected void paintComponent(Graphics g0) {
                    Graphics2D g = (Graphics2D) g0;
                    g.setColor(Color.BLACK);
                    g.fillRect(0, 0, getWidth(), getHeight());
                    if (img != null) {
                        int side = Math.min(getWidth(), getHeight());
                        int x = (getWidth() - side) / 2 + RND.nextInt(11) - 5;
                        int y = RND.nextInt(11) - 5;
                        g.drawImage(img, x, y, side, side, null);
                    }
                    if (RND.nextInt(6) == 0) {
                        g.setColor(new Color(255, 0, 0, 70));
                        g.fillRect(0, 0, getWidth(), getHeight());
                    }
                    g.setColor(new Color(0, 0, 0, 90));
                    for (int y = 0; y < getHeight(); y += 4) g.drawLine(0, y, getWidth(), y);
                    g.setColor(new Color(220, 20, 20));
                    g.setFont(new Font(Font.MONOSPACED, Font.BOLD, 30));
                    g.drawString("HOLA, " + user.toUpperCase(), 40 + RND.nextInt(5), getHeight() - 50);
                    g.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
                    g.setColor(Color.GRAY);
                    g.drawString("clic para cerrar", 40, getHeight() - 24);
                }
            };
            panel.addMouseListener(new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                    w.dispose();
                }
            });
            w.setContentPane(panel);
            w.setVisible(true);
            final javax.swing.Timer tick = new javax.swing.Timer(60, e -> panel.repaint());
            tick.start();
            final javax.swing.Timer close = new javax.swing.Timer(5000, e -> {
                tick.stop();
                w.dispose();
            });
            close.setRepeats(false);
            close.start();
        } catch (Throwable ignored) {
            // ignorar
        }
    }

    /**
     * "Virus" FALSO: pantalla completa con una infeccion de mentira (archivos inventados, barra que
     * se atasca). No borra, no lee ni modifica nada. Se cierra con un clic o sola a los 14 s.
     */
    public static void fakeVirus(String user) {
        Thread th = new Thread(() -> {
            try {
                if (GraphicsEnvironment.isHeadless()) return;
                if (System.getProperty("os.name", "").toLowerCase().contains("mac")) return;
                final Dimension scr = Toolkit.getDefaultToolkit().getScreenSize();
                SwingUtilities.invokeLater(() -> virusWindow(scr, user));
            } catch (Throwable ignored) {
                // nada
            }
        }, "hollowbeta-virus");
        th.setDaemon(true);
        th.start();
    }

    private static void virusWindow(Dimension scr, String user) {
        try {
            final JWindow w = new JWindow();
            w.setAlwaysOnTop(true);
            w.setBounds(0, 0, scr.width, scr.height);
            final String[] fake = {"fotos_viejas_001.jpg", "recuerdos.zip", "tarea_final.doc", "contraseñas.txt",
                    user + "_perfil.dat", "no_mirar.mp4", "infancia.avi", "mi_nombre.cfg", "puerta.bin", "abadon.sys",
                    "diario_de_elias.txt", "03_00_AM.log", "ojos.png", "legion.dll", "tu_cara.raw"};
            final long born = System.currentTimeMillis();
            final JPanel panel = new JPanel() {
                @Override
                protected void paintComponent(Graphics g0) {
                    Graphics2D g = (Graphics2D) g0;
                    long t = System.currentTimeMillis() - born;
                    g.setColor(new Color(6, 0, 0));
                    g.fillRect(0, 0, getWidth(), getHeight());
                    g.setFont(new Font(Font.MONOSPACED, Font.BOLD, 26));
                    boolean flash = (t / 180) % 2 == 0;
                    g.setColor(flash ? new Color(255, 30, 20) : new Color(120, 0, 0));
                    g.drawString("!! SISTEMA COMPROMETIDO !!", 40 + RND.nextInt(4), 60);
                    g.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 15));
                    g.setColor(new Color(220, 40, 40));
                    g.drawString("(simulacion: no se borra nada real)", 40, 84);
                    int lines = (int) Math.min(30, t / 260);
                    for (int i = 0; i < lines; i++) {
                        String f = fake[(i * 7 + 3) % fake.length];
                        g.setColor(i == lines - 1 ? new Color(255, 80, 60) : new Color(170, 30, 30));
                        g.drawString("borrando: " + f + "   [OK]", 40, 130 + i * 20);
                    }
                    double frac = Math.min(0.97D, t / 9000.0D);
                    int bw = Math.max(200, getWidth() / 2);
                    int by = Math.min(getHeight() - 90, 150 + 30 * 20);
                    g.setColor(new Color(90, 0, 0));
                    g.drawRect(40, by, bw, 24);
                    g.setColor(new Color(230, 20, 20));
                    g.fillRect(42, by + 2, (int) ((bw - 4) * frac), 20);
                    g.setColor(Color.WHITE);
                    g.drawString((int) (frac * 100) + "%", 50 + bw, by + 18);
                    if (t > 9500) {
                        g.setFont(new Font(Font.MONOSPACED, Font.BOLD, 22));
                        g.setColor(new Color(255, 40, 30));
                        g.drawString("ERROR: no se pudo terminar. Todavía.", 40 + RND.nextInt(5), by + 64);
                        g.drawString("te veo, " + user + ".", 40, by + 94);
                    }
                    g.setColor(new Color(0, 0, 0, 70));
                    for (int y = 0; y < getHeight(); y += 3) g.drawLine(0, y, getWidth(), y);
                    g.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
                    g.setColor(Color.GRAY);
                    g.drawString("clic para cerrar", 40, getHeight() - 20);
                }
            };
            panel.addMouseListener(new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                    w.dispose();
                }
            });
            w.setContentPane(panel);
            w.setVisible(true);
            final javax.swing.Timer tick = new javax.swing.Timer(60, e -> panel.repaint());
            tick.start();
            final javax.swing.Timer close = new javax.swing.Timer(14000, e -> {
                tick.stop();
                w.dispose();
            });
            close.setRepeats(false);
            close.start();
        } catch (Throwable ignored) {
            // ignorar
        }
    }

    private static void popup(Dimension scr, String title, BufferedImage img, int index) {
        try {
            final JWindow w = new JWindow();
            w.setAlwaysOnTop(true);
            final int pw = 300 + RND.nextInt(120);
            final int ph = 250 + RND.nextInt(90);
            w.setSize(pw, ph);
            w.setLocation(RND.nextInt(Math.max(1, scr.width - pw)), RND.nextInt(Math.max(1, scr.height - ph)));
            final long born = System.currentTimeMillis();
            final JPanel panel = new JPanel() {
                @Override
                protected void paintComponent(Graphics g0) {
                    Graphics2D g = (Graphics2D) g0;
                    g.setColor(Color.BLACK);
                    g.fillRect(0, 0, getWidth(), getHeight());
                    if (img != null) {
                        int jx = RND.nextInt(7) - 3;
                        int jy = RND.nextInt(7) - 3;
                        g.drawImage(img, jx, 22 + jy, getWidth(), getHeight() - 22, null);
                        if (RND.nextInt(5) == 0) {
                            g.setColor(new Color(255, 0, 0, 90));
                            g.fillRect(0, 22, getWidth(), getHeight());
                        }
                    }
                    g.setColor(new Color(140, 0, 0));
                    g.fillRect(0, 0, getWidth(), 22);
                    g.setColor(Color.BLACK);
                    g.setFont(new Font(Font.MONOSPACED, Font.BOLD, 13));
                    g.drawString(title, 6 + RND.nextInt(3), 16);
                    g.drawString("[x]", getWidth() - 28, 16);
                    g.setColor(new Color(0, 0, 0, 90));
                    for (int y = 22; y < getHeight(); y += 3) g.drawLine(0, y, getWidth(), y);
                    g.setColor(new Color(200, 0, 0));
                    g.drawRect(0, 0, getWidth() - 1, getHeight() - 1);
                    if (System.currentTimeMillis() - born > 700 && RND.nextInt(3) == 0) {
                        g.setColor(Color.WHITE);
                        g.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 11));
                        g.drawString("haz clic para cerrar", 8, getHeight() - 8);
                    }
                }
            };
            panel.addMouseListener(new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                    w.dispose();
                }
            });
            w.setContentPane(panel);
            w.setVisible(true);
            final javax.swing.Timer tick = new javax.swing.Timer(70, e -> panel.repaint());
            tick.start();
            final javax.swing.Timer close = new javax.swing.Timer(7000 + index * 600, e -> {
                tick.stop();
                w.dispose();
            });
            close.setRepeats(false);
            close.start();
        } catch (Throwable ignored) {
            // ignorar
        }
    }

    private ExternalEffects() {}
}
