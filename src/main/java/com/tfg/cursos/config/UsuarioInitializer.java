
package com.tfg.cursos.config;

import com.tfg.cursos.model.Interes;
import com.tfg.cursos.model.Rol;
import com.tfg.cursos.model.Usuario;
import com.tfg.cursos.model.NivelUsuario;
import com.tfg.cursos.model.PreferenciaDuracion;

import com.tfg.cursos.repository.InteresRepository;
import com.tfg.cursos.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import java.util.Set;
import java.util.stream.Collectors;

@Component
@Order(2)
public class UsuarioInitializer implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final InteresRepository interesRepository;
    private final PasswordEncoder passwordEncoder;

    public UsuarioInitializer(
            UsuarioRepository usuarioRepository,
            InteresRepository interesRepository,
            PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.interesRepository = interesRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {

        crearUsuariosPorRol();

        String[] nombres = {
                "Lucia", "Carlos", "Marta", "Daniel", "Sofia",
                "Alejandro", "Elena", "Pablo", "Laura", "Diego"
        };

        String[] apellidos = {
                "Garcia", "Lopez", "Martinez", "Sanchez", "Perez"
        };

        List<Interes> interesesDisponibles = interesRepository.findAll();

        if (interesesDisponibles.isEmpty()) {
            System.out.println("No hay intereses disponibles.");
            return;
        }

        Random random = new Random(42);

        // Ciframos la contraseña demo una sola vez.
        String passwordCifrada = passwordEncoder.encode("demo123");

        for (int i = 1; i <= 50; i++) {

            String email = String.format("alumno%03d@tfg.com", i);

            // Evitar usuarios duplicados.
            if (usuarioRepository.findByEmail(email).isPresent()) {
                continue;
            }

            Usuario usuario = new Usuario();

            String nombre = nombres[random.nextInt(nombres.length)];
            String apellido = apellidos[random.nextInt(apellidos.length)];

            usuario.setNombre(nombre + " " + apellido);
            usuario.setEmail(email);
            usuario.setPassword(passwordCifrada);
            usuario.setRol(Rol.ALUMNO);

            // Nivel de conocimientos.
            NivelUsuario[] niveles = NivelUsuario.values();
            usuario.setNivel(niveles[random.nextInt(niveles.length)]);

            // Preferencia de duración.
            PreferenciaDuracion[] duraciones = PreferenciaDuracion.values();
            usuario.setPreferenciaDuracion(
                    duraciones[random.nextInt(duraciones.length)]
            );

            // Asignar entre 2 y 4 intereses diferentes.
            List<Interes> seleccion = new ArrayList<>(interesesDisponibles);
            Collections.shuffle(seleccion, random);

            int cantidad = 2 + random.nextInt(3);

            Set<Interes> interesesUsuario = seleccion
                    .subList(0, Math.min(cantidad, seleccion.size()))
                    .stream()
                    .collect(Collectors.toSet());

            usuario.setIntereses(interesesUsuario);

            usuarioRepository.save(usuario);
        }

        System.out.println("Inicialización de alumnos sintéticos completada.");
    }

    private void crearUsuariosPorRol() {

        // Contraseña común para las cuentas de prueba.
        String passwordCifrada = passwordEncoder.encode("Demo123!");

        // Crear administradores.
        for (int i = 1; i <= 3; i++) {
            crearUsuarioSiNoExiste(
                    "Admin " + i,
                    "admin" + i + "@demo.com",
                    Rol.ADMIN,
                    passwordCifrada
            );
        }

        // Crear profesores.
        for (int i = 1; i <= 20; i++) {
            crearUsuarioSiNoExiste(
                    "Profesor " + i,
                    "profesor" + i + "@demo.com",
                    Rol.PROFESOR,
                    passwordCifrada
            );
        }

        System.out.println("Inicialización de administradores y profesores completada.");
    }

    private void crearUsuarioSiNoExiste(
            String nombre,
            String email,
            Rol rol,
            String passwordCifrada) {

        if (usuarioRepository.findByEmail(email).isPresent()) {
            return;
        }

        Usuario usuario = new Usuario();
        usuario.setNombre(nombre);
        usuario.setEmail(email);
        usuario.setPassword(passwordCifrada);
        usuario.setRol(rol);

        usuarioRepository.save(usuario);

        System.out.println("Usuario creado: " + email);
    }
}
