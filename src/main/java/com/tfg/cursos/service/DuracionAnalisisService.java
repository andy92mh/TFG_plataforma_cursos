package com.tfg.cursos.service;

import com.tfg.cursos.model.Curso;
import com.tfg.cursos.repository.CursoRepository;
import com.tfg.cursos.recomender.DuracionParser;
import com.tfg.cursos.model.PreferenciaDuracion;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class DuracionAnalisisService {

    private final CursoRepository cursoRepository;

    public DuracionAnalisisService(CursoRepository cursoRepository) {
        this.cursoRepository = cursoRepository;
    }

    /**
     * Analiza las duraciones de todos los cursos almacenados.
     *
     * @return resumen con el número de cursos de cada categoría
     */
    public Map<String, Long> analizarDuraciones() {

        List<Curso> cursos = cursoRepository.findAll();

        long cortos = 0;
        long medios = 0;
        long largos = 0;
        long sinClasificar = 0;

        for (Curso curso : cursos) {

            PreferenciaDuracion categoria =
                    DuracionParser.clasificar(curso.getDuracion());

            if (categoria == null) {
                sinClasificar++;
            } else {
                switch (categoria) {
                    case CORTA:
                        cortos++;
                        break;

                    case MEDIA:
                        medios++;
                        break;

                    case LARGA:
                        largos++;
                        break;
                }
            }
        }

        // Construimos el resumen de resultados
        Map<String, Long> resultados = new LinkedHashMap<>();

        resultados.put("TOTAL", (long) cursos.size());
        resultados.put("CORTA", cortos);
        resultados.put("MEDIA", medios);
        resultados.put("LARGA", largos);
        resultados.put("SIN_CLASIFICAR", sinClasificar);

        return resultados;
    }
}