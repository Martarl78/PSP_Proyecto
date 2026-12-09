package es.ilerna.psp.gmm;

import es.ilerna.psp.gmm.bernstein.AnalizadorBernsteinService;
import es.ilerna.psp.gmm.bernstein.BernsteinView;
import es.ilerna.psp.gmm.comunicacion.GestionFlujosService;
import es.ilerna.psp.gmm.comunicacion.GestionFlujosView;
import es.ilerna.psp.gmm.entorno.InfoEntorno;
import es.ilerna.psp.gmm.entorno.MonitorEntornoService;
import es.ilerna.psp.gmm.entorno.MonitorEntornoView;
import es.ilerna.psp.gmm.planificacion.PlanificacionView;
import es.ilerna.psp.gmm.planificacion.SimuladorPlanificacionService;
import es.ilerna.psp.gmm.procesos.CicloVidaService;
import es.ilerna.psp.gmm.procesos.CicloVidaView;
import es.ilerna.psp.gmm.procesos.EjecutorComandosService;
import es.ilerna.psp.gmm.procesos.EjecutorComandosView;
import es.ilerna.psp.gmm.procesos.ProcesoEjecutor;
import es.ilerna.psp.gmm.procesos.RegistroEjecucion;
import es.ilerna.psp.gmm.util.ConsolaUI;
import es.ilerna.psp.gmm.util.RegistroHistorico;
import es.ilerna.psp.gmm.worker.Lanzador;
import es.ilerna.psp.gmm.worker.ProcesamientoParaleloView;

import java.util.List;

/** Punto de entrada principal de la aplicacion de consola GMM-Java
 * (Gestor Multiproceso Multiplataforma). */

public final class Main {

    private Main() {
    }

    /** Inicia la aplicacion mostrando el menu principal y delegando en cada modulo.
     *
     * @param args argumentos de linea de comandos (no requeridos) */

    public static void main(String[] args) {
        MonitorEntornoService entornoService = new MonitorEntornoService();
        ProcesoEjecutor procesoEjecutor = new ProcesoEjecutor();

        MonitorEntornoView entornoView = new MonitorEntornoView(entornoService);
        EjecutorComandosView ejecutorView = new EjecutorComandosView(new EjecutorComandosService(procesoEjecutor));
        CicloVidaView cicloVidaView = new CicloVidaView(new CicloVidaService(procesoEjecutor));
        GestionFlujosView flujosView = new GestionFlujosView(new GestionFlujosService());
        ProcesamientoParaleloView paraleloView = new ProcesamientoParaleloView(new Lanzador());
        BernsteinView bernsteinView = new BernsteinView(new AnalizadorBernsteinService());
        PlanificacionView planificacionView = new PlanificacionView(new SimuladorPlanificacionService());

        boolean salir = false;
        while (!salir) {
            try {
                mostrarMenuPrincipal(entornoService.obtenerInformacion());
                int opcion = ConsolaUI.leerEntero("Seleccione una opcion: ", 0, 8);

                switch (opcion) {
                    case 1 -> {
                        entornoView.mostrar();
                        ConsolaUI.pausar();
                    }
                    case 2 -> ejecutorView.mostrarMenu();
                    case 3 -> cicloVidaView.mostrarMenu();
                    case 4 -> flujosView.mostrarMenu();
                    case 5 -> {
                        paraleloView.mostrar();
                        ConsolaUI.pausar();
                    }
                    case 6 -> bernsteinView.mostrarMenu();
                    case 7 -> planificacionView.mostrarMenu();
                    case 8 -> {
                        mostrarRegistrosEjecucion();
                        ConsolaUI.pausar();
                    }
                    case 0 -> {
                        salir = true;
                        System.out.println("\nCerrando GMM-Java. Hasta pronto.");
                    }
                }
            } catch (Exception e) {
                System.out.println("\n[ERROR INESPERADO] Se ha capturado un fallo en el modulo: " + e.getMessage());
                System.out.println("La aplicacion continuara ejecutandose de forma segura.");
                ConsolaUI.pausar();
            }
        }
    }

    private static void mostrarMenuPrincipal(InfoEntorno info) {
        System.out.println();
        System.out.println("====================================================");
        System.out.println("       GMM-JAVA | GESTOR MULTIPROCESO");
        System.out.println("====================================================");
        System.out.println("Sistema operativo: " + info.getSistemaOperativo().getNombreVisible()
                + " (" + info.getNombreOs() + ")");
        System.out.println("Version de Java: " + info.getVersionJava());
        System.out.println("Procesadores disponibles: " + info.getProcesadoresDisponibles());
        System.out.println("====================================================");
        System.out.println("[1] Informacion del sistema");
        System.out.println("[2] Ejecutor multiplataforma de comandos");
        System.out.println("[3] Control y supervision de procesos");
        System.out.println("[4] Gestion de entrada/salida y logs");
        System.out.println("[5] Procesamiento paralelo de ficheros");
        System.out.println("[6] Analisis de dependencias de Bernstein");
        System.out.println("[7] Simulador de planificacion de CPU");
        System.out.println("[8] Consultar registros de ejecucion");
        System.out.println("[0] Salir");
        System.out.println();
    }

    private static void mostrarRegistrosEjecucion() {
        ConsolaUI.imprimirCabecera("REGISTROS DE EJECUCION DE GMM-JAVA");

        ConsolaUI.imprimirSubtitulo("Registros de la sesion actual (en memoria)");
        List<RegistroEjecucion> sesion = RegistroHistorico.obtenerRegistrosSesion();
        if (sesion.isEmpty()) {
            System.out.println("Todavia no se han lanzado procesos en esta sesion.");
        } else {
            for (RegistroEjecucion reg : sesion) {
                System.out.println(reg.toLineaLog());
            }
        }

        ConsolaUI.imprimirSubtitulo("Historial persistente en disco (" + RegistroHistorico.getRutaFicheroLog() + ")");
        List<String> lineasDisco = RegistroHistorico.leerHistorialEnDisco();
        if (lineasDisco.isEmpty()) {
            System.out.println("El fichero de historial persistente aun esta vacio o no existe.");
        } else {
            int inicio = Math.max(0, lineasDisco.size() - 25);
            if (inicio > 0) {
                System.out.println("(Mostrando las ultimas 25 entradas de " + lineasDisco.size() + " totales)");
            }
            for (int i = inicio; i < lineasDisco.size(); i++) {
                System.out.println(lineasDisco.get(i));
            }
        }
    }
}
