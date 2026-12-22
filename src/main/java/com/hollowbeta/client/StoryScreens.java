package com.hollowbeta.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Pantallas de la historia: tarjeta de arranque (inicio) y creditos (final). */
public final class StoryScreens {

    /** Inicio: un "arranque" de programa viejo que escribe letra por letra. */
    public static class Intro extends Screen {
        private final String name;
        private int ticks;

        public Intro(String name) {
            super(Component.empty());
            this.name = name;
        }

        private String[] lines() {
            return new String[]{
                    "HOLLOW BETA  build 0.3.7  (c) Estudio Vela 2003",
                    "Cargando archivo de sesion... recuperado.",
                    "Buscando sujeto... ",
                    "Sujeto encontrado: " + name,
                    "",
                    "Si estas leyendo esto, el servidor ya te vio.",
                    "No hace falta que tengas miedo todavia.",
                    "",
                    "Elias lo intento. Fallo. Ahora te toca a ti.",
                    "",
                    "CAPITULO 0: La casa vacia",
                    "",
                    "no mires hacia abajo"
            };
        }

        @Override
        public void tick() {
            ticks++;
            if (ticks > 20 * 17) onClose();
        }

        @Override
        public boolean shouldCloseOnEsc() {
            return ticks > 40;
        }

        @Override
        public boolean isPauseScreen() {
            return false;
        }

        @Override
        public void render(GuiGraphics g, int mx, int my, float pt) {
            g.fill(0, 0, this.width, this.height, 0xFF020202);
            int chars = (int) ((ticks + pt) * 1.6F);
            int y = this.height / 2 - 70;
            for (String l : lines()) {
                int take = Math.min(l.length(), Math.max(0, chars));
                chars -= l.length() + 6;
                if (take <= 0) break;
                boolean red = l.startsWith("CAPITULO") || l.startsWith("no mires");
                int jx = (ticks % 37 == 0) ? 3 : 0;
                g.drawString(this.font, l.substring(0, take), this.width / 2 - 150 + jx, y, red ? 0xFFCC1111 : 0xFF33FF66, false);
                y += 12;
            }
            if ((ticks / 10) % 2 == 0) g.drawString(this.font, "_", this.width / 2 - 150, y, 0xFF33FF66, false);
        }
    }

    /** Final: creditos que suben sobre negro, con temblor de cinta. */
    public static class Credits extends Screen {
        private final String name;
        private int ticks;
        private String[] text;

        public Credits(String name) {
            super(Component.empty());
            this.name = name;
        }

        private String[] build() {
            return new String[]{
                    "#HOLLOW BETA", "Un juego de Estudio Vela (2003)", "Version recuperada", "", "",
                    "#SUJETO CERO", "Elias Vega", "",
                    "#EL ANFITRION", "Ezequiel Vega (ya no responde a ese nombre)", "",
                    "#LEGION", "Cuarenta y un nombres", "",
                    "#SUJETO UNO", name, "",
                    "#LAS CAPAS", "Cibercafe Lumen", "Escuela 14", "Supermercado Aurora", "Clinica Betel", "Catacumbas",
                    "Cuarto de juegos", "Campo de antenas", "Estacion sin nombre", "Motel Eden", "Feria abandonada",
                    "Laboratorio Vela", "Cementerio de copias", "El Vientre", "Catedral invertida", "El Origen", "",
                    "#ENTIDADES", "El Vigia", "Los Ojos", "La Sombra", "El Reptante", "El Doble", "El Anfitrion",
                    "El Pequeno", "Los Cantores", "La Novia", "Las Manos", "El Predicador", "La Pantalla", "",
                    "#BASADO EN", "Genesis 1:2", "Marcos 5:9", "Apocalipsis 9:11", "Isaias 14:12", "",
                    "#AGRADECIMIENTOS", "A quien jugo hasta el final", "A quien cerro la ventana", "",
                    "Gracias por jugar, " + name + ".", "",
                    "Elias esta libre.", "El servidor sigue encendido.", "",
                    "Sujeto 1: " + name + "  -  en linea.", "", "", "FIN"
            };
        }

        @Override
        protected void init() {
            this.text = build();
        }

        @Override
        public void tick() {
            ticks++;
            if (ticks > 20 * 60) onClose();
        }

        @Override
        public boolean shouldCloseOnEsc() {
            return ticks > 100;
        }

        @Override
        public boolean isPauseScreen() {
            return false;
        }

        @Override
        public void render(GuiGraphics g, int mx, int my, float pt) {
            g.fill(0, 0, this.width, this.height, 0xFF010101);
            if (text == null) text = build();
            float t = ticks + pt;
            float base = this.height - t * 0.9F;
            for (int i = 0; i < text.length; i++) {
                float y = base + i * 13;
                if (y < -12 || y > this.height) continue;
                String l = text[i];
                boolean head = l.startsWith("#");
                if (head) l = l.substring(1);
                int jitter = (int) (Math.sin(t * 0.7F + i) * (head ? 1.5F : 0.8F));
                int color = head ? 0xFFD83A3A : (l.equals("FIN") ? 0xFFFFFFFF : 0xFFC8C8B8);
                g.drawCenteredString(this.font, l, this.width / 2 + jitter, (int) y, color);
            }
        }
    }

    private StoryScreens() {}
}
