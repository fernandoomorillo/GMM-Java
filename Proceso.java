package modulo7;

public class Proceso {
    String id;
    int llegada;
    int rafaga;
    int prioridad;
    int restante;
    int finalizacion;
    int primeraEjecucion;

    public Proceso(String id, int llegada, int rafaga, int prioridad) {
        if (id == null || id.trim().isEmpty()) {
            throw new IllegalArgumentException("El identificador no puede estar vacio.");
        }
        if (llegada < 0) {
            throw new IllegalArgumentException("El tiempo de llegada no puede ser negativo.");
        }
        if (rafaga <= 0) {
            throw new IllegalArgumentException("La rafaga debe ser mayor que cero.");
        }
        if (prioridad <= 0) {
            throw new IllegalArgumentException("La prioridad debe ser mayor que cero.");
        }
        this.id = id.trim();
        this.llegada = llegada;
        this.rafaga = rafaga;
        this.prioridad = prioridad;
        this.restante = rafaga;
        this.finalizacion = -1;
        this.primeraEjecucion = -1;
    }

    public int getEspera() {
        return getRetorno() - rafaga;
    }

    public int getRetorno() {
        return finalizacion - llegada;
    }

    public int getRespuesta() {
        return primeraEjecucion - llegada;
    }
}
