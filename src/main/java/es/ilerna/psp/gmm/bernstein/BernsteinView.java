package es.ilerna.psp.gmm.bernstein;

import es.ilerna.psp.gmm.bernstein.AnalizadorBernsteinService.InformeBernstein;
import es.ilerna.psp.gmm.util.ConsolaUI;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**Interfaz de consola para el Modulo 06: Analizador de dependencias de Bernstein. */

public class BernsteinView {

    private final AnalizadorBernsteinService service;

    public BernsteinView(AnalizadorBernsteinService service) {
        this.service = service;
    }

    /** Muestra el submenu del Modulo 06. */
    public void mostrarMenu() {
        boolean volver = false;
        while (!volver) {
            ConsolaUI.imprimirCabecera("MODULO 06 | ANALIZADOR DE DEPENDENCIAS DE BERNSTEIN");
            System.out.println("[1] Analizar conjunto de ejemplo predefinido (5 tareas)");
            System.out.println("[2] Introducir conjunto de tareas manualmente (minimo 4 recomendado)");
            System.out.println("[0] Volver al menu principal");

            int opcion = ConsolaUI.leerEntero("Seleccione una opcion: ", 0, 2);
            switch (opcion) {
                case 0 -> volver = true;
                case 1 -> {
                    InformeBernstein informe = service.analizarConjunto(service.obtenerConjuntoEjemplo());
                    imprimirInforme(informe);
                    ConsolaUI.pausar();
                }
                case 2 -> {
                    List<TareaBernstein> tareas = leerTareasUsuario();
                    if (tareas.size() >= 2) {
                        InformeBernstein informe = service.analizarConjunto(tareas);
                        imprimirInforme(informe);
                    }
                    ConsolaUI.pausar();
                }
            }
        }
    }

    private List<TareaBernstein> leerTareasUsuario() {
        int cantidad = ConsolaUI.leerEntero("Numero de tareas a definir (4-10, minimo 2): ", 2, 10);
        List<TareaBernstein> tareas = new ArrayList<>();
        Set<String> idsUsados = new LinkedHashSet<>();

        for (int i = 1; i <= cantidad; i++) {
            ConsolaUI.imprimirSubtitulo("Definicion de la tarea #" + i);
            String id;
            while (true) {
                id = ConsolaUI.leerTextoConDefecto("Identificador de tarea", "P" + i);
                if (!idsUsados.contains(id)) {
                    idsUsados.add(id);
                    break;
                }
                System.out.println("[AVISO] El identificador '" + id + "' ya existe. Use otro distinto.");
            }
            String lecStr = ConsolaUI.leerTexto("Variables que LEE L(" + id + ") separadas por coma (vacio si ninguna): ", true);
            String escStr = ConsolaUI.leerTexto("Variables que ESCRIBE E(" + id + ") separadas por coma (vacio si ninguna): ", true);

            tareas.add(new TareaBernstein(id, parsearVariables(lecStr), parsearVariables(escStr)));
        }
        return tareas;
    }

    private Set<String> parsearVariables(String texto) {
        Set<String> vars = new LinkedHashSet<>();
        if (texto == null || texto.isBlank()) {
            return vars;
        }
        for (String parte : texto.split("[,;\\s]+")) {
            if (!parte.isBlank()) {
                vars.add(parte.trim());
            }
        }
        return vars;
    }

    private void imprimirInforme(InformeBernstein informe) {
        ConsolaUI.imprimirSubtitulo("M6.1. Tareas definidas");
        for (TareaBernstein t : informe.tareas()) {
            System.out.println("  " + t);
        }

        ConsolaUI.imprimirSubtitulo("M6.2 y M6.3. Diagnostico por pareja y justificacion");
        for (ResultadoPareja par : informe.parejas()) {
            String pi = par.getTareaI().getId();
            String pj = par.getTareaJ().getId();
            if (par.esCompatible()) {
                System.out.printf("  (%s, %s) -> COMPATIBLES EN PARALELO%n", pi, pj);
                System.out.printf("      Cumple: E(%s)nL(%s)=0, L(%s)nE(%s)=0 y E(%s)nE(%s)=0.%n",
                        pi, pj, pi, pj, pi, pj);
            } else {
                System.out.printf("  (%s, %s) -> INCOMPATIBLES (dependencia detectada)%n", pi, pj);
                for (ConflictoBernstein c : par.getConflictos()) {
                    System.out.println("      - Incumple " + c.getTipo().getCondicionIncumplida()
                            + " -> Conflicto " + c.getTipo().getDescripcion()
                            + " en variables: " + c.getVariablesConflicto());
                }
            }
        }

        ConsolaUI.imprimirSubtitulo("M6.4. Matriz de compatibilidad");
        List<TareaBernstein> tareas = informe.tareas();
        boolean[][] matriz = informe.matrizCompatible();

        System.out.printf("%-8s", "");
        for (TareaBernstein t : tareas) {
            System.out.printf("%-10s", t.getId());
        }
        System.out.println();

        for (int i = 0; i < tareas.size(); i++) {
            System.out.printf("%-8s", tareas.get(i).getId());
            for (int j = 0; j < tareas.size(); j++) {
                String celda = (i == j) ? "-" : (matriz[i][j] ? "OK" : "NO");
                System.out.printf("%-10s", celda);
            }
            System.out.println();
        }

        ConsolaUI.imprimirSubtitulo("M6.5. Grafo textual de dependencias (orden de referencia)");
        if (informe.aristasGrafo().isEmpty()) {
            System.out.println("  (Sin dependencias: todas las tareas son independientes entre si)");
        } else {
            for (String arista : informe.aristasGrafo()) {
                System.out.println("  " + arista);
            }
        }

        ConsolaUI.imprimirSubtitulo("Limitaciones del modelo estatico de Bernstein");
        System.out.println("  El analisis de Bernstein es un modelo estatico basado exclusivamente en conjuntos");
        System.out.println("  declarados de lectura L(P) y escritura E(P). Por si solo NO garantiza la ausencia de");
        System.out.println("  todos los problemas de concurrencia en una aplicacion real (aliasing/punteros,");
        System.out.println("  indexacion dinamica, efectos laterales de E/S, operaciones no atomicas o visibilidad");
        System.out.println("  de memoria entre hilos/procesos).");
    }
}
