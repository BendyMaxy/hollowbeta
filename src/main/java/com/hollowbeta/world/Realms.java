package com.hollowbeta.world;

import com.hollowbeta.HollowBeta;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * Lista central de los 17 mundos del mod, en el orden de la historia:
 * 0 Habitacion 0 (hollow), 1 El Campo (field) y 15 capas nuevas (indices 2..16).
 * Cada capa nueva tiene un chunk con un ARCHIVO (cofre) y otro con la PUERTA de salida.
 */
public final class Realms {

    public record Realm(int index, String path, String title, String subtitle,
                        int logCx, int logCz, int doorCx, int doorCz) {
        public ResourceLocation id() {
            return new ResourceLocation(HollowBeta.MODID, path);
        }

        public ResourceKey<Level> key() {
            return ResourceKey.create(Registries.DIMENSION, id());
        }

        /** true para las 15 capas generadas por RealmGenerator (indices 2..16). */
        public boolean isGenerated() {
            return index >= 2;
        }

        /** Numero de capa para mostrar: 1..15 (las capas nuevas). */
        public int layer() {
            return index - 1;
        }
    }

    public static final int HOLLOW = 0;
    public static final int FIELD = 1;
    public static final int FIRST = 2;
    public static final int LAST = 16;

    public static final List<Realm> ALL = List.of(
            new Realm(0, "hollow", "Habitación 0", "Despierta.", -99, -99, 2, 0),
            new Realm(1, "field", "El Campo", "Afuera no es mejor.", -99, -99, 0, 0),
            new Realm(2, "cafe", "Cibercafé Lumen", "Sesión 1", 2, 1, -3, 2),
            new Realm(3, "school", "Escuela 14", "Recreo", -2, 2, 3, -2),
            new Realm(4, "market", "Supermercado Aurora", "Pasillo 9", 3, 0, -2, -3),
            new Realm(5, "clinic", "Clínica Betel", "Sala de espera", 0, -3, 3, 2),
            new Realm(6, "catacomb", "Catacumbas", "Bajo la capilla", -3, -1, 2, 3),
            new Realm(7, "nursery", "Cuarto de juegos", "Hora de dormir", 1, 3, -3, -2),
            new Realm(8, "antennas", "Campo de antenas", "Señal 3:00", -2, -2, 4, 1),
            new Realm(9, "metro", "Estación sin nombre", "Último tren", 3, -2, -4, 0),
            new Realm(10, "motel", "Motel Edén", "Habitación 33", -1, 3, 2, -4),
            new Realm(11, "fair", "Feria abandonada", "Cierra a las 3", 2, -3, -3, 3),
            new Realm(12, "lab", "Laboratorio Vela", "Proyecto Lucero", -3, 1, 3, 3),
            new Realm(13, "graveyard", "Cementerio de copias", "Legión", 4, -1, -2, 3),
            new Realm(14, "womb", "El Vientre", "Nacer otra vez", 0, 3, -4, -2),
            new Realm(15, "cathedral", "Catedral invertida", "Abadón", -2, -3, 3, 4),
            new Realm(16, "source", "El Origen", "Anfitrión", 0, 3, 0, 6)
    );

    public static Realm get(int index) {
        return ALL.get(Math.max(0, Math.min(LAST, index)));
    }

    /** El mundo de este jugador/nivel, o null si no es uno de los nuestros. */
    public static Realm byKey(ResourceKey<Level> key) {
        for (Realm r : ALL) {
            if (r.key() == key || r.key().equals(key)) return r;
        }
        return null;
    }

    public static boolean isOurs(ResourceKey<Level> key) {
        return byKey(key) != null;
    }

    /** Aparicion al entrar: centro del chunk (0,0). El Campo es la excepcion (ver HollowDim). */
    public static final double SPAWN_X = 8.5D;
    public static final double SPAWN_Y = 61.0D;
    public static final double SPAWN_Z = 8.5D;

    private Realms() {}
}
