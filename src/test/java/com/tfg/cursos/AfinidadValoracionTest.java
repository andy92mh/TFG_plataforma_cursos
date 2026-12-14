
package com.tfg.cursos;

import com.tfg.cursos.recomender.AfinidadValoracion;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AfinidadValoracionTest {

    @Test
    void normalizaValoracionesCorrectamente() {
        assertEquals(1.0, AfinidadValoracion.calcular(5.0), 0.0001);
        assertEquals(0.9, AfinidadValoracion.calcular(4.5), 0.0001);
        assertEquals(0.8, AfinidadValoracion.calcular(4.0), 0.0001);
        assertEquals(0.6, AfinidadValoracion.calcular(3.0), 0.0001);
        assertEquals(0.4, AfinidadValoracion.calcular(2.0), 0.0001);
        assertEquals(0.0, AfinidadValoracion.calcular(0.0), 0.0001);
    }

    @Test
    void valoracionNulaDevuelveNull() {
        assertNull(AfinidadValoracion.calcular(null));
    }

    @Test
    void valoracionNegativaDevuelveNull() {
        assertNull(AfinidadValoracion.calcular(-1.0));
    }

    @Test
    void valoracionSuperiorACincoDevuelveNull() {
        assertNull(AfinidadValoracion.calcular(5.1));
    }
}
