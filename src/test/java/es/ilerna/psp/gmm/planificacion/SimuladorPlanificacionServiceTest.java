package es.ilerna.psp.gmm.planificacion;

import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas unitarias del Modulo 07: Simulador de algoritmos de planificacion de CPU.
 */
class SimuladorPlanificacionServiceTest {

    private final SimuladorPlanificacionService simulador = new SimuladorPlanificacionService();

    @Test
    void prueba01FcfsMetricasExactas() {
        var caso = BancoPruebasPlanificacion.obtenerTodos().get(0);
        ResultadoPlanificacion res = simulador.simular(caso.procesos(), AlgoritmoPlanificacion.FCFS, null);

        // P1(0,4)->fin 4, P2(1,3)->fin 7, P3(2,2)->fin 9, P4(3,1)->fin 10
        // Retornos: 4, 6, 7, 7 -> media 6.0
        // Esperas: 0, 3, 5, 6 -> media 3.5
        assertEquals(6.0, res.getMediaRetorno(), 0.001);
        assertEquals(3.5, res.getMediaEspera(), 0.001);
        assertEquals(3.5, res.getMediaPrimeraRespuesta(), 0.001);
        assertEquals(3, res.getCambiosProceso());
    }

    @Test
    void prueba03RoundRobinQuantum2OrdenLlegadaAntesDeReencolar() {
        var caso = BancoPruebasPlanificacion.obtenerTodos().get(2);
        ResultadoPlanificacion res = simulador.simular(caso.procesos(), AlgoritmoPlanificacion.ROUND_ROBIN, 2);

        // P1(0,5) fin 11, P2(1,4) fin 10, P3(2,2) fin 6
        // Retornos: 11, 9, 4 -> media 8.0
        // Esperas: 6, 5, 2 -> media 4.333...
        // 1a ejec: P1@0 (resp 0), P2@2 (resp 1), P3@4 (resp 2) -> media 1.0
        assertEquals(8.0, res.getMediaRetorno(), 0.001);
        assertEquals(13.0 / 3.0, res.getMediaEspera(), 0.001);
        assertEquals(1.0, res.getMediaPrimeraRespuesta(), 0.001);
    }

    @Test
    void prueba08SrtfYDesempateDeterminista() {
        var caso = BancoPruebasPlanificacion.obtenerTodos().get(7);
        ResultadoPlanificacion res = simulador.simular(caso.procesos(), AlgoritmoPlanificacion.SRTF, null);

        // P1:0..1, P2:1..2, P3:2..4 (fin 4), P2:4..7 (fin 7), P4:7..8 (fin 8), P1:8..17 (fin 17)
        // Retornos: P1=17, P2=6, P3=2, P4=2 -> media 6.75
        // Esperas: P1=7, P2=2, P3=0, P4=1 -> media 2.5
        assertEquals(6.75, res.getMediaRetorno(), 0.001);
        assertEquals(2.5, res.getMediaEspera(), 0.001);
    }

    @Test
    void prueba09DetectaPeriodosDeCpuInactiva() {
        var caso = BancoPruebasPlanificacion.obtenerTodos().get(8);
        ResultadoPlanificacion res = simulador.simular(caso.procesos(), caso.algoritmoPrincipal(), null);

        boolean hayIdle = res.getSegmentosGantt().stream().anyMatch(SegmentoGantt::esInactivo);
        assertTrue(hayIdle);
    }

    @Test
    void validaRestriccionesDeEntrada() {
        assertThrows(IllegalArgumentException.class, () -> new ProcesoPlanificable("P1", -1, 3));
        assertThrows(IllegalArgumentException.class, () -> new ProcesoPlanificable("P1", 0, 0));
        assertThrows(IllegalArgumentException.class, () -> simulador.simular(
                List.of(new ProcesoPlanificable("P1", 0, 2)),
                AlgoritmoPlanificacion.ROUND_ROBIN,
                0
        ));
    }
}
