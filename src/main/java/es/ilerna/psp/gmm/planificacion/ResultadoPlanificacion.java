package es.ilerna.psp.gmm.planificacion;

import java.util.Collections;
import java.util.List;

/** Resultado completo de una simulacion de algoritmo de planificacion de CPU. */
public final class ResultadoPlanificacion {

    private final AlgoritmoPlanificacion algoritmo;
    private final Integer quantum;
    private final List<SegmentoGantt> segmentosGantt;
    private final List<MetricasProceso> metricasProcesos;
    private final double mediaRetorno;
    private final double mediaEspera;
    private final double mediaPrimeraRespuesta;
    private final int cambiosProceso;
    private final int tiempoTotalSimulacion;

    public ResultadoPlanificacion(
            AlgoritmoPlanificacion algoritmo,
            Integer quantum,
            List<SegmentoGantt> segmentosGantt,
            List<MetricasProceso> metricasProcesos,
            double mediaRetorno,
            double mediaEspera,
            double mediaPrimeraRespuesta,
            int cambiosProceso,
            int tiempoTotalSimulacion) {
        this.algoritmo = algoritmo;
        this.quantum = quantum;
        this.segmentosGantt = Collections.unmodifiableList(segmentosGantt);
        this.metricasProcesos = Collections.unmodifiableList(metricasProcesos);
        this.mediaRetorno = mediaRetorno;
        this.mediaEspera = mediaEspera;
        this.mediaPrimeraRespuesta = mediaPrimeraRespuesta;
        this.cambiosProceso = cambiosProceso;
        this.tiempoTotalSimulacion = tiempoTotalSimulacion;
    }

    public AlgoritmoPlanificacion getAlgoritmo() {
        return algoritmo;
    }

    public Integer getQuantum() {
        return quantum;
    }

    public List<SegmentoGantt> getSegmentosGantt() {
        return segmentosGantt;
    }

    public List<MetricasProceso> getMetricasProcesos() {
        return metricasProcesos;
    }

    public double getMediaRetorno() {
        return mediaRetorno;
    }

    public double getMediaEspera() {
        return mediaEspera;
    }

    public double getMediaPrimeraRespuesta() {
        return mediaPrimeraRespuesta;
    }

    public int getCambiosProceso() {
        return cambiosProceso;
    }

    public int getTiempoTotalSimulacion() {
        return tiempoTotalSimulacion;
    }
}
