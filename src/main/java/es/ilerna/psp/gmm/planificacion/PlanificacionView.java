package es.ilerna.psp.gmm.planificacion;

import es.ilerna.psp.gmm.planificacion.BancoPruebasPlanificacion.CasoPrueba;
import es.ilerna.psp.gmm.util.ConsolaUI;
import es.ilerna.psp.gmm.util.ValidadorRutas;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Interfaz de consola del Modulo 07: Simulador y comparador de algoritmos de planificacion de CPU. */
public class PlanificacionView {

    private final SimuladorPlanificacionService service;
    private List<ProcesoPlanificable> conjuntoPersonalizado;

    public PlanificacionView(SimuladorPlanificacionService service) {
        this.service = service;
        this.conjuntoPersonalizado = BancoPruebasPlanificacion.obtenerTodos().get(0).procesos();
    }

    /** Muestra el submenu interactivo del Modulo 07. */
    public void mostrarMenu() {
        boolean volver = false;
        while (!volver) {
            ConsolaUI.imprimirCabecera("MODULO 07 | SIMULADOR DE PLANIFICACION DE CPU");
            System.out.println("[1] Ejecutar un caso del banco de pruebas (01-08 oficiales + 09-10 propios)");
            System.out.println("[2] Ejecutar todos los casos del banco de pruebas y guardar en evidencias/");
            System.out.println("[3] Definir conjunto propio de procesos");
            System.out.println("[4] Simular un algoritmo sobre el conjunto actual");
            System.out.println("[5] Comparador de los 6 algoritmos sobre un conjunto de procesos");
            System.out.println("[0] Volver al menu principal");

            int opcion = ConsolaUI.leerEntero("Seleccione una opcion: ", 0, 5);
            switch (opcion) {
                case 0 -> volver = true;
                case 1 -> ejecutarCasoBanco();
                case 2 -> ejecutarYExportarBancoCompleto();
                case 3 -> definirConjuntoPropio();
                case 4 -> ejecutarAlgoritmoIndividual();
                case 5 -> ejecutarComparador();
            }
        }
    }

    private void ejecutarCasoBanco() {
        List<CasoPrueba> casos = BancoPruebasPlanificacion.obtenerTodos();
        ConsolaUI.imprimirSubtitulo("Banco de pruebas disponible");
        for (CasoPrueba c : casos) {
            System.out.printf("[%2d] %-45s | %s%n", c.numero(), c.nombre(), c.objetivo());
        }
        int num = ConsolaUI.leerEntero("Seleccione el numero de prueba (1-" + casos.size() + "): ", 1, casos.size());
        CasoPrueba caso = casos.get(num - 1);

        ConsolaUI.imprimirSubtitulo(caso.nombre() + " | Objetivo: " + caso.objetivo());
        ResultadoPlanificacion res = service.simular(caso.procesos(), caso.algoritmoPrincipal(), caso.quantum());
        System.out.println(SimuladorPlanificacionService.formatearResultado(res));

        if (caso.compararFcfsVsSjf()) {
            ConsolaUI.imprimirSubtitulo("Comparativa directa FCFS frente a SJF para este caso");
            ResultadoPlanificacion fcfs = service.simular(caso.procesos(), AlgoritmoPlanificacion.FCFS, null);
            ResultadoPlanificacion sjf = service.simular(caso.procesos(), AlgoritmoPlanificacion.SJF, null);
            imprimirTablaComparativa(List.of(fcfs, sjf));
        }

        if (ConsolaUI.leerConfirmacion("Desea usar este conjunto como conjunto actual para el comparador?")) {
            conjuntoPersonalizado = caso.procesos();
        }
        ConsolaUI.pausar();
    }

    private void ejecutarYExportarBancoCompleto() {
        List<CasoPrueba> casos = BancoPruebasPlanificacion.obtenerTodos();
        StringBuilder reporte = new StringBuilder();
        reporte.append("====================================================================\n");
        reporte.append("  GMM-JAVA | RESULTADOS DEL BANCO DE PRUEBAS DE PLANIFICACION (M07)\n");
        reporte.append("====================================================================\n\n");

        for (CasoPrueba c : casos) {
            reporte.append("--------------------------------------------------------------------\n");
            reporte.append(c.nombre()).append(" | Objetivo: ").append(c.objetivo()).append("\n");
            reporte.append("Entrada: ").append(c.procesos()).append("\n\n");

            ResultadoPlanificacion res = service.simular(c.procesos(), c.algoritmoPrincipal(), c.quantum());
            reporte.append(SimuladorPlanificacionService.formatearResultado(res)).append("\n");

            if (c.compararFcfsVsSjf()) {
                ResultadoPlanificacion fcfs = service.simular(c.procesos(), AlgoritmoPlanificacion.FCFS, null);
                reporte.append("Comparativa FCFS de referencia para ").append(c.nombre()).append(":\n");
                reporte.append(SimuladorPlanificacionService.formatearResultado(fcfs)).append("\n");
            }
        }

        try {
            Path dirEvidencias = ValidadorRutas.asegurarDirectorio(Paths.get("evidencias"));
            Path salida = dirEvidencias.resolve("planificacion_banco_pruebas.txt");
            Files.writeString(salida, reporte.toString(), StandardCharsets.UTF_8);
            System.out.println(reporte);
            System.out.println("[OK] Resultados exportados en UTF-8 a: " + salida.toAbsolutePath().normalize());
        } catch (IOException e) {
            System.out.println("[ERROR] No se pudo guardar el fichero de evidencias: " + e.getMessage());
        }
        ConsolaUI.pausar();
    }

