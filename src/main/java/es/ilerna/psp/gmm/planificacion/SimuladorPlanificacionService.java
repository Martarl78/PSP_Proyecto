package es.ilerna.psp.gmm.planificacion;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

/** Motor de simulacion del Modulo 07.
 * Implementa FCFS, SJF, SRTF, Round Robin, Prioridades sin expropiacion y Prioridades con expropiacion. */
public class SimuladorPlanificacionService {

    /** Ejecuta la simulacion para un algoritmo y conjunto de procesos dados.

     * @param procesos lista de procesos validos con IDs unicos
     * @param algoritmo algoritmo de planificacion a simular
     * @param quantum quantum para Round Robin (debe ser &gt; 0 cuando proceda)
     * @return resultado completo con diagrama de Gantt, metricas por proceso y medias */

    public ResultadoPlanificacion simular(
            List<ProcesoPlanificable> procesos,
            AlgoritmoPlanificacion algoritmo,
            Integer quantum) {

        if (procesos == null || procesos.isEmpty()) {
            throw new IllegalArgumentException("Debe proporcionar al menos un proceso para simular.");
        }
        if (algoritmo == null) {
            throw new IllegalArgumentException("Debe especificar un algoritmo de planificacion.");
        }
        if (algoritmo == AlgoritmoPlanificacion.ROUND_ROBIN && (quantum == null || quantum <= 0)) {
            throw new IllegalArgumentException("Round Robin requiere un quantum mayor que cero.");
        }

        Set<String> ids = new HashSet<>();
        List<EstadoSimulacion> estados = new ArrayList<>();
        for (ProcesoPlanificable p : procesos) {
            if (!ids.add(p.getId())) {
                throw new IllegalArgumentException("Identificador de proceso duplicado: " + p.getId());
            }
            estados.add(new EstadoSimulacion(p));
        }

        // Orden base determinista: orden de llegada y, en igualdad, identificador
        Comparator<EstadoSimulacion> ordenBase = Comparator
                .comparingInt((EstadoSimulacion s) -> s.proceso.getTiempoLlegada())
                .thenComparing(s -> s.proceso.getId());
        estados.sort(ordenBase);

        List<TickRegistro> trazaTicks = new ArrayList<>();
        Queue<EstadoSimulacion> colaRR = new ArrayDeque<>();

        int completados = 0;
        int n = estados.size();
        int tiempo = 0;
        EstadoSimulacion enEjecucion = null;
        int quantumRestante = 0;
        boolean quantumAgotadoEnTickAnterior = false;

        while (completados < n) {
            // 1. Incorporar llegadas en el instante actual siguiendo orden determinista
            List<EstadoSimulacion> llegadasAhora = new ArrayList<>();
            for (EstadoSimulacion s : estados) {
                if (s.proceso.getTiempoLlegada() == tiempo) {
                    s.enSistema = true;
                    llegadasAhora.add(s);
                }
            }
            if (algoritmo == AlgoritmoPlanificacion.ROUND_ROBIN) {
                for (EstadoSimulacion s : llegadasAhora) {
                    colaRR.offer(s);
                }
                // En Round Robin, quien agoto su quantum se reencola DESPUES de las llegadas en este instante
                if (quantumAgotadoEnTickAnterior && enEjecucion != null && enEjecucion.tiempoRestante > 0) {
                    colaRR.offer(enEjecucion);
                    enEjecucion = null;
                }
                quantumAgotadoEnTickAnterior = false;
            }

            // 2. Seleccionar proceso a ejecutar en [tiempo, tiempo + 1)
            enEjecucion = seleccionarSiguiente(algoritmo, estados, colaRR, enEjecucion, quantum);
            if (algoritmo == AlgoritmoPlanificacion.ROUND_ROBIN && enEjecucion != null && quantumRestante == 0) {
                quantumRestante = quantum;
            }

            // 3. Ejecutar 1 unidad de tiempo
            if (enEjecucion == null) {
                trazaTicks.add(new TickRegistro(tiempo, null, false, false));
                tiempo++;
                continue;
            }

            if (enEjecucion.primeraEjecucion == null) {
                enEjecucion.primeraEjecucion = tiempo;
            }
            boolean esPrimerTickDelProceso = (enEjecucion.primeraEjecucion == tiempo);
            enEjecucion.tiempoRestante--;
            if (algoritmo == AlgoritmoPlanificacion.ROUND_ROBIN) {
                quantumRestante--;
            }

            boolean termino = (enEjecucion.tiempoRestante == 0);
            boolean agotoQuantum = (!termino && algoritmo == AlgoritmoPlanificacion.ROUND_ROBIN && quantumRestante == 0);

            trazaTicks.add(new TickRegistro(tiempo, enEjecucion.proceso.getId(), esPrimerTickDelProceso, termino));

            tiempo++;

            if (termino) {
                enEjecucion.finalizacion = tiempo;
                enEjecucion.completado = true;
                completados++;
                enEjecucion = null;
                quantumRestante = 0;
                quantumAgotadoEnTickAnterior = false;
            } else if (agotoQuantum) {
                quantumAgotadoEnTickAnterior = true;
            }
        }

        List<SegmentoGantt> segmentos = construirSegmentosGantt(trazaTicks, estados, algoritmo);
        int cambiosProceso = calcularCambiosProceso(segmentos);

        List<MetricasProceso> metricas = new ArrayList<>();
        double sumaRetorno = 0;
        double sumaEspera = 0;
        double sumaRespuesta = 0;

        for (EstadoSimulacion s : estados) {
            int llegada = s.proceso.getTiempoLlegada();
            int rafaga = s.proceso.getRafagaCpu();
            int fin = s.finalizacion;
            int primera = s.primeraEjecucion;

            int retorno = fin - llegada;
            int espera = retorno - rafaga;
            int respuesta = primera - llegada;

            sumaRetorno += retorno;
            sumaEspera += espera;
            sumaRespuesta += respuesta;

            metricas.add(new MetricasProceso(
                    s.proceso.getId(),
                    llegada,
                    rafaga,
                    s.proceso.getPrioridad(),
                    primera,
                    fin,
                    retorno,
                    espera,
                    respuesta
            ));
        }

        return new ResultadoPlanificacion(
                algoritmo,
                algoritmo == AlgoritmoPlanificacion.ROUND_ROBIN ? quantum : null,
                segmentos,
                metricas,
                sumaRetorno / n,
                sumaEspera / n,
                sumaRespuesta / n,
                cambiosProceso,
                tiempo
        );
    }

