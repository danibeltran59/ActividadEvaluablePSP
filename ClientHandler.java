package ActividadEvaluable;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class ClientHandler extends Thread {
    private Socket socket;
    private Servidor servidor;
    private PrintWriter out;
    private BufferedReader in;
    private Jugador jugador;

    public ClientHandler(Socket socket, Servidor servidor) {
        this.socket = socket;
        this.servidor = servidor;
    }

    @Override
    public void run() {
        try {
            out = new PrintWriter(socket.getOutputStream(), true);
            in = new BufferedReader(new InputStreamReader(socket.getInputStream()));

            String primerPaquete = in.readLine();

            if (primerPaquete != null) {
                String[] partes = primerPaquete.split(":");

                if (partes[0].equals("NICK")) {
                    String elNick;
                    if (partes.length >= 2) {
                        elNick = partes[1];
                    } else {
                        elNick = "Desconocido";
                    }

                    this.jugador = new Jugador(elNick);
                    servidor.agregarCliente(this);

                    String linea;
                    while ((linea = in.readLine()) != null) {
                        // Protocolo RESPUESTA|LETRA
                        if (linea.equals("RESPUESTA|A") || linea.equals("RESPUESTA|B") ||
                            linea.equals("RESPUESTA|C") || linea.equals("RESPUESTA|D")) {
                            jugador.setRespuestaActual(linea);
                        } else {
                            // Otros protocolos usan separador :
                            String[] lineaPartes = linea.split(":");

                            switch (lineaPartes[0]) {
                                // MEJORA 3: Chat de Sala - reenviar mensaje al servidor
                                case "CHAT":
                                    if (lineaPartes.length >= 2) {
                                        servidor.enviarChat(jugador.getNick(), lineaPartes[1]);
                                    }
                                    break;
                                // MEJORA 2: Sistema Ready Check - marcar jugador como listo
                                case "READY":
                                    jugador.setListo(true);
                                    servidor.enviarEstadoReady();
                                    servidor.enviarATodos("CHAT:SISTEMA:" + jugador.getNick() + " esta listo!");
                                    System.out.println(jugador.getNick() + " esta listo.");
                                    break;
                            }
                        }
                    }
                }
            }

        } catch (IOException e) {
            String nombreFallido = "Alguien";
            if (jugador != null) {
                nombreFallido = jugador.getNick();
            }
            System.err.println("El hilo de " + nombreFallido + " se cerro: " + e.getMessage());
        }

        if (jugador != null) {
            servidor.eliminarCliente(this);
        }
        try {
            socket.close();
        } catch (IOException e) {
            System.err.println("Error cerrando socket");
        }
    }

    public void enviarMensaje(String txt) {
        if (out != null) {
            out.println(txt);
        }
    }

    public void forzarDesconexion() {
        try {
            socket.close();
        } catch (IOException e) {
            System.err.println("Error al forzar desconexion");
        }
    }

    public Jugador getJugador() {
        return jugador;
    }
}
