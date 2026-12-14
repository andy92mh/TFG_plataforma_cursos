
package com.tfg.cursos;

import com.tfg.cursos.recomender.DiccionarioIntereses;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DiccionarioInteresesTest {

    @Test
    void debeContenerLos20Intereses() {
        assertEquals(20,
                DiccionarioIntereses.obtenerDiccionario().size());
    }

    @Test
    void debeRecuperarTerminosDeInteligenciaArtificial() {
        var terminos = DiccionarioIntereses.obtenerTerminos(
                "Inteligencia artificial");

        assertTrue(terminos.containsKey("artificial intelligence"));
        assertTrue(terminos.containsKey("machine learning"));
        assertTrue(terminos.containsKey("deep learning"));

        assertEquals(1.0,
                terminos.get("artificial intelligence"));
    }

    @Test
    void debeNormalizarCorrectamenteLosTextos() {
        assertEquals("inteligencia artificial",
                DiccionarioIntereses.normalizar(
                        "INTELIGENCIA ARTIFICIAL"));

        assertEquals("estadistica",
                DiccionarioIntereses.normalizar("ESTADÍSTICA"));
    }

    @Test
    void debeDevolverMapaVacioParaInteresDesconocido() {
        assertTrue(DiccionarioIntereses
                .obtenerTerminos("Interés inexistente")
                .isEmpty());
    }
}
