package ActividadEvaluable;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.ArrayList;

public class Servidor {
    private int MAX_JUGADORES = 10;
    private int TIEMPO_ESPERA_RONDAS = 100;

    private ArrayList<ClientHandler> clientesActivos;
    private ArrayList<Pregunta> preguntas;
    private boolean juegoIniciado;

    public Servidor() {
        clientesActivos = new ArrayList<>();
        preguntas = new ArrayList<>();
        juegoIniciado = false;
        cargarPreguntas();
    }

    private void cargarPreguntas() {
        preguntas.add(new Pregunta("Cual es la capital de Francia", "Madrid", "Londres", "Paris", "Berlin", "RESPUESTA|C"));
        preguntas.add(new Pregunta("Cuantos bits tiene un byte", "4", "8", "16", "32", "RESPUESTA|B"));
        preguntas.add(new Pregunta("Que lenguaje usamos en Sockets", "C++", "Java", "Python", "JavaScript", "RESPUESTA|B"));
        preguntas.add(new Pregunta("Puerto del protocolo HTTPS", "80", "443", "8080", "22", "RESPUESTA|B"));
        preguntas.add(new Pregunta("Que capa OSI tiene el direccionamiento IP", "Fisica", "Enlace de Datos", "Red", "Transporte", "RESPUESTA|C"));
    }

    public static void main(String[] args) {
        Servidor servidor = new Servidor();
        servidor.iniciar();
    }

    public void iniciar() {
        HiloAdmin hiloAdmin = new HiloAdmin(this);
        hiloAdmin.start();

        try {
            ServerSocket serverSocket = new ServerSocket(5000);
            System.out.println("Servidor escuchando en puerto 5000.");

            while (true) {
                Socket socket = serverSocket.accept();
                System.out.println("Nuevo jugador conectado desde: " + socket.getInetAddress());
                ClientHandler handler = new ClientHandler(socket, this);
                handler.start();
            }
        } catch (IOException e) {
            System.err.println("Error en el servidor: " + e.getMessage());
        }
    }

    public void agregarCliente(ClientHandler cliente) {
        if (juegoIniciado) {
            cliente.enviarMensaje("ERROR:El juego ya empezo");
            cliente.forzarDesconexion();
            return;
        }
        if (clientesActivos.size() >= MAX_JUGADORES) {
            cliente.enviarMensaje("ERROR:Sala llena");
            cliente.forzarDesconexion();
            return;
        }
        clientesActivos.add(cliente);
        System.out.println("Jugador registrado: " + cliente.getJugador().getNick());

        // MEJORA 3: Chat de Sala - notificar al resto
        enviarATodos("CHAT:SISTEMA:" + cliente.getJugador().getNick() + " se ha unido a la sala.");
        // MEJORA 2: Sistema Ready Check - enviar estado actualizado
        enviarEstadoReady();
    }

    public void eliminarCliente(ClientHandler cliente) {
        clientesActivos.remove(cliente);
        if (!juegoIniciado && cliente.getJugador() != null) {
            // MEJORA 3: Chat de Sala - notificar desconexion
            enviarATodos("CHAT:SISTEMA:" + cliente.getJugador().getNick() + " ha abandonado la sala.");
            // MEJORA 2: Sistema Ready Check - actualizar estado
            enviarEstadoReady();
        }
    }

    // MEJORA 3: Chat de Sala - reenviar mensaje a todos
    public void enviarChat(String nick, String mensaje) {
        enviarATodos("CHAT:" + nick + ":" + mensaje);
    }

    // MEJORA 2: Sistema Ready Check - comprobar si todos estan listos
    public boolean todosListos() {
        if (clientesActivos.size() == 0) {
            return false;
        }
        for (int i = 0; i < clientesActivos.size(); i++) {
            if (!clientesActivos.get(i).getJugador().getListo()) {
                return false;
            }
        }
        return true;
    }

