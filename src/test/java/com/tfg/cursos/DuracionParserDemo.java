
package com.tfg.cursos;

import com.tfg.cursos.recomender.DuracionParser;
import com.tfg.cursos.model.PreferenciaDuracion;

public class DuracionParserDemo {

    public static void main(String[] args) {

        String[] duraciones = {
                "2 weeks",
                "4 weeks",
                "8 weeks",
                "Approx. 9 hours to complete",
                "Approx. 25 hours to complete",
                "Approx. 66 hours to complete",
                "30 Minutes",
                "4 months to complete",
                "6 months at 10 hours a week",
                "4 - 8 Weeks to complete",
                "2 horas",
                "Flexible schedule",
                ""
        };

        System.out.println("RESULTADOS DEL PARSER");
        System.out.println("------------------------------");

        for (String duracion : duraciones) {

            PreferenciaDuracion resultado =
                    DuracionParser.clasificar(duracion);

            System.out.printf("%-40s -> %s%n",
                    duracion.isBlank() ? "(vacía)" : duracion,
                    resultado);
        }
    }
}