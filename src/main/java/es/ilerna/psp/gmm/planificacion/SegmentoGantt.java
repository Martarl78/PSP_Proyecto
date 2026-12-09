package es.ilerna.psp.gmm.planificacion;

/** Segmento continuo de uso de CPU o inactividad para construir el diagrama de Gantt textual.

 * @param inicio instante de inicio del tramo
 * @param fin instante de finalizacion del tramo
 * @param idProceso identificador del proceso o {@code IDLE} si la CPU esta inactiva
 * @param esInactivo true si representa un periodo de CPU inactiva
 * @param eventoInicio descripcion del evento de entrada (Inicio / Reanudacion / CPU inactiva)
 * @param eventoFin descripcion del evento de salida (Finalizacion / Expropiacion / Fin de quantum / Fin de inactividad) */

public record SegmentoGantt(
        int inicio,
        int fin,
        String idProceso,
        boolean esInactivo,
        String eventoInicio,
        String eventoFin) {
}
