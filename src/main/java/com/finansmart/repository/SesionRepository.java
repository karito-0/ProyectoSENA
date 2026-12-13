package com.finansmart.repository;

import com.finansmart.entity.Sesion;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SesionRepository extends JpaRepository<Sesion, Long> {
    java.util.Optional<Sesion> findByTokenDigestAndRevocadaEnIsNullAndExpiraEnAfter(String tokenDigest, java.time.LocalDateTime instante);
    java.util.List<Sesion> findAllByUsuarioIdAndRevocadaEnIsNull(Long usuarioId);
}
