package com.tfg.cursos.repository;

import com.tfg.cursos.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UsuarioRepository
        extends JpaRepository<Usuario, Long> {
    Optional<Usuario> findByEmail(String email);
}