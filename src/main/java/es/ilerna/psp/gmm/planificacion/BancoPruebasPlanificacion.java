package es.ilerna.psp.gmm.planificacion;

import java.util.List;

/** Banco de pruebas oficial del Modulo 07 (Pruebas 01 a 08 del enunciado)
    mas dos pruebas propias adicionales (CPU inactiva y llegadas simultaneas). */

public final class BancoPruebasPlanificacion {

    /** Caso de prueba predefinido con su algoritmo principal y descripcion de objetivo. */

    public record CasoPrueba(
            int numero,
            String nombre,
            AlgoritmoPlanificacion algoritmoPrincipal,
            Integer quantum,
            String objetivo,
            List<ProcesoPlanificable> procesos,
            boolean compararFcfsVsSjf) {
    }

    private BancoPruebasPlanificacion() {
    }

    /** Devuelve los 10 casos del banco de pruebas (8 oficiales + 2 propios).

        @return lista ordenada de casos de prueba */

    public static List<CasoPrueba> obtenerTodos() {
        return List.of(
                new CasoPrueba(1, "Prueba 01 - FCFS", AlgoritmoPlanificacion.FCFS, null,
                        "Calcular Gantt, esperas y retornos",
                        List.of(
                                new ProcesoPlanificable("P1", 0, 4),
                                new ProcesoPlanificable("P2", 1, 3),
                                new ProcesoPlanificable("P3", 2, 2),
                                new ProcesoPlanificable("P4", 3, 1)
                        ), false),

                new CasoPrueba(2, "Prueba 02 - SJF", AlgoritmoPlanificacion.SJF, null,
                        "Comparar espera media con FCFS",
                        List.of(
                                new ProcesoPlanificable("P1", 0, 7),
                                new ProcesoPlanificable("P2", 2, 4),
                                new ProcesoPlanificable("P3", 4, 1),
                                new ProcesoPlanificable("P4", 5, 4)
                        ), true),

                new CasoPrueba(3, "Prueba 03 - RR (q=2)", AlgoritmoPlanificacion.ROUND_ROBIN, 2,
                        "Comprobar los turnos y la espera media",
                        List.of(
                                new ProcesoPlanificable("P1", 0, 5),
                                new ProcesoPlanificable("P2", 1, 4),
                                new ProcesoPlanificable("P3", 2, 2)
                        ), false),

                new CasoPrueba(4, "Prueba 04 - Prioridades sin expropiacion", AlgoritmoPlanificacion.PRIORIDAD_NO_EXPROPIATIVA, null,
                        "Comprobar el orden de ejecucion (1 = maxima prioridad)",
                        List.of(
                                new ProcesoPlanificable("P1", 0, 4, 3),
                                new ProcesoPlanificable("P2", 1, 3, 1),
                                new ProcesoPlanificable("P3", 2, 1, 4),
                                new ProcesoPlanificable("P4", 3, 2, 2)
                        ), false),

                new CasoPrueba(5, "Prueba 05 - Prioridades con expropiacion", AlgoritmoPlanificacion.PRIORIDAD_EXPROPIATIVA, null,
                        "Verificar las interrupciones por prioridad",
                        List.of(
                                new ProcesoPlanificable("P1", 0, 7, 3),
                                new ProcesoPlanificable("P2", 2, 4, 1),
                                new ProcesoPlanificable("P3", 4, 3, 2)
                        ), false),

                new CasoPrueba(6, "Prueba 06 - RR (q=3)", AlgoritmoPlanificacion.ROUND_ROBIN, 3,
                        "Calcular Gantt y tiempos de espera",
                        List.of(
                                new ProcesoPlanificable("P1", 0, 9),
                                new ProcesoPlanificable("P2", 1, 5),
                                new ProcesoPlanificable("P3", 2, 3),
                                new ProcesoPlanificable("P4", 3, 5)
                        ), false),

                new CasoPrueba(7, "Prueba 07 - FCFS frente a SJF", AlgoritmoPlanificacion.SJF, null,
                        "Analizar las llegadas tardias comparando FCFS frente a SJF",
                        List.of(
                                new ProcesoPlanificable("P1", 0, 6),
                                new ProcesoPlanificable("P2", 5, 2),
                                new ProcesoPlanificable("P3", 6, 1)
                        ), true),

                new CasoPrueba(8, "Prueba 08 - SRTF", AlgoritmoPlanificacion.SRTF, null,
                        "Analizar las interrupciones y el tiempo medio de espera",
                        List.of(
                                new ProcesoPlanificable("P1", 0, 10),
                                new ProcesoPlanificable("P2", 1, 4),
                                new ProcesoPlanificable("P3", 2, 2),
                                new ProcesoPlanificable("P4", 6, 1)
                        ), false),

                new CasoPrueba(9, "Prueba 09 (Propia) - Intervalos de CPU inactiva", AlgoritmoPlanificacion.SRTF, null,
                        "Verificar deteccion de periodos IDLE cuando no hay procesos listos",
                        List.of(
                                new ProcesoPlanificable("P1", 0, 3, 2),
                                new ProcesoPlanificable("P2", 6, 4, 1),
                                new ProcesoPlanificable("P3", 12, 2, 3)
                        ), false),

                new CasoPrueba(10, "Prueba 10 (Propia) - Llegadas simultaneas", AlgoritmoPlanificacion.PRIORIDAD_NO_EXPROPIATIVA, null,
                        "Verificar regla de desempate (llegada y luego ID) con multiples procesos en t=0",
                        List.of(
                                new ProcesoPlanificable("P1", 0, 6, 2),
                                new ProcesoPlanificable("P2", 0, 2, 1),
                                new ProcesoPlanificable("P3", 0, 4, 2),
                                new ProcesoPlanificable("P4", 0, 3, 3)
                        ), false)
        );
    }
}
