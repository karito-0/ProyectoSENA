package com.finansmart.repository;

import com.finansmart.entity.Meta;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MetaRepository extends JpaRepository<Meta, Long> {
    java.util.List<Meta> findAllByUsuarioIdOrderByFechaObjetivoAsc(Long usuarioId);
    java.util.Optional<Meta> findByIdAndUsuarioId(Long id, Long usuarioId);
}
