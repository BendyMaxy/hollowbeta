package com.hollowbeta.dread;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.StringTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/**
 * La historia: los diarios de Elias. Cada pagina cabe en el libro (max ~250 caracteres).
 * Cada diario lleva la etiqueta NBT "hb_diary" para que la puerta de hierro los reconozca.
 */
public final class Diaries {

    public static final String[] TITLES = {
            "Día 1: El disco de papá",
            "Día 3: La casa vacía",
            "Día 5: Un nombre",
            "Día 6: Legión",
            "Día 8: El altar",
            "Día ?: El último"
    };

    private static final String[][] PAGES = {
            { // 1
                    "Día 1.\n\nPapá murió en marzo. Hoy abrí su vieja computadora. Entre sus cosas, un mundo de Minecraft Beta 1.7.3 llamado «Génesis».\n\nNunca lo vi jugar. Era pastor. Decía que los juegos eran vanidad.",
                    "El mundo tardó mucho en cargar. No hay árboles ni cielo. Solo una habitación de madera, una mesa de trabajo y un cofre.\n\nMe sentí en casa. Como si alguien la hubiera dejado ordenada para mí.",
                    "En la pared, a lápiz, con su letra:\n\n«Y la tierra estaba desordenada y vacía, y las tinieblas estaban sobre la faz del abismo.»\n\nGénesis 1:2.\n\nPapá nunca escribía en las paredes."
            },
            { // 2
                    "Día 3.\n\nSalí de la habitación. Hay más. Pasillos, salas vacías, luces que zumban. Todo amarillo, todo igual.\n\nNo hay mobs. No hay día. Solo la niebla y mis pasos.",
                    "Mateo 12:44. El espíritu inmundo vuelve a la casa de donde salió y «la halla desocupada, barrida y adornada».\n\nPapá lo leía en los funerales.",
                    "Esta casa está barrida. Adornada. Vacía.\n\nNadie limpia así un lugar por nada.\n\nLo limpian para recibir a alguien."
            },
            { // 3
                    "Día 5.\n\nEl chat dijo: «Elías se unió a la partida».\n\nYo soy Elías. Yo ya estaba dentro.\n\nMe giré. Un jugador con mi piel, mi ropa, mi cara. Quieto. Sin nombre sobre la cabeza.",
                    "Mientras lo miraba no se movía.\nCuando parpadeaba, estaba más cerca.\n\nEscribió en el chat con mi nombre:\n\n<Elías> no cierres la puerta\n\nYo no escribí nada.",
                    "Lo golpeé y se deshizo como humo.\n\nEl chat: «Elías fue asesinado por Legión».\n\nSigo vivo. Lo comprobé tres veces. Pero algo de mí, esa noche, sí murió."
            },
            { // 4
                    "Día 6.\n\nUn cartel que yo no puse:\n\n«MI NOMBRE ES LEGIÓN, PORQUE SOMOS MUCHOS»\n\nMarcos 5:9. El endemoniado de Gerasa. Papá lo leyó una vez, en voz muy baja, y cerró el libro.",
                    "No es uno solo. Cada vez que alguien duerme con miedo, uno más aprende su cara y su nombre.\n\nUna casa vacía necesita inquilinos. Y los inquilinos necesitan un cuerpo.",
                    "Aprendí cuándo vienen: cuando el miedo sube. No la oscuridad: saber que alguien mira.\n\nSi dejas de temer, se aburren.\n\nNo puedo dejar de temer."
            },
            { // 5
                    "Día 8.\n\nEncontré una capilla. Bancos, un altar de obsidiana, un cofre.\n\nY una cruz. Al revés.\n\nYo no la construí. Pero recuerdo haberla visto levantarse mientras dormía.",
                    "Apocalipsis 9:11: el ángel del abismo se llama, en hebreo, Abadón. Destrucción.\n\nLo vi grabado en el suelo. Y en el chat, a las 3:00. Siempre a las 3:00.",
                    "Hay una puerta de hierro en una sala vacía. No abre.\n\nEn un cartel, una sola frase:\n\n«Sal cuando sepas quién eres.»\n\nNo sé quién soy desde el día 5."
            },
            { // 6
                    "No sé qué día es. Las fechas se borran.\n\nEl reloj de la computadora marca siempre las 3:00. A veces las 3:07.\n\nLlevo semanas aquí. O minutos. O llevo toda la vida.",
                    "Entendí la puerta. No pide llave. Pide memoria.\n\nLleva contigo cuatro de mis diarios y te reconocerá. Sabrá que alguien recuerda lo que pasó aquí. Entonces cederá.",
                    "Si lees esto, ya no escribo yo.\n\n«¿Dónde estás?» Génesis 3:9. Dios llamó a Adán, que se escondía.\n\nNo te escondas.\nPero tampoco respondas."
            }
    };

    /** Diario n (1..6). */
    public static ItemStack make(int n) {
        int i = Math.max(1, Math.min(6, n)) - 1;
        ItemStack book = bookOf(TITLES[i], "Elías", PAGES[i]);
        book.getOrCreateTag().putInt("hb_diary", i + 1);
        return book;
    }

    /** La ultima entrada: la firma TU nombre. Se entrega al cruzar la puerta. */
    public static ItemStack finalEntry(String playerName) {
        String[] pages = {
                "Día ?.\n\nSoy " + playerName + ".\nCreo.\n\nLa puerta cedió. Afuera esperaba la misma luz de siempre, y detrás de mí una casa barrida y adornada, con un lugar libre.",
                "Cuando duermas, alguien aprenderá tu nombre y tu cara.\n\nYa lo hizo.\n\nTe escribe desde dentro de tu mano: " + playerName + ", " + playerName + ", " + playerName + ".",
                "Son las 3:00.\n\nNo cierres los ojos.\n\nNo los cierres.\n\n(Hay alguien detrás de ti.)"
        };
        return bookOf("Última entrada", playerName, pages);
    }

    private static ItemStack bookOf(String title, String author, String[] pages) {
        ItemStack book = new ItemStack(Items.WRITTEN_BOOK);
        CompoundTag tag = book.getOrCreateTag();
        tag.putString("title", title);
        tag.putString("author", author);
        ListTag list = new ListTag();
        for (String p : pages) {
            list.add(StringTag.valueOf(Component.Serializer.toJson(Component.literal(p))));
        }
        tag.put("pages", list);
        return book;
    }

    private Diaries() {}
}
