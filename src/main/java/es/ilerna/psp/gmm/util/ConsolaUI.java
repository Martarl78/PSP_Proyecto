package es.ilerna.psp.gmm.util;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

/** Utilidad centralizada para la interaccion con el usuario por consola.
 * Separa la lectura/formato de entrada y salida de la logica de negocio. */

public final class ConsolaUI {

    private static final Scanner SCANNER = new Scanner(System.in, StandardCharsets.UTF_8);

    static {
        try {
            System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
            System.setErr(new PrintStream(System.err, true, StandardCharsets.UTF_8));
        } catch (Exception ignored) {
            // Si no fuera posible reconfigurar el encoding de salida, se mantiene el predeterminado.
        }
    }

    private ConsolaUI() {
    }

    /** Imprime un titulo encuadrado con linea separadora.

     * @param titulo texto del encabezado */

    public static void imprimirCabecera(String titulo) {
        System.out.println();
        System.out.println("====================================================");
        System.out.println("  " + titulo);
        System.out.println("====================================================");
    }

    /** Imprime una subseccion visual.

     * @param subtitulo texto de la subseccion */

    public static void imprimirSubtitulo(String subtitulo) {
        System.out.println();
        System.out.println("--- " + subtitulo + " ---");
    }

    /** Lee una linea de texto no vacia o permite vacia si se indica.

     * @param mensaje texto mostrado antes de leer
     * @param permitirVacio true para aceptar cadena vacia
     * @return cadena introducida (recortada con trim) */

    public static String leerTexto(String mensaje, boolean permitirVacio) {
        while (true) {
            System.out.print(mensaje);
            if (!SCANNER.hasNextLine()) {
                return "";
            }
            String entrada = SCANNER.nextLine().trim();
            if (!entrada.isEmpty() || permitirVacio) {
                return entrada;
            }
            System.out.println("[AVISO] El valor no puede estar vacio. Intentelo de nuevo.");
        }
    }

    /** Lee una cadena con valor por defecto si el usuario pulsa Enter.

     * @param mensaje mensaje a mostrar
     * @param valorPorDefecto valor devuelto ante entrada vacia
     * @return texto introducido o valorPorDefecto */

    public static String leerTextoConDefecto(String mensaje, String valorPorDefecto) {
        System.out.print(mensaje + " [" + valorPorDefecto + "]: ");
        if (!SCANNER.hasNextLine()) {
            return valorPorDefecto;
        }
        String entrada = SCANNER.nextLine().trim();
        return entrada.isEmpty() ? valorPorDefecto : entrada;
    }

    /** Lee un numero entero dentro de un rango inclusivo.

     * @param mensaje mensaje a mostrar
     * @param minimo valor minimo permitido
     * @param maximo valor maximo permitido
     * @return entero valido dentro del rango */

    public static int leerEntero(String mensaje, int minimo, int maximo) {
        while (true) {
            System.out.print(mensaje);
            if (!SCANNER.hasNextLine()) {
                return minimo;
            }
            String entrada = SCANNER.nextLine().trim();
            try {
                int valor = Integer.parseInt(entrada);
                if (valor < minimo || valor > maximo) {
                    System.out.printf("[AVISO] Introduzca un numero entre %d y %d.%n", minimo, maximo);
                } else {
                    return valor;
                }
            } catch (NumberFormatException e) {
                System.out.println("[AVISO] Entrada no valida. Debe introducir un numero entero.");
            }
        }
    }

    /** Pregunta si/no al usuario.

     * @param mensaje pregunta
     * @return true si responde s/si */

    public static boolean leerConfirmacion(String mensaje) {
        while (true) {
            String resp = leerTexto(mensaje + " (s/n): ", false).toLowerCase();
            if ("s".equals(resp) || "si".equals(resp)) {
                return true;
            }
            if ("n".equals(resp) || "no".equals(resp)) {
                return false;
            }
            System.out.println("[AVISO] Responda con 's' o 'n'.");
        }
    }

    /** Pausa la ejecucion hasta que el usuario pulse Enter. */

    public static void pausar() {
        System.out.print("\nPulse ENTER para continuar...");
        if (SCANNER.hasNextLine()) {
            SCANNER.nextLine();
        }
    }
}