    private EstadoSimulacion seleccionarSiguiente(
            AlgoritmoPlanificacion algoritmo,
            List<EstadoSimulacion> estados,
            Queue<EstadoSimulacion> colaRR,
            EstadoSimulacion actual,
            Integer quantum) {

        if (algoritmo == AlgoritmoPlanificacion.ROUND_ROBIN) {
            return (actual != null) ? actual : colaRR.poll();
        }

        // Para algoritmos no expropiativos, si hay proceso activo no se interrumpe hasta terminar
        if (!algoritmo.esExpropiativo() && actual != null && !actual.completado) {
            return actual;
        }

        List<EstadoSimulacion> preparados = new ArrayList<>();
        for (EstadoSimulacion s : estados) {
            if (s.enSistema && !s.completado) {
                preparados.add(s);
            }
        }
        if (preparados.isEmpty()) {
            return null;
        }

        Comparator<EstadoSimulacion> criterio = switch (algoritmo) {
            case FCFS -> Comparator
                    .comparingInt((EstadoSimulacion s) -> s.proceso.getTiempoLlegada())
                    .thenComparing(s -> s.proceso.getId());
            case SJF -> Comparator
                    .comparingInt((EstadoSimulacion s) -> s.proceso.getRafagaCpu())
                    .thenComparingInt(s -> s.proceso.getTiempoLlegada())
                    .thenComparing(s -> s.proceso.getId());
            case SRTF -> Comparator
                    .comparingInt((EstadoSimulacion s) -> s.tiempoRestante)
                    .thenComparingInt(s -> s.proceso.getTiempoLlegada())
                    .thenComparing(s -> s.proceso.getId());
            case PRIORIDAD_NO_EXPROPIATIVA, PRIORIDAD_EXPROPIATIVA -> Comparator
                    .comparingInt((EstadoSimulacion s) -> s.proceso.getPrioridad())
                    .thenComparingInt(s -> s.proceso.getTiempoLlegada())
                    .thenComparing(s -> s.proceso.getId());
            case ROUND_ROBIN -> throw new IllegalStateException("Round Robin gestionado por cola FIFO");
        };

        preparados.sort(criterio);
        return preparados.get(0);
    }

    private List<SegmentoGantt> construirSegmentosGantt(
            List<TickRegistro> ticks,
            List<EstadoSimulacion> estados,
            AlgoritmoPlanificacion algoritmo) {

        Map<String, Integer> primeraVez = new HashMap<>();
        Map<String, Integer> finProceso = new HashMap<>();
        for (EstadoSimulacion s : estados) {
            primeraVez.put(s.proceso.getId(), s.primeraEjecucion);
            finProceso.put(s.proceso.getId(), s.finalizacion);
        }

        List<SegmentoGantt> segmentos = new ArrayList<>();
        if (ticks.isEmpty()) {
            return segmentos;
        }

        int i = 0;
        while (i < ticks.size()) {
            TickRegistro primero = ticks.get(i);
            String procId = primero.procesoId;
            int inicio = primero.tiempo;
            int j = i + 1;
            while (j < ticks.size() && java.util.Objects.equals(ticks.get(j).procesoId, procId)) {
                j++;
            }
            int fin = ticks.get(j - 1).tiempo + 1;

            if (procId == null) {
                segmentos.add(new SegmentoGantt(inicio, fin, "IDLE", true, "CPU inactiva", "Fin de inactividad"));
            } else {
                String eventoInicio = (primeraVez.get(procId) == inicio) ? "Inicio" : "Reanudacion";
                String eventoFin;
                if (finProceso.get(procId) == fin) {
                    eventoFin = "Finalizacion";
                } else if (algoritmo == AlgoritmoPlanificacion.ROUND_ROBIN) {
                    eventoFin = "Fin de quantum";
                } else {
                    eventoFin = "Expropiacion";
                }
                segmentos.add(new SegmentoGantt(inicio, fin, procId, false, eventoInicio, eventoFin));
            }
            i = j;
        }
        return segmentos;
    }

