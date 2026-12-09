package es.ilerna.psp.gmm.procesos;

import es.ilerna.psp.gmm.util.ConsolaUI;
import es.ilerna.psp.gmm.util.RegistroHistorico;

import java.util.List;

/** Interfaz de consola del Modulo 03: Control del ciclo de vida de los procesos. */

public class CicloVidaView {

    private final CicloVidaService service;

    public CicloVidaView(CicloVidaService service) {
        this.service = service;
    }

    /** Muestra el submenu del Modulo 03. */

    public void mostrarMenu() {
        boolean volver = false;
        while (!volver) {
            ConsolaUI.imprimirCabecera("MODULO 03 | CONTROL DEL CICLO DE VIDA DE LOS PROCESOS");
            System.out.println("[1] Ejecutar bateria completa obligatoria (6 ejecuciones)");
            System.out.println("[2] Probar espera ilimitada con waitFor()");
            System.out.println("[3] Probar espera limitada con timeout y cancelacion (destroy / destroyForcibly)");
            System.out.println("[4] Probar proceso Java auxiliar con System.exit(n)");
            System.out.println("[5] Ver historial de procesos de la sesion");
            System.out.println("[0] Volver al menu principal");

            int opcion = ConsolaUI.leerEntero("Seleccione una opcion: ", 0, 5);
            switch (opcion) {
                case 0 -> volver = true;
                case 1 -> {
                    System.out.println("\nLanzando bateria de 6 procesos (puede tardar ~2-3 segundos por el caso de timeout)...");
                    List<RegistroEjecucion> resultados = service.ejecutarBateriaCompleta();
                    mostrarResumenTabla(resultados, "RESULTADOS DE LA BATERIA (6 EJECUCIONES)");
                    ConsolaUI.pausar();
                }
                case 2 -> {
                    int seg = ConsolaUI.leerEntero("Segundos de duracion de la tarea (1-5): ", 1, 5);
                    System.out.println("Esperando finalizacion completa mediante waitFor()...");
                    RegistroEjecucion reg = service.ejecutarCasoPersonalizado("SLEEP", String.valueOf(seg), null);
                    System.out.println(reg.toLineaLog());
                    ConsolaUI.pausar();
                }
                case 3 -> {
                    int duracion = ConsolaUI.leerEntero("Duracion de la tarea simulada en segundos (2-15): ", 2, 15);
                    int timeout = ConsolaUI.leerEntero("Timeout maximo en segundos (1-10): ", 1, 10);
                    System.out.println("Lanzando proceso con waitFor(" + timeout + ", TimeUnit.SECONDS)...");
                    RegistroEjecucion reg = service.ejecutarCasoPersonalizado("SLEEP", String.valueOf(duracion), timeout);
                    System.out.println(reg.toLineaLog());
                    ConsolaUI.pausar();
                }
                case 4 -> {
                    int codigo = ConsolaUI.leerEntero("Codigo de salida deseado para System.exit(n) (0-255): ", 0, 255);
                    RegistroEjecucion reg = service.ejecutarCasoPersonalizado("EXIT", String.valueOf(codigo), 5);
                    System.out.println(reg.toLineaLog());
                    ConsolaUI.pausar();
                }
                case 5 -> {
                    List<RegistroEjecucion> historial = RegistroHistorico.obtenerRegistrosSesion();
                    mostrarResumenTabla(historial, "HISTORIAL DE PROCESOS EN LA SESION");
                    ConsolaUI.pausar();
                }
            }
        }
    }

    private void mostrarResumenTabla(List<RegistroEjecucion> registros, String titulo) {
        ConsolaUI.imprimirSubtitulo(titulo);
        if (registros.isEmpty()) {
            System.out.println("Todavia no hay ejecuciones registradas en esta sesion.");
            return;
        }
        int ok = 0;
        int incidencias = 0;
        for (RegistroEjecucion reg : registros) {
            System.out.println(reg.toLineaLog());
            if (reg.getEstadoFinal() == EstadoProceso.COMPLETADO) {
                ok++;
            } else {
                incidencias++;
            }
        }
        System.out.printf("%nResumen: %d total | %d completados correctamente | %d con incidencias/errores/timeout.%n",
                registros.size(), ok, incidencias);
    }
}
