package es.ilerna.psp.gmm.worker;

import es.ilerna.psp.gmm.procesos.EstadoProceso;
import es.ilerna.psp.gmm.procesos.RegistroEjecucion;
import es.ilerna.psp.gmm.util.RegistroHistorico;
import es.ilerna.psp.gmm.util.ValidadorRutas;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Coordinador del Modulo 05: lanza cinco procesos {@link ProcesadorFichero} independientes
 * (uno por vocal) de forma secuencial y concurrente, recopila resultados, compara tiempos
 * mediante {@code System.nanoTime()} y verifica contra un conteo de referencia. */
public class Lanzador {

    private static final List<Character> VOCALES = List.of('A', 'E', 'I', 'O', 'U');
    private final Path directorioResultados;

    public Lanzador() {
        this(Paths.get("resultados"));
    }

    public Lanzador(Path directorioResultados) {
        this.directorioResultados = directorioResultados.toAbsolutePath().normalize();
    }

    /** Ejecuta el analisis completo (secuencial + concurrente + verificacion de referencia)
     * sobre el fichero indicado.
     *
     * @param rutaFicheroEntrada ruta al fichero de texto UTF-8
     * @return resumen completo de resultados y tiempos
     * @throws IOException si ocurre un error de E/S o creacion de procesos
     * @throws InterruptedException si el hilo es interrumpido esperando procesos */

    public ResumenParalelo ejecutarAnalisisCompleto(String rutaFicheroEntrada)
            throws IOException, InterruptedException {

        Path ficheroEntrada = ValidadorRutas.validarFicheroLegible(rutaFicheroEntrada);
        ValidadorRutas.asegurarDirectorio(directorioResultados);

        // 1. Modalidad secuencial: iniciar y esperar cada proceso antes de lanzar el siguiente
        long inicioSec = System.nanoTime();
        List<DetalleVocal> detallesSecuencial = ejecutarSecuencial(ficheroEntrada);
        long tiempoSecuencialNs = System.nanoTime() - inicioSec;

        // 2. Modalidad concurrente: lanzar los 5 procesos antes de esperar su finalizacion
        long inicioConc = System.nanoTime();
        List<DetalleVocal> detallesConcurrente = ejecutarConcurrente(ficheroEntrada);
        long tiempoConcurrenteNs = System.nanoTime() - inicioConc;

        // 3. Verificacion secuencial de referencia en el proceso actual
        Map<Character, Long> referencia = calcularConteoReferencia(ficheroEntrada);

        boolean todoOk = true;
        for (DetalleVocal dv : detallesConcurrente) {
            Long ref = referencia.get(dv.vocal());
            if (dv.codigoSalida() != 0 || dv.conteo() == null || !dv.conteo().equals(ref)) {
                todoOk = false;
                break;
            }
        }
        for (DetalleVocal dv : detallesSecuencial) {
            Long ref = referencia.get(dv.vocal());
            if (dv.codigoSalida() != 0 || dv.conteo() == null || !dv.conteo().equals(ref)) {
                todoOk = false;
                break;
            }
        }

        return new ResumenParalelo(
                ficheroEntrada,
                directorioResultados,
                detallesSecuencial,
                detallesConcurrente,
                referencia,
                tiempoSecuencialNs,
                tiempoConcurrenteNs,
                todoOk
        );
    }

    private List<DetalleVocal> ejecutarSecuencial(Path ficheroEntrada) throws IOException, InterruptedException {
        List<DetalleVocal> resultados = new ArrayList<>();
        for (char vocal : VOCALES) {
            Path resPath = rutaResultado(vocal);
            Path errPath = rutaError(vocal);
            List<String> cmd = construirComando(ficheroEntrada, vocal, resPath);

            LocalDateTime inicio = LocalDateTime.now();
            long t0 = System.nanoTime();

            ProcessBuilder pb = new ProcessBuilder(cmd);
            pb.redirectError(ProcessBuilder.Redirect.to(errPath.toFile()));
            Process p = pb.start();
            int code = p.waitFor();

            long durMs = Math.max(0L, Duration.ofNanos(System.nanoTime() - t0).toMillis());
            RegistroHistorico.registrar(new RegistroEjecucion(
                    "M05-Secuencial-" + vocal, p.pid(), cmd, null, inicio, LocalDateTime.now(),
                    durMs, code, code == 0 ? EstadoProceso.COMPLETADO : EstadoProceso.ERROR,
                    resPath.getFileName().toString(), "", "Conteo secuencial vocal " + vocal
            ));

            Long conteo = (code == 0) ? leerConteoResultado(resPath) : null;
            resultados.add(new DetalleVocal(vocal, p.pid(), resPath, errPath, code, conteo));
        }
        return resultados;
    }

