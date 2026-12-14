
package com.tfg.cursos;

import com.tfg.cursos.model.Curso;
import com.tfg.cursos.model.Interes;
import com.tfg.cursos.model.Usuario;
import com.tfg.cursos.recomender.AfinidadAlumno;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class AfinidadAlumnoTest {

    @Test
    void debeCalcularMediaDeTodosLosIntereses() {
        Usuario usuario = new Usuario();
        usuario.setIntereses(Set.of(
                new Interes("Ciencia de datos"),
                new Interes("Inteligencia artificial"),
                new Interes("Ciberseguridad")
        ));

        Curso curso = new Curso();
        curso.setTitulo("Introduction to Data Science");
        curso.setSubCategoria("Machine Learning");

        // Ciencia de datos: 1.00
        // Inteligencia artificial: 0.70
        // Ciberseguridad: 0.00
        // Media: 0.5666...
        assertEquals(0.5667,
                AfinidadAlumno.calcular(usuario, curso), 0.0001);
    }

    @Test
    void debeDevolverCeroSiElUsuarioNoTieneIntereses() {
        Usuario usuario = new Usuario();
        usuario.setIntereses(Set.of());

        Curso curso = new Curso();
        curso.setTitulo("Introduction to Data Science");

        assertEquals(0.0,
                AfinidadAlumno.calcular(usuario, curso));
    }

    @Test
    void debeDevolverCeroSiElUsuarioEsNulo() {
        Curso curso = new Curso();

        assertEquals(0.0,
                AfinidadAlumno.calcular(null, curso));
    }

    @Test
    void debeDevolverCeroSiElCursoEsNulo() {
        Usuario usuario = new Usuario();

        assertEquals(0.0,
                AfinidadAlumno.calcular(usuario, null));
    }
}
