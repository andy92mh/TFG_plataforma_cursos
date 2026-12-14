package com.tfg.cursos;

import com.tfg.cursos.model.*;
import com.tfg.cursos.repository.*;
import com.tfg.cursos.service.EstadisticasService;
import com.tfg.cursos.service.ProgresoService;
import com.tfg.cursos.service.ValoracionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Pruebas de integracion de los permisos de los tres roles, del acceso a
 * materiales, de la regla de valoracion y de los dashboards.
 * Usan su propia base H2 en memoria y no abren el servidor TCP.
 */
@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:testdb;DB_CLOSE_DELAY=-1",
        "app.h2.tcp.enabled=false"
})
@AutoConfigureMockMvc
@Transactional
class SeguridadWebTest {

    private static final String ALUMNO = "alumno001@tfg.com";
    private static final String ALUMNO2 = "alumno002@tfg.com";
    private static final String ADMIN = "admin@tfg.com";

    @Autowired MockMvc mvc;
    @Autowired
    UsuarioRepository usuarios;
    @Autowired
    CursoRepository cursos;
    @Autowired
    InscripcionRepository inscripciones;
    @Autowired
    MaterialRepository materiales;
    @Autowired
    ValoracionRepository valoraciones;
    @Autowired
    ProgresoService progresoService;
    @Autowired
    ValoracionService valoracionService;
    @Autowired
    EstadisticasService estadisticas;

    /** Curso con profesor asignado y sin inscripciones de los dos alumnos de prueba. */
    private Curso curso;
    private Usuario profesor;
    private Usuario alumno;
    private Usuario alumno2;

    @BeforeEach
    void preparar() {
        alumno = usuarios.findByEmail(ALUMNO).orElseThrow();
        alumno2 = usuarios.findByEmail(ALUMNO2).orElseThrow();

        curso = cursos.findAll().stream()
                .filter(c -> c.getProfesor() != null)
                .filter(c -> !inscripciones.existsByUsuarioIdAndCursoId(alumno.getId(), c.getId()))
                .filter(c -> !inscripciones.existsByUsuarioIdAndCursoId(alumno2.getId(), c.getId()))
                .findFirst().orElseThrow();
        profesor = curso.getProfesor();
    }

    private Inscripcion inscribir(Usuario u, EstadoInscripcion estado) {
        Inscripcion i = new Inscripcion();
        i.setUsuario(u);
        i.setCurso(curso);
        i.setEstado(estado);
        return inscripciones.save(i);
    }

    private Material crearMaterial(String titulo) {
        Material m = new Material();
        m.setTitulo(titulo);
        m.setNombreArchivo(titulo + ".pdf");
        m.setNombreOriginal(titulo + ".pdf");
        m.setCurso(curso);
        return materiales.save(m);
    }

    // ---------------------------------------------------------- permisos

    @Test
    void anonimoEsRedirigidoAlLogin() throws Exception {
        for (String ruta : new String[]{"/alumno", "/profesor", "/admin"}) {
            mvc.perform(get(ruta).accept(MediaType.TEXT_HTML))
                    .andExpect(status().is3xxRedirection())
                    .andExpect(redirectedUrl("/login"));
        }
    }

    @Test
    void loginYEstilosSonPublicos() throws Exception {
        mvc.perform(get("/login")).andExpect(status().isOk());
        mvc.perform(get("/app.css")).andExpect(status().isOk());
    }

    @Test
    void alumnoNoAccedeAProfesorNiAdmin() throws Exception {
        mvc.perform(get("/profesor").with(user(ALUMNO).roles("ALUMNO")))
                .andExpect(status().isForbidden());
        mvc.perform(get("/admin").with(user(ALUMNO).roles("ALUMNO")))
                .andExpect(status().isForbidden());
    }

    @Test
    void profesorNoAccedeAAlumnoNiAdmin() throws Exception {
        mvc.perform(get("/alumno").with(user(profesor.getEmail()).roles("PROFESOR")))
                .andExpect(status().isForbidden());
        mvc.perform(get("/admin").with(user(profesor.getEmail()).roles("PROFESOR")))
                .andExpect(status().isForbidden());
    }

