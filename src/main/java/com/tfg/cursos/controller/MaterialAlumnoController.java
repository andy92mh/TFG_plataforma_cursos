package com.tfg.cursos.controller;

import com.tfg.cursos.model.Curso;
import com.tfg.cursos.model.Inscripcion;
import com.tfg.cursos.model.Material;
import com.tfg.cursos.model.Usuario;
import com.tfg.cursos.repository.*;
import com.tfg.cursos.service.AlmacenamientoMaterialService;
import com.tfg.cursos.service.ProgresoService;
import org.springframework.core.io.Resource;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.ResponseBody;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/** Acceso de los alumnos a los materiales de los cursos en los que estan inscritos. */
@Controller
public class MaterialAlumnoController {

    private final MaterialRepository materialRepository;
    private final MaterialConsultaRepository consultaRepository;
    private final CursoRepository cursoRepository;
    private final UsuarioRepository usuarioRepository;
    private final InscripcionRepository inscripcionRepository;
    private final AlmacenamientoMaterialService almacenamientoService;
    private final ProgresoService progresoService;

    public MaterialAlumnoController(
            MaterialRepository materialRepository,
            MaterialConsultaRepository consultaRepository,
            CursoRepository cursoRepository,
            UsuarioRepository usuarioRepository,
            InscripcionRepository inscripcionRepository,
            AlmacenamientoMaterialService almacenamientoService,
            ProgresoService progresoService) {

        this.materialRepository = materialRepository;
        this.consultaRepository = consultaRepository;
        this.cursoRepository = cursoRepository;
        this.usuarioRepository = usuarioRepository;
        this.inscripcionRepository = inscripcionRepository;
        this.almacenamientoService = almacenamientoService;
        this.progresoService = progresoService;
    }

    private Usuario inscritoEn(Long cursoId, Authentication autenticacion) {
        Usuario usuario = usuarioRepository
                .findByEmail(autenticacion.getName()).orElseThrow();

        if (!inscripcionRepository
                .existsByUsuarioIdAndCursoId(usuario.getId(), cursoId)) {
            throw new AccessDeniedException(
                    "Debes estar inscrito en el curso para ver sus materiales.");
        }
        return usuario;
    }

    @GetMapping("/alumno/cursos/{cursoId}/materiales")
    public String materiales(@PathVariable Long cursoId,
                             Authentication autenticacion,
                             Model model) {

        Usuario usuario = inscritoEn(cursoId, autenticacion);
        Curso curso = cursoRepository.findById(cursoId).orElseThrow();

        List<Material> materiales = materialRepository.findByCursoId(cursoId);
        Set<Long> vistos = new HashSet<>(
                consultaRepository.idsConsultados(usuario.getId(), cursoId));

        Inscripcion inscripcion = inscripcionRepository
                .findByUsuarioId(usuario.getId()).stream()
                .filter(i -> i.getCurso().getId().equals(cursoId))
                .findFirst().orElseThrow();

        model.addAttribute("curso", curso);
        model.addAttribute("materiales", materiales);
        model.addAttribute("vistos", vistos);
        model.addAttribute("progreso", inscripcion.getProgreso());
        return "alumno/materiales";
    }

    /**
     * Estado actual de los materiales del curso, para que la pagina de
     * materiales se actualice sola cuando el alumno vuelve de abrir un PDF.
     */
    @GetMapping("/alumno/cursos/{cursoId}/materiales/estado.json")
    @ResponseBody
    public Map<String, Object> estado(@PathVariable Long cursoId,
                                      Authentication autenticacion) {

        Usuario usuario = inscritoEn(cursoId, autenticacion);

        Set<Long> vistos = new HashSet<>(
                consultaRepository.idsConsultados(usuario.getId(), cursoId));

        int progreso = inscripcionRepository.findByUsuarioId(usuario.getId()).stream()
                .filter(i -> i.getCurso().getId().equals(cursoId))
                .map(i -> i.getProgreso() == null ? 0 : i.getProgreso())
                .findFirst().orElse(0);

        Map<String, Object> respuesta = new LinkedHashMap<>();
        respuesta.put("progreso", progreso);
        respuesta.put("vistos", vistos);
        respuesta.put("completado", progreso >= 100);
        return respuesta;
    }

    @GetMapping("/alumno/cursos/{cursoId}/materiales/{materialId}/ver")
    public ResponseEntity<Resource> ver(@PathVariable Long cursoId,
                                        @PathVariable Long materialId,
                                        Authentication autenticacion) {

        Usuario usuario = inscritoEn(cursoId, autenticacion);

        Material material = materialRepository.findById(materialId).orElseThrow();
        if (!material.getCurso().getId().equals(cursoId)) {
            throw new AccessDeniedException("El material no pertenece al curso.");
        }

        progresoService.registrarConsulta(usuario, material);

        return MaterialController.pdf(material,
                almacenamientoService.cargar(material.getNombreArchivo()));
    }
}
