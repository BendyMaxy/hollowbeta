package com.hollowbeta.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import net.minecraftforge.client.gui.overlay.ForgeGui;

import java.util.Random;

/** Capa visual "analogica": vineta, lineas de barrido, glitch, parpadeo negro y marca de tiempo VHS. */
public final class HauntOverlay {

    public static void render(ForgeGui gui, GuiGraphics g, float partialTick, int w, int h) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.options.hideGui) return;

        boolean hollow = ClientHaunt.inHollow();
        float inten = ClientHaunt.intensity();
        if (hollow) inten = Math.max(inten, 55.0F);
        int glitch = ClientHaunt.glitchTicks;
        Random r = ClientHaunt.RAND;

        // vineta oscura que se cierra con el miedo
        if (inten > 15.0F) {
            float a = Mth.clamp((inten - 15.0F) / 85.0F, 0.0F, 1.0F);
            int layerAlpha = (int) (a * 22.0F);
            int base = Math.min(w, h) / 40;
            int color = layerAlpha << 24;
            for (int i = 1; i <= 10; i++) {
                int t = i * base;
                g.fill(0, 0, w, t, color);
                g.fill(0, h - t, w, h, color);
                g.fill(0, t, t, h - t, color);
                g.fill(w - t, t, w, h - t, color);
            }
        }

        // lineas de barrido de cinta de video
        if (inten > 35.0F || glitch > 0) {
            for (int y = 0; y < h; y += 3) {
                g.fill(0, y, w, y + 1, 0x28000000);
            }
        }

        // glitch: barras de color desplazadas
        if (glitch > 0) {
            int bars = 5 + r.nextInt(6);
            for (int i = 0; i < bars; i++) {
                int y = r.nextInt(Math.max(1, h));
                int bh = 2 + r.nextInt(14);
                int x1 = r.nextInt(Math.max(1, w / 3));
                int x2 = w - r.nextInt(Math.max(1, w / 3));
                int color = (i % 2 == 0) ? 0x55FF0033 : 0x5500FFEE;
                g.fill(x1, y, x2, y + bh, color);
            }
            if (r.nextInt(4) == 0) {
                g.fill(0, 0, w, h, 0x18FFFFFF);
            }
        }

        // tinte calido de cinta vieja en las dimensiones del mod + linea de tracking
        if (hollow && mc.level != null) {
            g.fill(0, 0, w, h, ClientHaunt.inField() ? 0x16203050 : 0x1A604020);
            long gt = mc.level.getGameTime();
            int ty = (int) ((gt * 3L) % (h + 120L)) - 60;
            if (((gt / 200L) % 3L) == 0L) {
                g.fill(0, ty, w, ty + 6, 0x22FFFFFF);
                g.fill(0, ty + 6, w, ty + 8, 0x18000000);
            }
        }

        // ruido de pelicula
        if (inten > 45.0F) {
            int specks = (int) ((inten - 45.0F) * 0.9F);
            for (int i = 0; i < specks; i++) {
                int sx = r.nextInt(Math.max(1, w));
                int sy = r.nextInt(Math.max(1, h));
                g.fill(sx, sy, sx + 1 + r.nextInt(2), sy + 1, (r.nextBoolean() ? 0x55FFFFFF : 0x66000000));
            }
        }

        // eclipse rojo
        if (ClientHaunt.eclipseTicks > 0) {
            float total = Math.max(1, ClientHaunt.eclipseTotal);
            float left = ClientHaunt.eclipseTicks;
            float fade = Math.min(1.0F, Math.min(left, total - left) / 60.0F);
            int a = (int) (Mth.clamp(fade, 0.0F, 1.0F) * 150.0F);
            g.fill(0, 0, w, h, (a << 24) | 0x300000);
            int edge = (int) (a * 0.6F);
            g.fill(0, 0, w, h / 10, (edge << 24) | 0x600000);
            g.fill(0, h - h / 10, w, h, (edge << 24) | 0x600000);
        }

        // marca de tiempo estilo VHS (siempre en la dimension liminal, o durante glitches fuertes)
        if (hollow || (inten > 60.0F && glitch > 0)) {
            boolean blink = (mc.level != null && (mc.level.getGameTime() / 10) % 2 == 0);
            g.drawString(mc.font, "PLAY >", 20, 18, 0xFFE0E0E0, true);
            g.drawString(mc.font, "03:00 AM   JUL. 08 2011", 20, 30, 0xFFE0E0E0, true);
            if (blink) {
                g.fill(w - 52, 20, w - 44, 28, 0xFFCC0000);
                g.drawString(mc.font, "REC", w - 40, 20, 0xFFE0E0E0, true);
            }
        }

        // parpadeo: pantalla negra
        int bo = ClientHaunt.blackoutTicks;
        if (bo > 0) {
            float a = Mth.clamp(bo / 6.0F, 0.0F, 1.0F);
            g.fill(0, 0, w, h, ((int) (a * 255.0F)) << 24);
        }
    }

    private HauntOverlay() {}
}
