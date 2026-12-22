# Hollow Beta (mod de terror para Minecraft Java 1.20.1, Forge 47.x)

Terror psicológico analógico con ambientación **Minecraft Beta**, lugares **liminales**, temática **bíblica/demoníaca** y una historia contada con diarios. No hay mobs que te persigan a lo bruto: el miedo viene de que algo **sabe cosas de ti**.

> Importante: este proyecto está escrito contra la API de Forge 1.20.1 (mapeos oficiales), pero **no pude compilarlo aquí** (sin acceso a internet para descargar Forge). Revisé la sintaxis, pero si al compilar sale algún error de símbolo, pásame el mensaje y lo corrijo.

## Cómo compilarlo

**Opción A (recomendada):**
1. Descarga el **MDK de Forge 1.20.1 (47.3.0)** desde files.minecraftforge.net y extráelo.
2. Borra del MDK la carpeta `src/` y copia encima la carpeta `src/` de este proyecto.
3. Reemplaza `gradle.properties` por el de este proyecto (pone `mod_id=hollowbeta`).
4. En la carpeta del MDK ejecuta `gradlew build` (necesitas Java 17). El `.jar` queda en `build/libs/`.
5. Mételo en `.minecraft/mods/` con Forge 1.20.1 instalado.

**Opción B:** usa esta carpeta tal cual copiando antes `gradlew`, `gradlew.bat` y la carpeta `gradle/` del MDK.

Para probar en desarrollo: `gradlew runClient`.

## Qué hace

### El miedo oculto ("dread")
Cada jugador tiene un nivel de miedo invisible (0-100). Sube con oscuridad, noche, cuevas y soledad; baja con luz del día y compañía. Cuanto más alto, más fuertes los sustos. Los primeros 10 minutos de un mundo no pasa nada (configurable). Entre las **3:00 y las 3:59 de tu hora real** los eventos son el doble de frecuentes.

### Sustos (ninguno hace daño, todos juegan con la mente)
- Sonidos solo para ti, a tu espalda: pasos que se acercan, puertas, cofres, campanas lejanas.
- Antorchas que desaparecen detrás de ti; puertas de madera que se abren o cierran solas.
- Chat falso: "**TuNombre** se unió a la partida" (estando solo), mensajes escritos con *tu propio nombre*, logros y muertes falsas ("TuNombre fue asesinado por Legión").
- Mensajes que usan tus datos del juego: tus coordenadas exactas, la distancia a tu cama, lo que llevas en la mano, tu vida, la hora real.
- Carteles con versículos y tu nombre que aparecen cerca y se esfuman solos a los 2 minutos.
- Cambia el título de la ventana del juego, hace saltar tu casilla de la hotbar, glitches de cinta VHS, pantallas falsas de "guardando mundo / conexión perdida".
- Susurros locales con el **nombre de usuario de tu PC** y tu sistema operativo (todo queda en tu pantalla, no se envía nada; desactivable con `useSystemInfo=false`).
- Parpadeos negros: cierras los ojos y al abrirlos algo está cerca.

### El Doble
Entidad con **tu propia skin**, un poco más alta. Quieto si lo miras; cuando apartas la vista, está más cerca. Si lo golpeas o lo miras mucho tiempo, se desvanece. Si te toca: pantalla negra y despiertas en la **Habitación 0**. Con `doubleIsLethal=true` te mata.

### La dimensión liminal (`hollowbeta:hollow`)
Cuadrícula infinita de habitaciones con paredes y puertas deterministas, estética Beta (lana, arenisca, tablones, cobblestone, obsidiana, lámparas de redstone): oficinas amarillas, salas con pilares, piscinas vacías, pasillos en H, capillas con **cruz invertida** y altar de obsidiana. Niebla cercana, sin música, cámara que se inclina, marca "PLAY ▶ / REC" de cinta y lámparas que parpadean o se apagan. No se pueden romper ni poner bloques (salvo en creativo).

**Cómo se entra:** dormir una noche entera con el miedo alto (a veces despiertas allí) o que El Doble te toque.

