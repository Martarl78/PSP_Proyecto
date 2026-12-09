package es.ilerna.psp.gmm.util;

import es.ilerna.psp.gmm.entorno.SistemaOperativo;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.nio.file.Paths;

/** Utilidades para validacion de rutas, directorios y localizacion del entorno Java. */

public final class ValidadorRutas {

    private ValidadorRutas() {
    }

    /** Valida que una ruta corresponda a un directorio existente y accesible.

     * @param rutaTexto cadena con la ruta del directorio
     * @return Path normalizado si es valido
     * @throws IllegalArgumentException si la ruta es nula, vacia, no existe o no es legible */

    public static Path validarDirectorioExistente(String rutaTexto) {
        if (rutaTexto == null || rutaTexto.isBlank()) {
            throw new IllegalArgumentException("La ruta del directorio no puede estar vacia.");
        }
        try {
            Path ruta = Paths.get(rutaTexto).toAbsolutePath().normalize();
            if (!Files.exists(ruta)) {
                throw new IllegalArgumentException("El directorio no existe: " + ruta);
            }
            if (!Files.isDirectory(ruta)) {
                throw new IllegalArgumentException("La ruta indicada no es un directorio: " + ruta);
            }
            if (!Files.isReadable(ruta)) {
                throw new IllegalArgumentException("No hay permisos de lectura sobre el directorio: " + ruta);
            }
            return ruta;
        } catch (InvalidPathException e) {
            throw new IllegalArgumentException("La ruta tiene un formato invalido: " + rutaTexto, e);
        }
    }

    /** Valida que una ruta corresponda a un fichero regular existente y legible.

     * @param rutaTexto ruta del fichero
     * @return Path normalizado del fichero
     * @throws IllegalArgumentException si el fichero no existe o no se puede leer */

    public static Path validarFicheroLegible(String rutaTexto) {
        if (rutaTexto == null || rutaTexto.isBlank()) {
            throw new IllegalArgumentException("La ruta del fichero no puede estar vacia.");
        }
        try {
            Path ruta = Paths.get(rutaTexto).toAbsolutePath().normalize();
            if (!Files.exists(ruta)) {
                throw new IllegalArgumentException("El fichero no existe: " + ruta);
            }
            if (!Files.isRegularFile(ruta)) {
                throw new IllegalArgumentException("La ruta no corresponde a un fichero regular: " + ruta);
            }
            if (!Files.isReadable(ruta)) {
                throw new IllegalArgumentException("El fichero no tiene permisos de lectura: " + ruta);
            }
            return ruta;
        } catch (InvalidPathException e) {
            throw new IllegalArgumentException("Formato de ruta invalido: " + rutaTexto, e);
        }
    }

    /** Crea un directorio (y sus padres) si todavia no existe.

     * @param directorio ruta del directorio
     * @return Path absoluto normalizado
     * @throws IOException si ocurre un error al crearlo */

    public static Path asegurarDirectorio(Path directorio) throws IOException {
        Path normalizado = directorio.toAbsolutePath().normalize();
        if (!Files.exists(normalizado)) {
            Files.createDirectories(normalizado);
        }
        return normalizado;
    }

    /** Devuelve la ruta al ejecutable 'java' de la JVM actual de forma multiplataforma.
     *
     * @return ruta al binario java/java.exe o "java" como alternativa */

    public static String obtenerEjecutableJava() {
        String javaHome = System.getProperty("java.home");
        if (javaHome != null && !javaHome.isBlank()) {
            String nombreBinario = SistemaOperativo.detectar() == SistemaOperativo.WINDOWS ? "java.exe" : "java";
            Path candidato = Paths.get(javaHome, "bin", nombreBinario);
            if (Files.isRegularFile(candidato)) {
                return candidato.toAbsolutePath().toString();
            }
        }
        return "java";
    }

    /** Obtiene el classpath actual en ejecucion para lanzar clases auxiliares Java.
     *
     * @return cadena de classpath valida */

    public static String obtenerClasspathActual() {
        String cp = System.getProperty("java.class.path");
        return (cp == null || cp.isBlank()) ? "." : cp;
    }
}