    // MEJORA 2: Sistema Ready Check - enviar conteo a todos los clientes
    public void enviarEstadoReady() {
        int listos = 0;
        for (int i = 0; i < clientesActivos.size(); i++) {
            if (clientesActivos.get(i).getJugador().getListo()) {
                listos++;
            }
        }
        enviarATodos("READYCOUNT:" + listos + ":" + clientesActivos.size());
    }

    public void iniciarPartida() {
        if (clientesActivos.size() == 0) {
            System.out.println("No hay jugadores conectados.");
            return;
        }
        // MEJORA 2: Sistema Ready Check - verificar antes de arrancar
        if (!todosListos()) {
            System.out.println("No todos los jugadores estan listos. Esperando...");
            return;
        }

        juegoIniciado = true;
        System.out.println("Iniciando trivia con " + clientesActivos.size() + " jugadores.");
        enviarATodos("INFO:Comienza la trivia!");

        for (int i = 0; i < preguntas.size(); i++) {
            Pregunta p = preguntas.get(i);
            enviarATodos(p.formatearAProtocolo());

            int ciclos = 0;
            boolean todosHanRespondido = false;

            while (ciclos < TIEMPO_ESPERA_RONDAS && !todosHanRespondido) {
                ciclos++;
                try {
                    Thread.sleep(100);
                } catch (InterruptedException e) {}

                todosHanRespondido = true;
                for (int j = 0; j < clientesActivos.size(); j++) {
                    if (clientesActivos.get(j).getJugador().getRespuestaActual() == null) {
                        todosHanRespondido = false;
                        break;
                    }
                }
            }

            String correcta = p.getRespuestaCorrecta();
            for (int k = 0; k < clientesActivos.size(); k++) {
                ClientHandler h = clientesActivos.get(k);
                Jugador j = h.getJugador();
                String respuesta = j.getRespuestaActual();

                if (respuesta != null && respuesta.equals(correcta)) {
                    j.incrementarPuntuacion();
                    h.enviarMensaje("INFO:Acierto! Sumas 1 punto.");
                } else {
                    h.enviarMensaje("INFO:Incorrecto o fuera de tiempo. Era " + correcta);
                }

                j.resetRespuestaActual();
            }

            generarRanking(false);

            try {
                Thread.sleep(2000);
            } catch (InterruptedException e) {}
        }

        generarRanking(true);
    }

    private void generarRanking(boolean esFinal) {
        if (esFinal) {
            enviarATodos("INFO:--- CALIFICACIONES FINALES ---");
            System.out.println("--- RANKING FINAL ---");
        } else {
            enviarATodos("INFO:--- Ranking actualizado ---");
        }

        for (int i = 0; i < clientesActivos.size() - 1; i++) {
            for (int j = 0; j < clientesActivos.size() - i - 1; j++) {
                if (clientesActivos.get(j).getJugador().getPuntuacion() < clientesActivos.get(j + 1).getJugador().getPuntuacion()) {
                    ClientHandler aux = clientesActivos.get(j);
                    clientesActivos.set(j, clientesActivos.get(j + 1));
                    clientesActivos.set(j + 1, aux);
                }
            }
        }

        int plaza = 1;
        for (int i = 0; i < clientesActivos.size(); i++) {
            Jugador p = clientesActivos.get(i).getJugador();
            enviarATodos("RANKING:" + plaza + ":" + p.getNick() + ":" + p.getPuntuacion());
            if (esFinal) {
                System.out.println("Puesto " + plaza + " -> " + p.getNick() + " (" + p.getPuntuacion() + " puntos)");
            }
            plaza++;
        }

        if (esFinal) {
            enviarATodos("INFO:Gracias por participar. Fin del juego.");
            System.out.println("Fin del juego.");
        }
    }

    public void enviarATodos(String mensaje) {
        for (int i = 0; i < clientesActivos.size(); i++) {
            clientesActivos.get(i).enviarMensaje(mensaje);
        }
    }
}
