
package com.tfg.cursos;

import com.tfg.cursos.recomender.AfinidadPopularidad;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AfinidadPopularidadTest {

    @Test
    void popularidadMaximaDevuelveUno() {
        assertEquals(1.0,
                AfinidadPopularidad.calcular(220747), 0.0001);
    }

    @Test
    void popularidadCeroDevuelveCero() {
        assertEquals(0.0,
                AfinidadPopularidad.calcular(0), 0.0001);
    }

    @Test
    void visualizacionesNulasSeInterpretanComoCero() {
        assertEquals(0.0,
                AfinidadPopularidad.calcular(null), 0.0001);
    }

    @Test
    void popularidadSeCalculaCorrectamente() {
        double esperado = Math.log1p(1000)
                / Math.log1p(220747);

        assertEquals(esperado,
                AfinidadPopularidad.calcular(1000), 0.0001);
    }

    @Test
    void visualizacionesNegativasDevuelvenNull() {
        assertNull(AfinidadPopularidad.calcular(-1));
    }

    @Test
    void masVisualizacionesProducenMayorPopularidad() {
        double popularidadBaja =
                AfinidadPopularidad.calcular(100);

        double popularidadAlta =
                AfinidadPopularidad.calcular(10000);

        assertTrue(popularidadAlta > popularidadBaja);
    }
}
