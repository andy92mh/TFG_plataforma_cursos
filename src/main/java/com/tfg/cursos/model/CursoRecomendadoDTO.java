package com.tfg.cursos.model;

public record CursoRecomendadoDTO(
        Long id,
        String titulo,
        String categoria,
        String duracion,
        Double valoracion,
        Double puntuacion
) {}