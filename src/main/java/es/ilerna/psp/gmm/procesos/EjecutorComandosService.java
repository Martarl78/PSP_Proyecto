package es.ilerna.psp.gmm.procesos;

import es.ilerna.psp.gmm.entorno.SistemaOperativo;
import es.ilerna.psp.gmm.util.RegistroHistorico;
import es.ilerna.psp.gmm.util.ValidadorRutas;

import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Servicio del Modulo 02: Ejecutor de comandos multiplataforma.
 * Traduce operaciones logicas en comandos nativos de Windows o Linux con argumentos separados. */
public class EjecutorComandosService {

    /** Operaciones controladas disponibles en el Modulo 02. */
    public enum OperacionComando {
        LISTAR_ARCHIVOS("Listar archivos"),
        INFO_RED("Mostrar informacion de red"),
        NOMBRE_EQUIPO("Obtener nombre del equipo"),
        VERSION_JAVA("Consultar version de Java"),
        CLASE_JAVA_AUXILIAR("Ejecutar clase Java auxiliar (TareaAuxiliar)");

        private final String descripcion;

        OperacionComando(String descripcion) {
            this.descripcion = descripcion;
        }

        public String getDescripcion() {
            return descripcion;
        }
    }

    private final ProcesoEjecutor ejecutor;

    public EjecutorComandosService(ProcesoEjecutor ejecutor) {
        this.ejecutor = ejecutor;
    }

    /** Construye y ejecuta la operacion seleccionada usando {@link ProcessBuilder} con argumentos separados.

     * @param operacion operacion controlada elegida
     * @param directorioTrabajo directorio de trabajo validado (o null para usar el actual)
     * @param argumentosExtra argumentos dinamicos opcionales (por ejemplo, modo para TareaAuxiliar)
     * @return registro resultante de la ejecucion */

    public RegistroEjecucion ejecutarOperacion(
            OperacionComando operacion,
            Path directorioTrabajo,
            List<String> argumentosExtra) {

        SistemaOperativo so = SistemaOperativo.detectar();
        if (!so.esSoportado()) {
            RegistroEjecucion noSoportado = new RegistroEjecucion(
                    "M02", null, List.of(operacion.name()),
                    directorioTrabajo != null ? directorioTrabajo.toString() : null,
                    LocalDateTime.now(), LocalDateTime.now(), 0L, null,
                    EstadoProceso.NO_SOPORTADO, "", "",
                    "Sistema operativo no soportado para ejecucion de comandos especificos: " + System.getProperty("os.name")
            );
            RegistroHistorico.registrar(noSoportado);
            return noSoportado;
        }

        List<String> comando = construirComando(operacion, so, argumentosExtra);
        if (comando.isEmpty()) {
            RegistroEjecucion noDisponible = new RegistroEjecucion(
                    "M02", null, List.of(operacion.name()),
                    directorioTrabajo != null ? directorioTrabajo.toString() : null,
                    LocalDateTime.now(), LocalDateTime.now(), 0L, null,
                    EstadoProceso.NO_SOPORTADO, "", "",
                    "Comando no disponible en este sistema operativo."
            );
            RegistroHistorico.registrar(noDisponible);
            return noDisponible;
        }

        // Comprobacion previa de disponibilidad del ejecutable en el SO cuando procede
        String ejecutable = comando.get(0);
        if (operacion != OperacionComando.VERSION_JAVA && operacion != OperacionComando.CLASE_JAVA_AUXILIAR
                && !ejecutor.estaComandoDisponible(ejecutable)) {
            RegistroEjecucion noDisponible = new RegistroEjecucion(
                    "M02", null, comando,
                    directorioTrabajo != null ? directorioTrabajo.toString() : null,
                    LocalDateTime.now(), LocalDateTime.now(), 0L, null,
                    EstadoProceso.NO_SOPORTADO, "", "",
                    "Comando no disponible en el sistema operativo: '" + ejecutable + "' no encontrado en PATH."
            );
            RegistroHistorico.registrar(noDisponible);
            return noDisponible;
        }

        // java -version escribe habitualmente en stderr; combinamos flujos solo para mostrarlo junto si es version Java
        boolean combinar = (operacion == OperacionComando.VERSION_JAVA);
        return ejecutor.ejecutar("M02", comando, directorioTrabajo, 15, combinar);
    }

    /** Construye la lista de argumentos separados para el comando multiplataforma.

     * @param operacion operacion logica
     * @param so sistema operativo detectado
     * @param argumentosExtra parametros dinamicos adicionales
     * @return lista inmutable o modificable de argumentos */

    public List<String> construirComando(OperacionComando operacion, SistemaOperativo so, List<String> argumentosExtra) {
        List<String> cmd = new ArrayList<>();
        List<String> extras = (argumentosExtra == null) ? List.of() : argumentosExtra;

        switch (operacion) {
            case LISTAR_ARCHIVOS -> {
                if (so == SistemaOperativo.WINDOWS) {
                    cmd.add("cmd.exe");
                    cmd.add("/c");
                    cmd.add("dir");
                } else {
                    cmd.add("ls");
                    cmd.add("-la");
                }
                for (String arg : extras) {
                    if (arg != null && !arg.isBlank()) {
                        cmd.add(arg);
                    }
                }
            }
            case INFO_RED -> {
                if (so == SistemaOperativo.WINDOWS) {
                    cmd.add("ipconfig");
                } else {
                    if (ejecutor.estaComandoDisponible("ip")) {
                        cmd.add("ip");
                        cmd.add("addr");
                    } else if (ejecutor.estaComandoDisponible("ifconfig")) {
                        cmd.add("ifconfig");
                    } else if (ejecutor.estaComandoDisponible("hostname")) {
                        cmd.add("hostname");
                        cmd.add("-I");
                    } else {
                        return List.of();
                    }
                }
            }
            case NOMBRE_EQUIPO -> cmd.add("hostname");
            case VERSION_JAVA -> {
                cmd.add(ValidadorRutas.obtenerEjecutableJava());
                cmd.add("-version");
            }
            case CLASE_JAVA_AUXILIAR -> {
                cmd.add(ValidadorRutas.obtenerEjecutableJava());
                cmd.add("-cp");
                cmd.add(ValidadorRutas.obtenerClasspathActual());
                cmd.add("es.ilerna.psp.gmm.worker.TareaAuxiliar");
                if (extras.isEmpty()) {
                    cmd.add("OK");
                    cmd.add("Invocado desde Modulo 02");
                } else {
                    for (String arg : extras) {
                        if (arg != null && !arg.isBlank()) {
                            cmd.add(arg);
                        }
                    }
                }
            }
        }
        return cmd;
    }
}
