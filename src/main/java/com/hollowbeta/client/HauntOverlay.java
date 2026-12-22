package com.hollowbeta.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import net.minecraftforge.client.gui.overlay.ForgeGui;

import java.util.Random;

/** Capa visual "analogica": vineta, lineas de barrido, glitch, parpadeo negro y marca de tiempo VHS. */
public final class HauntOverlay {
    private static final net.minecraft.resources.ResourceLocation[] SCARES = new net.minecraft.resources.ResourceLocation[8];

    static {
        for (int i = 0; i < 8; i++) {
            SCARES[i] = new net.minecraft.resources.ResourceLocation("hollowbeta", "textures/gui/scare_" + i + ".png");
        }
    }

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

        // la "infeccion": ventanas viejas que se abren solas dentro del juego y un cursor que no es tuyo
        if (hollow || inten > 40.0F || glitch > 0) {
            virus(mc, g, w, h, inten, glitch);
        }

        // marca de sesion (solo en los mundos del mod)
        if (hollow && mc.level != null) {
            g.drawString(mc.font, "hollowbeta.exe  -  sesion 3:00", 6, 6, 0xFF9AFF9A, true);
        }

        // jumpscare / fotograma subliminal: imagen a pantalla completa con estrobo
        if (ClientHaunt.scareTicks > 0 && ClientHaunt.scareImg >= 0) {
            int left = ClientHaunt.scareTicks;
            boolean subliminal = ClientHaunt.scareTotal <= 3;
            boolean on = subliminal || (left % 3 != 0);
            if (on) {
                int side = Math.max(w, h);
                int ox = (w - side) / 2 + (r.nextInt(9) - 4);
                int oy = (h - side) / 2 + (r.nextInt(9) - 4);
                float alpha = subliminal ? 0.85F : Mth.clamp(left / 6.0F, 0.0F, 1.0F);
                com.mojang.blaze3d.systems.RenderSystem.enableBlend();
                g.setColor(1.0F, 1.0F, 1.0F, alpha);
                g.blit(SCARES[ClientHaunt.scareImg], ox, oy, side, side, 0.0F, 0.0F, 512, 512, 512, 512);
                g.setColor(1.0F, 1.0F, 1.0F, 1.0F);
                com.mojang.blaze3d.systems.RenderSystem.disableBlend();
            } else {
                g.fill(0, 0, w, h, 0xFF000000);
            }
        }

        // parpadeo: pantalla negra
        int bo = ClientHaunt.blackoutTicks;
        if (bo > 0) {
            float a = Mth.clamp(bo / 6.0F, 0.0F, 1.0F);
            g.fill(0, 0, w, h, ((int) (a * 255.0F)) << 24);
        }
    }

    private static final String[][] WINDOWS = {
            {"error.exe", "No se encontro al jugador.", "Se usara otro."},
            {"C:\\hollow\\", "1 archivo nuevo:", "tu_cara.bmp"},
            {"ADVERTENCIA", "Alguien mas esta usando", "este teclado."},
            {"descarga", "anfitrion.dat  97%", "No apague el equipo."},
            {"mensaje de ELIAS", "no le contestes", "por favor"},
            {"??????", "DETRAS DETRAS DETRAS", "DETRAS DETRAS DETRAS"},
            {"sistema", "Copiando sujeto...", "Parpadee para cancelar."},
    };

    private static void virus(Minecraft mc, GuiGraphics g, int w, int h, float inten, int glitch) {
        if (mc.level == null) return;
        long time = mc.level.getGameTime();
        long slot = time / 90L;
        Random er = new Random(slot * 6151L + 17L);
        long age = time % 90L;
        int count = glitch > 0 ? 6 : (er.nextFloat() < inten / 200.0F ? 1 + er.nextInt(inten > 75.0F ? 3 : 1) : 0);
        if (glitch == 0 && age > 45L) count = 0;
        for (int i = 0; i < count; i++) {
            String[] t = WINDOWS[er.nextInt(WINDOWS.length)];
            int ww = 150;
            int wh = 52;
            boolean left = er.nextBoolean();
            int x = left ? 4 + er.nextInt(Math.max(1, w / 6)) : w - ww - 4 - er.nextInt(Math.max(1, w / 6));
            int y = 20 + er.nextInt(Math.max(1, h - wh - 60));
            // marco gris de sistema antiguo, con estela como cuando una ventana se "traba"
            int trail = glitch > 0 ? 4 : 1;
            for (int k = trail - 1; k >= 0; k--) window(mc, g, x + k * 7, y + k * 5, ww, wh, t);
        }
        if (inten > 55.0F || glitch > 0) { // cursor ajeno
            float p = time * 0.031F;
            int cx = (int) (w / 2.0F + Math.sin(p * 1.7F) * w * 0.28F);
            int cy = (int) (h / 2.0F + Math.sin(p * 2.9F) * h * 0.22F);
            for (int k = 0; k < 9; k++) g.fill(cx, cy + k, cx + 1 + Math.min(k, 6), cy + k + 1, 0xFFF4F4F4);
            g.fill(cx + 2, cy + 9, cx + 5, cy + 13, 0xFFF4F4F4);
        }
    }

    private static void window(Minecraft mc, GuiGraphics g, int x, int y, int ww, int wh, String[] t) {
        g.fill(x, y, x + ww, y + wh, 0xFF404040);
        g.fill(x, y, x + ww - 1, y + wh - 1, 0xFFFFFFFF);
        g.fill(x + 1, y + 1, x + ww - 1, y + wh - 1, 0xFFC0C0C0);
        g.fill(x + 2, y + 2, x + ww - 2, y + 13, 0xFF000080);
        g.drawString(mc.font, t[0], x + 4, y + 4, 0xFFFFFFFF, false);
        g.fill(x + ww - 13, y + 3, x + ww - 4, y + 12, 0xFFC0C0C0);
        g.drawString(mc.font, "x", x + ww - 11, y + 3, 0xFF000000, false);
        g.drawString(mc.font, t[1], x + 8, y + 19, 0xFF000000, false);
        g.drawString(mc.font, t[2], x + 8, y + 30, 0xFF000000, false);
        g.fill(x + ww / 2 - 20, y + wh - 12, x + ww / 2 + 20, y + wh - 3, 0xFF808080);
        g.drawString(mc.font, "Aceptar", x + ww / 2 - 17, y + wh - 11, 0xFFFFFFFF, false);
    }

    private HauntOverlay() {}
}