    private List<DetalleVocal> ejecutarConcurrente(Path ficheroEntrada) throws IOException, InterruptedException {
        record ProcesoEnCurso(char vocal, Process proceso, Path resPath, Path errPath,
                                List<String> cmd, LocalDateTime inicio, long t0) {
        }

        List<ProcesoEnCurso> activos = new ArrayList<>();
        // Fase 1: lanzar los cinco procesos sin esperar antes para permitir solapamiento temporal
        for (char vocal : VOCALES) {
            Path resPath = rutaResultado(vocal);
            Path errPath = rutaError(vocal);
            List<String> cmd = construirComando(ficheroEntrada, vocal, resPath);

            LocalDateTime inicio = LocalDateTime.now();
            long t0 = System.nanoTime();
            ProcessBuilder pb = new ProcessBuilder(cmd);
            pb.redirectError(ProcessBuilder.Redirect.to(errPath.toFile()));
            Process p = pb.start();

            activos.add(new ProcesoEnCurso(vocal, p, resPath, errPath, cmd, inicio, t0));
        }

        // Fase 2: esperar la finalizacion de todos los procesos y recoger resultados
        List<DetalleVocal> resultados = new ArrayList<>();
        for (ProcesoEnCurso item : activos) {
            int code = item.proceso().waitFor();
            long durMs = Math.max(0L, Duration.ofNanos(System.nanoTime() - item.t0()).toMillis());
            RegistroHistorico.registrar(new RegistroEjecucion(
                    "M05-Concurrente-" + item.vocal(), item.proceso().pid(), item.cmd(), null,
                    item.inicio(), LocalDateTime.now(), durMs, code,
                    code == 0 ? EstadoProceso.COMPLETADO : EstadoProceso.ERROR,
                    item.resPath().getFileName().toString(), "", "Conteo concurrente vocal " + item.vocal()
            ));

            Long conteo = (code == 0) ? leerConteoResultado(item.resPath()) : null;
            resultados.add(new DetalleVocal(item.vocal(), item.proceso().pid(),
                    item.resPath(), item.errPath(), code, conteo));
        }
        return resultados;
    }

    private List<String> construirComando(Path ficheroEntrada, char vocal, Path rutaSalida) {
        return List.of(
                ValidadorRutas.obtenerEjecutableJava(),
                "-cp",
                ValidadorRutas.obtenerClasspathActual(),
                "es.ilerna.psp.gmm.worker.ProcesadorFichero",
                ficheroEntrada.toString(),
                String.valueOf(vocal),
                rutaSalida.toString()
        );
    }

    private Path rutaResultado(char vocal) {
        return directorioResultados.resolve("Resultado_" + vocal + ".txt");
    }

    private Path rutaError(char vocal) {
        return directorioResultados.resolve("Errores_" + vocal + ".txt");
    }

    private Long leerConteoResultado(Path resPath) throws IOException {
        if (!Files.exists(resPath)) {
            return null;
        }
        for (String linea : Files.readAllLines(resPath, StandardCharsets.UTF_8)) {
            if (linea.startsWith("Total=")) {
                return Long.parseLong(linea.substring("Total=".length()).trim());
            }
        }
        return null;
    }

    /** Realiza una comprobacion secuencial directa de las cinco vocales en UTF-8.
     *
     * @param fichero ruta del fichero
     * @return mapa vocal -> numero exacto de apariciones
     * @throws IOException si falla la lectura */

