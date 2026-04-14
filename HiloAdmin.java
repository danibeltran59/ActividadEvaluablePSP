package ActividadEvaluable;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.IOException;

public class HiloAdmin extends Thread {
    private Servidor servidor;

    public HiloAdmin(Servidor servidor) {
        this.servidor = servidor;
    }

    @Override
    public void run() {
        BufferedReader teclado = new BufferedReader(new InputStreamReader(System.in));
        System.out.println("===== ADMINISTRADOR DEL SERVIDOR =====");
        System.out.println("Escribe START para iniciar la partida.");
        // MEJORA 2: Sistema Ready Check - todos deben estar listos antes de START

        try {
            String comando;
            while ((comando = teclado.readLine()) != null) {
                if (comando.equals("START")) {
                    // MEJORA 2: Sistema Ready Check - comprobar antes de iniciar
                    if (servidor.todosListos()) {
                        System.out.println("Todos listos. Iniciando partida...");
                        servidor.iniciarPartida();
                        break;
                    } else {
                        System.out.println("No todos los jugadores estan listos. Esperando...");
                    }
                } else {
                    System.out.println("Comando no reconocido. Escribe START.");
                }
            }
        } catch (IOException e) {
            System.err.println("Error en la consola del admin: " + e.getMessage());
        }
    }
}