    @Test
    void cadaRolAccedeASuPanel() throws Exception {
        mvc.perform(get("/alumno").with(user(ALUMNO).roles("ALUMNO")))
                .andExpect(status().isOk()).andExpect(view().name("alumno/inicio"));
        mvc.perform(get("/profesor").with(user(profesor.getEmail()).roles("PROFESOR")))
                .andExpect(status().isOk()).andExpect(view().name("profesor/inicio"));
        mvc.perform(get("/admin").with(user(ADMIN).roles("ADMIN")))
                .andExpect(status().isOk()).andExpect(view().name("admin/inicio"));
    }

    @Test
    void apiProtegidaPorRol() throws Exception {
        mvc.perform(get("/api/usuarios").with(user(ALUMNO).roles("ALUMNO")))
                .andExpect(status().isForbidden());
        mvc.perform(post("/api/cursos").with(user(ALUMNO).roles("ALUMNO"))
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isForbidden());
        mvc.perform(get("/api/cursos").with(user(ALUMNO).roles("ALUMNO")))
                .andExpect(status().isOk());
    }

    // --------------------------------------------------------- materiales

    @Test
    void soloElProfesorPropietarioGestionaMateriales() throws Exception {
        mvc.perform(get("/profesor/cursos/{id}/materiales", curso.getId())
                        .with(user(profesor.getEmail()).roles("PROFESOR")))
                .andExpect(status().isOk()).andExpect(view().name("profesor/materiales"));

        Usuario otro = usuarios.findAll().stream()
                .filter(u -> u.getRol() == Rol.PROFESOR && !u.getId().equals(profesor.getId()))
                .findFirst().orElseThrow();

        mvc.perform(get("/profesor/cursos/{id}/materiales", curso.getId())
                        .with(user(otro.getEmail()).roles("PROFESOR")))
                .andExpect(status().isForbidden());
    }

    @Test
    void alumnoNoInscritoNoVeMateriales() throws Exception {
        mvc.perform(get("/alumno/cursos/{id}/materiales", curso.getId())
                        .with(user(ALUMNO).roles("ALUMNO")))
                .andExpect(status().isForbidden());
    }

    @Test
    void alumnoInscritoVeMateriales() throws Exception {
        inscribir(alumno, EstadoInscripcion.INSCRITO);
        mvc.perform(get("/alumno/cursos/{id}/materiales", curso.getId())
                        .with(user(ALUMNO).roles("ALUMNO")))
                .andExpect(status().isOk()).andExpect(view().name("alumno/materiales"));
    }

    // ----------------------------------------------------------- progreso

    @Test
    void progresoSeDerivaDeLosMaterialesConsultados() {
        Inscripcion insc = inscribir(alumno, EstadoInscripcion.INSCRITO);
        Material m1 = crearMaterial("tema1");
        Material m2 = crearMaterial("tema2");

        progresoService.registrarConsulta(alumno, m1);
        assertThat(insc.getProgreso()).isEqualTo(50);
        assertThat(insc.getEstado()).isEqualTo(EstadoInscripcion.EN_CURSO);

        // Consultar dos veces el mismo material no suma progreso.
        progresoService.registrarConsulta(alumno, m1);
        assertThat(insc.getProgreso()).isEqualTo(50);

        progresoService.registrarConsulta(alumno, m2);
        assertThat(insc.getProgreso()).isEqualTo(100);
        assertThat(insc.getEstado()).isEqualTo(EstadoInscripcion.COMPLETADO);
    }

    // --------------------------------------------------------- valoracion

    @Test
    void noSePuedeValorarSinCompletarElCurso() throws Exception {
        inscribir(alumno, EstadoInscripcion.EN_CURSO);

        mvc.perform(post("/alumno/cursos/{id}/valorar", curso.getId())
                        .with(user(ALUMNO).roles("ALUMNO")).with(csrf())
                        .param("puntuacion", "5"))
                .andExpect(status().is3xxRedirection());

        assertThat(valoraciones.findByUsuarioIdAndCursoId(alumno.getId(), curso.getId())).isEmpty();
    }

