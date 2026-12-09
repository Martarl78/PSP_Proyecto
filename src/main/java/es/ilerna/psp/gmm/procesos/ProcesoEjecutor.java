package es.ilerna.psp.gmm.procesos;

import es.ilerna.psp.gmm.util.RegistroHistorico;
import es.ilerna.psp.gmm.util.ValidadorRutas;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

/** Componente reutilizable para lanzar, supervisar, capturar flujos y cancelar procesos externos
    mediante {@link ProcessBuilder} y {@link Process}. */

public class ProcesoEjecutor {

    /** Ejecuta un comando esperando de forma ilimitada hasta su finalizacion.

     * @param origenModulo identificador del modulo invocador
     * @param comando lista de ejecutable y argumentos separados
     * @param directorioTrabajo directorio de trabajo opcional (null para heredar el actual)
     * @return registro completo de la ejecucion */

    public RegistroEjecucion ejecutar(String origenModulo, List<String> comando, Path directorioTrabajo) {
        return ejecutar(origenModulo, comando, directorioTrabajo, null, false);
    }

    /** Ejecuta un comando con tiempo maximo opcional y opcion de combinar flujos.

     * @param origenModulo identificador del modulo invocador
     * @param comando lista de ejecutable y argumentos separados
     * @param directorioTrabajo directorio de trabajo opcional
     * @param timeoutSegundos tiempo maximo en segundos (null para waitFor() sin limite)
     * @param combinarFlujos true para activar {@code redirectErrorStream(true)}
     * @return registro completo de la ejecucion */
    public RegistroEjecucion ejecutar(
            String origenModulo,
            List<String> comando,
            Path directorioTrabajo,
            Integer timeoutSegundos,
            boolean combinarFlujos) {

        if (comando == null || comando.isEmpty()) {
            throw new IllegalArgumentException("El comando a ejecutar no puede estar vacio.");
        }

        String dirTexto = null;
        if (directorioTrabajo != null) {
            Path dirValidado = ValidadorRutas.validarDirectorioExistente(directorioTrabajo.toString());
            dirTexto = dirValidado.toString();
        }

        ProcessBuilder pb = new ProcessBuilder(new ArrayList<>(comando));
        if (directorioTrabajo != null) {
            pb.directory(directorioTrabajo.toFile());
        }
        pb.redirectErrorStream(combinarFlujos);

        LocalDateTime inicio = LocalDateTime.now();
        long nanoInicio = System.nanoTime();

        Process proceso = null;
        Long pid = null;
        try {
            proceso = pb.start();
            pid = capturarPidSeguro(proceso);

            // Lectura asincrona de stdout y stderr para evitar bloqueos por saturacion de buffers
            CompletableFuture<String> futuroStdout = leerFlujoAsync(proceso.getInputStream());
            CompletableFuture<String> futuroStderr = combinarFlujos
                    ? CompletableFuture.completedFuture("")
                    : leerFlujoAsync(proceso.getErrorStream());

            EstadoProceso estado;
            Integer codigoSalida = null;
            String detalle;

            if (timeoutSegundos == null) {
                int code = proceso.waitFor();
                // Comprobacion explicita de finalizacion antes de consultar exitValue()
                if (!proceso.isAlive()) {
                    codigoSalida = proceso.exitValue();
                } else {
                    codigoSalida = code;
                }
                estado = (codigoSalida == 0) ? EstadoProceso.COMPLETADO : EstadoProceso.ERROR;
                detalle = (codigoSalida == 0)
                        ? "Proceso finalizado correctamente con codigo 0."
                        : "Proceso iniciado correctamente, pero devolvio codigo de error " + codigoSalida + ".";
            } else {
                boolean terminadoATiempo = proceso.waitFor(timeoutSegundos, TimeUnit.SECONDS);
                if (terminadoATiempo) {
                    if (!proceso.isAlive()) {
                        codigoSalida = proceso.exitValue();
                    }
                    estado = (codigoSalida != null && codigoSalida == 0)
                            ? EstadoProceso.COMPLETADO
                            : EstadoProceso.ERROR;
                    detalle = (estado == EstadoProceso.COMPLETADO)
                            ? "Proceso finalizado dentro del limite (" + timeoutSegundos + " s)."
                            : "Proceso finalizado dentro del limite con codigo " + codigoSalida + ".";
                } else {
                    StringBuilder avisoCancelacion = new StringBuilder();
                    avisoCancelacion.append("Tiempo maximo (").append(timeoutSegundos)
                            .append(" s) superado; el proceso PID=").append(pid).append(" sigue ejecutandose. ");

                    proceso.destroy();
                    boolean cerradoSuave = proceso.waitFor(2, TimeUnit.SECONDS);
                    if (cerradoSuave) {
                        avisoCancelacion.append("Finalizado tras destroy().");
                        estado = EstadoProceso.TIMEOUT;
                    } else if (proceso.isAlive()) {
                        avisoCancelacion.append("Sigue activo tras destroy(); aplicando destroyForcibly(). ");
                        proceso.destroyForcibly();
                        boolean cerradoForzoso = proceso.waitFor(3, TimeUnit.SECONDS);
                        if (cerradoForzoso || !proceso.isAlive()) {
                            avisoCancelacion.append("Terminacion forzosa confirmada.");
                        } else {
                            avisoCancelacion.append("El proceso no confirmo cierre inmediato.");
                        }
                        estado = EstadoProceso.CANCELADO;
                    } else {
                        estado = EstadoProceso.TIMEOUT;
                    }

                    if (!proceso.isAlive()) {
                        codigoSalida = proceso.exitValue();
                    }
                    detalle = avisoCancelacion.toString();
                }
            }

            String stdout = obtenerResultadoFlujo(futuroStdout);
            String stderr = obtenerResultadoFlujo(futuroStderr);
            LocalDateTime fin = LocalDateTime.now();
            long duracionMs = Math.max(0L, Duration.ofNanos(System.nanoTime() - nanoInicio).toMillis());

            RegistroEjecucion registro = new RegistroEjecucion(
                    origenModulo, pid, comando, dirTexto, inicio, fin, duracionMs,
                    codigoSalida, estado, stdout, stderr, detalle
            );
            RegistroHistorico.registrar(registro);
            return registro;

        } catch (IOException e) {
            LocalDateTime fin = LocalDateTime.now();
            long duracionMs = Math.max(0L, Duration.ofNanos(System.nanoTime() - nanoInicio).toMillis());
            RegistroEjecucion registro = new RegistroEjecucion(
                    origenModulo, pid, comando, dirTexto, inicio, fin, duracionMs,
                    null, EstadoProceso.ERROR_INICIO, "", e.getMessage(),
                    "No se pudo iniciar el programa/ejecutable: " + e.getMessage()
            );
            RegistroHistorico.registrar(registro);
            return registro;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            if (proceso != null && proceso.isAlive()) {
                proceso.destroyForcibly();
            }
            LocalDateTime fin = LocalDateTime.now();
            long duracionMs = Math.max(0L, Duration.ofNanos(System.nanoTime() - nanoInicio).toMillis());
            RegistroEjecucion registro = new RegistroEjecucion(
                    origenModulo, pid, comando, dirTexto, inicio, fin, duracionMs,
                    null, EstadoProceso.CANCELADO, "", "Hilo interrumpido",
                    "Ejecucion interrumpida externamente."
            );
            RegistroHistorico.registrar(registro);
            return registro;
        }
    }

