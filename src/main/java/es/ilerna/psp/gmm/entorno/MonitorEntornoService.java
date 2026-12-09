package es.ilerna.psp.gmm.entorno;

import java.util.LinkedHashMap;
import java.util.Map;

/** Servicio del Modulo 01 encargado de recopilar informacion del sistema operativo,
    maquina virtual Java (JVM) y variables de entorno mediante APIs estandar. */

public class MonitorEntornoService {

    private static final String NO_DISPONIBLE = "No disponible";

    /** Recopila de forma segura toda la informacion de entorno solicitada por el Modulo 01.

        @return objeto {@link InfoEntorno} con los datos capturados */
    public InfoEntorno obtenerInformacion() {
        SistemaOperativo so = SistemaOperativo.detectar();

        String nombreOs = leerPropiedad("os.name");
        String versionOs = leerPropiedad("os.version");
        String arquitecturaOs = leerPropiedad("os.arch");
        String versionJava = leerPropiedad("java.version");
        String proveedorJava = leerPropiedad("java.vendor");
        String dirTrabajo = leerPropiedad("user.dir");
        String dirUsuario = leerPropiedad("user.home");
        String dirTemporal = leerPropiedad("java.io.tmpdir");

        Runtime runtime = Runtime.getRuntime();
        int procesadores = runtime.availableProcessors();
        long memTotal = runtime.totalMemory();
        long memLibre = runtime.freeMemory();
        long memMax = runtime.maxMemory();

        Map<String, String> env = new ProcessBuilder().environment();
        Map<String, String> relevantes = new LinkedHashMap<>();
        relevantes.put("PATH", buscarVariableSinDistincionMayusculas(env, "PATH"));
        relevantes.put("JAVA_HOME", buscarVariableSinDistincionMayusculas(env, "JAVA_HOME"));

        if (so == SistemaOperativo.WINDOWS) {
            relevantes.put("TEMP", buscarVariableSinDistincionMayusculas(env, "TEMP"));
            relevantes.put("TMP", buscarVariableSinDistincionMayusculas(env, "TMP"));
        } else if (so == SistemaOperativo.LINUX) {
            relevantes.put("HOME", buscarVariableSinDistincionMayusculas(env, "HOME"));
        } else {
            relevantes.put("HOME", buscarVariableSinDistincionMayusculas(env, "HOME"));
            relevantes.put("TMPDIR", buscarVariableSinDistincionMayusculas(env, "TMPDIR"));
        }

        return new InfoEntorno(
                so, nombreOs, versionOs, arquitecturaOs, versionJava, proveedorJava,
                dirTrabajo, dirUsuario, dirTemporal,
                procesadores, memTotal, memLibre, memMax, relevantes
        );
    }

    private String leerPropiedad(String clave) {
        try {
            String valor = System.getProperty(clave);
            return (valor == null || valor.isBlank()) ? NO_DISPONIBLE : valor;
        } catch (SecurityException e) {
            return "Acceso restringido";
        }
    }

    private String buscarVariableSinDistincionMayusculas(Map<String, String> env, String nombre) {
        if (env == null) {
            return NO_DISPONIBLE;
        }
        if (env.containsKey(nombre)) {
            String v = env.get(nombre);
            return (v == null || v.isBlank()) ? NO_DISPONIBLE : v;
        }
        for (Map.Entry<String, String> entry : env.entrySet()) {
            if (entry.getKey() != null && entry.getKey().equalsIgnoreCase(nombre)) {
                String v = entry.getValue();
                return (v == null || v.isBlank()) ? NO_DISPONIBLE : v;
            }
        }
        return NO_DISPONIBLE;
    }

    /** Convierte bytes a megabytes con formato legible.

        @param bytes cantidad en bytes
        @return texto formateado en MB */

    public static String formatearMegabytes(long bytes) {
        if (bytes == Long.MAX_VALUE) {
            return "Sin limite definido";
        }
        double mb = bytes / (1024.0 * 1024.0);
        return String.format("%.2f MB (%d bytes)", mb, bytes);
    }
}
