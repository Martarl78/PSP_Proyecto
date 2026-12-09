package es.ilerna.psp.gmm.procesos;

/** Estados finales posibles tras la ejecucion de un proceso en GMM-Java. */

public enum EstadoProceso {
    COMPLETADO("completado"),
    ERROR("error"),
    TIMEOUT("timeout"),
    CANCELADO("cancelado"),
    ERROR_INICIO("error de inicio"),
    NO_SOPORTADO("no soportado");

    private final String etiqueta;

    EstadoProceso(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }
}
