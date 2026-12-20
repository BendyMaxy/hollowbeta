package com.hollowbeta.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Pantallas falsas de "error / guardando / desconexion" que se cierran solas. */
public class FalseScreen extends Screen {
    private final int variant;
    private int ticks;

    public FalseScreen(int variant) {
        super(Component.empty());
        this.variant = Math.floorMod(variant, 6);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    @Override
    public void tick() {
        if (++ticks > 75) {
            this.onClose();
        }
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        g.fill(0, 0, this.width, this.height, 0xFF000000);
        Minecraft mc = Minecraft.getInstance();
        String who = ClientHaunt.whoAmI(mc);
        String[] lines = switch (variant) {
            case 0 -> new String[]{"Guardando el mundo...", "Guardando fragmentos de terreno", "", "No apagues el equipo."};
            case 1 -> new String[]{"Se perdió la conexión", "Internal Exception: java.io.IOException:",
                    "Se ha forzado la interrupción de una conexión existente", "por el host remoto", "", "(el host eres tú)"};
            case 2 -> new String[]{"Y la tierra estaba desordenada y vacía,",
                    "y las tinieblas estaban sobre la faz del abismo.", "", "Génesis 1:2"};
            case 4 -> new String[]{"---- Informe de fallo de Minecraft ----", "",
                    "Descripción: Ticking entity", "",
                    "java.lang.IllegalStateException: Hay alguien detrás de " + who,
                    "    at net.minecraft.world.entity.Entity.tick(Entity.java:3:00)",
                    "    at net.minecraft.world.level.Level.guardTick(Level.java:666)", "",
                    "(No hay nada que reportar. Ya lo sabemos.)"};
            case 5 -> {
                int bx = mc.player != null ? mc.player.blockPosition().getX() >> 4 : 0;
                int bz = mc.player != null ? mc.player.blockPosition().getZ() >> 4 : 0;
                yield new String[]{"El mundo está dañado.", "",
                        "No se pudo leer el chunk [" + bx + ", " + bz + "].",
                        "Se encontró 1 jugador no registrado en esta zona.", "",
                        "Buscando copia de seguridad...", "No hay copia de seguridad."};
            }
            default -> new String[]{"Hola, " + who + ".", "", "Estoy en tu " + ClientHaunt.osName() + ".", "Estoy en tu casa."};
        };
        int y = this.height / 2 - lines.length * 6;
        for (int i = 0; i < lines.length; i++) {
            int color = (i == lines.length - 1 && ticks > 40) ? 0xFFAA0000 : 0xFFAAAAAA;
            g.drawCenteredString(this.font, lines[i], this.width / 2, y + i * 12, color);
        }
    }
}