    @Test
    void alCompletarSePuedeValorarYSeActualizaLaMedia() throws Exception {
        inscribir(alumno, EstadoInscripcion.COMPLETADO);

        mvc.perform(post("/alumno/cursos/{id}/valorar", curso.getId())
                        .with(user(ALUMNO).roles("ALUMNO")).with(csrf())
                        .param("puntuacion", "4"))
                .andExpect(status().is3xxRedirection());

        assertThat(valoraciones.findByUsuarioIdAndCursoId(alumno.getId(), curso.getId())).isPresent();
    }

    @Test
    void laMediaDelCursoSeActualizaIncrementalmente() {
        // Curso sin valoraciones previas.
        curso.setValoracion(null);
        curso.setNumeroValoraciones(null);
        cursos.save(curso);

        valoracionService.valorar(alumno, curso, 4, null);
        assertThat(curso.getValoracion()).isEqualTo(4.0);
        assertThat(curso.getNumeroValoraciones()).isEqualTo(1);

        valoracionService.valorar(alumno2, curso, 5, "Muy bueno");
        assertThat(curso.getValoracion()).isEqualTo(4.5);
        assertThat(curso.getNumeroValoraciones()).isEqualTo(2);

        // El segundo alumno cambia su nota de 5 a 3: (4.5*2 - 5 + 3) / 2 = 3.5
        valoracionService.valorar(alumno2, curso, 3, null);
        assertThat(curso.getValoracion()).isEqualTo(3.5);
        assertThat(curso.getNumeroValoraciones()).isEqualTo(2);
    }

    @Test
    void laPuntuacionDebeEstarEntre1Y5() {
        org.junit.jupiter.api.Assertions.assertThrows(IllegalArgumentException.class,
                () -> valoracionService.valorar(alumno, curso, 6, null));
    }

    // --------------------------------------------------------- dashboards

