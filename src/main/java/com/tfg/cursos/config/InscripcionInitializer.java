package com.tfg.cursos.config;

import com.tfg.cursos.model.*;
import com.tfg.cursos.repository.CursoRepository;
import com.tfg.cursos.repository.InscripcionRepository;
import com.tfg.cursos.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.text.Normalizer;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.stream.Collectors;

@Component
@Order(4)
public class InscripcionInitializer implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final CursoRepository cursoRepository;
    private final InscripcionRepository inscripcionRepository;

    private final Random random = new Random(42);

    public InscripcionInitializer(
            UsuarioRepository usuarioRepository,
            CursoRepository cursoRepository,
            InscripcionRepository inscripcionRepository) {
        this.usuarioRepository = usuarioRepository;
        this.cursoRepository = cursoRepository;
        this.inscripcionRepository = inscripcionRepository;
    }

    @Override
    @Transactional
    public void run(String... args) {

        // Evitamos generar inscripciones duplicadas al reiniciar.
        if (inscripcionRepository.count() > 0) {
            System.out.println("Ya existen inscripciones. No se generan nuevas.");
            return;
        }

        List<Usuario> usuarios = usuarioRepository.findAll()
                .stream()
                .filter(usuario -> usuario.getRol() == Rol.ALUMNO)
                .toList();

        List<Curso> cursos = cursoRepository.findAll();

        if (usuarios.isEmpty() || cursos.isEmpty()) {
            System.out.println("No se pueden generar inscripciones: faltan usuarios o cursos.");
            return;
        }

        List<Inscripcion> nuevasInscripciones = new ArrayList<>();

        for (Usuario usuario : usuarios) {

            // Cada alumno tendrá entre 3 y 8 cursos.
            int numeroCursos = 3 + random.nextInt(6);

            // Priorizamos cursos relacionados con sus intereses.
            List<Curso> cursosSeleccionados =
                    seleccionarCursos(usuario, cursos, numeroCursos);

            for (Curso curso : cursosSeleccionados) {

                Inscripcion inscripcion = new Inscripcion();
                inscripcion.setUsuario(usuario);
                inscripcion.setCurso(curso);

                asignarEstadoYProgreso(inscripcion);
                asignarFecha(inscripcion);

                nuevasInscripciones.add(inscripcion);
            }
        }

        inscripcionRepository.saveAll(nuevasInscripciones);

        System.out.println("Inscripciones de demostración generadas: "
                + nuevasInscripciones.size());
    }

    private List<Curso> seleccionarCursos(
            Usuario usuario, List<Curso> cursos, int cantidad) {

        Set<String> intereses = usuario.getIntereses()
                .stream()
                .map(Interes::getNombre)
                .map(this::normalizar)
                .collect(Collectors.toSet());

        List<Curso> cursosOrdenados = new ArrayList<>(cursos);

        // Ordenamos por afinidad con los intereses del alumno.
        cursosOrdenados.sort(
                Comparator.comparingInt(
                        (Curso curso) -> calcularAfinidad(curso, intereses)
                ).reversed()
        );

        // Tomamos una selección de los cursos mejor relacionados,
        // introduciendo variedad mediante una mezcla aleatoria.
        int limite = Math.min(40, cursosOrdenados.size());

        List<Curso> candidatos = new ArrayList<>(
                cursosOrdenados.subList(0, limite)
        );

        java.util.Collections.shuffle(candidatos, random);

        return candidatos.stream()
                .limit(cantidad)
                .toList();
    }

    private int calcularAfinidad(Curso curso, Set<String> intereses) {

        String informacionCurso = normalizar(
                (curso.getTitulo() == null ? "" : curso.getTitulo()) + " "
                        + (curso.getCategoria() == null ? "" : curso.getCategoria()) + " "
                        + (curso.getSubCategoria() == null ? "" : curso.getSubCategoria()) + " "
                        + (curso.getHabilidades() == null ? "" : curso.getHabilidades()) + " "
                        + (curso.getDescripcion() == null ? "" : curso.getDescripcion())
        );

        int puntuacion = 0;

        for (String interes : intereses) {
            if (!interes.isBlank() && informacionCurso.contains(interes)) {
                puntuacion++;
            }
        }

        return puntuacion;
    }

    private void asignarEstadoYProgreso(Inscripcion inscripcion) {

        int valor = random.nextInt(100);

        if (valor < 40) {
            inscripcion.setEstado(EstadoInscripcion.COMPLETADO);
            inscripcion.setProgreso(100);

        } else if (valor < 75) {
            inscripcion.setEstado(EstadoInscripcion.EN_CURSO);
            inscripcion.setProgreso(1 + random.nextInt(99));

        } else {
            inscripcion.setEstado(EstadoInscripcion.INSCRITO);
            inscripcion.setProgreso(0);
        }
    }

    private void asignarFecha(Inscripcion inscripcion) {

        // Fecha aleatoria dentro de los últimos 180 días.
        LocalDateTime fecha = LocalDateTime.now()
                .minusDays(random.nextInt(180))
                .minusHours(random.nextInt(24));

        inscripcion.setFechaInscripcion(fecha);
    }

    private String normalizar(String texto) {

        if (texto == null) {
            return "";
        }

        return Normalizer.normalize(texto, Normalizer.Form.NFD)
                .replaceAll("\\p{M}", "")
                .toLowerCase()
                .trim();
    }
}