    private int calcularCambiosProceso(List<SegmentoGantt> segmentos) {
        int segmentosActivos = 0;
        for (SegmentoGantt seg : segmentos) {
            if (!seg.esInactivo()) {
                segmentosActivos++;
            }
        }
        return Math.max(0, segmentosActivos - 1);
    }

    /** Formatea un resultado completo de simulacion (diagrama de Gantt + tabla de metricas + medias).

     * @param res resultado de simulacion
     * @return cadena lista para imprimir o guardar en evidencias */

    public static String formatearResultado(ResultadoPlanificacion res) {
        StringBuilder sb = new StringBuilder();
        String tituloAlg = res.getAlgoritmo().getNombreVisible();
        if (res.getQuantum() != null) {
            tituloAlg += " (q = " + res.getQuantum() + ")";
        }

        sb.append("Algoritmo: ").append(tituloAlg).append("\n");
        sb.append("Cambios de proceso: ").append(res.getCambiosProceso())
          .append(" | Tiempo total simulado: ").append(res.getTiempoTotalSimulacion()).append("\n\n");

        // Barra textual resumida de Gantt
        sb.append("Diagrama de Gantt (linea temporal):\n  ");
        for (SegmentoGantt seg : res.getSegmentosGantt()) {
            sb.append("[").append(seg.inicio()).append("]--")
              .append(seg.esInactivo() ? "IDLE" : seg.idProceso())
              .append("--");
        }
        if (!res.getSegmentosGantt().isEmpty()) {
            int ultimoFin = res.getSegmentosGantt().get(res.getSegmentosGantt().size() - 1).fin();
            sb.append("[").append(ultimoFin).append("]");
        }
        sb.append("\n\nDetalle de tramos e interrupciones:\n");
        sb.append(String.format("  %-12s %-10s %-14s %-16s%n", "Tramo", "Proceso", "Entrada", "Salida"));
        for (SegmentoGantt seg : res.getSegmentosGantt()) {
            sb.append(String.format("  [%2d -> %2d]   %-10s %-14s %-16s%n",
                    seg.inicio(), seg.fin(), seg.idProceso(), seg.eventoInicio(), seg.eventoFin()));
        }

        sb.append("\nMetricas por proceso:\n");
        sb.append(String.format("  %-6s %-8s %-8s %-6s %-10s %-8s %-10s %-10s %-10s%n",
                "ID", "Llegada", "Rafaga", "Prio", "1a_Ejec", "Fin", "T_Retorno", "T_Espera", "T_Resp"));
        for (MetricasProceso m : res.getMetricasProcesos()) {
            sb.append(String.format("  %-6s %-8d %-8d %-6d %-10d %-8d %-10d %-10d %-10d%n",
                    m.id(), m.tiempoLlegada(), m.rafagaCpu(), m.prioridad(),
                    m.primeraEjecucion(), m.finalizacion(),
                    m.tiempoRetorno(), m.tiempoEspera(), m.tiempoPrimeraRespuesta()));
        }

        sb.append(String.format("%nMedias:%n"));
        sb.append(String.format("  - Tiempo medio de retorno (T_finalizacion - T_llegada)          : %.2f%n", res.getMediaRetorno()));
        sb.append(String.format("  - Tiempo medio de espera (T_retorno - T_rafaga)                  : %.2f%n", res.getMediaEspera()));
        sb.append(String.format("  - Tiempo medio de primera respuesta (T_1a_ejecucion - T_llegada) : %.2f%n", res.getMediaPrimeraRespuesta()));
        sb.append("  Nota: El tiempo de retorno mide la duracion total desde la llegada hasta completar el proceso,\n");
        sb.append("        mientras que el tiempo de primera respuesta mide solo hasta que obtiene CPU por primera vez.\n");

        return sb.toString();
    }

    private static final class EstadoSimulacion {
        final ProcesoPlanificable proceso;
        int tiempoRestante;
        boolean enSistema;
        boolean completado;
        Integer primeraEjecucion;
        Integer finalizacion;

        EstadoSimulacion(ProcesoPlanificable proceso) {
            this.proceso = proceso;
            this.tiempoRestante = proceso.getRafagaCpu();
        }
    }

    private record TickRegistro(int tiempo, String procesoId, boolean primerTick, boolean ultimoTick) {
    }
}
