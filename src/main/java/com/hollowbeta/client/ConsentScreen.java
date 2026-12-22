package com.hollowbeta.client;

import com.hollowbeta.Config;
import com.hollowbeta.network.HauntPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * Pregunta UNA vez, de forma clara y sin trucos, si el jugador quiere los efectos "fuera del juego".
 * Hasta que diga que si, el mod no toca nada fuera de Minecraft.
 */
public class ConsentScreen extends Screen {
    private final HauntPacket pending;

    public ConsentScreen(HauntPacket pending) {
        super(Component.literal("Hollow Beta"));
        this.pending = pending;
    }

    @Override
    protected void init() {
        int cx = this.width / 2;
        int y = this.height / 2 + 80;
        this.addRenderableWidget(Button.builder(Component.literal("Sí, asústame"), b -> choose(1))
                .bounds(cx - 154, y, 150, 20).build());
        this.addRenderableWidget(Button.builder(Component.literal("No, gracias"), b -> choose(2))
                .bounds(cx + 4, y, 150, 20).build());
    }

    private void choose(int mode) {
        try {
            Config.EXTERNAL_MODE.set(mode);
            Config.SPEC.save();
        } catch (Throwable ignored) {
            // si no se puede guardar, vale solo para esta sesion
        }
        Minecraft mc = Minecraft.getInstance();
        this.onClose();
        if (mode == 1) ClientHaunt.runExternal(mc, pending);
    }

    @Override
    public boolean shouldCloseOnEsc() {
        return false;
    }

    @Override
    public boolean isPauseScreen() {
        return true;
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(g);
        int cx = this.width / 2;
        int y = this.height / 2 - 92;
        g.drawCenteredString(this.font, "Hollow Beta: efectos fuera del juego", cx, y, 0xFFCC3333);
        String[] lines = {
                "¿Quieres que el mod intente asustarte también 'fuera' de Minecraft?",
                "",
                "Si dices que sí, SOLO podrá hacer estas cosas:",
                "  1) Crear archivos de texto dentro de la carpeta del juego (carpeta hollowbeta).",
                "  2) Mostrar notificaciones del sistema con un mensaje.",
                "  3) Abrir ventanas con imágenes de miedo y una pantalla completa de ~5 segundos.",
                "  4) Mostrarte datos que el juego ya ve de tu PC (usuario, equipo, mundos, hora).",
                "  5) Hacer temblar la ventana del juego y cambiar su título.",
                "  6) Simular un 'virus' FALSO a pantalla completa (solo animación, no hace nada real).",
                "",
                "Todo se cierra con un clic o solo. Nada se guarda ni se envía por internet.",
                "NO cambia tu fondo de pantalla, ni mueve tu mouse, ni toca tus archivos o programas.",
                "Cambiar luego: config del mod, externalEffectsV2 (1 = sí, 2 = no)."
        };
        for (int i = 0; i < lines.length; i++) {
            g.drawCenteredString(this.font, lines[i], cx, y + 16 + i * 11, 0xFFD0D0D0);
        }
        super.render(g, mouseX, mouseY, partialTick);
    }
}
