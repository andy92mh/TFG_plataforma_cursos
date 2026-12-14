package com.tfg.cursos.config;

import com.tfg.cursos.model.Rol;
import com.tfg.cursos.model.Usuario;
import com.tfg.cursos.repository.UsuarioRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * Crea un administrador y un profesor de demostración para poder
 * probar las vistas de cada rol.
 *
 *   admin@tfg.com     / admin123
 *   profesor@tfg.com  / profesor123
 *   alumno001@tfg.com / demo123   (y hasta alumno050)
 */
@Component
@Order(6)
public class PersonalInitializer implements CommandLineRunner {

    private final UsuarioRepository usuarioRepository;
    private final PasswordEncoder passwordEncoder;

    public PersonalInitializer(UsuarioRepository usuarioRepository,
                               PasswordEncoder passwordEncoder) {
        this.usuarioRepository = usuarioRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        crearSiNoExiste("Administrador", "admin@tfg.com", "admin123", Rol.ADMIN);
        crearSiNoExiste("Profesor Demo", "profesor@tfg.com", "profesor123", Rol.PROFESOR);
    }

    private void crearSiNoExiste(String nombre, String email,
                                 String password, Rol rol) {

        if (usuarioRepository.findByEmail(email).isPresent()) {
            return;
        }

        Usuario usuario = new Usuario();
        usuario.setNombre(nombre);
        usuario.setEmail(email);
        usuario.setPassword(passwordEncoder.encode(password));
        usuario.setRol(rol);

        usuarioRepository.save(usuario);
    }
}
