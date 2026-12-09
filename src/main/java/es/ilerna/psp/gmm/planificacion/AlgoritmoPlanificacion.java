package es.ilerna.psp.gmm.planificacion;

/** Algoritmos de planificacion de CPU obligatorios del Modulo 07. */
public enum AlgoritmoPlanificacion {
    FCFS("FCFS (First-Come, First-Served)", false),
    SJF("SJF (Shortest Job First, no expropiativo)", false),
    SRTF("SRTF (Shortest Remaining Time First, expropiativo)", true),
    ROUND_ROBIN("Round Robin (con quantum configurable)", true),
    PRIORIDAD_NO_EXPROPIATIVA("Prioridades sin expropiacion (1 = maxima)", false),
    PRIORIDAD_EXPROPIATIVA("Prioridades con expropiacion (1 = maxima)", true);

    private final String nombreVisible;
    private final boolean expropiativo;

    AlgoritmoPlanificacion(String nombreVisible, boolean expropiativo) {
        this.nombreVisible = nombreVisible;
        this.expropiativo = expropiativo;
    }

    public String getNombreVisible() {
        return nombreVisible;
    }

    public boolean esExpropiativo() {
        return expropiativo;
    }
}
