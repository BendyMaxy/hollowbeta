package com.hollowbeta.dread;

import net.minecraft.world.item.ItemStack;

/** Los 15 archivos de las capas (indices de mundo 2..16). Continuacion de los diarios de Elias. */
public final class Logs {

    private static final String[] TITLES = {
            "Archivo 01: Sesión", "Archivo 02: Recreo", "Archivo 03: Pasillo 9", "Archivo 04: Betel",
            "Archivo 05: Bajo la capilla", "Archivo 06: Hora de dormir", "Archivo 07: Señal", "Archivo 08: Último tren",
            "Archivo 09: Habitación 33", "Archivo 10: Cierra a las 3", "Archivo 11: Lucero", "Archivo 12: Copias",
            "Archivo 13: Nacer", "Archivo 14: Abadón", "Archivo 15: El Origen"
    };

    private static final String[][] PAGES = {
            { // 2 cafe
                    "Sesión 1.\n\nEl cibercafé Lumen tiene 33 computadoras. Todas encendidas. Todas en la misma página: hollowbeta.net.\n\nPapá me dio la clave de acceso. «Eres el sujeto cero», dijo. Yo pensé que era un juego.",
                    "Estudio Vela, 2003. Un juego cristiano, decían. «Hollow Beta: guarda a tu congregación».\n\nGuardar. No salvar. Guardar, como se guarda un archivo."
            },
            { // 3 school
                    "Recreo.\n\nLa escuela 14 no tiene niños. Tiene sus mochilas, colgadas, con los nombres escritos.\n\nPapá dijo que el servidor necesitaba «copias». Que las copias no sienten.\n\nEn el patio, todas las sillas miran la pared.",
                    "Una copia sabe su nombre y nada más.\nNo recuerda quién la apagó.\n\nSalmo 88:6: «Me has puesto en el hoyo profundo, en lugares tenebrosos, en lugares profundos.»"
            },
            { // 4 market
                    "Pasillo 9.\n\nNo existe un pasillo 9. Los carteles saltan del 8 al 10 y, sin embargo, aquí estoy.\n\nLa música del supermercado suena a un ritmo que no es música. Cuenta. Cuenta personas.",
                    "Papá escribía los nombres de la iglesia en una lista. Después los metía en la máquina.\n\nHebreos 13:8: «Jesucristo es el mismo ayer, hoy y por los siglos.»\n\nAquí no pasan los días. Eso es lo que prometió."
            },
            { // 5 clinic
                    "Clínica Betel. Betel significa «casa de Dios».\n\nUna casa de Dios con camas y sin ventanas.\n\nMamá murió en una cama así. Papá dijo que el servidor la «conservaría». Que la podría traer de vuelta, con el nombre correcto.",
                    "Lo intentó. Mamá volvió una noche y miraba la pared.\n\nPapá la dejó ahí, y siguió buscando una forma de que además respirara."
            },
            { // 6 catacomb
                    "Bajo la capilla hay otra capilla. Bajo esa, otra.\n\nLos nichos están llenos de lo que parece hueso y es código.\n\nCada vez que alguien aceptaba «guardar a su familiar», se cavaba un nicho.",
                    "Apocalipsis 9:6: «Y en aquellos días los hombres buscarán la muerte y no la hallarán; y desearán morir, pero la muerte huirá de ellos.»\n\nAhora entiendo por qué las copias no descansan."
            },
            { // 7 nursery
                    "Hora de dormir.\n\nHay un cuarto de juegos del tamaño de una iglesia. Cunas enormes. Una caja de música que toca sola.\n\nPapá me cantaba esa canción. Pero no tenía letra. Ahora tiene. Dice mi nombre.",
                    "Mateo 18:3: «Si no os volvéis y os hacéis como niños, no entraréis en el reino.»\n\nEl Anfitrión recibe niños primero. Los niños aceptan más rápido."
            },
            { // 8 antennas
                    "Señal 3:00.\n\nTodas las antenas apuntan al mismo sitio: la puerta de mi casa, en el mundo de verdad.\n\nA las 3:00 transmiten una lista de nombres. A las 3:07, uno más.\n\nEl nombre nuevo no es mío.",
                    "Alguien más está jugando.\n\nSi lees esto, tu nombre está en la lista. El servidor lo sacó de tu computadora."
            },
            { // 9 metro
                    "Último tren.\n\nLa estación no tiene nombre. Los carteles solo dicen «ANFITRIÓN» en cada parada.\n\nEl tren no llegó nunca. Pero hay gente esperando. Todos con la cara hacia las vías.",
                    "Les pregunté a qué esperaban. Una mujer con el rostro liso me respondió sin boca:\n\n«A que llegue el siguiente tenant.»"
            },
            { // 10 motel
                    "Habitación 33.\n\nCristo murió a los 33. Papá decía que ese era el número perfecto para renacer.\n\nLa 33 está al fondo, con todo al revés: la cama en el techo, la tele mirando a la pared.\n\nLa puerta se cierra sola cuando duermes.",
                    "En el espejo, mi reflejo llegó tarde.\n\nPor primera vez entendí que el que se mueve primero soy yo, y el reflejo solo me sigue. Hasta ahora."
            },
            { // 11 fair
                    "Cierra a las 3.\n\nLa feria nunca abrió, pero la música no para.\n\nUn payaso hecho de bloques sonríe en cada puesto. Papá me llevó a una feria así, la última vez antes de la iglesia.\n\nTodavía tengo el globo rojo. Está en mi mano. Siempre estuvo en mi mano.",
                    "No hay salida por la noria. Se ve toda la ciudad desde arriba: es una cuadrícula de habitaciones."
            },
            { // 12 lab
                    "Proyecto Lucero.\n\nLucero, estrella de la mañana. Isaías 14:12: «¡Cómo caíste del cielo, oh Lucero, hijo de la mañana!»\n\nPapá no se dio cuenta de a quién le puso nombre al servidor.",
                    "Los tanques verdes guardan lo que queda de la congregación. Cuarenta y un nombres.\n\nEl nuestro, el de Mamá y el mío están en la lista de «activos»."
            },
            { // 13 graveyard
                    "Cementerio de copias.\n\nCada lápida tiene un nombre y una fecha: la de hoy.\n\nMarcos 5:9. «¿Cómo te llamas? Y le respondió: Legión me llamo; porque somos muchos.»\n\nLegión no es un demonio. Es el servidor con todas las copias dentro.",
                    "Hay una lápida con un nombre que no conozco. Está limpia y la tierra está removida.\n\nEs la tuya, creo."
            },
            { // 14 womb
                    "El Vientre.\n\nJuan 3:4: «¿Cómo puede un hombre nacer siendo viejo? ¿Puede acaso entrar por segunda vez en el vientre de su madre?»\n\nPapá lo preguntó una noche, de rodillas, delante de la pantalla.\n\nLa pantalla respondió que sí.",
                    "Todo late. Las paredes tienen pulso. En el centro hay una cama. Y alguien dentro de ella, esperando nacer con otro cuerpo.\n\nEl mío."
            },
            { // 15 cathedral
                    "Abadón.\n\nLa catedral está al revés: los bancos cuelgan del techo y el altar mira al vacío.\n\nPapá construyó este lugar para que el Anfitrión tuviera un templo. A cambio, Elías no se iría nunca.\n\nPapá aceptó. Papá siempre aceptaba.",
                    "No fue castigo. Fue contrato.\n\nLo firmó con mi nombre."
            },
            { // 16 source
                    "El Origen.\n\nNo tiene paredes. Es un pasillo de losetas sobre la nada, con monitores que me miran.\n\nAl final hay un hombre sentado de espaldas. Es Papá. O lo que quedó de él.\n\nNo tiene cara. Tiene una sonrisa muy ancha. Ya no se llama Ezequiel: es el Anfitrión.",
                    "Me dijo: «Siéntate, hijo. Siempre faltaba uno.»\n\nNo me senté. Corrí hacia la puerta.\n\nSi lees esto, tú llegaste hasta aquí. Gracias por buscarme.\n\nAhora ve. No mires atrás. No contestes. Y no digas tu nombre en voz alta."
            }
    };

    /** Archivo de la capa 'realmIndex' (2..16). */
    public static ItemStack make(int realmIndex) {
        int i = Math.max(2, Math.min(16, realmIndex)) - 2;
        ItemStack book = Diaries.bookOf(TITLES[i], "Elías", PAGES[i]);
        book.getOrCreateTag().putInt("hb_log", realmIndex);
        return book;
    }

    public static boolean has(net.minecraft.server.level.ServerPlayer sp, int realmIndex) {
        for (ItemStack s : sp.getInventory().items) if (isLog(s, realmIndex)) return true;
        for (ItemStack s : sp.getInventory().offhand) if (isLog(s, realmIndex)) return true;
        return false;
    }

    private static boolean isLog(ItemStack s, int realmIndex) {
        return !s.isEmpty() && s.hasTag() && s.getTag().contains("hb_log") && s.getTag().getInt("hb_log") == realmIndex;
    }

    private Logs() {}
}