    @Test
    void dashboardAdminDevuelveCifras() throws Exception {
        mvc.perform(get("/admin/estadisticas.json").with(user(ADMIN).roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalCursos").isNumber())
                .andExpect(jsonPath("$.inscripcionesPorCategoria").isArray())
                .andExpect(jsonPath("$.usuariosPorRol").isArray());

        assertThat(estadisticas.admin().get("totalCursos")).isNotEqualTo(0L);
    }

    @Test
    void dashboardProfesorYBuscador() throws Exception {
        mvc.perform(get("/profesor/estadisticas.json")
                        .with(user(profesor.getEmail()).roles("PROFESOR")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalCursos").isNumber());

        var todos = estadisticas.profesor(profesor.getId(), null);
        var ninguno = estadisticas.profesor(profesor.getId(), "zzz-no-existe-zzz");

        assertThat(((Number) ninguno.get("coincidencias")).longValue()).isZero();
        assertThat(ninguno.get("totalCursos")).isEqualTo(todos.get("totalCursos"));
    }

    // ------------------------------------------ listados de los dashboards

    @Test
    void listadosDelAdminSeAbrenDesdeLosDashboards() throws Exception {
        String categoria = curso.getCategoria() == null ? "Business" : curso.getCategoria();

        for (String ruta : new String[]{
                "/admin/detalle/cursos",
                "/admin/detalle/cursos?orden=valoracion",
                "/admin/detalle/usuarios",
                "/admin/detalle/usuarios?rol=ALUMNO",
                "/admin/detalle/inscripciones",
                "/admin/detalle/inscripciones?estado=COMPLETADO"}) {
            mvc.perform(get(ruta).with(user(ADMIN).roles("ADMIN")))
                    .andExpect(status().isOk())
                    .andExpect(view().name("detalle/lista"));
        }

        mvc.perform(get("/admin/detalle/cursos").param("categoria", categoria)
                        .with(user(ADMIN).roles("ADMIN")))
                .andExpect(status().isOk())
                .andExpect(view().name("detalle/lista"));
    }

    @Test
    void listadosDelAdminEstanProtegidos() throws Exception {
        mvc.perform(get("/admin/detalle/usuarios").with(user(ALUMNO).roles("ALUMNO")))
                .andExpect(status().isForbidden());
        mvc.perform(get("/admin/detalle/cursos")
                        .with(user(profesor.getEmail()).roles("PROFESOR")))
                .andExpect(status().isForbidden());
        mvc.perform(get("/admin/detalle/inscripciones").accept(MediaType.TEXT_HTML))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/login"));
    }

    @Test
    void profesorSoloVeLosInscritosDeSusCursos() throws Exception {
        inscribir(alumno, EstadoInscripcion.EN_CURSO);

        mvc.perform(get("/profesor/cursos/{id}/inscritos", curso.getId())
                        .with(user(profesor.getEmail()).roles("PROFESOR")))
                .andExpect(status().isOk())
                .andExpect(view().name("detalle/lista"));

        Usuario otro = usuarios.findAll().stream()
                .filter(u -> u.getRol() == Rol.PROFESOR)
                .filter(u -> !u.getId().equals(profesor.getId()))
                .findFirst().orElseThrow();

        mvc.perform(get("/profesor/cursos/{id}/inscritos", curso.getId())
                        .with(user(otro.getEmail()).roles("PROFESOR")))
                .andExpect(status().isForbidden());

        mvc.perform(get("/profesor/inscripciones")
                        .with(user(profesor.getEmail()).roles("PROFESOR")))
                .andExpect(status().isOk());
    }

    @Test
    @SuppressWarnings("unchecked")
    void graficaDelProfesorSoloIncluyeCursosConInscritos() {
        inscribir(alumno, EstadoInscripcion.EN_CURSO);

        List<Map<String, Object>> top = (List<Map<String, Object>>)
                estadisticas.profesor(profesor.getId(), null).get("topCursos");

        assertThat(top).isNotEmpty();
        assertThat(top).allSatisfy(c ->
                assertThat(((Number) c.get("inscritos")).longValue()).isPositive());
    }

    @Test
    void soloElAdministradorEscribeCursosPorLaApi() throws Exception {
        // Un profesor ya no puede crear, modificar ni eliminar cursos
        mvc.perform(post("/api/cursos").with(user("profesor1@demo.com").roles("PROFESOR"))
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isForbidden());
        mvc.perform(put("/api/cursos/" + curso.getId()).with(user("profesor1@demo.com").roles("PROFESOR"))
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isForbidden());
        mvc.perform(delete("/api/cursos/" + curso.getId()).with(user("profesor1@demo.com").roles("PROFESOR")))
                .andExpect(status().isForbidden());
        // El administrador no queda bloqueado: un curso que no existe da 404, no 403
        mvc.perform(delete("/api/cursos/999999999").with(user(ADMIN).roles("ADMIN")))
                .andExpect(status().isNotFound());
    }

    @Test
    void unAlumnoNoPuedeInscribirAOtroNiFijarElProgresoPorLaApi() throws Exception {
        String paraOtro = "{\"usuarioId\":" + alumno2.getId() + ",\"cursoId\":" + curso.getId() + "}";
        mvc.perform(post("/api/inscripciones").with(user(ALUMNO).roles("ALUMNO"))
                        .contentType(MediaType.APPLICATION_JSON).content(paraOtro))
                .andExpect(status().isForbidden());
        assertThat(inscripciones.existsByUsuarioIdAndCursoId(alumno2.getId(), curso.getId())).isFalse();

        String propia = "{\"usuarioId\":" + alumno.getId() + ",\"cursoId\":" + curso.getId() + "}";
        mvc.perform(post("/api/inscripciones").with(user(ALUMNO).roles("ALUMNO"))
                        .contentType(MediaType.APPLICATION_JSON).content(propia))
                .andExpect(status().isCreated());

        Inscripcion mia = inscripciones.findByUsuarioId(alumno.getId()).stream()
                .filter(i -> i.getCurso().getId().equals(curso.getId()))
                .findFirst().orElseThrow();
        mvc.perform(put("/api/inscripciones/" + mia.getId() + "/progreso")
                        .with(user(ALUMNO).roles("ALUMNO"))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"progreso\":100}"))
                .andExpect(status().isForbidden());
        assertThat(inscripciones.findById(mia.getId()).orElseThrow().getProgreso()).isZero();
    }

}
