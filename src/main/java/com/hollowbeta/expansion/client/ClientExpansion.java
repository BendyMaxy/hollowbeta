package com.hollowbeta.expansion.client;

import com.hollowbeta.HollowBeta;
import com.hollowbeta.expansion.config.ExpansionConfig;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.gui.overlay.ForgeGui;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

import java.util.Random;

/** All hallucinations stay inside the Minecraft window; no desktop or operating-system access. */
@Mod.EventBusSubscriber(modid = HollowBeta.MODID, value = Dist.CLIENT)
public final class ClientExpansion {
    private static final Random RANDOM = new Random();
    private static int activeEffect = -1;
    private static int remainingTicks;
    private static int totalTicks;
    private static String activeLine = "";
    private static int pulse;

    public static void trigger(int effectId, int duration, String line) {
        activeEffect = Mth.clamp(effectId, 0, 15);
        totalTicks = Mth.clamp(duration, 20, 240);
        remainingTicks = totalTicks;
        activeLine = line == null ? "" : line;
        pulse = 0;
    }

    @SubscribeEvent
    public static void distortCamera(ViewportEvent.ComputeCameraAngles event) {
        if (!ExpansionConfig.CAMERA_DISTORTIONS.get() || activeEffect < 0 || remainingTicks <= 0) return;
        if (activeEffect != 2 && activeEffect != 7 && activeEffect != 13) return;
        float time = (totalTicks - remainingTicks + (float) event.getPartialTick()) * 0.12F;
        float amount = activeEffect == 13 ? 0.42F : 0.22F;
        event.setRoll(event.getRoll() + Mth.sin(time) * amount);
        event.setYaw(event.getYaw() + Mth.sin(time * 0.43F) * amount * 0.18F);
    }

    @SubscribeEvent
    public static void distortFov(ViewportEvent.ComputeFov event) {
        if (!ExpansionConfig.CAMERA_DISTORTIONS.get() || activeEffect < 0 || remainingTicks <= 0) return;
        if (activeEffect != 7 && activeEffect != 13) return;
        float time = (totalTicks - remainingTicks + (float) event.getPartialTick()) * 0.09F;
        double shift = Mth.sin(time) * (activeEffect == 13 ? 2.2D : 1.25D);
        event.setFOV(Mth.clamp(event.getFOV() + shift, 30.0D, 110.0D));
    }

    @SubscribeEvent
    public static void distortFog(ViewportEvent.ComputeFogColor event) {
        if (!ExpansionConfig.CAMERA_DISTORTIONS.get() || activeEffect < 0 || remainingTicks <= 0) return;
        float amount = switch (activeEffect) {
            case 2 -> 0.16F;
            case 7 -> 0.10F;
            case 13 -> 0.22F;
            default -> 0.0F;
        };
        if (amount <= 0.0F) return;
        float target = activeEffect == 13 ? 0.24F : 0.11F;
        event.setRed(Mth.lerp(amount, event.getRed(), target));
        event.setGreen(Mth.lerp(amount, event.getGreen(), activeEffect == 13 ? 0.22F : 0.10F));
        event.setBlue(Mth.lerp(amount, event.getBlue(), activeEffect == 13 ? 0.28F : 0.12F));
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        if (remainingTicks > 0) remainingTicks--;
        if (remainingTicks <= 0) activeEffect = -1;
        if (remainingTicks > 0 && remainingTicks % 7 == 0) pulse++;
    }

    public static void render(ForgeGui gui, GuiGraphics g, float partialTick, int width, int height) {
        if (activeEffect < 0 || remainingTicks <= 0) return;
        Minecraft mc = Minecraft.getInstance();
        float progress = remainingTicks / (float) Math.max(1, totalTicks);
        int alpha = Mth.clamp((int) (progress * 150.0F), 0, 150);
        int centerX = width / 2, centerY = height / 2;
        switch (activeEffect) {
            case 0 -> drawNotice(g, width, "HOLLOW BETA", "Se ha guardado un recuerdo", alpha);
            case 1 -> drawStatic(g, width, height, alpha);
            case 2 -> { g.fill(0, 0, width, height, (alpha / 2) << 24); drawCorners(g, width, height, alpha); }
            case 3 -> drawScanlines(g, width, height, alpha, 7);
            case 4 -> { g.fill(0, height - 62, width, height, (alpha / 2 << 24) | 0x00101010); g.drawString(mc.font, "<Sistema> " + activeLine, 8, height - 52, 0xFFE4E4E4, true); }
            case 5 -> { drawScanlines(g, width, height, alpha / 2, 3); g.drawString(mc.font, "03:00 AM", width - 82, 12, 0xFFD3D0C7, true); }
            case 6 -> drawNotice(g, width, "AVISO", "El registro contiene una entrada nueva", alpha);
            case 7 -> { g.fill(0, 0, width, height, (alpha / 5 << 24) | 0x00AAB0B4); g.drawCenteredString(mc.font, activeLine, centerX, centerY + 24, 0xFFE8E8E8); }
            case 8 -> drawFalseConnection(g, width, height, alpha);
            case 9 -> { drawCorners(g, width, height, alpha); g.drawCenteredString(mc.font, "...", centerX, height - 42, 0xFFBFBAB0); }
            case 10 -> g.fill(0, 0, width, height, (int) (alpha * 1.55F) << 24);
            case 11 -> g.fill(0, 0, width, height, (alpha / 2 << 24) | 0x005C0000);
            case 12 -> drawEyes(g, width, height, alpha);
            case 13 -> { drawStatic(g, width, height, alpha / 2); drawScanlines(g, width, height, alpha / 2, 11); }
            case 14 -> drawFalseDeath(g, width, height, alpha);
            case 15 -> drawConsentEcho(g, width, height, alpha);
            default -> { }
        }
        if (activeEffect != 10 && activeEffect != 14 && !activeLine.isBlank() && remainingTicks < totalTicks - 8)
            g.drawCenteredString(mc.font, activeLine, centerX, height - 30, 0xFFD9D7D0);
    }

