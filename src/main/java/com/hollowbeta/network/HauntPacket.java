package com.hollowbeta.network;

import com.hollowbeta.client.ClientHaunt;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

/** Paquete servidor -> cliente con todos los efectos "en pantalla" del terror. */
public class HauntPacket {
    public static final int INTENSITY = 0;     // value = 0..100
    public static final int GLITCH = 1;        // value = ticks de glitch analogico
    public static final int FALSE_SCREEN = 2;  // value = variante de pantalla falsa
    public static final int WINDOW_TITLE = 3;  // text = titulo de la ventana
    public static final int WHISPER = 4;       // value = variante de susurro local
    public static final int BLACKOUT = 6;      // value = ticks de pantalla negra
    public static final int FILE = 7;          // value = variante de archivo (solo si el jugador acepto)
    public static final int NOTIFY = 8;        // value = variante de notificacion del sistema
    public static final int SILENCE = 9;       // value = ticks de silencio total
    public static final int ECLIPSE = 10;      // value = ticks de eclipse rojo
    public static final int JUMPSCARE = 11;    // value = imagen (0..7)
    public static final int SUBLIMINAL = 12;   // value = imagen, 2-3 ticks
    public static final int INVERT = 13;       // value = ticks con colores invertidos
    public static final int REDFLOOD = 14;     // value = ticks de saturacion roja
    public static final int SWARM = 15;        // ventanas del sistema (solo con permiso)
    public static final int SCAN = 17;         // "escaneo" con datos locales (solo con permiso)
    public static final int TAKEOVER = 18;     // pantalla completa temporal (solo con permiso)
    public static final int VIRUS = 19;        // "virus" falso a pantalla completa (solo con permiso)
    public static final int INTRO = 20;        // tarjeta de arranque (text = nombre del jugador)
    public static final int ENDING = 21;       // creditos finales (text = nombre del jugador)
    public static final int SHAKE = 16;        // temblor de la ventana del juego (solo con permiso)

    public final int type;
    public final int value;
    public final String text;

    public HauntPacket(int type, int value, String text) {
        this.type = type;
        this.value = value;
        this.text = text == null ? "" : text;
    }

    public void encode(FriendlyByteBuf buf) {
        buf.writeVarInt(type);
        buf.writeInt(value);
        buf.writeUtf(text, 256);
    }

    public static HauntPacket decode(FriendlyByteBuf buf) {
        return new HauntPacket(buf.readVarInt(), buf.readInt(), buf.readUtf(256));
    }

    public static void handle(HauntPacket msg, Supplier<NetworkEvent.Context> ctx) {
        ctx.get().enqueueWork(() ->
                DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ClientHaunt.handle(msg)));
        ctx.get().setPacketHandled(true);
    }
}
