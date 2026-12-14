
package com.tfg.cursos.repository;

import com.tfg.cursos.model.Material;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface MaterialRepository extends JpaRepository<Material, Long> {

    List<Material> findByCursoId(Long cursoId);
    List<Material> findByCursoProfesorId(Long profesorId);
    boolean existsByCursoId(Long cursoId);
}
