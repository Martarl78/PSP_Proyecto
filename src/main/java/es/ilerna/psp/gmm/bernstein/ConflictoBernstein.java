package es.ilerna.psp.gmm.bernstein;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Set;

/** Representa un conflicto concreto de Bernstein entre dos tareas y las variables implicadas. */
public final class ConflictoBernstein {

    private final TipoConflicto tipo;
    private final Set<String> variablesConflicto;

    public ConflictoBernstein(TipoConflicto tipo, Set<String> variablesConflicto) {
        this.tipo = tipo;
        this.variablesConflicto = Collections.unmodifiableSet(new LinkedHashSet<>(variablesConflicto));
    }

    public TipoConflicto getTipo() {
        return tipo;
    }

    public Set<String> getVariablesConflicto() {
        return variablesConflicto;
    }

    @Override
    public String toString() {
        return tipo.name() + " (" + tipo.getCondicionIncumplida() + ") en variables " + variablesConflicto;
    }
}
