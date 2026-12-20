package com.hollowbeta.client;

import com.hollowbeta.Config;
import com.hollowbeta.network.HauntPacket;
import com.hollowbeta.world.HollowDim;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;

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
    public static int silenceTicks;
    public static int eclipseTicks;
    public static int eclipseTotal = 1;
    private static boolean asked;

    public static float intensity() {
        return displayIntensity;
    }

    /** true en cualquiera de las dos dimensiones del mod (la casa o el campo). */
    public static boolean inHollow() {
        Minecraft mc = Minecraft.getInstance();
        return mc.level != null && HollowDim.isOurs(mc.level.dimension());
    }

    public static boolean inField() {
        Minecraft mc = Minecraft.getInstance();
        return mc.level != null && mc.level.dimension() == HollowDim.FIELD;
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
            case HauntPacket.SILENCE -> silenceTicks = Math.max(silenceTicks, p.value);
            case HauntPacket.ECLIPSE -> {
                eclipseTicks = Math.max(eclipseTicks, p.value);
                eclipseTotal = Math.max(1, eclipseTicks);
            }
            case HauntPacket.FILE, HauntPacket.NOTIFY -> external(mc, p);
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

    /** Efectos "fuera del juego": SOLO si el jugador dijo que si (o se le pregunta primero). */
    private static void external(Minecraft mc, HauntPacket p) {
        int mode = Config.EXTERNAL_MODE.get();
        if (mode == 2) return;
        if (mode == 0) {
            if (!asked && mc.screen == null) {
                asked = true;
                mc.setScreen(new ConsentScreen(p));
            }
            return;
        }
        runExternal(mc, p);
    }

    public static void runExternal(Minecraft mc, HauntPacket p) {
        if (p.type == HauntPacket.FILE) {
            String made = ExternalEffects.writeFile(p.value, whoAmI(mc));
            if (made != null && mc.player != null) {
                mc.gui.getChat().addMessage(Component.literal("Algo escribió un archivo en tu carpeta del juego: " + made)
                        .withStyle(ChatFormatting.DARK_GRAY, ChatFormatting.ITALIC));
            }
        } else if (p.type == HauntPacket.NOTIFY) {
            ExternalEffects.notifyTray(p.value, whoAmI(mc));
        }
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
            silenceTicks = 0;
            eclipseTicks = 0;
            return;
        }
        displayIntensity += (targetIntensity - displayIntensity) * 0.05F;
        if (glitchTicks > 0) glitchTicks--;
        if (blackoutTicks > 0) blackoutTicks--;
        if (silenceTicks > 0) silenceTicks--;
        if (eclipseTicks > 0) eclipseTicks--;
        if (inHollow() && hollowTicks % 140 == 20 && silenceTicks <= 0) {
            mc.level.playLocalSound(mc.player.getX(), mc.player.getY(), mc.player.getZ(),
                    SoundEvents.BEACON_AMBIENT, SoundSource.AMBIENT, 0.35F, 0.5F, false);
        }
        if (inHollow()) hollowTicks++;
        else hollowTicks = 0;
        if (titleRestore > 0 && --titleRestore == 0) {
            mc.updateTitle();
        }
    }

    private ClientHaunt() {}
}
