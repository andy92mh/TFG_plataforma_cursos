package com.tfg.cursos.recomender;

import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import com.tfg.cursos.model.PreferenciaDuracion;

public class DuracionParser {

    // Umbrales de clasificación
    private static final double HORAS_CORTA = 10;
    private static final double HORAS_MEDIA = 40;

    private static final double SEMANAS_CORTA = 2;
    private static final double SEMANAS_MEDIA = 6;

    // Patrones para identificar horas y semanas
    private static final Pattern HORAS_PATTERN =
            Pattern.compile("(\\d+(?:\\.\\d+)?)\\s*hours?");

    private static final Pattern HORAS_ESPANOL_PATTERN =
            Pattern.compile("(\\d+(?:\\.\\d+)?)\\s*horas?");

    private static final Pattern MINUTOS_PATTERN =
            Pattern.compile("(\\d+(?:\\.\\d+)?)\\s*minutes?");

    private static final Pattern SEMANAS_PATTERN =
            Pattern.compile("(\\d+(?:\\.\\d+)?)\\s*weeks?");

    // Intervalos de semanas, por ejemplo: 4 - 8 Weeks
    private static final Pattern INTERVALO_SEMANAS_PATTERN =
            Pattern.compile("(\\d+(?:\\.\\d+)?)\\s*-\\s*(\\d+(?:\\.\\d+)?)\\s*weeks?");

    // Meses y horas de dedicación semanal
    private static final Pattern MESES_HORAS_PATTERN =
            Pattern.compile("(\\d+(?:\\.\\d+)?)\\s*months?\\s*at\\s*(\\d+(?:\\.\\d+)?)\\s*hours?\\s*a\\s*week");

    // Duraciones expresadas en meses
    private static final Pattern MESES_PATTERN =
            Pattern.compile("(\\d+(?:\\.\\d+)?)\\s*months?");

    /**
     * Clasifica la duración de un curso.
     *
     * @param duracion texto original de duración del curso
     * @return CORTA, MEDIA, LARGA o null si no se puede clasificar
     */
    public static PreferenciaDuracion clasificar(String duracion) {

        if (duracion == null || duracion.isBlank()) {
            return null;
        }

        String texto = duracion.toLowerCase(Locale.ROOT)
                .trim()
                .replace(",", ".")
                .replaceAll("\\s+", " ");

        // 1. Intervalos de semanas
        Matcher intervalo = INTERVALO_SEMANAS_PATTERN.matcher(texto);

        if (intervalo.find()) {
            double minimo = Double.parseDouble(intervalo.group(1));
            double maximo = Double.parseDouble(intervalo.group(2));

            double puntoMedio = (minimo + maximo) / 2.0;

            return clasificarSemanas(puntoMedio);
        }

        // 2. Meses y horas de dedicación semanal
        Matcher mesesHoras = MESES_HORAS_PATTERN.matcher(texto);

        if (mesesHoras.find()) {
            double meses = Double.parseDouble(mesesHoras.group(1));
            double horasSemana = Double.parseDouble(mesesHoras.group(2));

            double semanas = meses * 4.345;
            double horasTotales = semanas * horasSemana;

            return clasificarHoras(horasTotales);
        }

        // 3. Horas en inglés
        Matcher horas = HORAS_PATTERN.matcher(texto);

        if (horas.find()) {
            double valor = Double.parseDouble(horas.group(1));
            return clasificarHoras(valor);
        }

        // 4. Horas en español
        Matcher horasEspanol = HORAS_ESPANOL_PATTERN.matcher(texto);

        if (horasEspanol.find()) {
            double valor = Double.parseDouble(horasEspanol.group(1));
            return clasificarHoras(valor);
        }

        // 5. Minutos
        Matcher minutos = MINUTOS_PATTERN.matcher(texto);

        if (minutos.find()) {
            double valor = Double.parseDouble(minutos.group(1)) / 60.0;
            return clasificarHoras(valor);
        }

        // 6. Semanas
        Matcher semanas = SEMANAS_PATTERN.matcher(texto);

        if (semanas.find()) {
            double valor = Double.parseDouble(semanas.group(1));
            return clasificarSemanas(valor);
        }

        // 7. Meses
        Matcher meses = MESES_PATTERN.matcher(texto);

        if (meses.find()) {
            double valor = Double.parseDouble(meses.group(1));
            return clasificarSemanas(valor * 4.345);
        }

        // 8. Información insuficiente o formato desconocido
        return null;
    }

    private static PreferenciaDuracion clasificarHoras(double horas) {

        if (horas <= HORAS_CORTA) {
            return PreferenciaDuracion.CORTA;
        }

        if (horas <= HORAS_MEDIA) {
            return PreferenciaDuracion.MEDIA;
        }

        return PreferenciaDuracion.LARGA;
    }

    private static PreferenciaDuracion clasificarSemanas(double semanas) {

        if (semanas <= SEMANAS_CORTA) {
            return PreferenciaDuracion.CORTA;
        }

        if (semanas <= SEMANAS_MEDIA) {
            return PreferenciaDuracion.MEDIA;
        }

        return PreferenciaDuracion.LARGA;
    }
}