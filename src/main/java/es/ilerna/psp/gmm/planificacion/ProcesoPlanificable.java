package es.ilerna.psp.gmm.planificacion;

import java.util.Objects;

/**Definicion inmutable de un proceso para el simulador de planificacion de CPU (Modulo 07).
   Un valor numerico de prioridad menor representa mayor prioridad (1 = prioridad mas alta). */
public final class ProcesoPlanificable {

    private final String id;
    private final int tiempoLlegada;
    private final int rafagaCpu;
    private final int prioridad;

    /** Crea un proceso validando sus restricciones de dominio.

     * @param id identificador unico no vacio
     * @param tiempoLlegada instante de llegada (&gt;= 0)
     * @param rafagaCpu tiempo total de CPU requerido (&gt; 0)
     * @param prioridad nivel de prioridad (&gt;= 1, donde 1 es maxima prioridad) */
    public ProcesoPlanificable(String id, int tiempoLlegada, int rafagaCpu, int prioridad) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("El identificador del proceso no puede estar vacio.");
        }
        if (tiempoLlegada < 0) {
            throw new IllegalArgumentException("El tiempo de llegada no puede ser negativo: " + tiempoLlegada);
        }
        if (rafagaCpu <= 0) {
            throw new IllegalArgumentException("La rafaga de CPU debe ser mayor que cero: " + rafagaCpu);
        }
        if (prioridad < 1) {
            throw new IllegalArgumentException("La prioridad debe ser >= 1 (1 representa la prioridad mas alta): " + prioridad);
        }
        this.id = id.trim();
        this.tiempoLlegada = tiempoLlegada;
        this.rafagaCpu = rafagaCpu;
        this.prioridad = prioridad;
    }

    /** Constructor para algoritmos sin prioridad explicita (asigna prioridad por defecto 1). */
    public ProcesoPlanificable(String id, int tiempoLlegada, int rafagaCpu) {
        this(id, tiempoLlegada, rafagaCpu, 1);
    }

    public String getId() {
        return id;
    }

    public int getTiempoLlegada() {
        return tiempoLlegada;
    }

    public int getRafagaCpu() {
        return rafagaCpu;
    }

    public int getPrioridad() {
        return prioridad;
    }

    @Override
    public String toString() {
        return String.format("%s(llegada=%d, rafaga=%d, prio=%d)", id, tiempoLlegada, rafagaCpu, prioridad);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ProcesoPlanificable that)) return false;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
