package es.ilerna.psp.gmm.planificacion;

/** Metricas calculadas para un proceso tras finalizar la simulacion de planificacion. */
public record MetricasProceso(
        String id,
        int tiempoLlegada,
        int rafagaCpu,
        int prioridad,
        int primeraEjecucion,
        int finalizacion,
        int tiempoRetorno,
        int tiempoEspera,
        int tiempoPrimeraRespuesta) {
}
