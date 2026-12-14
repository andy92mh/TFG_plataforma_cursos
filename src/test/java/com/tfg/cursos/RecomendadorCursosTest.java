
package com.tfg.cursos;

import com.tfg.cursos.model.Curso;
import com.tfg.cursos.model.Interes;
import com.tfg.cursos.model.Usuario;
import com.tfg.cursos.model.PreferenciaDuracion;
import com.tfg.cursos.recomender.AfinidadPopularidad;
import com.tfg.cursos.recomender.AfinidadValoracion;
import com.tfg.cursos.recomender.RecomendadorCursos;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class RecomendadorCursosTest {

    private Usuario crearUsuario(boolean conIntereses,
                                 PreferenciaDuracion preferencia) {
        Usuario usuario = new Usuario();
        usuario.setNombre("Usuario de prueba");
        usuario.setEmail("test@test.com");
        usuario.setPassword("password");

        usuario.setPreferenciaDuracion(preferencia);

        if (conIntereses) {
            Set<Interes> intereses = new HashSet<>();
            intereses.add(new Interes("Python"));
            intereses.add(new Interes("Data Analysis"));
            usuario.setIntereses(intereses);
        }

        return usuario;
    }

    private Curso crearCurso(String duracion,
                             Double valoracion,
                             Integer visualizaciones) {
        Curso curso = new Curso();
        curso.setTitulo("Curso de prueba");
        curso.setDuracion(duracion);
        curso.setValoracion(valoracion);
        curso.setNumeroVisualizaciones(visualizaciones);
        curso.setCategoria("Data Science");
        curso.setSubCategoria("Python");
        curso.setHabilidades("Python, Data Analysis");
        curso.setDescripcion("Curso de programación y análisis de datos");

        return curso;
    }

    @Test
    void debeCalcularPuntuacionConTresCriteriosDisponibles() {
        Usuario usuario = crearUsuario(true, PreferenciaDuracion.MEDIA);
        Curso curso = crearCurso("20 hours", 4.0, 1000);

        Double resultado = RecomendadorCursos.calcular(usuario, curso);

        assertNotNull(resultado);
        assertTrue(resultado >= 0.0 && resultado <= 1.0);
    }

    @Test
    void debeRedistribuirPesosCuandoSoloHayDosCriterios() {
        Usuario usuario = crearUsuario(false, PreferenciaDuracion.MEDIA);
        Curso curso = crearCurso("20 hours", 4.0, 1000);

        Double resultado = RecomendadorCursos.calcular(usuario, curso);

        double duracion = 1.0;
        double valoracion = 0.8;

        double esperado = (0.20 * duracion + 0.20 * valoracion)
                / (0.20 + 0.20);

        assertEquals(esperado, resultado, 0.0001);
    }

    @Test
    void debeCombinarUnCriterioConPopularidadAlCincuentaPorCiento() {
        Usuario usuario = crearUsuario(false, null);
        Curso curso = crearCurso(null, 4.0, 1000);

        Double resultado = RecomendadorCursos.calcular(usuario, curso);

        double popularidad = AfinidadPopularidad.calcular(1000);
        double valoracion = AfinidadValoracion.calcular(4.0);

        double esperado = 0.50 * valoracion + 0.50 * popularidad;

        assertEquals(esperado, resultado, 0.0001);
    }

    @Test
    void debeUtilizarSoloPopularidadCuandoNoHayCriteriosDisponibles() {
        Usuario usuario = crearUsuario(false, null);
        Curso curso = crearCurso(null, null, 1000);

        Double resultado = RecomendadorCursos.calcular(usuario, curso);

        assertEquals(AfinidadPopularidad.calcular(1000),
                resultado, 0.0001);
    }

    @Test
    void debeDevolverNullCuandoElCursoEsNulo() {
        Usuario usuario = crearUsuario(true, PreferenciaDuracion.MEDIA);

        assertNull(RecomendadorCursos.calcular(usuario, null));
    }

    @Test
    void debePermitirCalcularConUsuarioNulo() {
        Curso curso = crearCurso(null, 4.0, 1000);

        Double resultado = RecomendadorCursos.calcular(null, curso);

        assertNotNull(resultado);
        assertEquals(
                0.50 * AfinidadValoracion.calcular(4.0)
                        + 0.50 * AfinidadPopularidad.calcular(1000),
                resultado,
                0.0001
        );
    }

    @Test
    void debeGestionarUsuarioSinPreferenciasNiIntereses() {
        Usuario usuario = crearUsuario(false, null);
        Curso curso = crearCurso(null, null, 0);

        Double resultado = RecomendadorCursos.calcular(usuario, curso);

        assertEquals(0.0, resultado, 0.0001);
    }
}
