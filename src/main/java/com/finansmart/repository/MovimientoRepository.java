package com.finansmart.repository;

import com.finansmart.entity.Movimiento;
import org.springframework.data.jpa.repository.JpaRepository;

public interface MovimientoRepository extends JpaRepository<Movimiento, Long> {
    java.util.List<Movimiento> findAllByUsuarioIdOrderByFechaDesc(Long usuarioId);
    java.util.List<Movimiento> findAllByUsuarioIdAndFechaBetweenOrderByFechaDesc(Long usuarioId, java.time.LocalDate desde, java.time.LocalDate hasta);
    java.util.List<Movimiento> findAllByUsuarioIdAndTipoAndFechaBetweenOrderByFechaDesc(Long usuarioId, String tipo, java.time.LocalDate desde, java.time.LocalDate hasta);
    java.util.List<Movimiento> findAllByUsuarioIdAndCategoriaIdAndFechaBetweenOrderByFechaDesc(Long usuarioId, Long categoriaId, java.time.LocalDate desde, java.time.LocalDate hasta);
}
