
package com.tfg.cursos.recomender;

import com.tfg.cursos.model.PreferenciaDuracion;

public class AfinidadDuracion {

    /**
     * Calcula la afinidad entre la preferencia de duración
     * de un alumno y la duración de un curso.
     *
     * @param preferencia preferencia de duración del alumno
     * @param duracion duración original del curso
     * @return 1.0 si coinciden, 0.0 si no coinciden,
     *         o null si no se puede calcular
     */
    public static Double calcular(
            PreferenciaDuracion preferencia,
            String duracion) {

        if (preferencia == null || duracion == null || duracion.isBlank()) {
            return null;
        }

        PreferenciaDuracion duracionCurso =
                DuracionParser.clasificar(duracion);

        if (duracionCurso == null) {
            return null;
        }

        if (preferencia == duracionCurso) {
            return 1.0;
        }

        if (preferencia == PreferenciaDuracion.MEDIA
                || duracionCurso == PreferenciaDuracion.MEDIA) {
            return 0.3;
        }

        return 0.0;
    }
}