### La historia
Elías abrió el mundo "Génesis" de su padre pastor, ya fallecido, en un Beta 1.7.3. Encontró una casa "barrida y adornada" (Mateo 12:44) esperando inquilino. Seis diarios (cofres de la Habitación 0 y de las capillas) cuentan cómo **Legión** (Marcos 5:9) aprende nombres y caras. Hay una **puerta de hierro** en una sala vacía: solo cede si llevas contigo **4 diarios distintos**. Al salir recibes un último libro firmado con *tu* nombre... y algo te espera afuera.

## Comandos de prueba (OP)
- `/hollow enter` · `/hollow leave`
- `/hollow dread <0-100>` fija tu nivel de miedo
- `/hollow haunt <nombre>` lanza un susto concreto (autocompleta): `sound_behind`, `footsteps`, `fake_chat`, `sign`, `double`, `blink`, `false_screen`, `lamps`, etc.
- `/hollow diary <1-6>` te da un diario

## Configuración (`hollowbeta-common.toml`)
`enableHauntings`, `graceSeconds`, `intensityMultiplier`, `useSystemInfo`, `doubleCanAbduct`, `doubleIsLethal`, `sleepThreshold`.

## Notas
- No usa texturas propias: todo reutiliza assets de vanilla (el Doble usa tu skin).
- Mundos de Hollow ya generados se quedan con el diseño con el que se crearon.
- Pensado para jugar de noche, con auriculares y sin tapar la ventana de chat.

## Novedades 1.1.0
- Entidades nuevas: El Vigía (alto, reaparece detrás de ti), Ojos (brillan en la oscuridad), Sombras (siluetas negras con ojos blancos).
- 19 eventos nuevos (golpes, caja de música, silencio total, tormenta falsa, eclipse rojo, animales que te miran, cruz, antorchas rojas, nota, oscuridad, mareo, cambio de salas, objetos cambiados de lugar, giro de cámara...).
- 6 tipos de sala nuevos (biblioteca, salón de clases, sala de espera, sala enorme vacía, sala inundada, pozo) y 4 paletas nuevas.
- Segunda dimensión: El Campo (`/hollow field`). Su puerta de hierro te devuelve a la casa.
- Efectos "fuera del juego" OPCIONALES: solo con tu permiso (pantalla de pregunta la primera vez). Solo pueden crear txt en `hollowbeta/` dentro de la carpeta del juego y mostrar una notificación del sistema. Config: `externalEffects` (0 preguntar, 1 sí, 2 no).

## Novedades 1.2.0
- 8 imágenes de miedo (cinta dañada, rojo saturado) usadas en sustos a pantalla completa con estrobo, y fotogramas subliminales.
- Colores invertidos, inundación roja, efecto de cinta (post-procesado de vanilla), temblor de pantalla.
- Con permiso: ventanas pequeñas encima de todo (se cierran con un clic o solas), temblor de la ventana del juego y título distorsionado.
- Comandos nuevos de prueba: /hollow haunt jumpscare | subliminal | invert | redflood | window_swarm | window_shake

## Novedades 2.0.0
- Entidades remasterizadas con cuencas vacías, sonrisas torcidas y tics (movimientos bruscos): Vigía, Sombra y la nueva El Reptante (a cuatro patas, corre cuando no lo miras).
- "Te vi voltear": si giras la cámara de golpe tras un susto, el juego lo detecta y algo aparece justo donde miras.
- Parálisis temporal, latido continuo con el miedo alto, tics de cámara, ojos en los bordes de la pantalla.
- Con permiso: escaneo con datos locales de tu PC y pantalla completa de ~5 s (no cambia el fondo real). Config nueva: externalEffectsV2.
- Comandos de prueba: /hollow haunt crawler | paralysis | scan | takeover
- 2.1.0: "virus" falso a pantalla completa (`/hollow haunt virus`): solo animación, se cierra con un clic o a los 14 s.

## 3.0
- Historia completa: inicio, 17 mundos (Habitación 0, El Campo y 15 capas), final con créditos.
- En cada capa: busca el cofre con el archivo (altar de obsidiana) y usa la puerta de hierro.
- 7 criaturas nuevas que te arrastran a los mundos; texturas y modelos rehechos.
- Saturación real del juego por mundo (filtro propio), ventanas "virus" dentro del juego.
- Comandos: /hollow layer <1-15>, /hollow ending, /hollow intro, /hollow enter|field|leave, /hollow haunt <nombre>.
- Empieza en un mundo NUEVO.
