package com.hollowbeta.client;

import com.hollowbeta.Config;
import com.hollowbeta.network.HauntPacket;
import com.hollowbeta.world.HollowDim;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

import java.time.LocalTime;
import java.util.Random;

/** Estado y efectos del lado cliente (solo se carga en el cliente). */
public final class ClientHaunt {
    public static final Random RAND = new Random();

    private static float targetIntensity;
    private static float displayIntensity;
    public static int glitchTicks;
    public static int blackoutTicks;
    private static int titleRestore;
    public static long hollowTicks;

    public static float intensity() {
        return displayIntensity;
    }

    public static boolean inHollow() {
        Minecraft mc = Minecraft.getInstance();
        return mc.level != null && mc.level.dimension() == HollowDim.LEVEL;
    }

    public static void handle(HauntPacket p) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        switch (p.type) {
            case HauntPacket.INTENSITY -> targetIntensity = p.value;
            case HauntPacket.GLITCH -> glitchTicks = Math.max(glitchTicks, p.value);
            case HauntPacket.BLACKOUT -> blackoutTicks = Math.max(blackoutTicks, p.value);
            case HauntPacket.FALSE_SCREEN -> {
                if (mc.screen == null) mc.setScreen(new FalseScreen(p.value));
            }
            case HauntPacket.WINDOW_TITLE -> {
                if (!p.text.isEmpty()) {
                    mc.getWindow().setTitle(p.text);
                    titleRestore = 240;
                }
            }
            case HauntPacket.WHISPER -> whisper(mc, p.value);
            default -> { }
        }
    }

    /** Nombre de usuario del sistema (solo local) o, si esta desactivado, el nick del jugador. */
    public static String whoAmI(Minecraft mc) {
        if (Config.USE_SYSTEM_INFO.get()) {
            String u = System.getProperty("user.name", "");
            if (u != null && !u.isBlank()) return u;
        }
        return mc.player != null ? mc.player.getName().getString() : "tu";
    }

    public static String osName() {
        if (Config.USE_SYSTEM_INFO.get()) {
            String os = System.getProperty("os.name", "");
            if (os != null && !os.isBlank()) return os;
        }
        return "computadora";
    }

    private static void whisper(Minecraft mc, int variant) {
        String name = mc.player.getName().getString();
        String who = whoAmI(mc);
        LocalTime t = LocalTime.now();
        String hm = String.format("%02d:%02d", t.getHour(), t.getMinute());
        String msg = switch (Math.floorMod(variant, 5)) {
            case 0 -> "Son las " + hm + ". Nadie despierto a esta hora es inocente.";
            case 1 -> "Hola, " + who + ".";
            case 2 -> "Tu ventana sigue abierta, " + who + ". Qué descuido.";
            case 3 -> "Dejaste la luz de tu cuarto encendida. Desde afuera se ve.";
            default -> "No es " + name + ". No es " + who + ". Tampoco soy yo.";
        };
        mc.gui.getChat().addMessage(Component.literal(msg).withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));
    }

    public static void tick() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null) {
            targetIntensity = 0;
            displayIntensity = 0;
            glitchTicks = 0;
            blackoutTicks = 0;
            hollowTicks = 0;
            return;
        }
        displayIntensity += (targetIntensity - displayIntensity) * 0.05F;
        if (glitchTicks > 0) glitchTicks--;
        if (blackoutTicks > 0) blackoutTicks--;
        if (inHollow()) hollowTicks++;
        else hollowTicks = 0;
        if (titleRestore > 0 && --titleRestore == 0) {
            mc.updateTitle();
        }
    }

    private ClientHaunt() {}
}
