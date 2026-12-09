package es.ilerna.psp.gmm.bernstein;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/**
 * Servicio del Modulo 06: Analizador de dependencias de Bernstein.
 * Evalua parejas de tareas segun las condiciones:
 */

public class AnalizadorBernsteinService {

    /**
     * Comprueba las tres condiciones de Bernstein sobre la pareja ordenada

     * @param pi tarea precedente
     * @param pj tarea posterior
     * @return resultado con conflictos detectados (vacio si son paralelizables)
     */

    public ResultadoPareja analizarPareja(TareaBernstein pi, TareaBernstein pj) {
        List<ConflictoBernstein> conflictos = new ArrayList<>();

        Set<String> raw = interseccion(pi.getVariablesEscritura(), pj.getVariablesLectura());
        if (!raw.isEmpty()) {
            conflictos.add(new ConflictoBernstein(TipoConflicto.RAW, raw));
        }

        Set<String> war = interseccion(pi.getVariablesLectura(), pj.getVariablesEscritura());
        if (!war.isEmpty()) {
            conflictos.add(new ConflictoBernstein(TipoConflicto.WAR, war));
        }

        Set<String> waw = interseccion(pi.getVariablesEscritura(), pj.getVariablesEscritura());
        if (!waw.isEmpty()) {
            conflictos.add(new ConflictoBernstein(TipoConflicto.WAW, waw));
        }

        return new ResultadoPareja(pi, pj, conflictos);
    }

    /**
     * Analiza todas las parejas (Pi, Pj) respetando el orden de referencia (i &lt; j),
     * construye la matriz de compatibilidad y genera la representacion textual del grafo.
     *
     * @param tareas lista de al menos 2 tareas (recomendado &gt;= 4)
     * @return informe completo de analisis
     */

    public InformeBernstein analizarConjunto(List<TareaBernstein> tareas) {
        if (tareas == null || tareas.size() < 2) {
            throw new IllegalArgumentException("Se necesitan al menos 2 tareas para realizar el analisis.");
        }

        int n = tareas.size();
        boolean[][] matrizCompatible = new boolean[n][n];
        List<ResultadoPareja> resultadosParejas = new ArrayList<>();
        List<String> aristasGrafo = new ArrayList<>();

        for (int i = 0; i < n; i++) {
            matrizCompatible[i][i] = true;
            for (int j = i + 1; j < n; j++) {
                ResultadoPareja res = analizarPareja(tareas.get(i), tareas.get(j));
                resultadosParejas.add(res);
                boolean ok = res.esCompatible();
                matrizCompatible[i][j] = ok;
                matrizCompatible[j][i] = ok;

                if (!ok) {
                    StringBuilder etiqueta = new StringBuilder();
                    for (int k = 0; k < res.getConflictos().size(); k++) {
                        if (k > 0) etiqueta.append("; ");
                        ConflictoBernstein c = res.getConflictos().get(k);
                        etiqueta.append(c.getTipo().name()).append(":").append(c.getVariablesConflicto());
                    }
                    aristasGrafo.add(tareas.get(i).getId() + " ---> " + tareas.get(j).getId() + " [" + etiqueta + "]");
                }
            }
        }

        return new InformeBernstein(tareas, resultadosParejas, matrizCompatible, aristasGrafo);
    }

    /**
     * Devuelve un conjunto de ejemplo de cinco tareas para demostracion inmediata

     * @return lista con 5 tareas que ilustran RAW, WAR, WAW y parejas compatibles
     */

    public List<TareaBernstein> obtenerConjuntoEjemplo() {
        return List.of(
                new TareaBernstein("P1", Set.of("a", "b"), Set.of("x")),
                new TareaBernstein("P2", Set.of("x", "c"), Set.of("y")),
                new TareaBernstein("P3", Set.of("d"), Set.of("a", "z")),
                new TareaBernstein("P4", Set.of("m"), Set.of("x", "n")),
                new TareaBernstein("P5", Set.of("p", "q"), Set.of("r"))
        );
    }

    private Set<String> interseccion(Set<String> a, Set<String> b) {
        Set<String> resultado = new LinkedHashSet<>();
        for (String item : a) {
            if (b.contains(item)) {
                resultado.add(item);
            }
        }
        return resultado;
    }

    /** Resultado global del analisis de Bernstein sobre un conjunto de tareas. */
    public record InformeBernstein(
            List<TareaBernstein> tareas,
            List<ResultadoPareja> parejas,
            boolean[][] matrizCompatible,
            List<String> aristasGrafo) {
    }
}
