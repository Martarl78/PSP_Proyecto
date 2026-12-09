package es.ilerna.psp.gmm.worker;

import es.ilerna.psp.gmm.util.ValidadorRutas;

import java.io.BufferedReader;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

/** Proceso secundario del Modulo 05 (M5.2) encargado de contar las apariciones
 * de una vocal concreta (sin distinguir mayusculas/minusculas ni incluir acentuadas)
 * en un fichero UTF-8 y guardar el resultado en otro fichero. */
public final class ProcesadorFichero {

    private static final List<Character> VOCALES_VALIDAS = List.of('A', 'E', 'I', 'O', 'U');

    private ProcesadorFichero() {
    }

    /** Punto de entrada del proceso hijo.
     *
     * @param args {@code <rutaFicheroEntrada> <vocal> <rutaFicheroResultado>} */

    public static void main(String[] args) {
        if (args.length < 3) {
            System.err.println("[ProcesadorFichero][ERROR] Uso: ProcesadorFichero <fichero_entrada> <vocal> <fichero_salida>");
            System.exit(1);
        }

        String rutaEntrada = args[0];
        String vocalArg = args[1].trim().toUpperCase();
        String rutaSalida = args[2];

        if (vocalArg.length() != 1 || !VOCALES_VALIDAS.contains(vocalArg.charAt(0))) {
            System.err.println("[ProcesadorFichero][ERROR] Vocal no valida: '" + args[1] + "'. Debe ser A, E, I, O o U.");
            System.exit(2);
        }

        char vocalObjetivo = vocalArg.charAt(0);

        try {
            Path ficheroEntrada = ValidadorRutas.validarFicheroLegible(rutaEntrada);
            long total = contarVocalEnFichero(ficheroEntrada, vocalObjetivo);

            Path ficheroSalida = Paths.get(rutaSalida).toAbsolutePath().normalize();
            if (ficheroSalida.getParent() != null) {
                ValidadorRutas.asegurarDirectorio(ficheroSalida.getParent());
            }

            String contenidoResultado = String.format(
                    "Vocal=%c%nTotal=%d%nFichero=%s%nPID=%d%n",
                    vocalObjetivo, total, ficheroEntrada.getFileName(), ProcessHandle.current().pid()
            );
            Files.writeString(ficheroSalida, contenidoResultado, StandardCharsets.UTF_8);
            System.out.printf("Vocal %c procesada: %d ocurrencias -> %s%n",
                    vocalObjetivo, total, ficheroSalida.getFileName());
        } catch (IllegalArgumentException | IOException e) {
            System.err.println("[ProcesadorFichero][ERROR] " + e.getMessage());
            System.exit(3);
        }
    }

    /** Cuenta las apariciones de la vocal indicada en un fichero UTF-8,
     * sin distinguir mayusculas y minusculas (las vocales acentuadas se consideran distintas).
     *
     * @param fichero ruta del fichero legible
     * @param vocalMayuscula vocal objetivo en mayuscula ('A','E','I','O','U')
     * @return numero total de apariciones
     * @throws IOException si ocurre un error de lectura */

    public static long contarVocalEnFichero(Path fichero, char vocalMayuscula) throws IOException {
        char objetivoMin = Character.toLowerCase(vocalMayuscula);
        char objetivoMay = Character.toUpperCase(vocalMayuscula);
        long contador = 0;

        try (BufferedReader br = Files.newBufferedReader(fichero, StandardCharsets.UTF_8)) {
            int ch;
            while ((ch = br.read()) != -1) {
                if (ch == objetivoMin || ch == objetivoMay) {
                    contador++;
                }
            }
        }
        return contador;
    }
}
