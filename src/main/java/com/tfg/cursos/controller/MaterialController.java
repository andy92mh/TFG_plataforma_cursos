package com.tfg.cursos.controller;

import com.tfg.cursos.model.Curso;
import com.tfg.cursos.model.Material;
import com.tfg.cursos.model.Rol;
import com.tfg.cursos.model.Usuario;
import com.tfg.cursos.repository.CursoRepository;
import com.tfg.cursos.repository.MaterialConsultaRepository;
import com.tfg.cursos.repository.MaterialRepository;
import com.tfg.cursos.repository.UsuarioRepository;
import com.tfg.cursos.service.AlmacenamientoMaterialService;
import com.tfg.cursos.service.ProgresoService;
import org.springframework.core.io.Resource;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/profesor")
public class MaterialController {

    private final MaterialRepository materialRepository;
    private final MaterialConsultaRepository consultaRepository;
    private final CursoRepository cursoRepository;
    private final UsuarioRepository usuarioRepository;
    private final AlmacenamientoMaterialService almacenamientoService;
    private final ProgresoService progresoService;

    public MaterialController(
            MaterialRepository materialRepository,
            MaterialConsultaRepository consultaRepository,
            CursoRepository cursoRepository,
            UsuarioRepository usuarioRepository,
            AlmacenamientoMaterialService almacenamientoService,
            ProgresoService progresoService) {

        this.materialRepository = materialRepository;
        this.consultaRepository = consultaRepository;
        this.cursoRepository = cursoRepository;
        this.usuarioRepository = usuarioRepository;
        this.almacenamientoService = almacenamientoService;
        this.progresoService = progresoService;
    }

    /** El profesor solo gestiona sus cursos; el administrador, todos. */
    private Curso cursoPermitido(Long cursoId, Authentication autenticacion) {
        Usuario usuario = usuarioRepository
                .findByEmail(autenticacion.getName()).orElseThrow();
        Curso curso = cursoRepository.findById(cursoId).orElseThrow();

        boolean esAdmin = usuario.getRol() == Rol.ADMIN;
        boolean esPropietario = curso.getProfesor() != null
                && curso.getProfesor().getId().equals(usuario.getId());

        if (!esAdmin && !esPropietario) {
            throw new AccessDeniedException(
                    "No tienes permiso para gestionar este curso.");
        }
        return curso;
    }

    @GetMapping("/cursos/{cursoId}/materiales")
    public String listarMateriales(@PathVariable Long cursoId,
                                   Authentication autenticacion,
                                   Model model) {

        Curso curso = cursoPermitido(cursoId, autenticacion);
        List<Material> materiales = materialRepository.findByCursoId(cursoId);

        model.addAttribute("curso", curso);
        model.addAttribute("materiales", materiales);
        return "profesor/materiales";
    }

    @PostMapping("/cursos/{cursoId}/materiales")
    public String subirMaterial(@PathVariable Long cursoId,
                                @RequestParam String titulo,
                                @RequestParam("archivo") MultipartFile archivo,
                                Authentication autenticacion,
                                RedirectAttributes redirectAttributes) {

        Curso curso = cursoPermitido(cursoId, autenticacion);

        try {
            if (titulo == null || titulo.isBlank()) {
                throw new IllegalArgumentException("El título es obligatorio.");
            }

            String nombreArchivo = almacenamientoService.guardar(archivo);

            Material material = new Material();
            material.setTitulo(titulo.trim());
            material.setNombreArchivo(nombreArchivo);
            material.setNombreOriginal(archivo.getOriginalFilename());
            material.setCurso(curso);
            materialRepository.save(material);

            progresoService.recalcularCurso(cursoId);

            redirectAttributes.addFlashAttribute(
                    "mensajeExito", "Material subido correctamente.");

        } catch (IllegalArgumentException | IllegalStateException e) {
            redirectAttributes.addFlashAttribute("mensajeError", e.getMessage());
        }

        return "redirect:/profesor/cursos/" + cursoId + "/materiales";
    }

    @PostMapping("/cursos/{cursoId}/materiales/{materialId}/eliminar")
    @Transactional
    public String eliminarMaterial(@PathVariable Long cursoId,
                                   @PathVariable Long materialId,
                                   Authentication autenticacion,
                                   RedirectAttributes redirectAttributes) {

        cursoPermitido(cursoId, autenticacion);

        Material material = materialRepository.findById(materialId).orElseThrow();
        if (!material.getCurso().getId().equals(cursoId)) {
            throw new AccessDeniedException("El material no pertenece al curso.");
        }

        consultaRepository.deleteByMaterialId(materialId);
        materialRepository.delete(material);
        materialRepository.flush();
        almacenamientoService.eliminar(material.getNombreArchivo());

        progresoService.recalcularCurso(cursoId);

        redirectAttributes.addFlashAttribute(
                "mensajeExito", "Material eliminado.");
        return "redirect:/profesor/cursos/" + cursoId + "/materiales";
    }

    @GetMapping("/cursos/{cursoId}/materiales/{materialId}/ver")
    public ResponseEntity<Resource> verMaterial(@PathVariable Long cursoId,
                                                @PathVariable Long materialId,
                                                Authentication autenticacion) {

        cursoPermitido(cursoId, autenticacion);

        Material material = materialRepository.findById(materialId).orElseThrow();
        if (!material.getCurso().getId().equals(cursoId)) {
            throw new AccessDeniedException("El material no pertenece al curso.");
        }
        return pdf(material, almacenamientoService.cargar(material.getNombreArchivo()));
    }

    static ResponseEntity<Resource> pdf(Material material, Resource recurso) {
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.inline()
                                .filename(material.getNombreOriginal())
                                .build().toString())
                .body(recurso);
    }
}
