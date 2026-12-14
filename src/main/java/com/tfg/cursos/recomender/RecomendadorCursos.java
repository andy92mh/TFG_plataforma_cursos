package com.tfg.cursos.recomender;

import com.tfg.cursos.model.Curso;
import com.tfg.cursos.model.Usuario;

public class RecomendadorCursos {
    private static final double PESO_INTERESES = 0.60;
    private static final double PESO_DURACION = 0.20;
    private static final double PESO_VALORACION = 0.20;

    public static Double calcular(Usuario usuario, Curso curso) {

        if (curso == null) {
            return null;
        }

        // 1. Calculamos las cuatro afinidades.

        Double intereses = null;

        if (usuario != null
                && usuario.getIntereses() != null
                && !usuario.getIntereses().isEmpty()) {
            intereses = AfinidadAlumno.calcular(usuario, curso);
        }

        Double duracion = null;

        if (usuario != null) {
            duracion = AfinidadDuracion.calcular(
                    usuario.getPreferenciaDuracion(),
                    curso.getDuracion()
            );
        }

        Double valoracion = AfinidadValoracion.calcular(
                curso.getValoracion()
        );

        Double popularidad = AfinidadPopularidad.calcular(
                curso.getNumeroVisualizaciones()
        );

        // 2. Contamos los criterios personalizados disponibles.

        int criteriosDisponibles = 0;

        if (intereses != null) criteriosDisponibles++;
        if (duracion != null) criteriosDisponibles++;
        if (valoracion != null) criteriosDisponibles++;

        // 3. Aplicamos la estrategia correspondiente.

        if (criteriosDisponibles == 0) {
            return popularidad;
        }

        if (criteriosDisponibles == 1) {

            Double criterio = intereses != null
                    ? intereses
                    : duracion != null
                      ? duracion
                      : valoracion;

            return (0.50 * criterio) + (0.50 * popularidad);
        }

        // 4. Con dos o tres criterios, redistribuimos
        // proporcionalmente los pesos originales.

        double puntuacion = 0.0;
        double sumaPesos = 0.0;

        if (intereses != null) {
            puntuacion += PESO_INTERESES * intereses;
            sumaPesos += PESO_INTERESES;
        }

        if (duracion != null) {
            puntuacion += PESO_DURACION * duracion;
            sumaPesos += PESO_DURACION;
        }

        if (valoracion != null) {
            puntuacion += PESO_VALORACION * valoracion;
            sumaPesos += PESO_VALORACION;
        }

        return puntuacion / sumaPesos;
    }
}
