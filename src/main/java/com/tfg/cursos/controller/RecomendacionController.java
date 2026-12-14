package com.tfg.cursos.controller;

import com.tfg.cursos.model.CursoRecomendadoDTO;
import com.tfg.cursos.service.RecomendacionService;
import com.tfg.cursos.model.Usuario;
import com.tfg.cursos.repository.UsuarioRepository;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/recomendaciones")
public class RecomendacionController {

    private static final int NUMERO_RECOMENDACIONES = 10;

    private final UsuarioRepository usuarioRepository;
    private final RecomendacionService recomendacionService;

    public RecomendacionController(
            UsuarioRepository usuarioRepository,
            RecomendacionService recomendacionService) {
        this.usuarioRepository = usuarioRepository;
        this.recomendacionService = recomendacionService;
    }

    @GetMapping("/{usuarioId}")
    public ResponseEntity<List<CursoRecomendadoDTO>> recomendarCursos(
            @PathVariable Long usuarioId,
            Authentication autenticacion) {

        var usuarioOptional = usuarioRepository.findById(usuarioId);

        if (usuarioOptional.isEmpty()) {
            return ResponseEntity.notFound().build();
        }

        Usuario usuario = usuarioOptional.get();

        // Un alumno solo puede ver sus propias recomendaciones
        boolean esAlumno = autenticacion.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ALUMNO"));

        if (esAlumno && !usuario.getEmail().equals(autenticacion.getName())) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();
        }

        return ResponseEntity.ok(
                recomendacionService.recomendar(usuario, NUMERO_RECOMENDACIONES)
        );
    }
}
