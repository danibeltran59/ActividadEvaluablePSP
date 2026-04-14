package ActividadEvaluable;

import java.io.BufferedReader;
import java.io.IOException;
import javax.swing.SwingUtilities;

// MEJORA 1: Interfaz Swing Gamer - hilo que actualiza la interfaz con invokeLater
public class ClienteReceptor extends Thread {
    private BufferedReader inStream;
    private Cliente cliente;

    public ClienteReceptor(BufferedReader inStream, Cliente cliente) {
        this.inStream = inStream;
        this.cliente = cliente;
    }

    @Override
    public void run() {
        try {
            String mensaje;
            while ((mensaje = inStream.readLine()) != null) {
                // MEJORA 1: Interfaz Swing Gamer - usar invokeLater para actualizar la GUI
                final String paquete = mensaje;
                SwingUtilities.invokeLater(new Runnable() {
                    public void run() {
                        procesarMensaje(paquete);
                    }
                });
            }
        } catch (IOException e) {
            SwingUtilities.invokeLater(new Runnable() {
                public void run() {
                    cliente.agregarTexto("> Conexion con el servidor cerrada.");
                }
            });
        }
    }

    // Interpretar los mensajes del servidor y mostrarlos en la terminal grafica
    private void procesarMensaje(String paquete) {
        String[] partes = paquete.split(":");

        switch (partes[0]) {
            case "INFO":
                if (partes.length >= 2) {
                    cliente.agregarTexto("> " + partes[1]);
                }
                break;

            case "ERROR":
                if (partes.length >= 2) {
                    cliente.agregarTexto("[ERROR] " + partes[1]);
                }
                break;

            case "PREGUNTA":
                if (partes.length >= 6) {
                    cliente.agregarTexto("");
                    cliente.agregarTexto(">>> " + partes[1] + " <<<");
                    cliente.agregarTexto("  a) " + partes[2]);
                    cliente.agregarTexto("  b) " + partes[3]);
                    cliente.agregarTexto("  c) " + partes[4]);
                    cliente.agregarTexto("  d) " + partes[5]);
                    cliente.agregarTexto("Selecciona tu respuesta:");
                    // MEJORA 1: Interfaz Swing Gamer - habilitar botones cuando llega pregunta
                    cliente.habilitarRespuestas(true);
                }
                break;

            case "RANKING":
                if (partes.length >= 4) {
                    cliente.agregarTexto("  #" + partes[1] + " " + partes[2] + " - " + partes[3] + " pts");
                }
                break;

            // MEJORA 3: Chat de Sala - mostrar mensajes de chat
            case "CHAT":
                if (partes.length >= 3) {
                    cliente.agregarTexto("[" + partes[1] + "]: " + partes[2]);
                }
                break;

            // MEJORA 2: Sistema Ready Check - mostrar estado de jugadores listos
            case "READYCOUNT":
                if (partes.length >= 3) {
                    cliente.agregarTexto("> Jugadores listos: " + partes[1] + "/" + partes[2]);
                }
                break;

            default:
                cliente.agregarTexto(paquete);
                break;
        }
    }
}
