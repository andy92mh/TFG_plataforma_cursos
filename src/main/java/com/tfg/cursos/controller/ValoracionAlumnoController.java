package com.tfg.cursos.controller;

import com.tfg.cursos.model.Curso;
import com.tfg.cursos.model.Usuario;
import com.tfg.cursos.model.EstadoInscripcion;
import com.tfg.cursos.repository.CursoRepository;
import com.tfg.cursos.repository.InscripcionRepository;
import com.tfg.cursos.repository.UsuarioRepository;
import com.tfg.cursos.repository.ValoracionRepository;
import com.tfg.cursos.service.ValoracionService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ValoracionAlumnoController {

    private final UsuarioRepository usuarioRepository;
    private final CursoRepository cursoRepository;
    private final InscripcionRepository inscripcionRepository;
    private final ValoracionRepository valoracionRepository;
    private final ValoracionService valoracionService;

    public ValoracionAlumnoController(UsuarioRepository usuarioRepository,
                                      CursoRepository cursoRepository,
                                      InscripcionRepository inscripcionRepository,
                                      ValoracionRepository valoracionRepository,
                                      ValoracionService valoracionService) {
        this.usuarioRepository = usuarioRepository;
        this.cursoRepository = cursoRepository;
        this.inscripcionRepository = inscripcionRepository;
        this.valoracionRepository = valoracionRepository;
        this.valoracionService = valoracionService;
    }

    /** Solo puede valorar el alumno que ha completado el curso. */
    private boolean haCompletado(Usuario usuario, Long cursoId) {
        return inscripcionRepository.findByUsuarioId(usuario.getId()).stream()
                .anyMatch(i -> i.getCurso().getId().equals(cursoId)
                        && i.getEstado() == EstadoInscripcion.COMPLETADO);
    }

    private Usuario alumno(Authentication autenticacion) {
        return usuarioRepository.findByEmail(autenticacion.getName()).orElseThrow();
    }

    private static final String NO_COMPLETADO =
            "Podrás valorar el curso cuando lo hayas completado.";

    @GetMapping("/alumno/cursos/{cursoId}/valorar")
    public String formulario(@PathVariable Long cursoId,
                             Authentication autenticacion,
                             Model model,
                             RedirectAttributes redirectAttributes) {

        Usuario usuario = alumno(autenticacion);

        if (!haCompletado(usuario, cursoId)) {
            redirectAttributes.addFlashAttribute("mensaje", NO_COMPLETADO);
            return "redirect:/alumno/cursos/" + cursoId;
        }

        Curso curso = cursoRepository.findById(cursoId).orElseThrow();

        model.addAttribute("curso", curso);
        model.addAttribute("anterior", valoracionRepository
                .findByUsuarioIdAndCursoId(usuario.getId(), cursoId).orElse(null));
        return "alumno/valorar";
    }

    @PostMapping("/alumno/cursos/{cursoId}/valorar")
    public String valorar(@PathVariable Long cursoId,
                          @RequestParam int puntuacion,
                          @RequestParam(required = false) String comentario,
                          Authentication autenticacion,
                          RedirectAttributes redirectAttributes) {

        Usuario usuario = alumno(autenticacion);

        if (!haCompletado(usuario, cursoId)) {
            redirectAttributes.addFlashAttribute("mensaje", NO_COMPLETADO);
            return "redirect:/alumno/cursos/" + cursoId;
        }

        Curso curso = cursoRepository.findById(cursoId).orElseThrow();

        try {
            Curso actualizado = valoracionService.valorar(usuario, curso, puntuacion, comentario);
            Object[] resumen = valoracionRepository.resumenPorCurso(cursoId).get(0);
            double mediaApp = resumen[0] == null ? 0 : ((Number) resumen[0]).doubleValue();
            long totalApp = resumen[1] == null ? 0 : ((Number) resumen[1]).longValue();

            redirectAttributes.addFlashAttribute("mensaje",
                    String.format(java.util.Locale.forLanguageTag("es"),
                            "Gracias por tu valoración. Media del curso: %.2f (%d valoraciones). "
                                    + "Media de los alumnos de esta aplicación: %.2f (%d).",
                            actualizado.getValoracion(),
                            actualizado.getNumeroValoraciones(),
                            mediaApp, totalApp));
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("mensaje", e.getMessage());
        }
        return "redirect:/alumno/cursos/" + cursoId;
    }
}
