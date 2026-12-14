
package com.tfg.cursos.recomender;

public class AfinidadPopularidad {

    private static final double MAX_VISUALIZACIONES = 220747.0;

    public static Double calcular(Integer visualizaciones) {

        // Si no hay visualizaciones registradas, consideramos que son cero.
        if (visualizaciones == null) {
            visualizaciones = 0;
        }

        // No admitimos valores negativos.
        if (visualizaciones < 0) {
            return null;
        }

        // Normalizamos las visualizaciones mediante una escala logarítmica.
        return Math.log1p(visualizaciones)
                / Math.log1p(MAX_VISUALIZACIONES);
    }
}
