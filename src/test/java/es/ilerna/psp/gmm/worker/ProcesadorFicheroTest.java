package es.ilerna.psp.gmm.worker;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Pruebas unitarias del Modulo 05: ProcesadorFichero en UTF-8.
 */
class ProcesadorFicheroTest {

    @TempDir
    Path tempDir;

    @Test
    void cuentaVocalesSinDistinguirMayusculasYSinIncluirAcentuadas() throws Exception {
        Path fichero = tempDir.resolve("muestra.txt");
        Files.writeString(fichero, "Ala áÁ eE éÉ iI í oO ó uU ú", StandardCharsets.UTF_8);

        assertEquals(2L, ProcesadorFichero.contarVocalEnFichero(fichero, 'A'));
        assertEquals(2L, ProcesadorFichero.contarVocalEnFichero(fichero, 'E'));
        assertEquals(2L, ProcesadorFichero.contarVocalEnFichero(fichero, 'I'));
        assertEquals(2L, ProcesadorFichero.contarVocalEnFichero(fichero, 'O'));
        assertEquals(2L, ProcesadorFichero.contarVocalEnFichero(fichero, 'U'));
    }
}
