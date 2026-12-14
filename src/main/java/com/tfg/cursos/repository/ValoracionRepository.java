package com.tfg.cursos.repository;

import com.tfg.cursos.model.Valoracion;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;
import java.util.Optional;

public interface ValoracionRepository extends JpaRepository<Valoracion, Long> {

    // Obtener todas las valoraciones de un usuario
    List<Valoracion> findByUsuarioId(Long usuarioId);

    // Obtener todas las valoraciones de un curso
    List<Valoracion> findByCursoId(Long cursoId);

    boolean existsByCursoId(Long cursoId);

    /**
     * Resumen de las valoraciones dadas dentro de la aplicacion:
     * una fila con la media (null si no hay) y el numero de valoraciones.
     */
    @Query("select avg(v.puntuacion), count(v) from Valoracion v where v.curso.id = :cursoId")
    List<Object[]> resumenPorCurso(@Param("cursoId") Long cursoId);

    // Buscar la valoración de un usuario para un curso concreto
    Optional<Valoracion> findByUsuarioIdAndCursoId(Long usuarioId, Long cursoId);

}