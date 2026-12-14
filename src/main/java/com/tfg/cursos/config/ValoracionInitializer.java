package com.tfg.cursos.config;

import com.tfg.cursos.model.EstadoInscripcion;
import com.tfg.cursos.model.Inscripcion;
import com.tfg.cursos.model.Valoracion;
import com.tfg.cursos.repository.InscripcionRepository;
import com.tfg.cursos.repository.ValoracionRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

@Component
@Order(5)
public class ValoracionInitializer implements CommandLineRunner {

    private final InscripcionRepository inscripcionRepository;
    private final ValoracionRepository valoracionRepository;

    private final Random random = new Random(43);

    private final List<String> comentarios = List.of(
            "Curso muy interesante y bien estructurado.",
            "He aprendido conceptos muy útiles.",
            "Contenido claro y fácil de seguir.",
            "Buena experiencia de aprendizaje.",
            "Me ha resultado útil para ampliar mis conocimientos.",
            "Algunos contenidos podrían profundizarse más."
    );

    public ValoracionInitializer(
            InscripcionRepository inscripcionRepository,
            ValoracionRepository valoracionRepository) {
        this.inscripcionRepository = inscripcionRepository;
        this.valoracionRepository = valoracionRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {

        // Evitamos duplicar valoraciones al reiniciar la aplicación.
        if (valoracionRepository.count() > 0) {
            System.out.println("Ya existen valoraciones. No se generan nuevas.");
            return;
        }

        List<Inscripcion> inscripciones = inscripcionRepository.findAll();

        List<Valoracion> nuevasValoraciones = new ArrayList<>();

        for (Inscripcion inscripcion : inscripciones) {

            // Principalmente valoramos cursos completados.
            // Solo un 70 % de los completados recibe valoración.
            if (inscripcion.getEstado() != EstadoInscripcion.COMPLETADO
                    || random.nextInt(100) >= 70) {
                continue;
            }

            Valoracion valoracion = new Valoracion();

            valoracion.setUsuario(inscripcion.getUsuario());
            valoracion.setCurso(inscripcion.getCurso());

            // Tomamos la valoración del catálogo como referencia
            // y añadimos una pequeña variación individual.
            Double valoracionCurso = inscripcion.getCurso().getValoracion();

            int puntuacion;

            if (valoracionCurso != null) {
                puntuacion = (int) Math.round(
                        valoracionCurso + random.nextGaussian() * 0.7
                );
            } else {
                puntuacion = 3 + random.nextInt(3);
            }

            // Garantizamos que la puntuación esté entre 1 y 5.
            puntuacion = Math.max(1, Math.min(5, puntuacion));

            valoracion.setPuntuacion(puntuacion);

            // Añadimos comentarios de demostración en algunas valoraciones.
            if (random.nextInt(100) < 40) {
                valoracion.setComentario(
                        comentarios.get(random.nextInt(comentarios.size()))
                );
            }

            // La valoración se produce después de la inscripción.
            LocalDateTime fechaInscripcion = inscripcion.getFechaInscripcion();

            long diasTranscurridos = Math.max(
                    0,
                    ChronoUnit.DAYS.between(fechaInscripcion, LocalDateTime.now())
            );

            long diasHastaValoracion = diasTranscurridos == 0
                    ? 0
                    : random.nextInt((int) diasTranscurridos + 1);

            valoracion.setFechaValoracion(
                    fechaInscripcion.plusDays(diasHastaValoracion)
            );

            nuevasValoraciones.add(valoracion);
        }

        valoracionRepository.saveAll(nuevasValoraciones);

        System.out.println("Valoraciones de demostración generadas: "
                + nuevasValoraciones.size());
    }
}