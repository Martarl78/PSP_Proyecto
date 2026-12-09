package es.ilerna.psp.gmm.bernstein;

/** Tipos de conflicto detectados mediante las tres condiciones de Bernstein. */

public enum TipoConflicto {
    RAW("RAW (Lectura tras escritura)", "E(Pi) n L(Pj) = vacio"),
    WAR("WAR (Escritura tras lectura)", "L(Pi) n E(Pj) = vacio"),
    WAW("WAW (Escritura tras escritura)", "E(Pi) n E(Pj) = vacio");

    private final String descripcion;
    private final String condicionIncumplida;

    TipoConflicto(String descripcion, String condicionIncumplida) {
        this.descripcion = descripcion;
        this.condicionIncumplida = condicionIncumplida;
    }

    public String getDescripcion() {
        return descripcion;
    }

    public String getCondicionIncumplida() {
        return condicionIncumplida;
    }
}
