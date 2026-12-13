package com.finansmart.repository;

import com.finansmart.entity.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UsuarioRepository extends JpaRepository<Usuario, Long> {
    java.util.Optional<Usuario> findByCorreoNormalizadoIgnoreCase(String correoNormalizado);
    boolean existsByCorreoNormalizadoIgnoreCase(String correoNormalizado);
}
