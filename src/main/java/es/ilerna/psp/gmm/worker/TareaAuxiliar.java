package es.ilerna.psp.gmm.worker;

/** Proceso Java auxiliar multiplataforma empleado por los Modulos 02, 03 y 04
 * para pruebas de ejecucion, codigos de salida, retardos y flujos mixtos. */

public final class TareaAuxiliar {

    private TareaAuxiliar() {
    }

    /** Punto de entrada del proceso auxiliar.

     * @param args argumentos de ejecucion */

    public static void main(String[] args) {
        String modo = (args.length > 0) ? args[0].toUpperCase() : "OK";

        switch (modo) {
            case "OK" -> {
                String detalle = (args.length > 1) ? String.join(" ", java.util.Arrays.copyOfRange(args, 1, args.length))
                        : "Ejecucion correcta de TareaAuxiliar";
                System.out.println("[TareaAuxiliar] PID=" + ProcessHandle.current().pid() + " | " + detalle);
                System.exit(0);
            }
            case "EXIT" -> {
                int codigo = 1;
                if (args.length > 1) {
                    try {
                        codigo = Integer.parseInt(args[1]);
                    } catch (NumberFormatException e) {
                        System.err.println("[TareaAuxiliar] Codigo de salida no numerico: " + args[1]);
                        System.exit(2);
                    }
                }
                System.out.println("[TareaAuxiliar] Finalizando intencionadamente con System.exit(" + codigo + ")");
                System.exit(codigo);
            }
            case "SLEEP" -> {
                int segundos = 5;
                if (args.length > 1) {
                    try {
                        segundos = Math.max(1, Integer.parseInt(args[1]));
                    } catch (NumberFormatException ignored) {
                        segundos = 5;
                    }
                }
                System.out.println("[TareaAuxiliar] Iniciando espera de " + segundos + " segundos (PID="
                        + ProcessHandle.current().pid() + ")...");
                System.out.flush();
                try {
                    Thread.sleep(segundos * 1000L);
                    System.out.println("[TareaAuxiliar] Espera completada normalmente.");
                    System.exit(0);
                } catch (InterruptedException e) {
                    System.err.println("[TareaAuxiliar] Proceso interrumpido durante la espera.");
                    Thread.currentThread().interrupt();
                    System.exit(130);
                }
            }
            case "ERROR_CONTROLADO" -> {
                System.out.println("[TareaAuxiliar] Iniciando operacion previa al fallo...");
                System.err.println("[TareaAuxiliar][STDERR] Error controlado simulado en el proceso hijo.");
                System.err.println("[TareaAuxiliar][STDERR] Detalle tecnico: validacion simulada fallida (codigo 1).");
                System.exit(1);
            }
            case "MIXTO" -> {
                System.out.println("[STDOUT-1] Paso 1: inicializacion del proceso auxiliar.");
                System.err.println("[STDERR-1] Aviso 1: parametro opcional no especificado.");
                System.out.println("[STDOUT-2] Paso 2: procesamiento de datos simulado.");
                System.err.println("[STDERR-2] Aviso 2: umbral de advertencia superado.");
                System.out.println("[STDOUT-3] Paso 3: finalizacion de tarea mixta.");
                System.exit(0);
            }
            default -> {
                System.err.println("[TareaAuxiliar] Modo desconocido: " + modo);
                System.exit(64);
            }
        }
    }
}
