package com.tfg.cursos.controller;

import com.tfg.cursos.model.Curso;
import com.tfg.cursos.repository.CursoRepository;
import com.tfg.cursos.repository.CursoSpecification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.DeleteMapping;

@RestController
@RequestMapping("/api/cursos")
public class CursoController {

    private final CursoRepository cursoRepository;

    public CursoController(CursoRepository cursoRepository) {
        this.cursoRepository = cursoRepository;
    }

    @GetMapping
    public Page<Curso> listarCursos(Pageable pageable) {
        return cursoRepository.findAll(pageable);
    }
    @GetMapping("/buscar")
    public Page<Curso> buscarCursos(
            @RequestParam(required = false) String titulo,
            @RequestParam(required = false) String categoria,
            @RequestParam(required = false) String idioma,
            @RequestParam(required = false) String plataforma,
            Pageable pageable) {

        return cursoRepository.findAll(
                CursoSpecification.filtrarCursos(titulo, categoria, idioma, plataforma),
                pageable
        );
    }
    @GetMapping("/{id}")
    public ResponseEntity<Curso> obtenerCurso(@PathVariable Long id) {

        return cursoRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }
    @PostMapping
    public Curso crearCurso(@RequestBody Curso curso) {
        return cursoRepository.save(curso);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Curso> modificarCurso(
            @PathVariable Long id,
            @RequestBody Curso cursoActualizado) {

        return cursoRepository.findById(id)
                .map(cursoExistente -> {
                    cursoActualizado.setId(id);
                    return ResponseEntity.ok(
                            cursoRepository.save(cursoActualizado)
                    );
                })
                .orElse(ResponseEntity.notFound().build());
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarCurso(@PathVariable Long id) {

        if (!cursoRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }

        cursoRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
