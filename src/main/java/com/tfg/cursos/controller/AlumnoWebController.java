package com.tfg.cursos.controller;

import com.tfg.cursos.model.*;
import com.tfg.cursos.repository.*;
import com.tfg.cursos.service.EstadisticasService;
import com.tfg.cursos.service.RecomendacionService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.springframework.web.util.UriComponentsBuilder;

import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

@Controller
public class AlumnoWebController {

    private final UsuarioRepository usuarioRepository;
    private final InscripcionRepository inscripcionRepository;
    private final RecomendacionService recomendacionService;
    private final CursoRepository cursoRepository;
    private final InteresRepository interesRepository;
    private final ValoracionRepository valoracionRepository;
    private final EstadisticasService estadisticas;

    public AlumnoWebController(
            UsuarioRepository usuarioRepository,
            InscripcionRepository inscripcionRepository,
            RecomendacionService recomendacionService,
            CursoRepository cursoRepository,
            InteresRepository interesRepository,
            ValoracionRepository valoracionRepository,
            EstadisticasService estadisticas) {

        this.usuarioRepository = usuarioRepository;
        this.inscripcionRepository = inscripcionRepository;
        this.recomendacionService = recomendacionService;
        this.cursoRepository = cursoRepository;
        this.interesRepository = interesRepository;
        this.valoracionRepository = valoracionRepository;
        this.estadisticas = estadisticas;
    }

    /** Divide un texto separado por comas en una lista limpia y sin repetidos. */
    private static List<String> dividir(String texto, int maximo) {
        if (texto == null || texto.isBlank()) return List.of();
        return Arrays.stream(texto.split(","))
                .map(String::trim)
                .filter(t -> !t.isEmpty())
                .distinct()
                .limit(maximo)
                .toList();
    }

    /** Cursos por pagina en el explorador. */
    private static final int TAMANO_CATALOGO = 20;

    private Page<Curso> paginaDeCursos(String buscar, int numero) {
        boolean hayBusqueda = buscar != null && !buscar.isBlank();
        Pageable pageable = PageRequest.of(Math.max(0, numero), TAMANO_CATALOGO, Sort.by("titulo"));
        return hayBusqueda
                ? cursoRepository.buscarPorTituloOCategoria(buscar.trim(), pageable)
                : cursoRepository.findAll(pageable);
    }

    @GetMapping("/alumno/cursos")
    public String explorarCursos(
            @RequestParam(required = false) String buscar,
            @RequestParam(defaultValue = "0") int pagina,
            Authentication autenticacion,
            Model model) {

        Usuario usuario = usuarioRepository.findByEmail(autenticacion.getName())
                .orElseThrow();

        // Solo se leen de la base de datos los cursos de la pagina pedida.
        Page<Curso> resultado = paginaDeCursos(buscar, pagina);
        if (resultado.getTotalPages() > 0 && pagina >= resultado.getTotalPages()) {
            resultado = paginaDeCursos(buscar, resultado.getTotalPages() - 1);
        }

        // Prefijo de los enlaces de paginacion, conservando la busqueda.
        UriComponentsBuilder b = UriComponentsBuilder.fromPath("/alumno/cursos");
        Map<String, Object> valores = new LinkedHashMap<>();
        if (buscar != null && !buscar.isBlank()) {
            b.queryParam("buscar", "{buscar}");
            valores.put("buscar", buscar);
        }
        String url = b.encode().buildAndExpand(valores).toUriString();

        List<Long> cursosInscritos = inscripcionRepository
                .findByUsuarioId(usuario.getId())
                .stream()
                .map(i -> i.getCurso().getId())
                .toList();

        int paginas = Math.max(1, resultado.getTotalPages());
        int desde = resultado.getNumber() * TAMANO_CATALOGO;

        model.addAttribute("cursos", resultado.getContent());
        model.addAttribute("cursosInscritos", cursosInscritos);
        model.addAttribute("buscar", buscar);
        model.addAttribute("total", resultado.getTotalElements());
        model.addAttribute("pagina", resultado.getNumber());
        model.addAttribute("paginas", paginas);
        model.addAttribute("desde", resultado.isEmpty() ? 0 : desde + 1);
        model.addAttribute("hasta", desde + resultado.getNumberOfElements());
        model.addAttribute("base", url + (url.contains("?") ? "&" : "?"));

        return "alumno/cursos";
    }


    @GetMapping("/alumno/cursos/{id}")
    public String detalleCurso(
            @PathVariable Long id,
            Authentication autenticacion,
            Model model) {

        Usuario usuario = usuarioRepository.findByEmail(autenticacion.getName())
                .orElseThrow();

        Curso curso = cursoRepository.findById(id).orElse(null);

        if (curso == null) {
            return "redirect:/alumno/cursos";
        }

        Inscripcion inscripcion = inscripcionRepository
                .findByUsuarioId(usuario.getId()).stream()
                .filter(i -> i.getCurso().getId().equals(id))
                .findFirst().orElse(null);

        // Valoraciones dadas dentro de la aplicacion (aparte de la del catalogo original).
        Object[] resumen = valoracionRepository.resumenPorCurso(id).get(0);
        Double mediaApp = resumen[0] == null ? null
                : Math.round(((Number) resumen[0]).doubleValue() * 100) / 100.0;
        long totalApp = resumen[1] == null ? 0 : ((Number) resumen[1]).longValue();

        Integer miPuntuacion = valoracionRepository
                .findByUsuarioIdAndCursoId(usuario.getId(), id)
                .map(Valoracion::getPuntuacion).orElse(null);

        model.addAttribute("curso", curso);
        model.addAttribute("inscrito", inscripcion != null);
        model.addAttribute("inscripcion", inscripcion);
        model.addAttribute("puedeValorar", inscripcion != null
                && inscripcion.getEstado() == EstadoInscripcion.COMPLETADO);
        model.addAttribute("profesorNombre",
                curso.getProfesor() == null ? null : curso.getProfesor().getNombre());
        model.addAttribute("instructores", dividir(curso.getInstructores(), 6));
        model.addAttribute("habilidades", dividir(curso.getHabilidades(), 14));
        model.addAttribute("mediaApp", mediaApp);
        model.addAttribute("totalApp", totalApp);
        model.addAttribute("miPuntuacion", miPuntuacion);

        return "alumno/detalle-curso";
    }


