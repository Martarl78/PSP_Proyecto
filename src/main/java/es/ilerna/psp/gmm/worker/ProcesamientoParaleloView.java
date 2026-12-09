package es.ilerna.psp.gmm.worker;

import es.ilerna.psp.gmm.util.ConsolaUI;
import es.ilerna.psp.gmm.worker.Lanzador.ResumenParalelo;

import java.nio.file.Paths;

/** Interfaz de consola para el Modulo 05: Procesamiento paralelo de ficheros mediante Lanzador y ProcesadorFichero. */

public class ProcesamientoParaleloView {

    private final Lanzador lanzador;

    public ProcesamientoParaleloView(Lanzador lanzador) {
        this.lanzador = lanzador;
    }

    /** Solicita el fichero de entrada, ejecuta el analisis paralelo/secuencial y muestra la explicacion tecnica. */

    public void mostrar() {
        ConsolaUI.imprimirCabecera("MODULO 05 | PROCESAMIENTO PARALELO DE FICHEROS");
        String defecto = Paths.get("datos", "texto_prueba.txt").toString();
        String ruta = ConsolaUI.leerTextoConDefecto("Ruta del fichero de texto a analizar", defecto);

        try {
            System.out.println("\nEjecutando recuento de vocales (A, E, I, O, U) en modo secuencial y concurrente...");
            ResumenParalelo resumen = lanzador.ejecutarAnalisisCompleto(ruta);
            System.out.println();
            System.out.println(Lanzador.formatearResumen(resumen));

            ConsolaUI.imprimirSubtitulo("Analisis de rendimiento (Secuencial vs Concurrente)");
            System.out.println("- En ficheros pequenos o medianos, el coste de crear 5 procesos independientes");
            System.out.println("  y arrancar 5 maquinas virtuales Java (JVM) puede superar o igualar el tiempo");
            System.out.println("  ahorrado al repartir la lectura entre multiples nucleos.");
            System.out.println("- Ademas, los 5 procesos compiten por el acceso de lectura al mismo fichero en disco");
            System.out.println("  y por los nucleos disponibles (Runtime.availableProcessors()).");
            System.out.println("- En ficheros de gran tamano o tareas intensivas en CPU, la modalidad concurrente");
            System.out.println("  aprovecha mejor el paralelismo al solapar la ejecucion de los procesos hijos.");
        } catch (IllegalArgumentException e) {
            System.out.println("[ERROR] Validacion de fichero: " + e.getMessage());
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            System.out.println("[ERROR] Ejecucion interrumpida.");
        } catch (Exception e) {
            System.out.println("[ERROR] No se pudo completar el analisis paralelo: " + e.getMessage());
        }
    }
}
