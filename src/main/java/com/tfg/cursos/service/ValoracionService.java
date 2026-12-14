package com.tfg.cursos.service;

import com.tfg.cursos.model.Curso;
import com.tfg.cursos.model.Usuario;
import com.tfg.cursos.model.Valoracion;
import com.tfg.cursos.repository.CursoRepository;
import com.tfg.cursos.repository.ValoracionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Guarda la valoracion del alumno y actualiza la media del curso de forma
 * incremental (sin recorrer todas las valoraciones).
 */
@Service
public class ValoracionService {

    private final ValoracionRepository valoracionRepository;
    private final CursoRepository cursoRepository;

    public ValoracionService(ValoracionRepository valoracionRepository,
                             CursoRepository cursoRepository) {
        this.valoracionRepository = valoracionRepository;
        this.cursoRepository = cursoRepository;
    }

    @Transactional
    public Curso valorar(Usuario usuario, Curso curso, int puntuacion, String comentario) {

        if (puntuacion < 1 || puntuacion > 5) {
            throw new IllegalArgumentException("La puntuación debe estar entre 1 y 5.");
        }

        int n = curso.getNumeroValoraciones() == null ? 0 : curso.getNumeroValoraciones();
        double media = curso.getValoracion() == null ? 0.0 : curso.getValoracion();

        var anterior = valoracionRepository
                .findByUsuarioIdAndCursoId(usuario.getId(), curso.getId());

        double nuevaMedia;
        int nuevoTotal;

        if (anterior.isPresent() && n > 0) {
            // El alumno cambia su nota: se sustituye la anterior.
            nuevoTotal = n;
            nuevaMedia = (media * n - anterior.get().getPuntuacion() + puntuacion) / n;
        } else if (n == 0 || curso.getValoracion() == null) {
            // Curso sin valoraciones: la media es esta primera nota.
            nuevoTotal = 1;
            nuevaMedia = puntuacion;
        } else {
            // Nueva valoracion sobre un curso ya valorado.
            nuevoTotal = n + 1;
            nuevaMedia = (media * n + puntuacion) / nuevoTotal;
        }

        Valoracion valoracion = anterior.orElseGet(Valoracion::new);
        valoracion.setUsuario(usuario);
        valoracion.setCurso(curso);
        valoracion.setPuntuacion(puntuacion);
        valoracion.setComentario(
                comentario == null || comentario.isBlank() ? null : comentario.trim());
        valoracionRepository.save(valoracion);

        // Se guarda con 9 decimales (y no con 2): en cursos con miles de
        // valoraciones un voto nuevo mueve la media menos de 0,005, y redondear
        // a 2 decimales haria que la media nunca cambiara. Se muestra con 2.
        curso.setValoracion(Math.round(nuevaMedia * 1e9) / 1e9);
        curso.setNumeroValoraciones(nuevoTotal);
        return cursoRepository.save(curso);
    }
}
