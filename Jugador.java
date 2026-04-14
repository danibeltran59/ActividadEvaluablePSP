package ActividadEvaluable;

public class Jugador {
    private String nick;
    private int puntuacion;
    private String respuestaActual;
    // MEJORA 2: Sistema Ready Check - campo para saber si el jugador esta listo
    private boolean listo;

    public Jugador(String nick) {
        this.nick = nick;
        this.puntuacion = 0;
        this.respuestaActual = null;
        this.listo = false;
    }

    public String getNick() {
        return nick;
    }

    public void setNick(String nick) {
        this.nick = nick;
    }

    public int getPuntuacion() {
        return puntuacion;
    }

    public void incrementarPuntuacion() {
        this.puntuacion++;
    }

    public String getRespuestaActual() {
        return respuestaActual;
    }

    public void setRespuestaActual(String respuestaActual) {
        this.respuestaActual = respuestaActual;
    }

    public void resetRespuestaActual() {
        this.respuestaActual = null;
    }

    // MEJORA 2: Sistema Ready Check
    public boolean getListo() {
        return listo;
    }

    // MEJORA 2: Sistema Ready Check
    public void setListo(boolean listo) {
        this.listo = listo;
    }
}