    private void definirConjuntoPropio() {
        int n = ConsolaUI.leerEntero("Numero de procesos a definir (1-12): ", 1, 12);
        List<ProcesoPlanificable> lista = new ArrayList<>();
        Set<String> usados = new HashSet<>();

        for (int i = 1; i <= n; i++) {
            ConsolaUI.imprimirSubtitulo("Proceso #" + i);
            String id;
            while (true) {
                id = ConsolaUI.leerTextoConDefecto("Identificador", "P" + i);
                if (usados.add(id)) {
                    break;
                }
                System.out.println("[AVISO] El ID ya existe.");
            }
            int llegada = ConsolaUI.leerEntero("Tiempo de llegada (>= 0): ", 0, 10000);
            int rafaga = ConsolaUI.leerEntero("Rafaga de CPU (> 0): ", 1, 10000);
            int prio = ConsolaUI.leerEntero("Prioridad (1 = maxima): ", 1, 100);
            lista.add(new ProcesoPlanificable(id, llegada, rafaga, prio));
        }

        conjuntoPersonalizado = lista;
        System.out.println("[OK] Conjunto actual actualizado con " + lista.size() + " procesos.");
        ConsolaUI.pausar();
    }

    private void ejecutarAlgoritmoIndividual() {
        ConsolaUI.imprimirSubtitulo("Seleccion de algoritmo");
        AlgoritmoPlanificacion[] algoritmos = AlgoritmoPlanificacion.values();
        for (int i = 0; i < algoritmos.length; i++) {
            System.out.printf("[%d] %s%n", i + 1, algoritmos[i].getNombreVisible());
        }
        int sel = ConsolaUI.leerEntero("Algoritmo (1-" + algoritmos.length + "): ", 1, algoritmos.length);
        AlgoritmoPlanificacion elegido = algoritmos[sel - 1];
        Integer quantum = (elegido == AlgoritmoPlanificacion.ROUND_ROBIN)
                ? ConsolaUI.leerEntero("Quantum (> 0): ", 1, 100)
                : null;

        ResultadoPlanificacion res = service.simular(conjuntoPersonalizado, elegido, quantum);
        System.out.println();
        System.out.println(SimuladorPlanificacionService.formatearResultado(res));
        ConsolaUI.pausar();
    }

    private void ejecutarComparador() {
        ConsolaUI.imprimirSubtitulo("Comparador de algoritmos sobre el conjunto actual");
        System.out.println("Procesos actuales: " + conjuntoPersonalizado);
        int quantum = ConsolaUI.leerEntero("Quantum para Round Robin (> 0): ", 1, 100);

        List<ResultadoPlanificacion> comparados = new ArrayList<>();
        for (AlgoritmoPlanificacion alg : AlgoritmoPlanificacion.values()) {
            Integer q = (alg == AlgoritmoPlanificacion.ROUND_ROBIN) ? quantum : null;
            comparados.add(service.simular(conjuntoPersonalizado, alg, q));
        }

        imprimirTablaComparativa(comparados);

        ConsolaUI.imprimirSubtitulo("Analisis comparativo de estrategias");
        System.out.println("- FCFS es simple y evita inanicion, pero sufre el efecto convoy si un proceso largo llega primero.");
        System.out.println("- SJF y SRTF minimizan el tiempo medio de espera, pero pueden causar inanicion a procesos largos");
        System.out.println("  y requieren conocer o estimar de antemano las rafagas de CPU.");
        System.out.println("- Round Robin mejora la equidad y el tiempo de primera respuesta en sistemas interactivos,");
        System.out.println("  a costa de aumentar los cambios de contexto si el quantum es demasiado pequeno.");
        System.out.println("- Prioridades atiende antes tareas criticas, pero requiere envejecimiento para evitar inanicion.");
        System.out.println("Ningun algoritmo es optimo para todos los escenarios: la eleccion depende del objetivo del sistema.");
        ConsolaUI.pausar();
    }

    private void imprimirTablaComparativa(List<ResultadoPlanificacion> resultados) {
        System.out.println();
        System.out.printf("%-44s %-12s %-12s %-14s %-10s%n",
                "Algoritmo", "T_Espera_Med", "T_Retorno_Med", "T_Resp_Med", "Cambios");
        System.out.println("----------------------------------------------------------------------------------------------");
        for (ResultadoPlanificacion r : resultados) {
            String nombre = r.getAlgoritmo().getNombreVisible();
            if (r.getQuantum() != null) {
                nombre += " (q=" + r.getQuantum() + ")";
            }
            System.out.printf("%-44s %-12.2f %-12.2f %-14.2f %-10d%n",
                    nombre,
                    r.getMediaEspera(),
                    r.getMediaRetorno(),
                    r.getMediaPrimeraRespuesta(),
                    r.getCambiosProceso());
        }
    }
}
