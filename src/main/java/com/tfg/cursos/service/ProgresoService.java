package com.tfg.cursos.service;

import com.tfg.cursos.model.Inscripcion;
import com.tfg.cursos.model.Material;
import com.tfg.cursos.model.MaterialConsulta;
import com.tfg.cursos.model.Usuario;
import com.tfg.cursos.model.EstadoInscripcion;
import com.tfg.cursos.repository.InscripcionRepository;
import com.tfg.cursos.repository.MaterialConsultaRepository;
import com.tfg.cursos.repository.MaterialRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Progreso = materiales consultados / materiales del curso (0-100).
 * El estado de la inscripcion se deriva del progreso.
 */
@Service
public class ProgresoService {

    private final MaterialRepository materialRepository;
    private final MaterialConsultaRepository consultaRepository;
    private final InscripcionRepository inscripcionRepository;

    public ProgresoService(MaterialRepository materialRepository,
                           MaterialConsultaRepository consultaRepository,
                           InscripcionRepository inscripcionRepository) {
        this.materialRepository = materialRepository;
        this.consultaRepository = consultaRepository;
        this.inscripcionRepository = inscripcionRepository;
    }

    /** Registra la consulta (una sola vez por alumno y material) y recalcula. */
    @Transactional
    public void registrarConsulta(Usuario usuario, Material material) {
        Long cursoId = material.getCurso().getId();

        if (!consultaRepository.existsByUsuarioIdAndMaterialId(
                usuario.getId(), material.getId())) {
            consultaRepository.save(new MaterialConsulta(usuario, material));
        }

        inscripcionRepository.findByUsuarioId(usuario.getId()).stream()
                .filter(i -> i.getCurso().getId().equals(cursoId))
                .findFirst()
                .ifPresent(this::recalcular);
    }

    /** Recalcula todas las inscripciones de un curso (tras subir/borrar material). */
    @Transactional
    public void recalcularCurso(Long cursoId) {
        inscripcionRepository.findByCursoId(cursoId).forEach(this::recalcular);
    }

    private void recalcular(Inscripcion inscripcion) {
        Long cursoId = inscripcion.getCurso().getId();
        long total = materialRepository.findByCursoId(cursoId).size();

        if (total == 0) {
            return; // sin materiales no se toca el progreso existente
        }

        long vistos = consultaRepository.countByUsuarioIdAndMaterialCursoId(
                inscripcion.getUsuario().getId(), cursoId);

        int progreso = (int) Math.min(100, Math.round(100.0 * vistos / total));
        inscripcion.setProgreso(progreso);
        inscripcion.setEstado(progreso >= 100 ? EstadoInscripcion.COMPLETADO
                : progreso > 0 ? EstadoInscripcion.EN_CURSO
                : EstadoInscripcion.INSCRITO);

        inscripcionRepository.save(inscripcion);
    }
}
