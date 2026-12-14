
package com.tfg.cursos;

import com.tfg.cursos.model.PreferenciaDuracion;
import com.tfg.cursos.recomender.DuracionParser;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class DuracionParserTest {

    @Test
    void debeClasificarDuracionesCortas() {
        assertEquals(PreferenciaDuracion.CORTA,
                DuracionParser.clasificar("2 weeks"));

        assertEquals(PreferenciaDuracion.CORTA,
                DuracionParser.clasificar("Approx. 9 hours to complete"));

        assertEquals(PreferenciaDuracion.CORTA,
                DuracionParser.clasificar("30 Minutes"));
    }

    @Test
    void debeClasificarDuracionesMedias() {
        assertEquals(PreferenciaDuracion.MEDIA,
                DuracionParser.clasificar("4 weeks"));

        assertEquals(PreferenciaDuracion.MEDIA,
                DuracionParser.clasificar("Approx. 25 hours to complete"));
    }

    @Test
    void debeClasificarDuracionesLargas() {
        assertEquals(PreferenciaDuracion.LARGA,
                DuracionParser.clasificar("8 weeks"));

        assertEquals(PreferenciaDuracion.LARGA,
                DuracionParser.clasificar("Approx. 66 hours to complete"));

        assertEquals(PreferenciaDuracion.LARGA,
                DuracionParser.clasificar("4 months to complete"));
    }

    @Test
    void debeReconocerIntervalosDeSemanas() {
        assertEquals(PreferenciaDuracion.MEDIA,
                DuracionParser.clasificar("4 - 8 Weeks to complete"));
    }

    @Test
    void debeReconocerDuracionesEnEspanol() {
        assertEquals(PreferenciaDuracion.CORTA,
                DuracionParser.clasificar("2 horas"));
    }

    @Test
    void debeClasificarDuracionesConHorasSemanales() {
        assertEquals(PreferenciaDuracion.LARGA,
                DuracionParser.clasificar("6 months at 10 hours a week"));
    }

    @Test
    void debeDevolverNullCuandoNoHayInformacionSuficiente() {
        assertNull(DuracionParser.clasificar(null));
        assertNull(DuracionParser.clasificar(""));
        assertNull(DuracionParser.clasificar("Flexible schedule"));
    }
}