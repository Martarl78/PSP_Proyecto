package es.ilerna.psp.gmm.procesos;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Collections;
import java.util.List;

/** Registro completo del ciclo de vida y resultado de una ejecucion de proceso. */
public final class RegistroEjecucion {

    private static final DateTimeFormatter FMT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");

    private final String origenModulo;
    private final Long pid;
    private final List<String> comando;
    private final String directorioTrabajo;
    private final LocalDateTime fechaInicio;
    private final LocalDateTime fechaFin;
    private final long duracionMs;
    private final Integer codigoSalida;
    private final EstadoProceso estadoFinal;
    private final String salidaEstandar;
    private final String salidaError;
    private final String detalle;

    public RegistroEjecucion(
            String origenModulo,
            Long pid,
            List<String> comando,
            String directorioTrabajo,
            LocalDateTime fechaInicio,
            LocalDateTime fechaFin,
            long duracionMs,
            Integer codigoSalida,
            EstadoProceso estadoFinal,
            String salidaEstandar,
            String salidaError,
            String detalle) {
        this.origenModulo = origenModulo;
        this.pid = pid;
        this.comando = comando == null ? List.of() : Collections.unmodifiableList(comando);
        this.directorioTrabajo = directorioTrabajo;
        this.fechaInicio = fechaInicio;
        this.fechaFin = fechaFin;
        this.duracionMs = duracionMs;
        this.codigoSalida = codigoSalida;
        this.estadoFinal = estadoFinal;
        this.salidaEstandar = salidaEstandar == null ? "" : salidaEstandar;
        this.salidaError = salidaError == null ? "" : salidaError;
        this.detalle = detalle == null ? "" : detalle;
    }

    public String getOrigenModulo() {
        return origenModulo;
    }

    public Long getPid() {
        return pid;
    }

    public List<String> getComando() {
        return comando;
    }

    public String getComandoTexto() {
        return String.join(" ", comando);
    }

    public String getDirectorioTrabajo() {
        return directorioTrabajo;
    }

    public LocalDateTime getFechaInicio() {
        return fechaInicio;
    }

    public LocalDateTime getFechaFin() {
        return fechaFin;
    }

    public long getDuracionMs() {
        return duracionMs;
    }

    public Integer getCodigoSalida() {
        return codigoSalida;
    }

    public EstadoProceso getEstadoFinal() {
        return estadoFinal;
    }

    public String getSalidaEstandar() {
        return salidaEstandar;
    }

    public String getSalidaError() {
        return salidaError;
    }

    public String getDetalle() {
        return detalle;
    }

    /** Formatea el registro como linea resumida para ficheros de log o tablas en consola.

     * @return linea formateada */

    public String toLineaLog() {
        String pidStr = (pid != null) ? String.valueOf(pid) : "N/A";
        String exitStr = (codigoSalida != null) ? String.valueOf(codigoSalida) : "N/A";
        return String.format("[%s -> %s] Modulo=%s | PID=%s | Duracion=%d ms | Exit=%s | Estado=%s | Cmd=\"%s\" | Dir=\"%s\" | Detalle=%s",
                fechaInicio != null ? fechaInicio.format(FMT) : "N/A",
                fechaFin != null ? fechaFin.format(FMT) : "N/A",
                origenModulo,
                pidStr,
                duracionMs,
                exitStr,
                estadoFinal.getEtiqueta().toUpperCase(),
                getComandoTexto(),
                directorioTrabajo != null ? directorioTrabajo : "(por defecto)",
                detalle);
    }
}
