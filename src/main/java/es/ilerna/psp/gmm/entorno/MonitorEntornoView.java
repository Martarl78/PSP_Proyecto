package es.ilerna.psp.gmm.entorno;

import es.ilerna.psp.gmm.util.ConsolaUI;

import java.util.Map;

/** Vista de consola del Modulo 01: Monitor de entorno y propiedades del sistema. */

public class MonitorEntornoView {

    private final MonitorEntornoService service;

    public MonitorEntornoView(MonitorEntornoService service) {
        this.service = service;
    }

    /** Ejecuta la visualizacion del informe de entorno y JVM. */

    public void mostrar() {
        ConsolaUI.imprimirCabecera("MODULO 01 | MONITOR DE ENTORNO Y PROPIEDADES DEL SISTEMA");
        InfoEntorno info = service.obtenerInformacion();

        ConsolaUI.imprimirSubtitulo("M1.1. Identificacion del sistema operativo");
        System.out.println("Sistema operativo       : " + info.getNombreOs());
        System.out.println("Version / Arquitectura  : " + info.getVersionOs() + " / " + info.getArquitecturaOs());
        System.out.println("Version de Java         : " + info.getVersionJava() + " (" + info.getProveedorJava() + ")");
        System.out.println("Directorio de trabajo   : " + info.getDirectorioTrabajo());
        System.out.println("Directorio personal     : " + info.getDirectorioUsuario());
        System.out.println("Directorio temporal     : " + info.getDirectorioTemporal());

        ConsolaUI.imprimirSubtitulo("M1.2. Informacion de la JVM");
        System.out.println("Procesadores disponibles: " + info.getProcesadoresDisponibles());
        System.out.println("Memoria total heap JVM  : " + MonitorEntornoService.formatearMegabytes(info.getMemoriaTotalJvmBytes()));
        System.out.println("Memoria libre heap JVM  : " + MonitorEntornoService.formatearMegabytes(info.getMemoriaLibreJvmBytes()));
        System.out.println("Memoria maxima JVM      : " + MonitorEntornoService.formatearMegabytes(info.getMemoriaMaximaJvmBytes()));
        System.out.println("[NOTA] Estas cantidades corresponden a la memoria gestionada por el heap de la JVM");
        System.out.println("       y no necesariamente a la memoria RAM fisica total del equipo.");

        ConsolaUI.imprimirSubtitulo("M1.3. Variables de entorno relevantes (ProcessBuilder.environment())");
        for (Map.Entry<String, String> entry : info.getVariablesEntornoRelevantes().entrySet()) {
            System.out.printf("%-12s: %s%n", entry.getKey(), entry.getValue());
        }

        ConsolaUI.imprimirSubtitulo("M1.4. Identificacion multiplataforma");
        System.out.println("Plataforma detectada    : " + info.getSistemaOperativo().getNombreVisible());
        if (info.getSistemaOperativo().esSoportado()) {
            System.out.println("Estado de compatibilidad: Sistema soportado para ejecucion multiplataforma.");
        } else {
            System.out.println("[AVISO] Sistema operativo no soportado para ejecucion de comandos especificos (solo Windows y Linux).");
        }
    }
}
