package es.ilerna.psp.gmm.bernstein;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Pruebas unitarias del Modulo 06: Analizador de dependencias de Bernstein.
 */
class AnalizadorBernsteinServiceTest {

    private final AnalizadorBernsteinService service = new AnalizadorBernsteinService();

    @Test
    void detectaConflictosRawWarYWaw() {
        TareaBernstein p1 = new TareaBernstein("P1", Set.of("a"), Set.of("x", "z"));
        TareaBernstein p2 = new TareaBernstein("P2", Set.of("x"), Set.of("a", "z"));

        ResultadoPareja res = service.analizarPareja(p1, p2);
        assertFalse(res.esCompatible());
        assertEquals(3, res.getConflictos().size());
        assertEquals(TipoConflicto.RAW, res.getConflictos().get(0).getTipo());
        assertEquals(Set.of("x"), res.getConflictos().get(0).getVariablesConflicto());
        assertEquals(TipoConflicto.WAR, res.getConflictos().get(1).getTipo());
        assertEquals(Set.of("a"), res.getConflictos().get(1).getVariablesConflicto());
        assertEquals(TipoConflicto.WAW, res.getConflictos().get(2).getTipo());
        assertEquals(Set.of("z"), res.getConflictos().get(2).getVariablesConflicto());
    }

    @Test
    void tareasSinInterseccionSonCompatibles() {
        TareaBernstein p1 = new TareaBernstein("P1", Set.of("a", "b"), Set.of("x"));
        TareaBernstein p2 = new TareaBernstein("P2", Set.of("a", "c"), Set.of("y"));

        // Lecturas compartidas sin escritura no violan Bernstein
        ResultadoPareja res = service.analizarPareja(p1, p2);
        assertTrue(res.esCompatible());
        assertTrue(res.getConflictos().isEmpty());
    }

    @Test
    void matrizYGrafoConCuatroOMasTareas() {
        List<TareaBernstein> ejemplo = service.obtenerConjuntoEjemplo();
        AnalizadorBernsteinService.InformeBernstein informe = service.analizarConjunto(ejemplo);

        assertEquals(5, informe.tareas().size());
        assertFalse(informe.matrizCompatible()[0][1]); // P1 -> P2 RAW en x
        assertTrue(informe.matrizCompatible()[0][4]);  // P1 y P5 independientes
        assertFalse(informe.aristasGrafo().isEmpty());
    }
}
