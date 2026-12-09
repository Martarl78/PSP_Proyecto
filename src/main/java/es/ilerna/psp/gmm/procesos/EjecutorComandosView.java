package es.ilerna.psp.gmm.procesos;

import es.ilerna.psp.gmm.procesos.EjecutorComandosService.OperacionComando;
import es.ilerna.psp.gmm.util.ConsolaUI;
import es.ilerna.psp.gmm.util.ValidadorRutas;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.List;

/** Interfaz de consola para el Modulo 02: Ejecutor de comandos multiplataforma. */

public class EjecutorComandosView {

    private final EjecutorComandosService service;

    public EjecutorComandosView(EjecutorComandosService service) {
        this.service = service;
    }

    /** Muestra el submenu del Modulo 02 y permite ejecutar operaciones equivalentes en Windows y Linux. */

    public void mostrarMenu() {
        boolean volver = false;
        while (!volver) {
            ConsolaUI.imprimirCabecera("MODULO 02 | EJECUTOR MULTIPLATAFORMA DE COMANDOS");
            System.out.println("[1] Listar archivos (dir / ls -la)");
            System.out.println("[2] Mostrar informacion de red (ipconfig / ip addr)");
            System.out.println("[3] Obtener nombre del equipo (hostname)");
            System.out.println("[4] Consultar version de Java (java -version)");
            System.out.println("[5] Ejecutar clase Java auxiliar (TareaAuxiliar)");
            System.out.println("[6] Probar gestion de errores (comando inexistente / codigo error)");
            System.out.println("[0] Volver al menu principal");

            int opcion = ConsolaUI.leerEntero("Seleccione una opcion: ", 0, 6);
            if (opcion == 0) {
                volver = true;
                continue;
            }

            if (opcion == 6) {
                ejecutarPruebaErrores();
                ConsolaUI.pausar();
                continue;
            }

            Path dirTrabajo = solicitarDirectorioTrabajo();
            if (dirTrabajo == null) {
                ConsolaUI.pausar();
                continue;
            }

            OperacionComando operacion = switch (opcion) {
                case 1 -> OperacionComando.LISTAR_ARCHIVOS;
                case 2 -> OperacionComando.INFO_RED;
                case 3 -> OperacionComando.NOMBRE_EQUIPO;
                case 4 -> OperacionComando.VERSION_JAVA;
                default -> OperacionComando.CLASE_JAVA_AUXILIAR;
            };

            List<String> extras = solicitarArgumentosExtra(operacion);
            RegistroEjecucion reg = service.ejecutarOperacion(operacion, dirTrabajo, extras);
            imprimirResultado(reg);
            ConsolaUI.pausar();
        }
    }

    private Path solicitarDirectorioTrabajo() {
        String defecto = Paths.get("").toAbsolutePath().normalize().toString();
        String ruta = ConsolaUI.leerTextoConDefecto("Directorio de trabajo para el subproceso", defecto);
        try {
            Path validado = ValidadorRutas.validarDirectorioExistente(ruta);
            System.out.println("Directorio verificado y accesible: " + validado);
            return validado;
        } catch (IllegalArgumentException e) {
            System.out.println("[ERROR] " + e.getMessage());
            return null;
        }
    }

    private List<String> solicitarArgumentosExtra(OperacionComando operacion) {
        List<String> extras = new ArrayList<>();
        if (operacion == OperacionComando.CLASE_JAVA_AUXILIAR) {
            System.out.println("Modos disponibles para TareaAuxiliar: OK, EXIT <codigo>, ERROR_CONTROLADO, MIXTO");
            String modo = ConsolaUI.leerTextoConDefecto("Modo de ejecucion", "OK");
            extras.add(modo);
            if ("OK".equalsIgnoreCase(modo)) {
                String msg = ConsolaUI.leerTextoConDefecto("Mensaje dinamico", "Prueba dinamica desde Modulo 02");
                extras.add(msg);
            } else if ("EXIT".equalsIgnoreCase(modo)) {
                int code = ConsolaUI.leerEntero("Codigo de salida (0-255): ", 0, 255);
                extras.add(String.valueOf(code));
            }
        }
        return extras;
    }

    private void ejecutarPruebaErrores() {
        ConsolaUI.imprimirSubtitulo("M2.4. Demostracion de distincion de errores");
        System.out.println("1) Caso A: Programa que no puede iniciarse (ejecutable inexistente).");
        ProcesoEjecutor ejecutorDirecto = new ProcesoEjecutor();
        RegistroEjecucion r1 = ejecutorDirecto.ejecutar("M02-Error", List.of("ejecutable_inexistente_gmm_xyz"), null);
        imprimirResultado(r1);

        System.out.println("\n2) Caso B: Proceso que arranca pero devuelve codigo de error distinto de cero.");
        RegistroEjecucion r2 = service.ejecutarOperacion(
                OperacionComando.CLASE_JAVA_AUXILIAR,
                Paths.get("").toAbsolutePath().normalize(),
                List.of("EXIT", "7")
        );
        imprimirResultado(r2);
    }

    private void imprimirResultado(RegistroEjecucion reg) {
        ConsolaUI.imprimirSubtitulo("Resultado de ejecucion");
        System.out.println("Comando ejecutado   : " + reg.getComandoTexto());
        System.out.println("Directorio trabajo  : " + (reg.getDirectorioTrabajo() != null ? reg.getDirectorioTrabajo() : "(actual)"));
        System.out.println("PID                 : " + (reg.getPid() != null ? reg.getPid() : "N/A"));
        System.out.println("Estado final        : " + reg.getEstadoFinal().getEtiqueta().toUpperCase());
        System.out.println("Codigo de salida    : " + (reg.getCodigoSalida() != null ? reg.getCodigoSalida() : "N/A"));
        System.out.println("Duracion            : " + reg.getDuracionMs() + " ms");
        System.out.println("Diagnostico         : " + reg.getDetalle());

        if (!reg.getSalidaEstandar().isBlank()) {
            System.out.println("\n--- Salida estandar ---");
            System.out.println(reg.getSalidaEstandar());
        }
        if (!reg.getSalidaError().isBlank()) {
            System.out.println("\n--- Salida de error ---");
            System.out.println(reg.getSalidaError());
        }
    }
}
