
package com.tfg.cursos.controller;

import com.tfg.cursos.model.Curso;
import com.tfg.cursos.model.Rol;
import com.tfg.cursos.model.Usuario;
import com.tfg.cursos.repository.*;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/admin/cursos")
public class AdminCursoWebController {

    private final CursoRepository cursoRepository;
    private final UsuarioRepository usuarioRepository;
    private final InscripcionRepository inscripcionRepository;
    private final MaterialRepository materialRepository;
    private final ValoracionRepository valoracionRepository;

    public AdminCursoWebController(
            CursoRepository cursoRepository,
            UsuarioRepository usuarioRepository,
            InscripcionRepository inscripcionRepository,
            MaterialRepository materialRepository,
            ValoracionRepository valoracionRepository) {

        this.cursoRepository = cursoRepository;
        this.usuarioRepository = usuarioRepository;
        this.inscripcionRepository = inscripcionRepository;
        this.materialRepository = materialRepository;
        this.valoracionRepository = valoracionRepository;
    }

    @GetMapping
    public String listar(
            @RequestParam(defaultValue = "0") int pagina,
            @RequestParam(required = false) String buscar,
            Model model) {

        int paginaSegura = Math.max(0, pagina);

        Page<Curso> resultados;

        if (buscar != null && !buscar.isBlank()) {
            resultados = cursoRepository.buscarPorTituloOCategoria(
                    buscar.trim(),
                    PageRequest.of(paginaSegura, 20, Sort.by("titulo").ascending())
            );
        } else {
            resultados = cursoRepository.findAll(
                    PageRequest.of(paginaSegura, 20, Sort.by("titulo").ascending())
            );
        }

        model.addAttribute("paginaCursos", resultados);
        model.addAttribute("buscar", buscar == null ? "" : buscar);

        return "admin/cursos";
    }
    // Formulario para crear un curso
    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("curso", new Curso());
        cargarProfesores(model);
        return "admin/curso-formulario";
    }

    // Formulario para editar un curso
    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {

        Curso curso = cursoRepository.findById(id)
                .orElseThrow();

        model.addAttribute("curso", curso);
        cargarProfesores(model);

        return "admin/curso-formulario";
    }

    // Guardar un curso nuevo o los cambios de uno existente
    @PostMapping("/guardar")
    public String guardar(
            @ModelAttribute Curso datos,
            @RequestParam(required = false) Long profesorId,
            RedirectAttributes redirectAttributes) {

        if (datos.getTitulo() == null || datos.getTitulo().isBlank()) {
            redirectAttributes.addFlashAttribute(
                    "mensajeError", "El título del curso es obligatorio.");
            return "redirect:/admin/cursos/nuevo";
        }

        Curso curso;

        if (datos.getId() == null) {
            curso = new Curso();
        } else {
            curso = cursoRepository.findById(datos.getId())
                    .orElseThrow();
        }

        curso.setTitulo(datos.getTitulo());
        curso.setUrl(datos.getUrl());
        curso.setDescripcion(datos.getDescripcion());
        curso.setCategoria(datos.getCategoria());
        curso.setSubCategoria(datos.getSubCategoria());
        curso.setTipoCurso(datos.getTipoCurso());
        curso.setIdioma(datos.getIdioma());
        curso.setHabilidades(datos.getHabilidades());
        curso.setInstructores(datos.getInstructores());
        curso.setValoracion(datos.getValoracion());
        curso.setNumeroValoraciones(datos.getNumeroValoraciones());
        curso.setNumeroVisualizaciones(datos.getNumeroVisualizaciones());
        curso.setDuracion(datos.getDuracion());
        curso.setPlataforma(datos.getPlataforma());
        curso.setNivel(datos.getNivel());

        if (profesorId != null) {
            Usuario profesor = usuarioRepository.findById(profesorId)
                    .filter(u -> u.getRol() == Rol.PROFESOR)
                    .orElseThrow();

            curso.setProfesor(profesor);
        } else {
            curso.setProfesor(null);
        }

        cursoRepository.save(curso);

        redirectAttributes.addFlashAttribute(
                "mensajeExito", "Curso guardado correctamente.");

        return "redirect:/admin";
    }

    // Eliminar un curso si no tiene información asociada
    @PostMapping("/{id}/eliminar")
    public String eliminar(
            @PathVariable Long id,
            RedirectAttributes redirectAttributes) {

        Curso curso = cursoRepository.findById(id).orElseThrow();

        boolean tieneInscripciones =
                inscripcionRepository.existsByCursoId(id);

        boolean tieneMateriales =
                materialRepository.existsByCursoId(id);

        boolean tieneValoraciones =
                valoracionRepository.existsByCursoId(id);

        if (tieneInscripciones || tieneMateriales || tieneValoraciones) {
            redirectAttributes.addFlashAttribute(
                    "mensajeError",
                    "No se puede eliminar este curso porque tiene inscripciones, materiales o valoraciones asociadas."
            );
            return "redirect:/admin";
        }

        cursoRepository.delete(curso);

        redirectAttributes.addFlashAttribute(
                "mensajeExito", "Curso eliminado correctamente.");

        return "redirect:/admin";
    }

    private void cargarProfesores(Model model) {

        List<Usuario> profesores = usuarioRepository.findAll()
                .stream()
                .filter(u -> u.getRol() == Rol.PROFESOR)
                .toList();

        model.addAttribute("profesores", profesores);
    }
}
