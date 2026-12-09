package es.ilerna.psp.gmm.procesos;

import es.ilerna.psp.gmm.util.ValidadorRutas;

import java.util.ArrayList;
import java.util.List;

/** Servicio del Modulo 03: Control del ciclo de vida de los procesos.
    Ejecuta una bateria completa de al menos seis escenarios de ciclo de vida y sincronizacion. */
public class CicloVidaService {

    private final ProcesoEjecutor ejecutor;

    public CicloVidaService(ProcesoEjecutor ejecutor) {
        this.ejecutor = ejecutor;
    }

    /** Ejecuta la bateria obligatoria de seis pruebas del Modulo 03:
     *
     * @return lista con los 6 registros de ejecucion generados */

    public List<RegistroEjecucion> ejecutarBateriaCompleta() {
        List<RegistroEjecucion> resultados = new ArrayList<>();
        String javaBin = ValidadorRutas.obtenerEjecutableJava();
        String cp = ValidadorRutas.obtenerClasspathActual();

        // 1. Proceso Java auxiliar que finaliza correctamente (waitFor() ilimitado)
        resultados.add(ejecutor.ejecutar(
                "M03-Bateria-1",
                List.of(javaBin, "-cp", cp, "es.ilerna.psp.gmm.worker.TareaAuxiliar", "OK", "Bateria caso 1"),
                null, null, false
        ));

        // 2. Comando de sistema que finaliza correctamente con espera limitada (waitFor con timeout)
        resultados.add(ejecutor.ejecutar(
                "M03-Bateria-2",
                List.of("hostname"),
                null, 5, false
        ));

        // 3. Ejecutable inexistente
        resultados.add(ejecutor.ejecutar(
                "M03-Bateria-3",
                List.of("programa_inexistente_gmm_test"),
                null, 5, false
        ));

        // 4. Proceso que devuelve codigo de salida distinto de cero (ERROR_CONTROLADO -> exit 1)
        resultados.add(ejecutor.ejecutar(
                "M03-Bateria-4",
                List.of(javaBin, "-cp", cp, "es.ilerna.psp.gmm.worker.TareaAuxiliar", "ERROR_CONTROLADO"),
                null, 5, false
        ));

        // 5. Proceso que supera el tiempo maximo establecido (duerme 10s con timeout de 2s -> cancelacion)
        resultados.add(ejecutor.ejecutar(
                "M03-Bateria-5",
                List.of(javaBin, "-cp", cp, "es.ilerna.psp.gmm.worker.TareaAuxiliar", "SLEEP", "10"),
                null, 2, false
        ));

        // 6. Programa Java auxiliar que termina mediante System.exit(42)
        resultados.add(ejecutor.ejecutar(
                "M03-Bateria-6",
                List.of(javaBin, "-cp", cp, "es.ilerna.psp.gmm.worker.TareaAuxiliar", "EXIT", "42"),
                null, 5, false
        ));

        return resultados;
    }

    /** Lanza un proceso Java auxiliar personalizado para probar espera ilimitada o limitada.

     * @param modo modo de TareaAuxiliar (OK, EXIT, SLEEP, ERROR_CONTROLADO)
     * @param argumento argumento adicional del modo
     * @param timeoutSegundos null para waitFor() sin limite, o segundos para waitFor(timeout, SECONDS)
     * @return registro de ejecucion */

    public RegistroEjecucion ejecutarCasoPersonalizado(String modo, String argumento, Integer timeoutSegundos) {
        String javaBin = ValidadorRutas.obtenerEjecutableJava();
        String cp = ValidadorRutas.obtenerClasspathActual();
        List<String> cmd = new ArrayList<>();
        cmd.add(javaBin);
        cmd.add("-cp");
        cmd.add(cp);
        cmd.add("es.ilerna.psp.gmm.worker.TareaAuxiliar");
        cmd.add(modo);
        if (argumento != null && !argumento.isBlank()) {
            cmd.add(argumento);
        }
        return ejecutor.ejecutar("M03-Personalizado", cmd, null, timeoutSegundos, false);
    }
}
