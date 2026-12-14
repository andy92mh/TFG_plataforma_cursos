package com.tfg.cursos.repository;

import com.tfg.cursos.model.MaterialConsulta;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface MaterialConsultaRepository
        extends JpaRepository<MaterialConsulta, Long> {

    boolean existsByUsuarioIdAndMaterialId(Long usuarioId, Long materialId);

    long countByUsuarioIdAndMaterialCursoId(Long usuarioId, Long cursoId);

    void deleteByMaterialId(Long materialId);

    @Query("select c.material.id from MaterialConsulta c "
            + "where c.usuario.id = :usuarioId and c.material.curso.id = :cursoId")
    List<Long> idsConsultados(Long usuarioId, Long cursoId);
}
