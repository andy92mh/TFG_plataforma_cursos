package com.tfg.cursos.recomender;

public class AfinidadValoracion {

    public static Double calcular(Double valoracion) {

        // Si no existe valoración, no podemos calcular la afinidad.
        if (valoracion == null) {
            return null;
        }

        // Comprobamos que la valoración esté dentro del rango permitido.
        if (valoracion < 0 || valoracion > 5) {
            return null;
        }

        // Normalizamos la valoración a una escala de 0 a 1.
        return valoracion / 5.0;
    }
}