    @PostMapping("/alumno/cursos/{id}/inscribirse")
    public String inscribirse(
            @PathVariable Long id,
            Authentication autenticacion,
            RedirectAttributes redirectAttributes) {

        Usuario usuario = usuarioRepository.findByEmail(autenticacion.getName())
                .orElseThrow();

        Curso curso = cursoRepository.findById(id).orElse(null);

        if (curso == null) {
            return "redirect:/alumno/cursos";
        }

        if (inscripcionRepository.existsByUsuarioIdAndCursoId(
                usuario.getId(), curso.getId())) {

            redirectAttributes.addFlashAttribute(
                    "mensaje", "Ya estás inscrito en este curso.");

            return "redirect:/alumno/cursos/" + id;
        }

        Inscripcion inscripcion = new Inscripcion();
        inscripcion.setUsuario(usuario);
        inscripcion.setCurso(curso);

        inscripcionRepository.save(inscripcion);

        redirectAttributes.addFlashAttribute(
                "mensaje", "¡Te has inscrito correctamente!");

        return "redirect:/alumno";
    }

    @GetMapping("/alumno/perfil")
    public String verPerfil(Authentication autenticacion, Model model) {

        Usuario usuario = usuarioRepository.findByEmail(autenticacion.getName())
                .orElseThrow();

        model.addAttribute("usuario", usuario);
        model.addAttribute("interesesDisponibles", interesRepository.findAll());
        model.addAttribute("preferenciasDuracion", PreferenciaDuracion.values());

        return "alumno/perfil";
    }


    @PostMapping("/alumno/perfil")
    public String guardarPerfil(
            Authentication autenticacion,
            @RequestParam(name = "intereses", required = false) List<Long> interesesIds,
            @RequestParam PreferenciaDuracion preferenciaDuracion,
            RedirectAttributes redirectAttributes) {

        Usuario usuario = usuarioRepository.findByEmail(autenticacion.getName())
                .orElseThrow();

        Set<Interes> interesesSeleccionados = new HashSet<>();

        if (interesesIds != null && !interesesIds.isEmpty()) {
            interesesSeleccionados.addAll(
                    interesRepository.findAllById(interesesIds)
            );
        }

        usuario.setIntereses(interesesSeleccionados);
        usuario.setPreferenciaDuracion(preferenciaDuracion);

        usuarioRepository.save(usuario);

        redirectAttributes.addFlashAttribute(
                "mensajeExito", "Tu perfil se ha actualizado correctamente."
        );

        return "redirect:/alumno/perfil";
    }

    @GetMapping("/alumno/mis-cursos")
    public String misCursos(Authentication autenticacion, Model model) {

        Usuario usuario = usuarioRepository.findByEmail(autenticacion.getName())
                .orElseThrow();

        List<Inscripcion> inscripciones =
                inscripcionRepository.findByUsuarioId(usuario.getId());

        model.addAttribute("usuario", usuario);
        model.addAttribute("inscripciones", inscripciones);

        return "alumno/mis-cursos";
    }

    @GetMapping("/alumno")
    public String inicio(Authentication autenticacion, Model model) {

        Usuario usuario = usuarioRepository.findByEmail(autenticacion.getName())
                .orElseThrow();

        List<Inscripcion> inscripciones =
                inscripcionRepository.findByUsuarioId(usuario.getId());

        long enCurso = inscripciones.stream()
                .filter(i -> i.getEstado() == EstadoInscripcion.EN_CURSO)
                .count();

        long completados = inscripciones.stream()
                .filter(i -> i.getEstado() == EstadoInscripcion.COMPLETADO)
                .count();

        long progresoMedio = Math.round(
                inscripciones.stream()
                        .mapToInt(Inscripcion::getProgreso)
                        .average()
                        .orElse(0)
        );

        model.addAttribute("usuario", usuario);
        model.addAttribute("inscripciones", inscripciones);
        model.addAttribute("recomendaciones",
                recomendacionService.recomendar(usuario, 6));
        model.addAttribute("totalInscritos", inscripciones.size());
        model.addAttribute("valorados",
                valoracionRepository.findByUsuarioId(usuario.getId()).size());
        model.addAttribute("enCurso", enCurso);
        model.addAttribute("completados", completados);
        model.addAttribute("progresoMedio", progresoMedio);

        return "alumno/inicio";
    }

    /** Datos de las graficas del panel del alumno. */
    @GetMapping("/alumno/estadisticas.json")
    @ResponseBody
    public Map<String, Object> estadisticasJson(Authentication autenticacion) {
        Usuario usuario = usuarioRepository.findByEmail(autenticacion.getName())
                .orElseThrow();
        return estadisticas.alumno(usuario.getId());
    }
}
