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
    public static int scareImg = -1;
    public static int scareTicks;
    public static int scareTotal = 1;
    public static int invertTicks;
    public static int redFloodTicks;
    private static int shakeTicks;
    private static int shakeX;
    private static int shakeY;
    private static String activeEffect = "";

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
            case HauntPacket.FILE, HauntPacket.NOTIFY, HauntPacket.SWARM, HauntPacket.SHAKE,
                 HauntPacket.SCAN, HauntPacket.TAKEOVER, HauntPacket.VIRUS -> external(mc, p);
            case HauntPacket.JUMPSCARE -> {
                scareImg = Math.floorMod(p.value, 8);
                scareTotal = 26;
                scareTicks = 26;
                mc.getSoundManager().play(net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(
                        SoundEvents.ENDERMAN_SCREAM, 0.4F + RAND.nextFloat() * 0.3F, 1.0F));
            }
            case HauntPacket.SUBLIMINAL -> {
                scareImg = Math.floorMod(p.value, 8);
                scareTotal = 3;
                scareTicks = 3;
            }
            case HauntPacket.INTRO -> {
                if (mc.screen == null) mc.setScreen(new StoryScreens.Intro(p.text));
            }
            case HauntPacket.ENDING -> mc.setScreen(new StoryScreens.Credits(p.text));
            case HauntPacket.INVERT -> invertTicks = Math.max(invertTicks, p.value);
            case HauntPacket.REDFLOOD -> redFloodTicks = Math.max(redFloodTicks, p.value);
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
        } else if (p.type == HauntPacket.SWARM) {
            ExternalEffects.swarm(p.value, whoAmI(mc));
        } else if (p.type == HauntPacket.SHAKE) {
            startShake(mc, p.value);
        } else if (p.type == HauntPacket.SCAN) {
            ExternalEffects.scan(whoAmI(mc), LocalInfo.lines(mc));
        } else if (p.type == HauntPacket.VIRUS) {
            ExternalEffects.fakeVirus(whoAmI(mc));
        } else if (p.type == HauntPacket.TAKEOVER) {
            ExternalEffects.takeover(p.value, whoAmI(mc));
        }
    }

    private static void startShake(Minecraft mc, int ticks) {
        try {
            if (mc.getWindow().isFullscreen() || shakeTicks > 0) return;
            long w = mc.getWindow().getWindow();
            int[] x = new int[1];
            int[] y = new int[1];
            org.lwjgl.glfw.GLFW.glfwGetWindowPos(w, x, y);
            shakeX = x[0];
            shakeY = y[0];
            shakeTicks = ticks;
        } catch (Throwable ignored) {
            shakeTicks = 0;
        }
    }

    private static void tickShake(Minecraft mc) {
        if (shakeTicks <= 0) return;
        shakeTicks--;
        try {
            long w = mc.getWindow().getWindow();
            if (shakeTicks == 0) {
                org.lwjgl.glfw.GLFW.glfwSetWindowPos(w, shakeX, shakeY);
                mc.updateTitle();
            } else {
                int a = Math.min(14, shakeTicks / 2 + 3);
                org.lwjgl.glfw.GLFW.glfwSetWindowPos(w, shakeX + RAND.nextInt(a * 2 + 1) - a, shakeY + RAND.nextInt(a * 2 + 1) - a);
                if (shakeTicks % 6 == 0) mc.getWindow().setTitle("M\u0336i\u0336n\u0336e\u0336c\u0336r\u0336a\u0336f\u0336t\u0336 " + RAND.nextInt(999));
            }
        } catch (Throwable ignored) {
            shakeTicks = 0;
        }
    }

    /** Efectos de pantalla de vanilla (post-procesado) para el aspecto de cinta danada. */
    private static String gradeFor(Minecraft mc) {
        com.hollowbeta.world.Realms.Realm r = mc.level == null ? null : com.hollowbeta.world.Realms.byKey(mc.level.dimension());
        boolean strong = redFloodTicks > 0 || intensity() > 75.0F;
        if (r != null) return "hollowbeta:shaders/post/grade_" + r.index() + (strong ? "b" : "a") + ".json";
        if (intensity() > 70.0F) return "hollowbeta:shaders/post/grade_ow2.json";
        if (intensity() > 35.0F) return "hollowbeta:shaders/post/grade_ow1.json";
        return "";
    }

    /** Saturacion real del juego: un filtro propio que cambia los colores de toda la imagen segun el mundo. */
    private static void updatePostEffect(Minecraft mc) {
        String want = invertTicks > 0 ? "minecraft:shaders/post/invert.json" : gradeFor(mc);
        if (want.equals(activeEffect)) return;
        try {
            if (want.isEmpty()) {
                if (!activeEffect.isEmpty()) mc.gameRenderer.shutdownEffect();
            } else {
                mc.gameRenderer.loadEffect(new net.minecraft.resources.ResourceLocation(want));
            }
            activeEffect = want;
        } catch (Throwable ex) {
            activeEffect = want; // no reintentar cada tick
        }
    }

    private static Double savedGamma;

    /** Cambia el brillo del juego dentro de los mundos del mod y lo devuelve al salir. */
    private static void gammaTick(Minecraft mc) {
        try {
            boolean want = mc.level != null && inHollow();
            if (want && savedGamma == null) {
                savedGamma = mc.options.gamma().get();
                mc.options.gamma().set(0.0D);
            } else if (!want && savedGamma != null) {
                mc.options.gamma().set(savedGamma);
                savedGamma = null;
            }
        } catch (Throwable ignored) {
            savedGamma = null;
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
        gammaTick(mc);
        if (mc.level == null || mc.player == null) {
            targetIntensity = 0;
            displayIntensity = 0;
            glitchTicks = 0;
            blackoutTicks = 0;
            hollowTicks = 0;
            silenceTicks = 0;
            eclipseTicks = 0;
            scareTicks = 0;
            invertTicks = 0;
            redFloodTicks = 0;
            activeEffect = "";
            return;
        }
        displayIntensity += (targetIntensity - displayIntensity) * 0.05F;
        if (glitchTicks > 0) glitchTicks--;
        if (blackoutTicks > 0) blackoutTicks--;
        if (silenceTicks > 0) silenceTicks--;
        if (eclipseTicks > 0) eclipseTicks--;
        if (scareTicks > 0) scareTicks--;
        if (invertTicks > 0) invertTicks--;
        if (redFloodTicks > 0) redFloodTicks--;
        tickShake(mc);
        if (mc.screen == null) updatePostEffect(mc);
        if (inHollow() && hollowTicks % 140 == 20 && silenceTicks <= 0) {
            mc.level.playLocalSound(mc.player.getX(), mc.player.getY(), mc.player.getZ(),
                    SoundEvents.BEACON_AMBIENT, SoundSource.AMBIENT, 0.35F, 0.5F, false);
        }
        float hb = inHollow() ? Math.max(displayIntensity, 55.0F) : displayIntensity;
        if (hb > 68.0F && silenceTicks <= 0) {
            int period = (int) Math.max(14.0F, 52.0F - (hb - 68.0F) * 1.2F);
            if (mc.player.tickCount % period == 0) {
                mc.level.playLocalSound(mc.player.getX(), mc.player.getY(), mc.player.getZ(),
                        SoundEvents.WARDEN_HEARTBEAT, SoundSource.AMBIENT, 0.55F, 0.95F, false);
            }
        }
        if (inHollow()) hollowTicks++;
        else hollowTicks = 0;
        if (titleRestore > 0 && --titleRestore == 0) {
            mc.updateTitle();
        }
    }

    private ClientHaunt() {}
}
