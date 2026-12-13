package com.finansmart.repository;

import com.finansmart.entity.Presupuesto;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PresupuestoRepository extends JpaRepository<Presupuesto, Long> {
    java.util.List<Presupuesto> findAllByUsuarioIdOrderByPeriodoInicioDesc(Long usuarioId);
}
