package es.ilerna.psp.gmm.worker;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;

/** Programa auxiliar para el Modulo 04 (M4.5 - Comunicacion padre-hijo).
 * Lee lineas desde la entrada estandar en UTF-8, procesa cada mensaje y devuelve
 * una respuesta al proceso padre. Finaliza limpiamente al recibir {@code FIN} / {@code SALIR}
 * o cuando se cierra el flujo de entrada (EOF). */
public final class EcoLector {

    private EcoLector() {
    }

    /** Punto de entrada del proceso hijo EcoLector.
     *
     * @param args argumentos (no requeridos) */

    public static void main(String[] args) {
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
        System.setErr(new PrintStream(System.err, true, StandardCharsets.UTF_8));

        int lineasProcesadas = 0;
        int totalCaracteres = 0;

        try (BufferedReader lector = new BufferedReader(new InputStreamReader(System.in, StandardCharsets.UTF_8))) {
            String linea;
            while ((linea = lector.readLine()) != null) {
                String limpia = linea.trim();
                if ("FIN".equalsIgnoreCase(limpia) || "SALIR".equalsIgnoreCase(limpia)) {
                    System.out.println("[EcoLector] Instruccion de finalizacion recibida ('" + limpia + "'). Cerrando.");
                    break;
                }
                lineasProcesadas++;
                totalCaracteres += linea.length();
                String transformada = linea.toUpperCase();
                System.out.printf("[EcoLector #%d] Recibido (%d chars): %s%n",
                        lineasProcesadas, linea.length(), transformada);
                System.out.flush();
            }
            System.out.printf("[EcoLector] Resumen final: %d lineas procesadas, %d caracteres totales.%n",
                    lineasProcesadas, totalCaracteres);
            System.out.flush();
        } catch (IOException e) {
            System.err.println("[EcoLector][ERROR] Fallo leyendo la entrada estandar: " + e.getMessage());
            System.exit(1);
        }
    }
}
