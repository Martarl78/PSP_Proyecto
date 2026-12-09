package es.ilerna.psp.gmm.bernstein;

import java.util.Collections;
import java.util.List;

/** Resultado del analisis de compatibilidad de Bernstein para una pareja ordenada de tareas (Pi, Pj). */

public final class ResultadoPareja {

    private final TareaBernstein tareaI;
    private final TareaBernstein tareaJ;
    private final List<ConflictoBernstein> conflictos;

    public ResultadoPareja(TareaBernstein tareaI, TareaBernstein tareaJ, List<ConflictoBernstein> conflictos) {
        this.tareaI = tareaI;
        this.tareaJ = tareaJ;
        this.conflictos = Collections.unmodifiableList(conflictos);
    }

    public TareaBernstein getTareaI() {
        return tareaI;
    }

    public TareaBernstein getTareaJ() {
        return tareaJ;
    }

    public List<ConflictoBernstein> getConflictos() {
        return conflictos;
    }

    public boolean esCompatible() {
        return conflictos.isEmpty();
    }
}
