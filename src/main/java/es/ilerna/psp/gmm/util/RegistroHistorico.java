package es.ilerna.psp.gmm.util;

import es.ilerna.psp.gmm.procesos.RegistroEjecucion;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Repositorio centralizado de registros de ejecucion en memoria y en fichero UTF-8
 * ({@code logs/historial_ejecuciones.log}). */

public final class RegistroHistorico {

    private static final Path FICHERO_LOG = Paths.get("logs", "historial_ejecuciones.log");
    private static final List<RegistroEjecucion> REGISTROS_SESION = new ArrayList<>();

    private RegistroHistorico() {
    }

    /** Registra una ejecucion en memoria y la anade de forma persistente al log en disco.

     * @param registro registro de ejecucion a almacenar */

    public static synchronized void registrar(RegistroEjecucion registro) {
        if (registro == null) {
            return;
        }
        REGISTROS_SESION.add(registro);
        try {
            ValidadorRutas.asegurarDirectorio(FICHERO_LOG.getParent());
            String linea = registro.toLineaLog() + System.lineSeparator();
            Files.writeString(
                    FICHERO_LOG,
                    linea,
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND
            );
        } catch (IOException e) {
            System.err.println("[AVISO] No se pudo guardar el registro en disco: " + e.getMessage());
        }
    }

    /** Devuelve una vista inmutable de los registros capturados durante la sesion actual.

     * @return lista de registros en memoria */

    public static synchronized List<RegistroEjecucion> obtenerRegistrosSesion() {
        return Collections.unmodifiableList(new ArrayList<>(REGISTROS_SESION));
    }

    /** Lee todas las lineas persistidas en {@code logs/historial_ejecuciones.log}.
     *
     * @return lista de lineas del historial persistente */

    public static synchronized List<String> leerHistorialEnDisco() {
        if (!Files.exists(FICHERO_LOG)) {
            return List.of();
        }
        try {
            return Files.readAllLines(FICHERO_LOG, StandardCharsets.UTF_8);
        } catch (IOException e) {
            return List.of("[ERROR] No se pudo leer el fichero de historial: " + e.getMessage());
        }
    }

    /** Devuelve la ruta normalizada del fichero principal de historial.
     *
     * @return ruta al fichero de log */

    public static Path getRutaFicheroLog() {
        return FICHERO_LOG.toAbsolutePath().normalize();
    }
}
