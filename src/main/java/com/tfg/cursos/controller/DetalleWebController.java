package com.tfg.cursos.controller;

import com.tfg.cursos.model.Curso;
import com.tfg.cursos.model.Rol;
import com.tfg.cursos.model.Usuario;
import com.tfg.cursos.model.EstadoInscripcion;
import com.tfg.cursos.repository.CursoRepository;
import com.tfg.cursos.repository.UsuarioRepository;
import com.tfg.cursos.service.DetalleService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Listados que se abren desde los dashboards: al pulsar una tarjeta o
 * una gráfica se muestra la lista de cursos, usuarios o inscripciones
 * que hay detrás de esa cifra.
 */
@Controller
public class DetalleWebController {

    private static final String ENLACE_EDITAR_CURSO = "/admin/cursos/%d/editar";
    private static final String ENLACE_MATERIALES = "/profesor/cursos/%d/materiales";

    private final DetalleService detalle;
    private final UsuarioRepository usuarioRepository;
    private final CursoRepository cursoRepository;

    public DetalleWebController(DetalleService detalle,
                                UsuarioRepository usuarioRepository,
                                CursoRepository cursoRepository) {
        this.detalle = detalle;
        this.usuarioRepository = usuarioRepository;
        this.cursoRepository = cursoRepository;
    }

    // ---------------------------------------------------------------- utilidades

    private static boolean hay(String s) {
        return s != null && !s.isBlank();
    }

