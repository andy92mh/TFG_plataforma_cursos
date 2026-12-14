
package com.tfg.cursos;

import com.tfg.cursos.recomender.CoincidenciaTexto;
import com.tfg.cursos.recomender.DiccionarioIntereses;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class CoincidenciaTextoTest {

    @Test
    void debeDetectarCoincidenciaDirecta() {
        var terminos = DiccionarioIntereses.obtenerTerminos("Ciencia de datos");

        assertEquals(1.0,
                CoincidenciaTexto.buscarMejorCoincidencia(
                        "Introduction to Data Science", terminos));
    }

    @Test
    void debeDetectarConceptoRelacionado() {
        var terminos = DiccionarioIntereses.obtenerTerminos("Inteligencia artificial");

        assertEquals(0.70,
                CoincidenciaTexto.buscarMejorCoincidencia(
                        "Introduction to Machine Learning", terminos));
    }

    @Test
    void debeDetectarTerminoEspecifico() {
        var terminos = DiccionarioIntereses.obtenerTerminos("Programación");

        assertEquals(0.40,
                CoincidenciaTexto.buscarMejorCoincidencia(
                        "Python for Everybody", terminos));
    }

    @Test
    void noDebeDetectarCoincidenciasParciales() {
        var terminos = Map.of("ai", 1.0);

        assertEquals(0.0,
                CoincidenciaTexto.buscarMejorCoincidencia(
                        "Said something interesting", terminos));
    }

    @Test
    void debeDevolverCeroSiNoHayCoincidencias() {
        var terminos = DiccionarioIntereses.obtenerTerminos("Ciberseguridad");

        assertEquals(0.0,
                CoincidenciaTexto.buscarMejorCoincidencia(
                        "Introduction to Graphic Design", terminos));
    }
}
