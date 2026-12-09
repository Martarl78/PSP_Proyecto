package es.ilerna.psp.gmm.bernstein;

import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.Objects;
import java.util.Set;

/** Representa una tarea o proceso con su identificador, conjunto de lectura L(P)
    y conjunto de escritura E(P) para el analisis de dependencias de Bernstein. */

public final class TareaBernstein {

    private final String id;
    private final Set<String> variablesLectura;
    private final Set<String> variablesEscritura;

    public TareaBernstein(String id, Set<String> variablesLectura, Set<String> variablesEscritura) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("El identificador de la tarea no puede estar vacio.");
        }
        this.id = id.trim();
        this.variablesLectura = Collections.unmodifiableSet(normalizar(variablesLectura));
        this.variablesEscritura = Collections.unmodifiableSet(normalizar(variablesEscritura));
    }

    private Set<String> normalizar(Set<String> entrada) {
        Set<String> limpio = new LinkedHashSet<>();
        if (entrada != null) {
            for (String v : entrada) {
                if (v != null && !v.isBlank()) {
                    limpio.add(v.trim());
                }
            }
        }
        return limpio;
    }

    public String getId() {
        return id;
    }

    public Set<String> getVariablesLectura() {
        return variablesLectura;
    }

    public Set<String> getVariablesEscritura() {
        return variablesEscritura;
    }

    @Override
    public String toString() {
        return String.format("%s | L(%s)=%s | E(%s)=%s", id, id, variablesLectura, id, variablesEscritura);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof TareaBernstein that)) return false;
        return Objects.equals(id, that.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
