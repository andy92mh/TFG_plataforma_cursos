
package com.tfg.cursos;

import com.tfg.cursos.model.PreferenciaDuracion;
import com.tfg.cursos.recomender.AfinidadDuracion;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AfinidadDuracionTest {

    @Test
    void preferenciaCorta() {
        assertEquals(1.0, AfinidadDuracion.calcular(
                PreferenciaDuracion.CORTA, "8 hours"));

        assertEquals(0.3, AfinidadDuracion.calcular(
                PreferenciaDuracion.CORTA, "15 hours"));

        assertEquals(0.0, AfinidadDuracion.calcular(
                PreferenciaDuracion.CORTA, "60 hours"));
    }

    @Test
    void preferenciaMedia() {
        assertEquals(0.3, AfinidadDuracion.calcular(
                PreferenciaDuracion.MEDIA, "8 hours"));

        assertEquals(1.0, AfinidadDuracion.calcular(
                PreferenciaDuracion.MEDIA, "15 hours"));

        assertEquals(0.3, AfinidadDuracion.calcular(
                PreferenciaDuracion.MEDIA, "60 hours"));
    }

    @Test
    void preferenciaLarga() {
        assertEquals(0.0, AfinidadDuracion.calcular(
                PreferenciaDuracion.LARGA, "8 hours"));

        assertEquals(0.3, AfinidadDuracion.calcular(
                PreferenciaDuracion.LARGA, "15 hours"));

        assertEquals(1.0, AfinidadDuracion.calcular(
                PreferenciaDuracion.LARGA, "60 hours"));
    }

    @Test
    void preferenciaNulaDevuelveNull() {
        assertNull(AfinidadDuracion.calcular(null, "8 hours"));
    }

    @Test
    void duracionNulaDevuelveNull() {
        assertNull(AfinidadDuracion.calcular(
                PreferenciaDuracion.CORTA, null));
    }

    @Test
    void duracionDesconocidaDevuelveNull() {
        assertNull(AfinidadDuracion.calcular(
                PreferenciaDuracion.CORTA, "Flexible"));
    }
}