    /** Comprueba si un ejecutable existe en el sistema o PATH invocando una verificacion ligera.
     *
     * @param nombreEjecutable nombre del comando
     * @return true si el comando esta disponible */

    public boolean estaComandoDisponible(String nombreEjecutable) {
        if (nombreEjecutable == null || nombreEjecutable.isBlank()) {
            return false;
        }
        String checkCmd = es.ilerna.psp.gmm.entorno.SistemaOperativo.detectar()
                == es.ilerna.psp.gmm.entorno.SistemaOperativo.WINDOWS ? "where" : "which";
        ProcessBuilder pb = new ProcessBuilder(checkCmd, nombreEjecutable);
        try {
            Process p = pb.start();
            boolean finished = p.waitFor(3, TimeUnit.SECONDS);
            if (!finished) {
                p.destroyForcibly();
                return false;
            }
            return p.exitValue() == 0;
        } catch (IOException | InterruptedException e) {
            if (e instanceof InterruptedException) {
                Thread.currentThread().interrupt();
            }
            return false;
        }
    }

    private Long capturarPidSeguro(Process proceso) {
        try {
            return proceso.pid();
        } catch (UnsupportedOperationException e) {
            return null;
        }
    }

    private CompletableFuture<String> leerFlujoAsync(InputStream stream) {
        return CompletableFuture.supplyAsync(() -> {
            StringBuilder sb = new StringBuilder();
            try (BufferedReader br = new BufferedReader(new InputStreamReader(stream, StandardCharsets.UTF_8))) {
                String linea;
                while ((linea = br.readLine()) != null) {
                    if (sb.length() > 0) {
                        sb.append(System.lineSeparator());
                    }
                    sb.append(linea);
                }
            } catch (IOException e) {
                sb.append("[ERROR leyendo flujo: ").append(e.getMessage()).append("]");
            }
            return sb.toString();
        });
    }

    private String obtenerResultadoFlujo(CompletableFuture<String> futuro) {
        try {
            return futuro.get(5, TimeUnit.SECONDS);
        } catch (Exception e) {
            return "[Tiempo agotado esperando cierre de flujo]";
        }
    }
}
