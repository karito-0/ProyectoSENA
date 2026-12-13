package com.finansmart.repository;

import com.finansmart.entity.Auditoria;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuditoriaRepository extends JpaRepository<Auditoria, Long> {
    java.util.List<Auditoria> findAllByOrderByInstanteDesc();
}
