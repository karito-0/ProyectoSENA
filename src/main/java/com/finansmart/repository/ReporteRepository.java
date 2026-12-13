package com.finansmart.repository;

import com.finansmart.entity.Reporte;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ReporteRepository extends JpaRepository<Reporte, Long> {
    java.util.List<Reporte> findAllByUsuarioIdOrderByGeneradoEnDesc(Long usuarioId);
}
