package com.tfg.cursos.repository;

import com.tfg.cursos.model.Curso;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface CursoRepository extends JpaRepository<Curso, Long> , JpaSpecificationExecutor<Curso> {

    List<Curso> findByProfesorId(Long profesorId);

    @Query("""
    SELECT c FROM Curso c
    WHERE LOWER(c.titulo) LIKE LOWER(CONCAT('%', :buscar, '%'))
       OR LOWER(c.categoria) LIKE LOWER(CONCAT('%', :buscar, '%'))
""")
    Page<Curso> buscarPorTituloOCategoria(
            @Param("buscar") String buscar,
            Pageable pageable
    );
}