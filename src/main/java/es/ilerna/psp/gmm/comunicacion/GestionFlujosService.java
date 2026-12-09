package es.ilerna.psp.gmm.comunicacion;

import es.ilerna.psp.gmm.entorno.SistemaOperativo;
import es.ilerna.psp.gmm.procesos.EstadoProceso;
import es.ilerna.psp.gmm.procesos.RegistroEjecucion;
import es.ilerna.psp.gmm.util.RegistroHistorico;
import es.ilerna.psp.gmm.util.ValidadorRutas;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Servicio del Modulo 04: Gestion de entrada, salida, combinacion de flujos,
    registros en ficheros, comunicacion padre-hijo con EcoLector y herencia de consola. */

public class GestionFlujosService {

    private final Path dirLogs = Paths.get("logs");

    /** M4.1: Captura explicitamente la salida estandar mediante
        {@code Process.getInputStream()}, {@link InputStreamReader} y {@link BufferedReader}.
        @return lineas recibidas desde stdout del proceso hijo */

    public List<String> capturarSalidaEstandar() throws IOException, InterruptedException {
        List<String> cmd = construirComandoInfoSistema();
        LocalDateTime inicio = LocalDateTime.now();
        long t0 = System.nanoTime();

        Process proceso = new ProcessBuilder(cmd).start();
        List<String> lineas = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(proceso.getInputStream(), StandardCharsets.UTF_8))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                lineas.add(linea);
            }
        }
        int code = proceso.waitFor();
        registrar("M04-M4.1-Stdout", proceso.pid(), cmd, inicio, t0, code,
                String.join(System.lineSeparator(), lineas), "", "Captura directa de getInputStream().");
        return lineas;
    }

    /** M4.2: Captura de errores mediante {@code Process.getErrorStream()} sobre un caso controlado.
        @return resultado separado con lineas de stdout y stderr */

    public ResultadoFlujosSeparados capturarErrorControlado() throws IOException, InterruptedException {
        List<String> cmd = comandoTareaAuxiliar("ERROR_CONTROLADO");
        LocalDateTime inicio = LocalDateTime.now();
        long t0 = System.nanoTime();

        Process proceso = new ProcessBuilder(cmd).start();
        List<String> stdout = new ArrayList<>();
        List<String> stderr = new ArrayList<>();

        try (BufferedReader outBr = new BufferedReader(new InputStreamReader(proceso.getInputStream(), StandardCharsets.UTF_8));
             BufferedReader errBr = new BufferedReader(new InputStreamReader(proceso.getErrorStream(), StandardCharsets.UTF_8))) {
            String linea;
            while ((linea = outBr.readLine()) != null) {
                stdout.add(linea);
            }
            while ((linea = errBr.readLine()) != null) {
                stderr.add(linea);
            }
        }
        int code = proceso.waitFor();
        registrar("M04-M4.2-Stderr", proceso.pid(), cmd, inicio, t0, code,
                String.join(System.lineSeparator(), stdout),
                String.join(System.lineSeparator(), stderr),
                "Captura separada de getErrorStream() con error controlado.");
        return new ResultadoFlujosSeparados(code, stdout, stderr);
    }

    /**
     * M4.3: Demostracion de {@code redirectErrorStream(true)} combinando stdout y stderr
        en un unico flujo cronologico frente a la captura separada.
        @return lineas combinadas recibidas desde {@code getInputStream()} */

    public List<String> demostrarCombinacionFlujos() throws IOException, InterruptedException {
        List<String> cmd = comandoTareaAuxiliar("MIXTO");
        LocalDateTime inicio = LocalDateTime.now();
        long t0 = System.nanoTime();

        ProcessBuilder pb = new ProcessBuilder(cmd);
        pb.redirectErrorStream(true);
        Process proceso = pb.start();

        List<String> combinado = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(proceso.getInputStream(), StandardCharsets.UTF_8))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                combinado.add(linea);
            }
        }
        int code = proceso.waitFor();
        registrar("M04-M4.3-RedirectErr", proceso.pid(), cmd, inicio, t0, code,
                String.join(System.lineSeparator(), combinado), "",
                "Demostracion de redirectErrorStream(true).");
        return combinado;
    }

    /** M4.4: Registro de salida y errores en ficheros usando {@link ProcessBuilder.Redirect}.
       @param sobrescribir true para {@code Redirect.to}, false para {@code Redirect.appendTo}
       @return ruta de los ficheros generados (salida y errores) */

    public ResultadoFicherosLog registrarEnFicheros(boolean sobrescribir) throws IOException, InterruptedException {
        ValidadorRutas.asegurarDirectorio(dirLogs);
        Path ficheroSalida = dirLogs.resolve("m04_salida.txt").toAbsolutePath().normalize();
        Path ficheroErrores = dirLogs.resolve("m04_errores.txt").toAbsolutePath().normalize();

        List<String> cmd = comandoTareaAuxiliar("MIXTO");
        LocalDateTime inicio = LocalDateTime.now();
        long t0 = System.nanoTime();

        ProcessBuilder pb = new ProcessBuilder(cmd);
        if (sobrescribir) {
            pb.redirectOutput(ProcessBuilder.Redirect.to(ficheroSalida.toFile()));
        } else {
            pb.redirectOutput(ProcessBuilder.Redirect.appendTo(ficheroSalida.toFile()));
        }
        pb.redirectError(ProcessBuilder.Redirect.to(ficheroErrores.toFile()));

        Process proceso = pb.start();
        int code = proceso.waitFor();

        String contenidoOut = Files.exists(ficheroSalida) ? Files.readString(ficheroSalida, StandardCharsets.UTF_8) : "";
        String contenidoErr = Files.exists(ficheroErrores) ? Files.readString(ficheroErrores, StandardCharsets.UTF_8) : "";

        registrar("M04-M4.4-Ficheros", proceso.pid(), cmd, inicio, t0, code,
                contenidoOut, contenidoErr,
                sobrescribir ? "Salida sobrescrita y errores en fichero independiente."
                        : "Salida anadida (append) y errores en fichero independiente.");

        return new ResultadoFicherosLog(ficheroSalida, ficheroErrores, contenidoOut, contenidoErr);
    }

    /** M4.5: Comunicacion bidireccional padre-hijo con {@code EcoLector} usando
     {@code getOutputStream()} y {@link PrintWriter}, enviando lineas y cerrando limpiamente.

     @param mensajes lineas a enviar al proceso hijo
     @param enviarInstruccionFin true para enviar "FIN" antes de cerrar el flujo
     @return lineas de respuesta recibidas desde EcoLector */

    public List<String> comunicarConEcoLector(List<String> mensajes, boolean enviarInstruccionFin)
            throws IOException, InterruptedException {
        if (mensajes == null || mensajes.isEmpty()) {
            throw new IllegalArgumentException("Debe indicar al menos un mensaje para enviar a EcoLector.");
        }

        List<String> cmd = List.of(
                ValidadorRutas.obtenerEjecutableJava(),
                "-cp",
                ValidadorRutas.obtenerClasspathActual(),
                "es.ilerna.psp.gmm.worker.EcoLector"
        );

        LocalDateTime inicio = LocalDateTime.now();
        long t0 = System.nanoTime();

        ProcessBuilder pb = new ProcessBuilder(cmd);
        pb.redirectErrorStream(true);
        Process proceso = pb.start();

        // Escritura hacia la entrada estandar del hijo mediante PrintWriter en UTF-8
        try (PrintWriter escritor = new PrintWriter(
                new OutputStreamWriter(proceso.getOutputStream(), StandardCharsets.UTF_8), true)) {
            for (String msg : mensajes) {
                escritor.println(msg);
            }
            if (enviarInstruccionFin) {
                escritor.println("FIN");
            }
            escritor.flush();
        } // Al salir del try-with-resources se cierra stdin del hijo (EOF) si no se envio FIN

        List<String> respuestas = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(proceso.getInputStream(), StandardCharsets.UTF_8))) {
            String linea;
            while ((linea = br.readLine()) != null) {
                respuestas.add(linea);
            }
        }

        int code = proceso.waitFor();
        registrar("M04-M4.5-EcoLector", proceso.pid(), cmd, inicio, t0, code,
                String.join(System.lineSeparator(), respuestas), "",
                "Comunicacion bidireccional padre-hijo con EcoLector.");
        return respuestas;
    }

    /** M4.6: Demostracion independiente de {@code inheritIO()}, heredando la consola del proceso padre.

        @return codigo de salida del proceso hijo */

    public int demostrarInheritIO() throws IOException, InterruptedException {
        List<String> cmd = comandoTareaAuxiliar("OK", "Salida heredada directamente mediante inheritIO()");
        LocalDateTime inicio = LocalDateTime.now();
        long t0 = System.nanoTime();

        ProcessBuilder pb = new ProcessBuilder(cmd);
        // inheritIO() conecta stdin, stdout y stderr del hijo directamente con la consola del padre.
        // Es incompatible con la lectura simultanea mediante getInputStream() o redirectOutput(File).
        pb.inheritIO();

        Process proceso = pb.start();
        int code = proceso.waitFor();
        registrar("M04-M4.6-InheritIO", proceso.pid(), cmd, inicio, t0, code,
                "(heredado en consola)", "(heredado en consola)",
                "Demostracion de inheritIO() independiente de otras redirecciones.");
        return code;
    }

    private List<String> construirComandoInfoSistema() {
        if (SistemaOperativo.detectar() == SistemaOperativo.WINDOWS) {
            return List.of("cmd.exe", "/c", "echo GMM-Java M4.1 Salida Estandar & hostname");
        }
        return List.of("sh", "-c", "echo 'GMM-Java M4.1 Salida Estandar' && hostname");
    }

    private List<String> comandoTareaAuxiliar(String... args) {
        List<String> cmd = new ArrayList<>();
        cmd.add(ValidadorRutas.obtenerEjecutableJava());
        cmd.add("-cp");
        cmd.add(ValidadorRutas.obtenerClasspathActual());
        cmd.add("es.ilerna.psp.gmm.worker.TareaAuxiliar");
        cmd.addAll(List.of(args));
        return cmd;
    }

    private void registrar(String modulo, long pid, List<String> cmd, LocalDateTime inicio,
                           long nanoInicio, int code, String stdout, String stderr, String detalle) {
        long duracionMs = Math.max(0L, Duration.ofNanos(System.nanoTime() - nanoInicio).toMillis());
        RegistroEjecucion reg = new RegistroEjecucion(
                modulo, pid, cmd, null, inicio, LocalDateTime.now(), duracionMs,
                code, code == 0 ? EstadoProceso.COMPLETADO : EstadoProceso.ERROR,
                stdout, stderr, detalle
        );
        RegistroHistorico.registrar(reg);
    }

    /** Resultado de captura separada stdout/stderr. */
    public record ResultadoFlujosSeparados(int codigoSalida, List<String> stdout, List<String> stderr) {
    }

    /** Resultado del registro persistente en ficheros de salida y error. */
    public record ResultadoFicherosLog(Path ficheroSalida, Path ficheroErrores, String contenidoSalida, String contenidoErrores) {
    }
}
