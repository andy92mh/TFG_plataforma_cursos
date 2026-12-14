package com.tfg.cursos.config;

import com.tfg.cursos.model.Interes;
import com.tfg.cursos.repository.InteresRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.core.annotation.Order;

@Component
@Order(1)
public class InteresInitializer implements CommandLineRunner {

    private final InteresRepository interesRepository;

    public InteresInitializer(InteresRepository interesRepository) {
        this.interesRepository = interesRepository;
    }

    @Override
    public void run(String... args) {

        String[] intereses = {
                "Programación",
                "Desarrollo web",
                "Inteligencia artificial",
                "Ciencia de datos",
                "Machine Learning",
                "Ciberseguridad",
                "Bases de datos",
                "Diseño gráfico",
                "Diseño UX/UI",
                "Marketing digital",
                "Negocios y emprendimiento",
                "Finanzas",
                "Gestión de proyectos",
                "Idiomas",
                "Matemáticas",
                "Estadística",
                "Cloud Computing",
                "Desarrollo móvil",
                "Educación",
                "Productividad"
        };

        for (String nombre : intereses) {

            if (interesRepository.findByNombre(nombre).isEmpty()) {

                Interes interes = new Interes(nombre);

                interesRepository.save(interes);
            }
        }

        System.out.println("Catálogo de intereses inicializado correctamente.");
    }
}