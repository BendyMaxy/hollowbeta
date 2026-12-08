# Hollow Beta 2.0.0

Mod de terror psicológico para **Minecraft Java 1.20.1 + Forge 47.3.0**. Hollow Beta 2.0 reúne el contenido original y la expansión en **un solo mod, con el mismo modid: `hollowbeta`**.

La idea sigue siendo el horror atmosférico de Minecraft Beta: el mundo no necesita perseguirte constantemente; basta con que algo parezca recordar cosas que tú no has hecho.

## Contenido original conservado

- Sistema de miedo oculto (0-100), que responde a oscuridad, noche y soledad.
- 19 sucesos originales: sonidos a la espalda, pasos, puertas, carteles, chat falso, glitches y más.
- El Doble, que toma la apariencia del jugador local y altera la exploración.
- La dimensión original `hollowbeta:hollow`, sus habitaciones, capillas, diarios y puerta.
- Comandos originales bajo `/hollow`.

## Novedades de 2.0.0

- Tres nuevas presencias: **El Vigía**, **Los Ojos** y **Legión**, cada una con textura y modelo propios.
- 16 fenómenos visuales nuevos: avisos ficticios dentro del HUD, estática, líneas VHS, reflejos, falsas pantallas de conexión, mensajes, oscurecimiento y distorsión atmosférica.
- Segunda dimensión: **El Campo** (`hollowbeta:the_field`).
- Seis lugares construidos en El Campo: capilla, huerto, círculo de monolitos, estación, archivo y casa vacía.
- Apariciones a distancia y comportamiento específico para cada presencia.
- Configuración independiente en `hollowbeta-expansion-common.toml`.

## Probarlo

Con trucos/OP:

- `/hollow enter` y `/hollow leave`: dimensión original.
- `/hollow dread <0-100>`: fija el miedo original.
- `/hollow haunt <nombre>`: ejecuta un susto original.
- `/hollow diary <1-6>`: entrega un diario.
- `/hollowexpansion field`: entra en El Campo.
- `/hollowexpansion return`: vuelve al Overworld.
- `/hollowexpansion test <0-15>`: prueba uno de los 16 efectos nuevos.

## Privacidad y efectos externos

Los falsos avisos, errores, pantallas y mensajes se dibujan **dentro de la ventana de Minecraft**. El mod no controla Windows, no dibuja sobre el escritorio, no lee documentos personales y no transmite datos a servicios externos. La opción original `useSystemInfo` ahora viene desactivada por defecto.

## Compilar

El repositorio incluye GitHub Actions. Cada push a la rama principal o de desarrollo ejecuta `gradle build` con Java 17 y adjunta el JAR como artifact `hollowbeta-jar`. Requiere Minecraft 1.20.1 y Forge 47.x.
