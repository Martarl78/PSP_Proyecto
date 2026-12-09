package es.ilerna.psp.gmm.entorno;

import java.util.Collections;
import java.util.Map;

/** Modelo inmutable que agrupa las propiedades del sistema, datos de la JVM
    y variables de entorno relevantes obtenidas en el Modulo 01. */
public final class InfoEntorno {

    private final SistemaOperativo sistemaOperativo;
    private final String nombreOs;
    private final String versionOs;
    private final String arquitecturaOs;
    private final String versionJava;
    private final String proveedorJava;
    private final String directorioTrabajo;
    private final String directorioUsuario;
    private final String directorioTemporal;

    private final int procesadoresDisponibles;
    private final long memoriaTotalJvmBytes;
    private final long memoriaLibreJvmBytes;
    private final long memoriaMaximaJvmBytes;

    private final Map<String, String> variablesEntornoRelevantes;

    public InfoEntorno(
            SistemaOperativo sistemaOperativo,
            String nombreOs,
            String versionOs,
            String arquitecturaOs,
            String versionJava,
            String proveedorJava,
            String directorioTrabajo,
            String directorioUsuario,
            String directorioTemporal,
            int procesadoresDisponibles,
            long memoriaTotalJvmBytes,
            long memoriaLibreJvmBytes,
            long memoriaMaximaJvmBytes,
            Map<String, String> variablesEntornoRelevantes) {
        this.sistemaOperativo = sistemaOperativo;
        this.nombreOs = nombreOs;
        this.versionOs = versionOs;
        this.arquitecturaOs = arquitecturaOs;
        this.versionJava = versionJava;
        this.proveedorJava = proveedorJava;
        this.directorioTrabajo = directorioTrabajo;
        this.directorioUsuario = directorioUsuario;
        this.directorioTemporal = directorioTemporal;
        this.procesadoresDisponibles = procesadoresDisponibles;
        this.memoriaTotalJvmBytes = memoriaTotalJvmBytes;
        this.memoriaLibreJvmBytes = memoriaLibreJvmBytes;
        this.memoriaMaximaJvmBytes = memoriaMaximaJvmBytes;
        this.variablesEntornoRelevantes = Collections.unmodifiableMap(variablesEntornoRelevantes);
    }

    public SistemaOperativo getSistemaOperativo() {
        return sistemaOperativo;
    }

    public String getNombreOs() {
        return nombreOs;
    }

    public String getVersionOs() {
        return versionOs;
    }

    public String getArquitecturaOs() {
        return arquitecturaOs;
    }

    public String getVersionJava() {
        return versionJava;
    }

    public String getProveedorJava() {
        return proveedorJava;
    }

    public String getDirectorioTrabajo() {
        return directorioTrabajo;
    }

    public String getDirectorioUsuario() {
        return directorioUsuario;
    }

    public String getDirectorioTemporal() {
        return directorioTemporal;
    }

    public int getProcesadoresDisponibles() {
        return procesadoresDisponibles;
    }

    public long getMemoriaTotalJvmBytes() {
        return memoriaTotalJvmBytes;
    }

    public long getMemoriaLibreJvmBytes() {
        return memoriaLibreJvmBytes;
    }

    public long getMemoriaMaximaJvmBytes() {
        return memoriaMaximaJvmBytes;
    }

    public Map<String, String> getVariablesEntornoRelevantes() {
        return variablesEntornoRelevantes;
    }
}