    public Map<Character, Long> calcularConteoReferencia(Path fichero) throws IOException {
        Map<Character, Long> mapa = new LinkedHashMap<>();
        for (char v : VOCALES) {
            mapa.put(v, 0L);
        }
        try (BufferedReader br = Files.newBufferedReader(fichero, StandardCharsets.UTF_8)) {
            int ch;
            while ((ch = br.read()) != -1) {
                char upper = switch (ch) {
                    case 'a', 'A' -> 'A';
                    case 'e', 'E' -> 'E';
                    case 'i', 'I' -> 'I';
                    case 'o', 'O' -> 'O';
                    case 'u', 'U' -> 'U';
                    default -> 0;
                };
                if (upper != 0) {
                    mapa.put(upper, mapa.get(upper) + 1L);
                }
            }
        }
        return mapa;
    }

    /** Permite ejecutar Lanzador de manera autonoma desde consola.
     *
     * @param args opcionalmente {@code <ruta_fichero>} */

    public static void main(String[] args) {
        String ruta = (args.length > 0) ? args[0] : Paths.get("datos", "texto_prueba.txt").toString();
        try {
            ResumenParalelo res = new Lanzador().ejecutarAnalisisCompleto(ruta);
            System.out.println(formatearResumen(res));
        } catch (Exception e) {
            System.err.println("[Lanzador][ERROR] " + e.getMessage());
            System.exit(1);
        }
    }

    /** Genera el informe legible siguiendo el formato esperado por el Modulo 05.
     *
     * @param res resumen de ejecucion
     * @return texto formateado */

    public static String formatearResumen(ResumenParalelo res) {
        StringBuilder sb = new StringBuilder();
        sb.append("ANALISIS DEL FICHERO\n\n");
        sb.append("Fichero: ").append(res.ficheroEntrada().getFileName())
          .append(" (").append(res.ficheroEntrada()).append(")\n");
        sb.append("Directorio de resultados: ").append(res.directorioResultados()).append("\n");
        sb.append("Procesos lanzados: ").append(res.detallesConcurrente().size()).append("\n\n");

        for (DetalleVocal dv : res.detallesConcurrente()) {
            Long ref = res.referencia().get(dv.vocal());
            String estado = (dv.codigoSalida() == 0) ? "Finalizado" : "Error(" + dv.codigoSalida() + ")";
            sb.append(String.format("%c -> %-15s | %s | Recuento: %s (Referencia: %d | PID: %d)%n",
                    dv.vocal(),
                    dv.ficheroResultado().getFileName(),
                    estado,
                    dv.conteo() != null ? dv.conteo() : "N/A",
                    ref,
                    dv.pid()));
        }

        double msSec = res.tiempoSecuencialNs() / 1_000_000.0;
        double msConc = res.tiempoConcurrenteNs() / 1_000_000.0;
        sb.append(String.format("%nTiempo secuencial : %.2f ms (%d ns)%n", msSec, res.tiempoSecuencialNs()));
        sb.append(String.format("Tiempo concurrente: %.2f ms (%d ns)%n", msConc, res.tiempoConcurrenteNs()));
        sb.append("Coincidencia con referencia: ").append(res.verificacionCorrecta() ? "SI (100%)" : "NO").append("\n");
        sb.append("Estado de la operacion: ").append(res.verificacionCorrecta() ? "COMPLETADA" : "CON INCIDENCIAS").append("\n");
        return sb.toString();
    }

    /** Resultado individual de un proceso hijo de vocal. */

    public record DetalleVocal(char vocal, long pid, Path ficheroResultado, Path ficheroError, int codigoSalida, Long conteo) {
    }

    /** Resumen comparativo completo de la ejecucion secuencial frente a concurrente. */

    public record ResumenParalelo(
            Path ficheroEntrada,
            Path directorioResultados,
            List<DetalleVocal> detallesSecuencial,
            List<DetalleVocal> detallesConcurrente,
            Map<Character, Long> referencia,
            long tiempoSecuencialNs,
            long tiempoConcurrenteNs,
            boolean verificacionCorrecta) {
    }
}
