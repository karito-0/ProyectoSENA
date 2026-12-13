package com.finansmart.repository;

import com.finansmart.entity.ReporteGastoCategoria;
import com.finansmart.entity.ReporteGastoCategoriaId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReporteGastoCategoriaRepository extends JpaRepository<ReporteGastoCategoria, ReporteGastoCategoriaId> {
}
