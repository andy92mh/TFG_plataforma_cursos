package com.tfg.cursos.controller;

import com.tfg.cursos.model.Inscripcion;
import com.tfg.cursos.model.EstadoInscripcion;
import com.tfg.cursos.repository.CursoRepository;
import com.tfg.cursos.repository.InscripcionRepository;
import com.tfg.cursos.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.Authentication;

import java.util.List;

@RestController
@RequestMapping("/api/inscripciones")
public class InscripcionController {

    private final InscripcionRepository inscripcionRepository;
    private final UsuarioRepository usuarioRepository;
    private final CursoRepository cursoRepository;
    private Authentication autenticacion;

    public InscripcionController(
            InscripcionRepository inscripcionRepository,
            UsuarioRepository usuarioRepository,
            CursoRepository cursoRepository)
            {

        this.inscripcionRepository = inscripcionRepository;
        this.usuarioRepository = usuarioRepository;
        this.cursoRepository = cursoRepository;
    }

    // Crear una inscripción
    @PostMapping
    public ResponseEntity<?> crearInscripcion(
            @RequestBody InscripcionRequest solicitud,
            Authentication autenticacion) {

        var usuario = usuarioRepository.findById(solicitud.getUsuarioId());
        var curso = cursoRepository.findById(solicitud.getCursoId());

        if (usuario.isEmpty() || curso.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        // Solo el propio usuario (o el administrador) puede inscribir
        boolean esAdmin = autenticacion.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        if (!esAdmin && !usuario.get().getEmail().equals(autenticacion.getName())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }


        // Evitar inscripciones duplicadas
        if (inscripcionRepository.existsByUsuarioIdAndCursoId(
                solicitud.getUsuarioId(), solicitud.getCursoId())) {
            return ResponseEntity.status(HttpStatus.CONFLICT)
                    .body("El usuario ya está inscrito en este curso");
        }

        Inscripcion inscripcion = new Inscripcion();
        inscripcion.setUsuario(usuario.get());
        inscripcion.setCurso(curso.get());

        Inscripcion guardada = inscripcionRepository.save(inscripcion);

        return ResponseEntity.status(HttpStatus.CREATED).body(guardada);
    }

    // Consultar las inscripciones de un alumno
    @GetMapping("/usuario/{usuarioId}")
    public ResponseEntity<List<Inscripcion>> listarPorUsuario(
            @PathVariable Long usuarioId) {

        if (!usuarioRepository.existsById(usuarioId)) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(
                inscripcionRepository.findByUsuarioId(usuarioId)
        );
    }

    // Consultar los alumnos inscritos en un curso
    @GetMapping("/curso/{cursoId}")
    public ResponseEntity<List<Inscripcion>> listarPorCurso(
            @PathVariable Long cursoId) {

        if (!cursoRepository.existsById(cursoId)) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok(
                inscripcionRepository.findByCursoId(cursoId)
        );
    }

    // Estructura de los datos recibidos en el POST
    public static class InscripcionRequest {

        private Long usuarioId;
        private Long cursoId;

        public Long getUsuarioId() {
            return usuarioId;
        }

        public void setUsuarioId(Long usuarioId) {
            this.usuarioId = usuarioId;
        }

        public Long getCursoId() {
            return cursoId;
        }

        public void setCursoId(Long cursoId) {
            this.cursoId = cursoId;
        }
    }
    // Actualizar el progreso de una inscripción
    @PutMapping("/{id}/progreso")
    public ResponseEntity<?> actualizarProgreso(
            @PathVariable Long id,
            @RequestBody ProgresoRequest solicitud) {

        if (solicitud.getProgreso() == null ||
                solicitud.getProgreso() < 0 ||
                solicitud.getProgreso() > 100) {

            return ResponseEntity.badRequest()
                    .body("El progreso debe estar entre 0 y 100");
        }

        return inscripcionRepository.findById(id)
                .map(inscripcion -> {

                    int progreso = solicitud.getProgreso();

                    inscripcion.setProgreso(progreso);

                    if (progreso == 0) {
                        inscripcion.setEstado(EstadoInscripcion.INSCRITO);
                    } else if (progreso < 100) {
                        inscripcion.setEstado(EstadoInscripcion.EN_CURSO);
                    } else {
                        inscripcion.setEstado(EstadoInscripcion.COMPLETADO);
                    }

                    Inscripcion actualizada =
                            inscripcionRepository.save(inscripcion);

                    return ResponseEntity.ok(actualizada);
                })
                .orElse(ResponseEntity.notFound().build());
    }
    public static class ProgresoRequest {

        private Integer progreso;

        public Integer getProgreso() {
            return progreso;
        }

        public void setProgreso(Integer progreso) {
            this.progreso = progreso;
        }
    }
}