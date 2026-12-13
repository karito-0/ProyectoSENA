package com.finansmart.repository;

import com.finansmart.entity.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoriaRepository extends JpaRepository<Categoria, Long> {
    java.util.List<Categoria> findAllByActivaTrueOrderByNombreAsc();
    java.util.List<Categoria> findAllByTipoMovimientoAndActivaTrueOrderByNombreAsc(String tipoMovimiento);
}
