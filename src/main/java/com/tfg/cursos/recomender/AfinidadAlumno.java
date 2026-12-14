
package com.tfg.cursos.recomender;

import com.tfg.cursos.model.Curso;
import com.tfg.cursos.model.Interes;
import com.tfg.cursos.model.Usuario;

public final class AfinidadAlumno {

    private AfinidadAlumno() {}

    public static double calcular(Usuario usuario, Curso curso) {

        if (usuario == null || curso == null
                || usuario.getIntereses() == null
                || usuario.getIntereses().isEmpty()) {
            return 0.0;
        }

        double sumaAfinidades = 0.0;

        for (Interes interes : usuario.getIntereses()) {
            sumaAfinidades += AfinidadIntereses.calcular(
                    interes.getNombre(), curso);
        }

        return sumaAfinidades / usuario.getIntereses().size();
    }
}
