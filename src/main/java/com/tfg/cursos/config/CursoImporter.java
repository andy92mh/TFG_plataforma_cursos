
package com.tfg.cursos.config;

import com.tfg.cursos.model.Curso;
import com.tfg.cursos.model.Rol;
import com.tfg.cursos.model.Usuario;
import com.tfg.cursos.repository.CursoRepository;
import com.tfg.cursos.repository.UsuarioRepository;
import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Component
@Order(3)
public class CursoImporter implements CommandLineRunner {

    private final CursoRepository cursoRepository;
    private final UsuarioRepository usuarioRepository;

    public CursoImporter(
            CursoRepository cursoRepository,
            UsuarioRepository usuarioRepository) {
        this.cursoRepository = cursoRepository;
        this.usuarioRepository = usuarioRepository;
    }

    private void importarCursos() throws IOException {

        ClassPathResource recurso =
                new ClassPathResource("Online_Courses.csv");

        List<Curso> cursos = new ArrayList<>();

        // Obtener los profesores y ordenarlos por email
        List<Usuario> profesores = usuarioRepository.findAll()
                .stream()
                .filter(usuario -> usuario.getRol() == Rol.PROFESOR)
                .sorted(Comparator.comparing(Usuario::getEmail))
                .toList();

        if (profesores.size() != 20) {
            throw new IllegalStateException(
                    "Se esperaban 20 profesores, pero se han encontrado "
                            + profesores.size()
            );
        }

        try (
                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(
                                recurso.getInputStream(),
                                StandardCharsets.UTF_8
                        )
                );

                CSVParser parser = CSVFormat.DEFAULT.builder()
                        .setDelimiter(',')
                        .setHeader()
                        .setAllowMissingColumnNames(true)
                        .setSkipHeaderRecord(true)
                        .setTrim(true)
                        .get()
                        .parse(reader)
        ) {

            for (CSVRecord registro : parser) {

                Curso curso = new Curso();

                curso.setTitulo(registro.get("Title"));
                curso.setUrl(registro.get("URL"));
                curso.setDescripcion(registro.get("Short Intro"));
                curso.setCategoria(registro.get("Category"));
                curso.setSubCategoria(registro.get("Sub-Category"));
                curso.setTipoCurso(registro.get("Course Type"));
                curso.setIdioma(registro.get("Language"));
                curso.setHabilidades(registro.get("Skills"));
                curso.setInstructores(registro.get("Instructors"));
                curso.setDuracion(registro.get("Duration"));
                curso.setPlataforma(registro.get("Site"));
                curso.setNivel(registro.get("Level"));

                // Convertir la valoración histórica
                Double valoracion =
                        convertirValoracion(registro.get("Rating"));

                curso.setValoracion(valoracion);

                // Recuperar el contador original
                Integer numeroValoraciones =
                        convertirNumeroValoraciones(
                                registro.get("Number of ratings")
                        );

                // Generar un contador si hay valoración
                // pero el número de valoraciones está vacío
                if (valoracion != null && numeroValoraciones == null) {
                    numeroValoraciones =
                            generarNumeroValoraciones(registro.get("URL"));
                }

                if (numeroValoraciones == null) {
                    numeroValoraciones = 0;
                }

                curso.setNumeroValoraciones(numeroValoraciones);

                curso.setNumeroVisualizaciones(
                        convertirVisualizaciones(
                                registro.get("Number of viewers")
                        )
                );

                // Asignar profesor de forma equilibrada
                Usuario profesor = profesores.get(
                        (int) ((registro.getRecordNumber() - 1)
                                % profesores.size())
                );

                curso.setProfesor(profesor);

                cursos.add(curso);
            }
        }

        cursoRepository.saveAll(cursos);

        System.out.println("Cursos importados: " + cursos.size());
        System.out.println(
                "Cursos almacenados en BD: " + cursoRepository.count()
        );
    }

    private Double convertirValoracion(String valor) {

        if (valor == null || valor.isBlank()) {
            return null;
        }

        String limpio = valor.trim();

        if (!limpio.matches(
                "(?i)^[0-5](\\.\\d+)?\\s*(stars?)?$")) {
            return null;
        }

        limpio = limpio.replaceAll(
                "(?i)\\s*stars?$", ""
        ).trim();

        return Double.valueOf(limpio);
    }

    private Integer convertirNumeroValoraciones(String valor) {

        if (valor == null || valor.isBlank()) {
            return null;
        }

        try {
            double numero = Double.parseDouble(
                    valor.replace(",", "").trim()
            );

            if (!Double.isFinite(numero)
                    || numero < 0
                    || numero > Integer.MAX_VALUE) {
                return null;
            }

            return (int) Math.round(numero);

        } catch (NumberFormatException e) {
            return null;
        }
    }

    private Integer generarNumeroValoraciones(String url) {

        // Generación reproducible entre 250 y 350
        int semilla = url == null ? 0 : url.hashCode();

        return 250 + Math.floorMod(semilla, 101);
    }

    private Integer convertirVisualizaciones(String valor) {

        if (valor == null || valor.isBlank()) {
            return null;
        }

        String numero = valor.replaceAll("[^0-9]", "");

        return numero.isEmpty()
                ? null
                : Integer.valueOf(numero);
    }

    @Override
    public void run(String... args) throws Exception {
        importarCursos();
    }
}
