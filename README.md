# Trivia en Red - Sockets en Java

Aplicación cliente-servidor en Java que permite jugar a una trivia en tiempo real entre varios alumnos conectados en la misma red local.

**Asignatura:** PSP - Programación de Servicios y Procesos  
**Curso:** 2º DAM  
**Práctica:** 1.2 - Actividad Evaluable

---

## Reglas del juego

- El servidor admite hasta **10 jugadores** simultáneos.
- Cada jugador se identifica con un **nick** al conectarse.
- El juego consta de **5 preguntas** tipo test.
- Cada pregunta tiene **4 opciones** de respuesta: A, B, C o D.
- Todos los jugadores reciben las preguntas **al mismo tiempo**.
- Cada jugador envía una **única respuesta** por pregunta.
- Solo se consideran válidas las respuestas dentro del **tiempo establecido**.
- Cada respuesta correcta suma **1 punto**.
- Las respuestas incorrectas o fuera de tiempo **no suman puntos**.

---

## Estructura del proyecto

El proyecto está compuesto por **7 clases**, cada una en su propio archivo:

| Clase | Descripción |
|---|---|
| `Servidor.java` | Núcleo del servidor. Gestiona conexiones, preguntas y lógica de juego. |
| `ClientHandler.java` | Hilo que gestiona la comunicación individual con cada jugador. |
| `HiloAdmin.java` | Hilo que escucha el comando `START` en la consola del servidor. |
| `Jugador.java` | Clase modelo que encapsula el estado de cada participante. |
| `Pregunta.java` | Clase modelo para las preguntas de la trivia. |
| `Cliente.java` | Programa cliente con interfaz gráfica Swing. |
| `ClienteReceptor.java` | Hilo que recibe mensajes del servidor y actualiza la interfaz. |

---

## Protocolo de comunicación

La comunicación entre cliente y servidor se realiza mediante cadenas de texto con separadores `:` y `|`.

### Cliente → Servidor

| Mensaje | Descripción |
|---|---|
| `NICK:nombre` | Identificación del jugador |
| `RESPUESTA\|LETRA` | Respuesta a una pregunta (A, B, C o D) |
| `READY` | El jugador confirma que está listo |
| `CHAT:mensaje` | Mensaje de chat en la sala |

### Servidor → Cliente

| Mensaje | Descripción |
|---|---|
| `PREGUNTA:enunciado:a:b:c:d` | Pregunta con sus 4 opciones |
| `INFO:mensaje` | Mensaje informativo (acierto, error, inicio, fin) |
| `RANKING:posicion:nick:puntos` | Clasificación tras cada ronda |
| `ERROR:mensaje` | Error (sala llena, juego ya iniciado) |
| `CHAT:nick:mensaje` | Mensaje de chat de un jugador |
| `READYCOUNT:listos:total` | Estado del ready check |

---

## Tecnologías utilizadas

- **Java SE** (sin librerías externas)
- `java.net.Socket` / `java.net.ServerSocket`
- `java.io.BufferedReader` / `java.io.PrintWriter`
- `java.util.ArrayList`
- `javax.swing` (interfaz gráfica)
- Concurrencia con `Thread`

---

## Cómo ejecutar

### Requisitos

- Java JDK 17 o superior instalado.
- Todos los equipos deben estar en la **misma red local**.

### 1. Compilar

```bash
cd src
javac ActividadEvaluable/*.java
```

### 2. Iniciar el servidor

```bash
java ActividadEvaluable.Servidor
```

El servidor quedará escuchando en el **puerto 5000** y mostrará la consola del administrador.

### 3. Conectar clientes

Desde cada equipo de la red local, ejecutar:

```bash
java ActividadEvaluable.Cliente
```

Se abrirá un diálogo pidiendo el nick y a continuación la ventana gráfica del juego.

> **Nota:** Si se ejecuta en el mismo equipo que el servidor, la conexión es a `localhost`. Para conectarse desde otro equipo, hay que cambiar `"localhost"` por la IP del servidor en `Cliente.java`.

### 4. Iniciar la partida

1. Cada jugador pulsa el botón **"LISTO PARA COMBATE"** en su ventana.
2. Cuando todos estén listos, el administrador escribe `START` en la consola del servidor.
3. Las preguntas se envían automáticamente a todos los jugadores.

---

## Mejoras implementadas (+2 puntos)

### Mejora 1: Interfaz Swing con temática Gamer

Interfaz gráfica con estética de terminal retro:
- Fondo negro con texto verde neón.
- Fuente `Monospaced` para simular una terminal.
- Botones estilizados con colores personalizados.
- `JTextArea` no editable como pantalla de terminal.
- Hilo secundario que actualiza la GUI con `SwingUtilities.invokeLater()`.

### Mejora 2: Ready Check (Sala de Espera)

Sistema de confirmación antes de iniciar:
- Cada jugador debe pulsar **"LISTO PARA COMBATE"** antes de jugar.
- El servidor muestra el conteo de jugadores listos (`READYCOUNT`).
- El administrador **no puede iniciar** (`START`) hasta que todos confirmen.

### Mejora 3: Chat de Sala

Sistema de chat por broadcast:
- Los jugadores pueden escribir mensajes en el campo de texto y pulsar **"TRANSMITIR"**.
- El servidor reenvía los mensajes a todos los jugadores conectados.
- Se notifica automáticamente cuando un jugador se une o abandona la sala.

---

## Funcionamiento resumido

```
1. El servidor se inicia y queda a la espera de conexiones.
2. Los clientes se conectan y envían su nick.
3. Los jugadores chatean y confirman que están listos.
4. El administrador escribe START cuando todos están preparados.
5. El servidor envía las 5 preguntas una a una.
6. Cada jugador responde pulsando A, B, C o D.
7. Tras cada pregunta se muestra el ranking actualizado.
8. Al finalizar se muestra la clasificación final con el ganador.
```
