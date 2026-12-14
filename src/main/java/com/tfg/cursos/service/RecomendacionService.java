package com.tfg.cursos.service;

import com.tfg.cursos.model.Usuario;
import com.tfg.cursos.model.CursoRecomendadoDTO;
import com.tfg.cursos.recomender.RecomendadorCursos;
import com.tfg.cursos.repository.CursoRepository;
import com.tfg.cursos.repository.InscripcionRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Obtiene las recomendaciones de un alumno.
 * Lo usan tanto la API REST como las páginas web.
 */
@Service
public class RecomendacionService {

    private final CursoRepository cursoRepository;
    private final InscripcionRepository inscripcionRepository;

    public RecomendacionService(CursoRepository cursoRepository,
                                InscripcionRepository inscripcionRepository) {
        this.cursoRepository = cursoRepository;
        this.inscripcionRepository = inscripcionRepository;
    }

    /**
     * Devuelve los mejores cursos para el usuario, sin incluir
     * aquellos en los que ya está inscrito.
     */
    @Transactional(readOnly = true)
    public List<CursoRecomendadoDTO> recomendar(Usuario usuario, int limite) {

        Set<Long> yaInscritos = inscripcionRepository
                .findByUsuarioId(usuario.getId())
                .stream()
                .map(inscripcion -> inscripcion.getCurso().getId())
                .collect(Collectors.toSet());

        return cursoRepository.findAll().stream()
                .filter(curso -> !yaInscritos.contains(curso.getId()))
                .map(curso -> {
                    Double puntuacion = RecomendadorCursos.calcular(usuario, curso);

                    if (puntuacion == null) {
                        return null;
                    }

                    return new CursoRecomendadoDTO(
                            curso.getId(),
                            curso.getTitulo(),
                            curso.getCategoria(),
                            curso.getDuracion(),
                            curso.getValoracion(),
                            puntuacion
                    );
                })
                .filter(Objects::nonNull)
                .sorted(Comparator.comparing(CursoRecomendadoDTO::puntuacion).reversed())
                .limit(limite)
                .toList();
    }
}
