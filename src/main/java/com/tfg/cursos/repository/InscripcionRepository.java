package com.tfg.cursos.repository;

import com.tfg.cursos.model.Inscripcion;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface InscripcionRepository
        extends JpaRepository<Inscripcion, Long> {

    List<Inscripcion> findByUsuarioId(Long usuarioId);

    List<Inscripcion> findByCursoId(Long cursoId);

    boolean existsByCursoId(Long cursoId);

    boolean existsByUsuarioIdAndCursoId(Long usuarioId, Long cursoId);
}