    private static Rol rolDe(String texto) {
        if (!hay(texto)) return null;
        try {
            return Rol.valueOf(texto.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private static EstadoInscripcion estadoDe(String texto) {
        if (!hay(texto)) return null;
        try {
            return EstadoInscripcion.valueOf(texto.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    /**
     * Prefijo de los enlaces de paginación: la ruta con sus filtros ya
     * codificados, terminada en "?" o en "&" para añadir "pagina=N".
     */
    private static String base(String ruta, Map<String, String> filtros) {
        UriComponentsBuilder b = UriComponentsBuilder.fromPath(ruta);
        Map<String, Object> valores = new LinkedHashMap<>();
        for (Map.Entry<String, String> f : filtros.entrySet()) {
            if (hay(f.getValue())) {
                b.queryParam(f.getKey(), "{" + f.getKey() + "}");
                valores.put(f.getKey(), f.getValue());
            }
        }
        String url = b.encode().buildAndExpand(valores).toUriString();
        return url + (url.contains("?") ? "&" : "?");
    }

    private void pintar(Model model, String titulo, String subtitulo,
                        DetalleService.Resultado resultado, String base,
                        String volverUrl, String volverTexto) {
        model.addAttribute("titulo", titulo);
        model.addAttribute("subtitulo", subtitulo);
        model.addAttribute("resultado", resultado);
        model.addAttribute("base", base);
        model.addAttribute("volverUrl", volverUrl);
        model.addAttribute("volverTexto", volverTexto);
    }

    // -------------------------------------------------------------------- admin

    @GetMapping("/admin/detalle/cursos")
    public String cursos(@RequestParam(required = false) String categoria,
                         @RequestParam(required = false) String orden,
                         @RequestParam(defaultValue = "0") int pagina,
                         Model model) {

        boolean porValoracion = "valoracion".equals(orden);
        DetalleService.Resultado r =
                detalle.cursos(categoria, porValoracion, pagina, ENLACE_EDITAR_CURSO);

        String titulo = hay(categoria) ? "Cursos de la categoría " + categoria
                : (porValoracion ? "Cursos mejor valorados" : "Cursos del catálogo");
        String subtitulo = r.getTotal() + " cursos. "
                + (porValoracion ? "Ordenados por valoración."
                : "Ordenados por número de inscritos.")
                + " Pulsa el título para editar un curso.";

        Map<String, String> filtros = new LinkedHashMap<>();
        filtros.put("categoria", categoria);
        filtros.put("orden", orden);

        pintar(model, titulo, subtitulo, r, base("/admin/detalle/cursos", filtros),
                "/admin", "← Volver al panel");
        return "detalle/lista";
    }

    @GetMapping("/admin/detalle/usuarios")
    public String usuarios(@RequestParam(required = false) String rol,
                           @RequestParam(defaultValue = "0") int pagina,
                           Model model) {

        Rol filtro = rolDe(rol);
        DetalleService.Resultado r = detalle.usuarios(filtro, pagina);

        String titulo = filtro == null ? "Usuarios de la plataforma"
                : "Usuarios con rol " + DetalleService.nombreRol(filtro).toLowerCase();

        Map<String, String> filtros = new LinkedHashMap<>();
        filtros.put("rol", filtro == null ? null : filtro.name());

        pintar(model, titulo, r.getTotal() + " usuarios.", r,
                base("/admin/detalle/usuarios", filtros),
                "/admin", "← Volver al panel");
        return "detalle/lista";
    }

    @GetMapping("/admin/detalle/inscripciones")
    public String inscripciones(@RequestParam(required = false) String estado,
                                @RequestParam(required = false) String categoria,
                                @RequestParam(required = false) Long cursoId,
                                @RequestParam(defaultValue = "0") int pagina,
                                Model model) {

        EstadoInscripcion filtro = estadoDe(estado);
        DetalleService.Resultado r = detalle.inscripciones(
                filtro, categoria, cursoId, null, pagina, ENLACE_EDITAR_CURSO);

        String titulo = "Inscripciones";
        if (filtro == EstadoInscripcion.COMPLETADO) {
            titulo = "Cursos completados";
        } else if (filtro != null) {
            titulo = "Inscripciones: " + DetalleService.nombreEstado(filtro).toLowerCase();
        }
        if (hay(categoria)) {
            titulo += " en la categoría " + categoria;
        }
        if (cursoId != null) {
            titulo = cursoRepository.findById(cursoId)
                    .map(c -> "Inscripciones de «" + c.getTitulo() + "»")
                    .orElse(titulo);
        }

        Map<String, String> filtros = new LinkedHashMap<>();
        filtros.put("estado", filtro == null ? null : filtro.name());
        filtros.put("categoria", categoria);
        filtros.put("cursoId", cursoId == null ? null : String.valueOf(cursoId));

        pintar(model, titulo, r.getTotal() + " inscripciones.", r,
                base("/admin/detalle/inscripciones", filtros),
                "/admin", "← Volver al panel");
        return "detalle/lista";
    }

    // ------------------------------------------------------------------- alumno

    private static final String ENLACE_CURSO_ALUMNO = "/alumno/cursos/%d";

    @GetMapping("/alumno/detalle/cursos")
    public String misCursos(@RequestParam(required = false) String estado,
                            @RequestParam(defaultValue = "0") int pagina,
                            Authentication autenticacion, Model model) {

        Usuario usuario = usuarioRepository.findByEmail(autenticacion.getName())
                .orElseThrow();
        EstadoInscripcion filtro = estadoDe(estado);

        DetalleService.Resultado r = detalle.misCursos(
                usuario.getId(), filtro, pagina, ENLACE_CURSO_ALUMNO);

        String titulo = filtro == null ? "Mis cursos inscritos"
                : "Mis cursos: " + DetalleService.nombreEstado(filtro).toLowerCase();

        Map<String, String> filtros = new LinkedHashMap<>();
        filtros.put("estado", filtro == null ? null : filtro.name());

        pintar(model, titulo,
                r.getTotal() + " cursos. Pulsa el título para abrir el curso.", r,
                base("/alumno/detalle/cursos", filtros), "/alumno", "← Volver a mi panel");
        return "detalle/lista";
    }

    @GetMapping("/alumno/detalle/valoraciones")
    public String misValoraciones(@RequestParam(required = false) Integer puntuacion,
                                  @RequestParam(defaultValue = "0") int pagina,
                                  Authentication autenticacion, Model model) {

        Usuario usuario = usuarioRepository.findByEmail(autenticacion.getName())
                .orElseThrow();
        Integer filtro = puntuacion != null && puntuacion >= 1 && puntuacion <= 5
                ? puntuacion : null;

        DetalleService.Resultado r = detalle.misValoraciones(
                usuario.getId(), filtro, pagina, ENLACE_CURSO_ALUMNO);

        String titulo = filtro == null ? "Cursos que he valorado"
                : "Cursos que he valorado con un " + filtro;

        Map<String, String> filtros = new LinkedHashMap<>();
        filtros.put("puntuacion", filtro == null ? null : String.valueOf(filtro));

        pintar(model, titulo,
                r.getTotal() + " valoraciones. Pulsa el título para abrir el curso.", r,
                base("/alumno/detalle/valoraciones", filtros),
                "/alumno", "← Volver a mi panel");
        return "detalle/lista";
    }

    // ----------------------------------------------------------------- profesor

    /** El profesor ve las inscripciones de sus cursos; el administrador, todas. */
    @GetMapping("/profesor/inscripciones")
    public String inscripcionesProfesor(@RequestParam(defaultValue = "0") int pagina,
                                        Authentication autenticacion,
                                        Model model) {

        Usuario usuario = usuarioRepository.findByEmail(autenticacion.getName())
                .orElseThrow();
        Long profesorId = usuario.getRol() == Rol.ADMIN ? null : usuario.getId();

        DetalleService.Resultado r = detalle.inscripciones(
                null, null, null, profesorId, pagina, ENLACE_MATERIALES);

        pintar(model, "Inscripciones en mis cursos",
                r.getTotal() + " inscripciones. Pulsa el título para gestionar los materiales del curso.",
                r, base("/profesor/inscripciones", new LinkedHashMap<>()),
                "/profesor", "← Volver al panel del profesor");
        return "detalle/lista";
    }

    @GetMapping("/profesor/cursos/{cursoId}/inscritos")
    public String inscritosDeCurso(@PathVariable Long cursoId,
                                   @RequestParam(defaultValue = "0") int pagina,
                                   Authentication autenticacion,
                                   Model model) {

        Usuario usuario = usuarioRepository.findByEmail(autenticacion.getName())
                .orElseThrow();
        Curso curso = cursoRepository.findById(cursoId).orElseThrow();

        boolean esAdmin = usuario.getRol() == Rol.ADMIN;
        boolean esPropietario = curso.getProfesor() != null
                && curso.getProfesor().getId().equals(usuario.getId());
        if (!esAdmin && !esPropietario) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN,
                    "No tienes permiso para ver este curso.");
        }

        DetalleService.Resultado r = detalle.inscripciones(
                null, null, cursoId, null, pagina, ENLACE_MATERIALES);

        pintar(model, "Alumnos de «" + curso.getTitulo() + "»",
                r.getTotal() + " alumnos inscritos.", r,
                base("/profesor/cursos/" + cursoId + "/inscritos", new LinkedHashMap<>()),
                "/profesor", "← Volver al panel del profesor");
        return "detalle/lista";
    }
}
