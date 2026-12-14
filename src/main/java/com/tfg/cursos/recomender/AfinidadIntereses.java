
package com.tfg.cursos.recomender;

import com.tfg.cursos.model.Curso;

import java.util.Map;

public final class AfinidadIntereses {

    private AfinidadIntereses() {}

    public static double calcular( String interes, Curso curso) {

        if (interes == null || curso == null) {
            return 0.0;
        }

        Map<String, Double> terminos =
                DiccionarioIntereses.obtenerTerminos(interes);

        if (terminos.isEmpty()) {
            return 0.0;
        }

        double mejorPuntuacion = 0.0;

        mejorPuntuacion = Math.max(mejorPuntuacion,
                CoincidenciaTexto.buscarMejorCoincidencia(
                        curso.getTitulo(), terminos));

        mejorPuntuacion = Math.max(mejorPuntuacion,
                CoincidenciaTexto.buscarMejorCoincidencia(
                        curso.getSubCategoria(), terminos));

        mejorPuntuacion = Math.max(mejorPuntuacion,
                CoincidenciaTexto.buscarMejorCoincidencia(
                        curso.getCategoria(), terminos));

        mejorPuntuacion = Math.max(mejorPuntuacion,
                CoincidenciaTexto.buscarMejorCoincidencia(
                        curso.getHabilidades(), terminos));

        mejorPuntuacion = Math.max(mejorPuntuacion,
                CoincidenciaTexto.buscarMejorCoincidencia(
                        curso.getDescripcion(), terminos));

        return mejorPuntuacion;
    }
}
