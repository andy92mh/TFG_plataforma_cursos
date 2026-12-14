
package com.tfg.cursos.recomender;

import java.util.Map;

public final class CoincidenciaTexto {

    private CoincidenciaTexto() {}

    public static double buscarMejorCoincidencia(
            String texto, Map<String, Double> terminos) {

        if (texto == null || texto.isBlank() || terminos == null) {
            return 0.0;
        }

        String textoNormalizado = DiccionarioIntereses.normalizar(texto);
        double mejorPuntuacion = 0.0;

        for (Map.Entry<String, Double> termino : terminos.entrySet()) {
            String palabra = termino.getKey();

            if (!palabra.isBlank()
                    && (" " + textoNormalizado + " ")
                    .contains(" " + palabra + " ")) {

                mejorPuntuacion = Math.max(
                        mejorPuntuacion, termino.getValue());
            }
        }

        return mejorPuntuacion;
    }
}
