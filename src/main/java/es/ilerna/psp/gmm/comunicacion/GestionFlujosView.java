package es.ilerna.psp.gmm.comunicacion;

import es.ilerna.psp.gmm.comunicacion.GestionFlujosService.ResultadoFicherosLog;
import es.ilerna.psp.gmm.comunicacion.GestionFlujosService.ResultadoFlujosSeparados;
import es.ilerna.psp.gmm.util.ConsolaUI;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

/** Interfaz de consola del Modulo 04: Gestion de entrada, salida y logs de procesos. */
public class GestionFlujosView {

    private final GestionFlujosService service;

    public GestionFlujosView(GestionFlujosService service) {
        this.service = service;
    }

    /** Muestra el submenu del Modulo 04. */
    public void mostrarMenu() {
        boolean volver = false;
        while (!volver) {
            ConsolaUI.imprimirCabecera("MODULO 04 | GESTION DE ENTRADA, SALIDA Y LOGS");
            System.out.println("[1] M4.1 Capturar salida estandar (getInputStream + BufferedReader)");
            System.out.println("[2] M4.2 Capturar flujo de errores controlado (getErrorStream)");
            System.out.println("[3] M4.3 Combinar flujos (redirectErrorStream(true)) y comparativa");
            System.out.println("[4] M4.4 Guardar salida (sobrescribir/anadir) y errores en ficheros");
            System.out.println("[5] M4.5 Comunicacion bidireccional padre-hijo con EcoLector");
            System.out.println("[6] M4.6 Demostracion de herencia de consola (inheritIO)");
            System.out.println("[0] Volver al menu principal");

            int opcion = ConsolaUI.leerEntero("Seleccione una opcion: ", 0, 6);
            try {
                switch (opcion) {
                    case 0 -> volver = true;
                    case 1 -> ejecutarM41();
                    case 2 -> ejecutarM42();
                    case 3 -> ejecutarM43();
                    case 4 -> ejecutarM44();
                    case 5 -> ejecutarM45();
                    case 6 -> ejecutarM46();
                }
            } catch (IOException | InterruptedException e) {
                if (e instanceof InterruptedException) {
                    Thread.currentThread().interrupt();
                }
                System.out.println("[ERROR] Fallo durante la gestion de flujos: " + e.getMessage());
                ConsolaUI.pausar();
            }
        }
    }

    private void ejecutarM41() throws IOException, InterruptedException {
        ConsolaUI.imprimirSubtitulo("M4.1 Captura de salida estandar");
        List<String> lineas = service.capturarSalidaEstandar();
        lineas.forEach(System.out::println);
        ConsolaUI.pausar();
    }

    private void ejecutarM42() throws IOException, InterruptedException {
        ConsolaUI.imprimirSubtitulo("M4.2 Captura de errores (caso controlado)");
        ResultadoFlujosSeparados res = service.capturarErrorControlado();
        System.out.println("Codigo de salida: " + res.codigoSalida());
        System.out.println("STDOUT:");
        res.stdout().forEach(l -> System.out.println("  " + l));
        System.out.println("STDERR:");
        res.stderr().forEach(l -> System.out.println("  " + l));
        ConsolaUI.pausar();
    }

    private void ejecutarM43() throws IOException, InterruptedException {
        ConsolaUI.imprimirSubtitulo("M4.3 Combinacion de flujos con redirectErrorStream(true)");
        List<String> lineas = service.demostrarCombinacionFlujos();
        lineas.forEach(System.out::println);
        System.out.println("\n[EXPLICACION TECNICA]");
        System.out.println("- Con redirectErrorStream(true), stderr se fusiona con stdout en un unico flujo.");
        System.out.println("  Ventaja: mantiene el orden cronologico de mensajes y evita bloqueos si no se leen");
        System.out.println("  dos tuberias por separado. Desventaja: no se puede distinguir por stream que linea");
        System.out.println("  fue salida normal y cual fue error sin usar prefijos o captura separada.");
        ConsolaUI.pausar();
    }

    private void ejecutarM44() throws IOException, InterruptedException {
        ConsolaUI.imprimirSubtitulo("M4.4 Registro en ficheros");
        System.out.println("[1] Sobrescribir fichero de salida (Redirect.to)");
        System.out.println("[2] Anadir al fichero existente (Redirect.appendTo)");
        int modo = ConsolaUI.leerEntero("Modo de escritura en salida: ", 1, 2);

        ResultadoFicherosLog res = service.registrarEnFicheros(modo == 1);
        System.out.println("Fichero de salida  : " + res.ficheroSalida());
        System.out.println("Fichero de errores : " + res.ficheroErrores());
        System.out.println("\n--- Contenido actual del fichero de salida ---");
        System.out.println(res.contenidoSalida());
        System.out.println("--- Contenido del fichero de errores ---");
        System.out.println(res.contenidoErrores());
        ConsolaUI.pausar();
    }

    private void ejecutarM45() throws IOException, InterruptedException {
        ConsolaUI.imprimirSubtitulo("M4.5 Comunicacion bidireccional con EcoLector");
        System.out.println("Introduzca lineas para enviar al proceso hijo EcoLector.");
        System.out.println("Escriba 'FIN' para terminar (o pulse Enter vacio tras al menos 1 mensaje para cerrar entrada).");

        List<String> mensajes = new ArrayList<>();
        boolean enviarFin = false;
        while (true) {
            String texto = ConsolaUI.leerTexto("Mensaje #" + (mensajes.size() + 1) + ": ", !mensajes.isEmpty());
            if (texto.isEmpty()) {
                break;
            }
            if ("FIN".equalsIgnoreCase(texto)) {
                enviarFin = true;
                break;
            }
            mensajes.add(texto);
        }

        if (mensajes.isEmpty()) {
            mensajes.add("Hola EcoLector desde GMM-Java");
            mensajes.add("Comunicacion padre-hijo mediante getOutputStream y PrintWriter");
            enviarFin = true;
            System.out.println("Se usaran mensajes de demostracion por defecto.");
        }

        List<String> respuestas = service.comunicarConEcoLector(mensajes, enviarFin);
        System.out.println("\n--- Respuestas recibidas desde EcoLector ---");
        respuestas.forEach(System.out::println);
        ConsolaUI.pausar();
    }

    private void ejecutarM46() throws IOException, InterruptedException {
        ConsolaUI.imprimirSubtitulo("M4.6 Herencia de consola (inheritIO)");
        System.out.println("Ejecutando proceso hijo con pb.inheritIO() (el hijo escribe directo en esta consola):");
        int code = service.demostrarInheritIO();
        System.out.println("Proceso hijo finalizado con codigo: " + code);
        System.out.println("\n[NOTA] inheritIO() no es compatible simultaneamente con getInputStream(),");
        System.out.println("getErrorStream() ni Redirect.to()/appendTo() sobre el mismo flujo.");
        ConsolaUI.pausar();
    }
}
