package com.tfg.cursos.repository;

import com.tfg.cursos.model.Curso;
import org.springframework.data.jpa.domain.Specification;

public class CursoSpecification {

    public static Specification<Curso> filtrarCursos(
            String titulo,
            String categoria,
            String idioma,
            String plataforma) {

        return (root, query, criteriaBuilder) -> {

            var predicates = criteriaBuilder.conjunction();

            if (titulo != null && !titulo.isBlank()) {
                predicates = criteriaBuilder.and(
                        predicates,
                        criteriaBuilder.like(
                                criteriaBuilder.lower(root.get("titulo")),
                                "%" + titulo.toLowerCase() + "%"
                        )
                );
            }

            if (categoria != null && !categoria.isBlank()) {
                predicates = criteriaBuilder.and(
                        predicates,
                        criteriaBuilder.equal(
                                criteriaBuilder.lower(root.get("categoria")),
                                categoria.toLowerCase()
                        )
                );
            }

            if (idioma != null && !idioma.isBlank()) {
                predicates = criteriaBuilder.and(
                        predicates,
                        criteriaBuilder.equal(
                                criteriaBuilder.lower(root.get("idioma")),
                                idioma.toLowerCase()
                        )
                );
            }

            if (plataforma != null && !plataforma.isBlank()) {
                predicates = criteriaBuilder.and(
                        predicates,
                        criteriaBuilder.equal(
                                criteriaBuilder.lower(root.get("plataforma")),
                                plataforma.toLowerCase()
                        )
                );
            }

            return predicates;
        };
    }
}