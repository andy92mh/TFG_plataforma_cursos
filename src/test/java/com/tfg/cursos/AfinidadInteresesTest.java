
package com.tfg.cursos;

import com.tfg.cursos.model.Curso;
import com.tfg.cursos.recomender.AfinidadIntereses;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AfinidadInteresesTest {

    @Test
    void debeDetectarInteresEnTitulo() {
        Curso curso = new Curso();
        curso.setTitulo("Introduction to Data Science");

        assertEquals(1.0,
                AfinidadIntereses.calcular("Ciencia de datos", curso));
    }

    @Test
    void debeDetectarInteresEnSubcategoria() {
        Curso curso = new Curso();
        curso.setSubCategoria("Machine Learning");

        assertEquals(0.70,
                AfinidadIntereses.calcular("Inteligencia artificial", curso));
    }

    @Test
    void debeDetectarInteresEnHabilidades() {
        Curso curso = new Curso();
        curso.setHabilidades("Python, SQL, Data Analysis");

        assertEquals(0.40,
                AfinidadIntereses.calcular("Programación", curso));
    }

    @Test
    void debeDevolverCeroSiNoHayCoincidencias() {
        Curso curso = new Curso();
        curso.setTitulo("Introduction to Graphic Design");

        assertEquals(0.0,
                AfinidadIntereses.calcular("Ciberseguridad", curso));
    }

    @Test
    void noDebeSumarCoincidenciasDeDistintosCampos() {
        Curso curso = new Curso();
        curso.setTitulo("Introduction to Data Science");
        curso.setCategoria("Data Science");
        curso.setSubCategoria("Data Analysis");

        assertEquals(1.0,
                AfinidadIntereses.calcular("Ciencia de datos", curso));
    }

    @Test
    void debeDevolverCeroParaCursoNulo() {
        assertEquals(0.0,
                AfinidadIntereses.calcular("Programación", null));
    }
}
