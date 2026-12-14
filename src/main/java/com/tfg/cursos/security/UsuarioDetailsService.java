package com.tfg.cursos.security;

import com.tfg.cursos.model.Rol;
import com.tfg.cursos.model.Usuario;
import com.tfg.cursos.repository.UsuarioRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * Conecta Spring Security con nuestra tabla de usuarios.
 * El "nombre de usuario" del login es el correo electrónico.
 */
@Service
public class UsuarioDetailsService implements UserDetailsService {

    private final UsuarioRepository usuarioRepository;

    public UsuarioDetailsService(UsuarioRepository usuarioRepository) {
        this.usuarioRepository = usuarioRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email)
            throws UsernameNotFoundException {

        Usuario usuario = usuarioRepository.findByEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException(
                        "No existe ningún usuario con el correo " + email));

        Rol rol = usuario.getRol() != null ? usuario.getRol() : Rol.ALUMNO;

        return org.springframework.security.core.userdetails.User
                .withUsername(usuario.getEmail())
                .password(usuario.getPassword())
                .roles(rol.name())
                .build();
    }
}
