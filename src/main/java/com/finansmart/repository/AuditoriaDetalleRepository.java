package com.finansmart.repository;

import com.finansmart.entity.AuditoriaDetalle;
import com.finansmart.entity.AuditoriaDetalleId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AuditoriaDetalleRepository extends JpaRepository<AuditoriaDetalle, AuditoriaDetalleId> {
}