    private static void drawNotice(GuiGraphics g, int width, String title, String body, int alpha) {
        int x = width - 238, y = 18;
        g.fill(x, y, width - 14, y + 48, (Math.min(220, alpha + 55) << 24) | 0x00141416);
        g.fill(x, y, x + 2, y + 48, (Math.min(255, alpha + 80) << 24) | 0x008D8A7D);
        g.drawString(Minecraft.getInstance().font, title, x + 10, y + 7, 0xFFE9E6DD, false);
        g.drawString(Minecraft.getInstance().font, body, x + 10, y + 25, 0xFFB7B4AC, false);
    }

    private static void drawFalseConnection(GuiGraphics g, int width, int height, int alpha) {
        g.fill(0, 0, width, height, (alpha / 3 << 24));
        g.fill(width / 4, height / 3, width * 3 / 4, height * 2 / 3, (Math.min(235, alpha + 45) << 24) | 0x000B0D10);
        g.drawCenteredString(Minecraft.getInstance().font, "MUNDO NO DISPONIBLE", width / 2, height / 2 - 20, 0xFFE6E6E6);
        g.drawCenteredString(Minecraft.getInstance().font, "Intentando recordar la ruta...", width / 2, height / 2 + 2, 0xFF9C9C9C);
    }

    private static void drawFalseDeath(GuiGraphics g, int width, int height, int alpha) {
        g.fill(0, 0, width, height, (Math.min(185, alpha + 25) << 24) | 0x00440000);
        g.drawCenteredString(Minecraft.getInstance().font, "Has desaparecido", width / 2, height / 2 - 18, 0xFFFF5555);
        g.drawCenteredString(Minecraft.getInstance().font, "El mundo sigue aqui.", width / 2, height / 2 + 2, 0xFFE2D9D9);
    }

    private static void drawConsentEcho(GuiGraphics g, int width, int height, int alpha) {
        int left = width / 2 - 132, top = height / 2 - 52, right = width / 2 + 132, bottom = height / 2 + 52;
        g.fill(0, 0, width, height, alpha / 5 << 24);
        g.fill(left, top, right, bottom, (Math.min(232, alpha + 38) << 24) | 0x00131416);
        g.fill(left, top, right, top + 2, (Math.min(220, alpha + 45) << 24) | 0x007D827B);
        g.drawString(Minecraft.getInstance().font, "HOLLOW BETA // ARCHIVO 00", left + 14, top + 12, 0xFFE1DED5, false);
        g.drawCenteredString(Minecraft.getInstance().font, "¿RECUERDAS HABER ACEPTADO?", width / 2, top + 36, 0xFFD4D1C8);
        g.fill(left + 20, top + 62, left + 112, top + 84, (Math.min(210, alpha + 28) << 24) | 0x00242627);
        g.fill(right - 112, top + 62, right - 20, top + 84, (Math.min(210, alpha + 28) << 24) | 0x00242627);
        g.drawCenteredString(Minecraft.getInstance().font, "RECUERDO", left + 66, top + 69, 0xFFBDBBB2);
        g.drawCenteredString(Minecraft.getInstance().font, "NO SÉ", right - 66, top + 69, 0xFFBDBBB2);
    }

    private static void drawStatic(GuiGraphics g, int width, int height, int alpha) {
        int a = Mth.clamp(alpha, 0, 120);
        for (int i = 0; i < 34; i++) {
            int y = RANDOM.nextInt(Math.max(1, height)), x = RANDOM.nextInt(Math.max(1, width));
            int w = 4 + RANDOM.nextInt(Math.max(5, width / 4)), h = 1 + RANDOM.nextInt(3);
            int rgb = RANDOM.nextBoolean() ? 0x00D6D2C8 : 0x003B4048;
            g.fill(x, y, Math.min(width, x + w), Math.min(height, y + h), (a << 24) | rgb);
        }
    }

    private static void drawScanlines(GuiGraphics g, int width, int height, int alpha, int spacing) {
        int a = Mth.clamp(alpha, 0, 100);
        for (int y = pulse % spacing; y < height; y += spacing) g.fill(0, y, width, y + 1, (a << 24) | 0x001A1A1A);
    }

    private static void drawCorners(GuiGraphics g, int width, int height, int alpha) {
        int shade = Mth.clamp(alpha / 2, 0, 90) << 24;
        g.fill(0, 0, width, 12, shade); g.fill(0, height - 12, width, height, shade);
        g.fill(0, 0, 12, height, shade); g.fill(width - 12, 0, width, height, shade);
    }

    private static void drawEyes(GuiGraphics g, int width, int height, int alpha) {
        int color = (Mth.clamp(alpha, 0, 160) << 24) | 0x00B9A99A;
        int left = 24 + pulse % 3, right = width - 56 - pulse % 3, y = height / 3 + pulse % 5;
        g.fill(left, y, left + 18, y + 4, color); g.fill(left + 5, y - 4, left + 13, y + 8, color);
        g.fill(right, y + 12, right + 18, y + 16, color); g.fill(right + 5, y + 8, right + 13, y + 20, color);
    }

    private ClientExpansion() {}
}